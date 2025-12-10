package com.example.visitor_ms_v_one.repository

import com.example.visitor_ms_v_one.model.entity.Visitor
import com.example.visitor_ms_v_one.model.entity.VisitorWithHost
import com.example.visitor_ms_v_one.model.response.CurrentVisitorResponse
import com.example.visitor_ms_v_one.repository.database.query.VisitorQuery
import org.springframework.stereotype.Repository
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter


@Repository
interface VisitorRepository {
    fun create(visitor: Visitor): Int
    fun findAll(): List<Visitor>
    fun findById(id: Long): Visitor?
    fun findByHostId(hostId: Long): List<Visitor>
    fun findCurrentVisitors(): List<Visitor>
    fun findTodayVisitors(): List<Visitor>
    fun update(visitor: Visitor): Boolean
    fun deleteById(id: Long): Boolean
    fun checkOutVisitor(id: Long): Boolean

    fun findAllWithHost(): List<VisitorWithHost>
    fun findByIdWithHost(id: Long): VisitorWithHost?
    fun findCurrentVisitorsWithHost(): CurrentVisitorResponse?
    fun findTodayVisitorsWithHost(): List<VisitorWithHost>
    fun findByHostIdWithHost(hostId: Long): List<VisitorWithHost>
}

@Repository
class VisitorRepositoryImpl : VisitorRepository {
    private val sql2o = com.example.visitor_ms_v_one.config.DatabaseConfig.sql2o

    override fun create(visitor: Visitor): Int {
        return sql2o?.open()?.createQuery(VisitorQuery.INSERT)?.bind(visitor)?.executeUpdate()?.getKey(Int::class.java) ?: 0
    }

    override fun findAll(): List<Visitor> {
        return sql2o?.open()?.createQuery(VisitorQuery.FIND_ALL)?.executeAndFetch(Visitor::class.java) ?: emptyList()
    }

    override fun findById(id: Long): Visitor? {
        return sql2o?.open()?.createQuery(VisitorQuery.FIND_BY_ID)
            ?.addParameter("id", id)
            ?.executeAndFetchFirst(Visitor::class.java)
    }

    override fun findByHostId(hostId: Long): List<Visitor> {
        return sql2o?.open()?.createQuery(VisitorQuery.FIND_BY_HOST_ID)
            ?.addParameter("hostId", hostId)
            ?.executeAndFetch(Visitor::class.java) ?: emptyList()
    }

    override fun findCurrentVisitors(): List<Visitor> {
        return sql2o?.open()?.createQuery(VisitorQuery.FIND_CURRENT_VISITORS)?.executeAndFetch(Visitor::class.java) ?: emptyList()
    }

    override fun findTodayVisitors(): List<Visitor> {
        return sql2o?.open()?.createQuery(VisitorQuery.FIND_TODAY_VISITORS)?.executeAndFetch(Visitor::class.java) ?: emptyList()
    }

    override fun update(visitor: Visitor): Boolean {
        return sql2o?.open()
            ?.createQuery(VisitorQuery.UPDATE)
            ?.bind(visitor)
            ?.executeUpdate()
            ?.result
            ?.let { it > 0 } ?: false
    }

    override fun deleteById(id: Long): Boolean {
        return sql2o?.open()
            ?.createQuery(VisitorQuery.DELETE_BY_ID)
            ?.addParameter("id", id)
            ?.executeUpdate()
            ?.result
            ?.let { it > 0 } ?: false
    }

    override fun checkOutVisitor(id: Long): Boolean {
        return sql2o?.open()
            ?.createQuery(VisitorQuery.CHECK_OUT)
            ?.addParameter("id", id)
            ?.executeUpdate()
            ?.result
            ?.let { it > 0 } ?: false
    }

    override fun findAllWithHost(): List<VisitorWithHost> {
        return sql2o?.open()?.createQuery(VisitorQuery.FIND_ALL_WITH_HOST)?.executeAndFetch(VisitorWithHost::class.java) ?: emptyList()
    }

    override fun findByIdWithHost(id: Long): VisitorWithHost? {
        return sql2o?.open()?.createQuery(VisitorQuery.FIND_BY_ID_WITH_HOST)
            ?.addParameter("id", id)
            ?.executeAndFetch(VisitorWithHost::class.java)?.firstOrNull()
    }

    override fun findCurrentVisitorsWithHost(): CurrentVisitorResponse? {
        return sql2o?.open()?.createQuery(VisitorQuery.FIND_CURRENT_VISITORS_WITH_HOST)
            ?.executeAndFetch(CurrentVisitorResponse::class.java)?.firstOrNull()
    }

    override fun findTodayVisitorsWithHost(): List<VisitorWithHost> {
        return sql2o?.open()?.createQuery(VisitorQuery.FIND_TODAY_VISITORS_WITH_HOST)?.executeAndFetch(VisitorWithHost::class.java)?: emptyList()
    }

    override fun findByHostIdWithHost(hostId: Long): List<VisitorWithHost> {
        return sql2o?.open()?.createQuery(VisitorQuery.FIND_BY_HOST_ID_WITH_HOST)
            ?.addParameter("hostId", hostId)
            ?.executeAndFetch(VisitorWithHost::class.java)?: emptyList()
    }



    // Helper method to safely convert any timestamp object to Instant
    private fun convertToInstant(obj: Any?): java.time.Instant? {
        return when (obj) {
            is java.sql.Timestamp -> obj.toInstant()
            is java.sql.Date -> obj.toInstant()
            is java.util.Date -> obj.toInstant()
            is String -> {
                try {
                    java.time.Instant.parse(obj)
                } catch (e: Exception) {
                    // If that fails, try your database format
                    val formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
                    val localDateTime = java.time.LocalDateTime.parse(obj, formatter)
                    localDateTime.atZone(java.time.ZoneId.systemDefault()).toInstant()
                }
            }
            is Long -> java.time.Instant.ofEpochMilli(obj)
            else -> null
        }
    }

    // New function to format Instant to database format
    fun formatToDatabaseFormat(instant: Instant): String {
        return instant.atZone(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
    }
}