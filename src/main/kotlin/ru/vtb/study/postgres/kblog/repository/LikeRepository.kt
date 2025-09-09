package ru.vtb.study.postgres.kblog.repository

import org.springframework.data.jpa.repository.JpaRepository
import ru.vtb.study.postgres.kblog.entity.Like
import java.util.*

interface LikeRepository : JpaRepository<Like, UUID> {
}