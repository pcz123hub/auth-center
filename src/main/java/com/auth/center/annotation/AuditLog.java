package com.auth.center.annotation;

import java.lang.annotation.*;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AuditLog {

    /**
     * 操作描述
     */
    String action() default "";

    /**
     * 资源类型
     */
    String resourceType() default "";

    /**
     * 是否记录请求参数
     */
    boolean recordParams() default true;
}
