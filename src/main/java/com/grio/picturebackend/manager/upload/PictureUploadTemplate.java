package com.grio.picturebackend.manager.upload;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.RandomUtil;
import com.grio.picturebackend.config.CosClientConfig;
import com.grio.picturebackend.exception.BusinessException;
import com.grio.picturebackend.exception.ErrorCode;
import com.grio.picturebackend.manager.CosManager;
import com.grio.picturebackend.model.dto.file.PictureUploadResult;
import com.qcloud.cos.COSClient;
import com.qcloud.cos.model.PutObjectResult;
import com.qcloud.cos.model.ciModel.persistence.CIObject;
import com.qcloud.cos.model.ciModel.persistence.ImageInfo;
import com.qcloud.cos.model.ciModel.persistence.ProcessResults;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;
import java.io.File;
import java.util.Date;
import java.util.List;

/**
 * 图片上传模板
 */
@Slf4j
public abstract class PictureUploadTemplate {
    @Resource
    private CosClientConfig cosClientConfig;

    @Resource
    private COSClient cosClient;

    @Resource
    private CosManager cosManager;


    /**
     * 上传图片
     * @param inputSource 输入源
     * @param uploadPathPrefix 上传路径前缀
     * @return
     */
    public PictureUploadResult uploadPicture(Object inputSource, String uploadPathPrefix) {
        //1.校验图片
        validatePicture(inputSource);
        //2.获取图片上传地址
        String uuid = RandomUtil.randomString(16);
        String originalFilename = getOriginalFilename(inputSource);
        String uploadFilename = String.format("%s_%s.%s", DateUtil.formatDate(new Date()), uuid, FileUtil.getSuffix(originalFilename));
        String uploadPath = String.format("%s/%s", uploadPathPrefix, uploadFilename);
        //解析结果并返回
        File file = null;
        try {
            //3. 创建临时文件，获取文件到服务器
            file = File.createTempFile(uploadPath, null);
            //处理文件来源
            processFile(inputSource, file);
            //4. 上传到对象存储
            PutObjectResult putObjectResult = cosManager.putPictureObject(uploadPath, file);
            //5. 获取图片信息对象
            ImageInfo imageInfo = putObjectResult.getCiUploadResult().getOriginalInfo().getImageInfo();

            //获取图片处理后的结果
            ProcessResults processResults = putObjectResult.getCiUploadResult().getProcessResults();
            List<CIObject> objectList = processResults.getObjectList();
            if (CollUtil.isNotEmpty(objectList)) {
                // 0 - 获取压缩之后得到的文件信息
                CIObject compressedCiObject = objectList.get(0);
                // 1 - 获取缩略图信息，默认等于压缩图
                CIObject thumbnailCiObject = compressedCiObject;
                if (objectList.size() > 1) {
                    thumbnailCiObject = objectList.get(1);
                }
                //封装压缩图的返回结果
                return buildResult(originalFilename, compressedCiObject, thumbnailCiObject);
            }

            return buildResult(originalFilename, file, uploadPath, imageInfo);
        } catch (Exception e) {
            log.error("图片上传到对象存储失败", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "上传失败");
        } finally {
            //临时文件清理
            deleteTempFile(file);
        }

    }


    /**
     * 处理文件来源
     *
     * @param inputSource
     * @param file
     */
    protected abstract void processFile(Object inputSource, File file) throws Exception;
    /**
     * 获取原始文件名
     * @param inputSource
     * @return
     */
    protected abstract String getOriginalFilename(Object inputSource);

    /**
     * 检验输入源（文件或url）
     * @param inputSource
     */
    protected abstract void validatePicture(Object inputSource);

    /**
     * 临时文件清理
     */
    public void deleteTempFile(File file) {
        if (file == null) {
            return;
        }
        //删除临时文件
        boolean deleteResult = file.delete();
        if (!deleteResult) {
            log.error("file delete error, filepath = {}", file.getAbsolutePath());
        }

    }

    /**
     * 封装返回结果
     */
    private PictureUploadResult buildResult(String originalFilename, File file, String uploadPath, ImageInfo imageInfo) {
        //计算宽高
        int picWidth = imageInfo.getWidth();
        int picHeight = imageInfo.getHeight();
        double picScale = NumberUtil.round((picWidth * 1.0) / picHeight, 2).doubleValue();

        //封装返回结果
        PictureUploadResult pictureUploadResult = new PictureUploadResult();
        pictureUploadResult.setUrl(cosClientConfig.getHost() + "/" + uploadPath);
        pictureUploadResult.setPicName(FileUtil.mainName(originalFilename));
        pictureUploadResult.setPicSize(FileUtil.size(file));
        pictureUploadResult.setPicWidth(picWidth);
        pictureUploadResult.setPicHeight(picHeight);
        pictureUploadResult.setPicScale(picScale);
        pictureUploadResult.setPicFormat(imageInfo.getFormat());

        //返回结果
        return pictureUploadResult;
    }

    /**
     * 封装返回结果
     * @param originalFilename
     * @param compressedCiObject
     */
    private PictureUploadResult buildResult(String originalFilename, CIObject compressedCiObject, CIObject thumbnailCiObject) {
        //计算宽高
        int picWidth = compressedCiObject.getWidth();
        int picHeight = compressedCiObject.getHeight();
        double picScale = NumberUtil.round((picWidth * 1.0) / picHeight, 2).doubleValue();

        //封装返回结果
        PictureUploadResult pictureUploadResult = new PictureUploadResult();
        //设置原图地址
        pictureUploadResult.setUrl(cosClientConfig.getHost() + "/" + compressedCiObject.getKey());
        pictureUploadResult.setPicName(FileUtil.mainName(originalFilename));
        pictureUploadResult.setPicSize(compressedCiObject.getSize().longValue());
        pictureUploadResult.setPicWidth(picWidth);
        pictureUploadResult.setPicHeight(picHeight);
        pictureUploadResult.setPicScale(picScale);
        pictureUploadResult.setPicFormat(compressedCiObject.getFormat());
        // 设置缩略图地址
        pictureUploadResult.setThumbnailUrl(cosClientConfig.getHost() + "/" + thumbnailCiObject.getKey());

        //返回结果
        return pictureUploadResult;
    }

}
