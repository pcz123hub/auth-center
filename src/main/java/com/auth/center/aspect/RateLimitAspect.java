package com.auth.center.aspect;

import cn.hutool.cache.Cache;
import cn.hutool.cache.CacheUtil;
import com.auth.center.annotation.RateLimit;
import com.auth.center.enums.ResultCode;
import com.auth.center.exception.BusinessException;
import com.auth.center.utils.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

@Slf4j
@Aspect
@Component
public class RateLimitAspect {

    private final Cache<String, RateLimitCounter> cache = CacheUtil.newTimedCache(60000);

    @Around("@annotation(com.auth.center.annotation.RateLimit)")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        RateLimit annotation = method.getAnnotation(RateLimit.class);

        if (annotation == null) {
            return point.proceed();
        }

        String ip = SecurityUtils.getClientIp(null);
        String key = ip + ":" + method.getDeclaringClass().getName() + "." + method.getName();

        RateLimitCounter counter = cache.get(key);
        if (counter == null) {
            counter = new RateLimitCounter(1, System.currentTimeMillis());
            cache.put(key, counter, annotation.time() * 1000L);
        } else {
            if (System.currentTimeMillis() - counter.getStartTime() > annotation.time() * 1000L) {
                counter.setStartTime(System.currentTimeMillis());
                counter.setCount(1);
            } else {
                counter.setCount(counter.getCount() + 1);
            }
            if (counter.getCount() > annotation.count()) {
                log.warn("接口限流: key={}, limit={}/{}s", key, annotation.count(), annotation.time());
                throw new BusinessException(ResultCode.RATE_LIMIT);
            }
        }

        return point.proceed();
    }

    private static class RateLimitCounter {
        private int count;
        private long startTime;

        RateLimitCounter(int count, long startTime) {
            this.count = count;
            this.startTime = startTime;
        }

        public int getCount() { return count; }
        public void setCount(int count) { this.count = count; }
        public long getStartTime() { return startTime; }
        public void setStartTime(long startTime) { this.startTime = startTime; }
    }
}
