package com.auth.center.aspect;

import cn.hutool.json.JSONUtil;
import com.auth.center.annotation.AuditLog;
import com.auth.center.service.SysAuditLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class AuditLogAspect {

    private final SysAuditLogService auditLogService;

    @Around("@annotation(com.auth.center.annotation.AuditLog)")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long startTime = System.currentTimeMillis();

        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        AuditLog annotation = method.getAnnotation(AuditLog.class);

        // 获取请求信息
        HttpServletRequest request = null;
        ServletRequestAttributes ra = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (ra != null) {
            request = ra.getRequest();
        }

        String action = annotation.action();
        String resourceType = annotation.resourceType();
        String requestMethod = request != null ? request.getMethod() : null;
        String requestUrl = request != null ? request.getRequestURI() : null;
        String requestParams = null;

        if (annotation.recordParams() && request != null) {
            Map<String, Object> params = new HashMap<>();
            // 请求参数
            request.getParameterMap().forEach((k, v) -> {
                if (!"password".equalsIgnoreCase(k) && !"oldPassword".equalsIgnoreCase(k)) {
                    params.put(k, v.length == 1 ? v[0] : v);
                }
            });
            if (!params.isEmpty()) {
                requestParams = JSONUtil.toJsonStr(params);
            }
        }

        try {
            Object result = point.proceed();
            long duration = System.currentTimeMillis() - startTime;

            auditLogService.recordOperation(action, resourceType, null,
                    requestMethod, requestUrl, requestParams, 200, "成功", duration);

            return result;
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            auditLogService.recordOperation(action, resourceType, null,
                    requestMethod, requestUrl, requestParams, 500, e.getMessage(), duration);
            throw e;
        }
    }
}
