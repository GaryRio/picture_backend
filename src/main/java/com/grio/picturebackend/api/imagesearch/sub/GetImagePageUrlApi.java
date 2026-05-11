package com.grio.picturebackend.api.imagesearch.sub;

import cn.hutool.core.exceptions.UtilException;
import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.URLUtil;
import cn.hutool.http.HttpException;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpStatus;
import cn.hutool.json.JSONUtil;
import com.grio.picturebackend.exception.BusinessException;
import com.grio.picturebackend.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 获取以图搜图页面地址（step1）
 */
@Slf4j
public class GetImagePageUrlApi {

    public static String getImagePageUrl(String imageUrl) {
        HashMap<String, Object> formData = new HashMap<>();
        formData.put("image", imageUrl);
        formData.put("tn", "pc");
        formData.put("from", "pc");
        formData.put("image_source", "PC_UPLOAD_URL");
        // 获取当前时间戳
        long uptime = System.currentTimeMillis();
        // 请求地址
        String url = "https://graph.baidu.com/upload?uptime=" + uptime;
        String acsToken = "1762146718623_1762152301224_ZXfXd6RehTKkpjBhqAQROJ//Rc/E/Ge2j3b/Jv+ePqaHDDjnN+1ohe13FBLMvSdiitmVOsNELQ0tMi15rBC+es0GG62I1WCBm5FCt7y2BVk3gWN7BghZI/TVwrnEm8h1A0F6nZvlTB/yxa1jWox+27S3xXbnqaeIFpaUb8bAwRp08Z7FXcpAbJxVMkf55h4K115wdIb7kd6s2cGtdsTgzPU5tX0XzGhep4T76VjbGUgGvg3BWtj/cchLAEtGx1TI77+3lOMwP+EghD7DNd2GqhBJBQuoBJvDdpXhrg/nc3WiYza/szHmoyrARxzQAdKBL5VGhcllKrg2kPFo6rGADLUl1SN0tCTNLXgZBBb795Dxre1QbuGDyps5gXdLxMQ8fbfcUxBFqpmH+pMJlDmlpQh2sx5PpFwiDDZiwfCiKgoEeK9okE+yZgcxcjmuRMZbm7IU2u8wNt47bv6VH73o9g==";

        try {
            HttpResponse httpResponse = HttpRequest.post(url)
                    .form(formData)
                    .header("Acs-Token", acsToken)
                    .timeout(5000)
                    .execute();
            if (httpResponse.getStatus() != HttpStatus.HTTP_OK) {
                throw new BusinessException(ErrorCode.OPERATION_ERROR, "接口调用失败");
            }
            //解析响应
            String body = httpResponse.body();
            Map<String, Object> result = JSONUtil.toBean(body, Map.class);
            //处理解析结果
            if (result == null || !Integer.valueOf(0).equals(result.get("status"))) {
                throw new BusinessException(ErrorCode.OPERATION_ERROR, "接口调用失败");
            }
            Map<String, Object> data = (Map<String, Object>) result.get("data");
            //对url进行解码
            String rawUrl = (String) data.get("url");
            String searchResultUrl = URLUtil.decode(rawUrl, StandardCharsets.UTF_8);
            if (StrUtil.isBlank(searchResultUrl)) {
                throw new BusinessException(ErrorCode.OPERATION_ERROR, "未返回有效的结果地址");
            }
            return searchResultUrl;
        } catch (Exception e) {
            log.error("获取图片搜索接口失败", e);
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "搜索失败");
        }
    }

    public static void main(String[] args) {
        //测试
        String imageUrl = "https://grio-picture-1326966241.cos.ap-nanjing.myqcloud.com/space/1984075130253541378/2025-10-31_5bEmdYWfUneR2vvK.webp";
        String searchResultUrl = getImagePageUrl(imageUrl);
        System.out.println("searchResultUrl = " + searchResultUrl);
    }
}
