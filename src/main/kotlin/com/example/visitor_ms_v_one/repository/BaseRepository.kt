package com.example.visitor_ms_v_one.repository

import com.example.visitor_ms_v_one.config.DatabaseConfig
import org.sql2o.Connection
import org.sql2o.Sql2o


abstract class BaseRepository {
    private var sql2o: Sql2o? = DatabaseConfig.sql2o

    protected val connection: Connection
         get() = sql2o!!.open()
}