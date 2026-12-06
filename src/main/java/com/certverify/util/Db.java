package com.certverify.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Db {
    static {
        try { Class.forName("com.mysql.cj.jdbc.Driver"); } catch (ClassNotFoundException e) { throw new ExceptionInInitializerError(e); }
    }
    private Db() {}
    public static Connection get() throws SQLException {
        return DriverManager.getConnection(Config.get("db.url", "jdbc:mysql://localhost:3306/certverify"),
                Config.get("db.user", "root"), Config.get("db.password", ""));
    }
}
