package ru.vtb.study.postgres.kblog.service

import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.util.*
import javax.sql.DataSource

@Component
class AuditUserContext(private val dataSource: DataSource) {

    @Transactional
    fun setCurrentUser(userId: UUID?) {
        val connection = dataSource.connection
        try {
            val statement = connection.createStatement()
            if (userId != null) {
                statement.execute("SET LOCAL app.current_user_id = '$userId'")
            } else {
                statement.execute("SET LOCAL app.current_user_id TO NULL")
            }
        } finally {
            connection.close()
        }
    }

    fun clearCurrentUser() {
        setCurrentUser(null)
    }
}