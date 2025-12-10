package com.example.visitor_ms_v_one.repository


import com.example.visitor_ms_v_one.config.DatabaseConfig
import com.example.visitor_ms_v_one.model.entity.User
import com.example.visitor_ms_v_one.repository.database.query.UserQuery
import org.springframework.stereotype.Repository
import org.sql2o.Sql2o

@Repository
interface UserRepository {
    fun create(user: User): Int
    fun read(): MutableList<User>
    fun findByEmail (email: String): User ?
    fun findByUsername (username: String): User?
    fun findAll(): List<User>
    fun findById(id: Long): User?
    fun update(user: User): Boolean
    fun deleteById(id: Long): Boolean
}

@Repository
class UserRepositoryImpl (): UserRepository {
    private var sql2o: Sql2o? = DatabaseConfig.sql2o
    override fun create(user: User): Int {
        return sql2o?.open()?.createQuery(UserQuery.INSERT)?.bind(user)?.executeUpdate()?.getKey(Int::class.java) ?: 0
    }

    override fun read(): MutableList<User> {
        return sql2o?.open()?.createQuery(UserQuery.READ)?.executeAndFetch(User::class.java) ?: mutableListOf()
    }

    override fun findByUsername(username: String): User? {
        return sql2o?.open()?.createQuery(UserQuery.FIND_BY_USERNAME)
            ?.addParameter("username", username)
            ?.executeAndFetchFirst(User::class.java)
    }

    override fun findByEmail(email: String): User? {
        return sql2o?.open()?.createQuery(UserQuery.FIND_BY_EMAIL)
            ?.addParameter("email", email)
            ?.executeAndFetchFirst(User::class.java)
    }

    override fun findAll(): List<User> {
        return sql2o?.open()?.createQuery(UserQuery.FIND_ALL)
            ?.executeAndFetch(User::class.java) ?: mutableListOf()
    }

    override fun findById(id: Long): User? {
        return sql2o?.open()?.createQuery(UserQuery.FIND_BY_ID)
            ?.addParameter("id", id)
            ?.executeAndFetchFirst(User::class.java)
    }

    override fun update(user: User): Boolean {
        return sql2o?.open()
            ?.createQuery(UserQuery.UPDATE)
            ?.bind(user)
            ?.executeUpdate()
            ?.result
            ?.let { it > 0 } ?: false
    }

    override fun deleteById(id: Long): Boolean {
        return sql2o?.open()
            ?.createQuery(UserQuery.DELETE_BY_ID)
            ?.addParameter("id", id)
            ?.executeUpdate()
            ?.result
            ?.let { it > 0 } ?: false
    }
}