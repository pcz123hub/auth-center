package com.auth.center.mapper;

import com.auth.center.model.entity.SysPermission;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SysPermissionMapper extends BaseMapper<SysPermission> {

    List<SysPermission> selectByRoleId(Long roleId);

    List<SysPermission> selectByUserId(Long userId);

    List<SysPermission> selectMenuByUserId(Long userId);
}
