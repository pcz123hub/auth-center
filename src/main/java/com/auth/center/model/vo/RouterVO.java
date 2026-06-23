package com.auth.center.model.vo;

import lombok.Data;

import java.util.List;

@Data
public class RouterVO {
    private Long id;
    private Long parentId;
    private String name;
    private String path;
    private String component;
    private String icon;
    private Integer sort;
    private Integer visible;
    private String permCode;
    private Meta meta;
    private List<RouterVO> children;

    @Data
    public static class Meta {
        private String title;
        private String icon;
        private List<String> perms;
        private Boolean hidden;

        public Meta(String title, String icon, List<String> perms, Boolean hidden) {
            this.title = title;
            this.icon = icon;
            this.perms = perms;
            this.hidden = hidden;
        }
    }
}
