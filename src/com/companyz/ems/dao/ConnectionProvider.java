package com.companyz.ems.dao;

import java.sql.Connection;
import java.sql.SQLException;

/** Supplies JDBC connections. Lets the DAOs be tested against any database. */
public interface ConnectionProvider {
    Connection getConnection() throws SQLException;
}
