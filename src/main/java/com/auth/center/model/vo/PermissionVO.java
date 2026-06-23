package com.auth.center.model.vo;

import lombok.Data;

import java.util.List;

@Data
public class PermissionVO {
    private Long id;
    private Long parentId;
    private String permName;
    private String permCode;
    private Integer permType;
    private String path;
    private String component;
    private String icon;
    private String perms;
    private Integer sort;
    private Integer visible;
    private Integer status;
    private String remark;
    private List<PermissionVO> children;
}
