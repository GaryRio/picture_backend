package com.grio.picturebackend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.grio.picturebackend.model.domain.SpaceUser;
import com.grio.picturebackend.model.dto.spaceuser.SpaceUserAddRequest;
import com.grio.picturebackend.model.dto.spaceuser.SpaceUserQueryRequest;
import com.grio.picturebackend.model.vo.SpaceUserVO;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
* @author 14299
* @description 针对表【space_user(空间用户关联)】的数据库操作Service
* @createDate 2025-11-10 11:05:06
*/
public interface SpaceUserService extends IService<SpaceUser> {

    long addSpaceUser(SpaceUserAddRequest spaceUserAddRequest);

    void validSpaceUser(SpaceUser spaceUser, boolean add);

    QueryWrapper<SpaceUser> getQueryWrapper(SpaceUserQueryRequest spaceUserQueryRequest);

    SpaceUserVO getSpaceUserVO(SpaceUser spaceUser, HttpServletRequest request);

    List<SpaceUserVO> getSpaceUserVOList(List<SpaceUser> spaceUserList);
}
