package org.example.demo.dao;
import java.sql.*;
public class DBUtil {
    public static void closePreparedStatement(PreparedStatement ps) {
        try{
            if (ps != null) {
                ps.close();
            }
        }catch(SQLException e){
            System.err.println("SQL Exception: " + e.getMessage());
        }
    }

    public static void closeResultSet(ResultSet rs) {
        try {
            if (rs != null) {
                rs.close();
            }
        } catch (SQLException ex) {
            System.err.println("SQL Exception: " + ex.getMessage());
        }
    }
}
