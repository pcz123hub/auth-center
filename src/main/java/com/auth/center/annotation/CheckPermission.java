package com.auth.center.annotation;

import java.lang.annotation.*;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CheckPermission {

    /**
     * 需要的权限标识
     */
    String[] value() default {};

    /**
     * 逻辑关系 AND(同时满足) | OR(满足其一)
     */
    Logical logical() default Logical.OR;

    enum Logical {
        AND, OR
    }
}
