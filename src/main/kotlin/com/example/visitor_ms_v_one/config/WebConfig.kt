package com.example.visitor_ms_v_one.config

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.config.annotation.InterceptorRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

@Configuration
class WebConfig(
    @Autowired private val customAuthInterceptor: CustomAuthInterceptor
) : WebMvcConfigurer {

    override fun addInterceptors(registry: InterceptorRegistry) {
        registry.addInterceptor(customAuthInterceptor)
            .addPathPatterns("/**")
            .excludePathPatterns(
                "/api/auth/login",
                "/api/auth/register",
                "/public/**", "/swagger-ui.html",
                "/swagger-ui/**",
                "/v3/api-docs",
                "/v3/api-docs/**",
                "/swagger-resources",
                "/swagger-resources/**",
                "/webjars/**",
                "/favicon.ico"
            )
    }
}