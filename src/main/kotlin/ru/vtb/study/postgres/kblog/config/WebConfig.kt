package ru.vtb.study.postgres.kblog.config

import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.config.annotation.InterceptorRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer
import ru.vtb.study.postgres.kblog.service.AuditInterceptor

@Configuration
class WebConfig(private val auditInterceptor: AuditInterceptor) : WebMvcConfigurer {

    override fun addInterceptors(registry: InterceptorRegistry) {
        registry.addInterceptor(auditInterceptor)
    }
}