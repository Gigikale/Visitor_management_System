package com.example.visitor_ms_v_one.config

import org.sql2o.Sql2o


object DatabaseConfig {
    var sql2o: Sql2o? = null
        private set
    //@Value("\$spring.datasource.url:")
     var URL :String = "jdbc:mysql://localhost:3306/Visitor_Management_s"
    //@Value("\$spring.datasource.username:")
  var USERNAME :String = "root"
    //@Value("\$spring.datasource.password:")
  var PASSWORD :String = "kalenebari@93"

    init {
        try {
            println(URL)
            val connectionString = "$URL?serverTimezone=UTC"
            sql2o = Sql2o(connectionString, USERNAME, PASSWORD)
        } catch (e: Exception) {
            throw RuntimeException("Failed to initialize database connection", e)
        }
    }
}