package com.auth.center.annotation;

import java.lang.annotation.*;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireRole {

    /**
     * 需要的角色编码
     */
    String[] value() default {};

    /**
     * 逻辑关系
     */
    Logical logical() default Logical.OR;

    enum Logical {
        AND, OR
    }
}
