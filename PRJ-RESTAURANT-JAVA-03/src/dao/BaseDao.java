package dao;

import config.DatabaseConnection;
import java.sql.Connection;
import java.sql.SQLException;

public abstract class BaseDao {
    protected Connection getConnection() throws SQLException {
        return DatabaseConnection.getConnection();
    }
}