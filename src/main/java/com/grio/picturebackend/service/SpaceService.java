package com.grio.picturebackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.baomidou.mybatisplus.extension.service.IService;

import com.grio.picturebackend.model.domain.Space;
import com.grio.picturebackend.model.domain.User;
import com.grio.picturebackend.model.dto.space.SpaceAddRequest;
import com.grio.picturebackend.model.dto.space.SpaceQueryRequest;
import com.grio.picturebackend.model.vo.SpaceVO;

import javax.servlet.http.HttpServletRequest;

/**
* @author 14299
* @description 针对表【space(空间)】的数据库操作Service
* @createDate 2025-09-18 15:26:06
*/
public interface SpaceService extends IService<Space> {

    /**
     * 创建空间
     * @param spaceAddRequest
     * @param loginUser
     * @return
     */
    long addSpace(SpaceAddRequest spaceAddRequest, User loginUser);
    /**
     * 校验
     * @param Space
     */
    void validateSpace(Space Space, boolean add);
    
    /**
     * 获取查询条件
     * @param SpaceQueryRequest
     * @return
     */
    QueryWrapper<Space> getQueryWrapper(SpaceQueryRequest SpaceQueryRequest);

    /**
     * 获取空间包装类
     * @param Space
     * @return
     */
    SpaceVO getSpaceVO(Space Space);

    /**
     * 获取空间包装类（分页）
     * @param SpacePage
     * @param request
     * @return
     */
    Page<SpaceVO> getSpaceVOPage(Page<Space> SpacePage, HttpServletRequest request);

    /**
     * 根据空间等级填充空间信息
     * @param space
     */
    void fillSpaceBySpaceLevel(Space space);
}
