package ru.vtb.study.postgres.kblog.service

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.servlet.HandlerInterceptor
import ru.vtb.study.postgres.kblog.entity.User

@Component
class AuditInterceptor(private val auditUserContext: AuditUserContext) : HandlerInterceptor {

    override fun preHandle(request: HttpServletRequest, response: HttpServletResponse, handler: Any): Boolean {
        val authentication = SecurityContextHolder.getContext().authentication
        val userId = authentication?.principal?.let {
            if (it is User) it.id else null
        }
        auditUserContext.setCurrentUser(userId)
        return true
    }

    override fun afterCompletion(
        request: HttpServletRequest,
        response: HttpServletResponse,
        handler: Any,
        ex: Exception?
    ) {
        auditUserContext.clearCurrentUser()
    }
}