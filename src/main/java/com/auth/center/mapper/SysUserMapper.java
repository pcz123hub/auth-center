package com.auth.center.mapper;

import com.auth.center.model.entity.SysUser;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    List<String> selectRoleCodesByUserId(Long userId);

    List<String> selectPermCodesByUserId(Long userId);

    List<String> selectPermsByUserId(Long userId);
}
