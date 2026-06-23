package com.auth.center.aspect;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import com.auth.center.annotation.CheckPermission;
import com.auth.center.enums.ResultCode;
import com.auth.center.exception.BusinessException;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.List;

@Aspect
@Component
public class CheckPermissionAspect {

    @Around("@annotation(com.auth.center.annotation.CheckPermission) || @within(com.auth.center.annotation.CheckPermission)")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();

        // 类上的注解
        CheckPermission classAnnotation = point.getTarget().getClass().getAnnotation(CheckPermission.class);
        // 方法上的注解（覆盖类）
        CheckPermission methodAnnotation = method.getAnnotation(CheckPermission.class);

        CheckPermission annotation = methodAnnotation != null ? methodAnnotation : classAnnotation;
        if (annotation == null) {
            return point.proceed();
        }

        String[] perms = annotation.value();
        CheckPermission.Logical logical = annotation.logical();

        if (perms.length == 0) {
            return point.proceed();
        }

        // 获取当前用户的权限
        List<String> userPerms = StpUtil.getPermissionList();

        boolean hasPermission;
        if (logical == CheckPermission.Logical.AND) {
            hasPermission = userPerms.containsAll(java.util.Arrays.asList(perms));
        } else {
            hasPermission = java.util.Arrays.stream(perms).anyMatch(userPerms::contains);
        }

        if (!hasPermission) {
            throw new BusinessException(ResultCode.PERMISSION_DENIED,
                    "缺少权限: " + String.join(", ", perms));
        }

        return point.proceed();
    }
}
