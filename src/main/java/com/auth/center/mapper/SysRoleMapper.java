package com.auth.center.mapper;

import com.auth.center.model.entity.SysRole;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {

    List<Long> selectPermIdsByRoleId(Long roleId);

    List<Long> selectUserIdsByRoleId(Long roleId);

    List<SysRole> selectRolesByUserId(Long userId);
}
