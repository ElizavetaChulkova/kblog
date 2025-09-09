package ru.vtb.study.postgres.kblog.exception

class UsernameNotFoundException(
    override val message: String
) : RuntimeException() {}