package com.auth.center.config;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.context.model.SaRequest;
import cn.dev33.satoken.context.model.SaResponse;
import cn.dev33.satoken.filter.SaServletFilter;
import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaHttpMethod;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Slf4j
@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    /**
     * 注册 Sa-Token 拦截器，注解鉴权
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SaInterceptor())
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/api/auth/login",
                        "/api/auth/logout",
                        "/api/oauth2/authorize",
                        "/api/oauth2/token",
                        "/api/auth/captcha",
                        "/api/system/health",
                        "/error"
                );
    }

    /**
     * CORS 跨域配置
     */
    @Bean
    public SaServletFilter corsFilter() {
        return new SaServletFilter()
                .addInclude("/**")
                .addExclude("/favicon.ico")
                .setBeforeAuth(r -> {
                    SaHolder.getResponse()
                            .setHeader("Access-Control-Allow-Origin", "*")
                            .setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS, PATCH")
                            .setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization, X-Requested-With")
                            .setHeader("Access-Control-Max-Age", "3600")
                            .setHeader("Access-Control-Expose-Headers", "Authorization");

                    // 预检请求直接返回
                    if (SaHolder.getRequest().getMethod().equals(SaHttpMethod.OPTIONS.name())) {
                        SaHolder.getResponse().setStatus(200);
                        return;
                    }
                });
    }
}
