package com.auth.center.aspect;

import cn.dev33.satoken.stp.StpUtil;
import com.auth.center.annotation.RequireRole;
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
public class RequireRoleAspect {

    @Around("@annotation(com.auth.center.annotation.RequireRole) || @within(com.auth.center.annotation.RequireRole)")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();

        RequireRole classAnnotation = point.getTarget().getClass().getAnnotation(RequireRole.class);
        RequireRole methodAnnotation = method.getAnnotation(RequireRole.class);

        RequireRole annotation = methodAnnotation != null ? methodAnnotation : classAnnotation;
        if (annotation == null) {
            return point.proceed();
        }

        String[] roles = annotation.value();
        RequireRole.Logical logical = annotation.logical();

        if (roles.length == 0) {
            return point.proceed();
        }

        List<String> userRoles = StpUtil.getRoleList();

        boolean hasRole;
        if (logical == RequireRole.Logical.AND) {
            hasRole = userRoles.containsAll(java.util.Arrays.asList(roles));
        } else {
            hasRole = java.util.Arrays.stream(roles).anyMatch(userRoles::contains);
        }

        if (!hasRole) {
            throw new BusinessException(ResultCode.PERMISSION_DENIED,
                    "需要角色: " + String.join(", ", roles));
        }

        return point.proceed();
    }
}
