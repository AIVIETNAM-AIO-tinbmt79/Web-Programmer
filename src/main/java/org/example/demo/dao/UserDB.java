package org.example.demo.dao;

import java.sql.*;
import org.example.demo.model.User;


public class UserDB {

    public static int insert(User user) {
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;

        String query = "INSERT INTO \"user\" (email, first_name, last_name) VALUES (?, ?, ?)";
        try {
            if (connection == null) {
                System.err.println("Connection is null!");
                return 0;
            }
            ps = connection.prepareStatement(query);
            ps.setString(1, user.getEmail());
            ps.setString(2, user.getFirstName());
            ps.setString(3, user.getLastName());
            return ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("SQLException (insert): " + e.getMessage());
            return 0;
        } finally {
            DBUtil.closePreparedStatement(ps);
            pool.freeConnection(connection);
        }
    }

    public static int update(User user) {
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;

        String query = "UPDATE \"user\" SET first_name = ?, last_name = ? WHERE email = ?";
        try {
            if (connection == null) {
                return 0;
            }
            ps = connection.prepareStatement(query);
            ps.setString(1, user.getFirstName());
            ps.setString(2, user.getLastName());
            ps.setString(3, user.getEmail());
            return ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("SQLException (update): " + e.getMessage());
            return 0;
        } finally {
            DBUtil.closePreparedStatement(ps);
            pool.freeConnection(connection);
        }
    }

    public static int delete(User user) {
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;

        String query = "DELETE FROM \"user\" WHERE email = ?";
        try {
            if (connection == null) {
                return 0;
            }
            ps = connection.prepareStatement(query);
            ps.setString(1, user.getEmail());
            return ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("SQLException (delete): " + e.getMessage());
            return 0;
        } finally {
            DBUtil.closePreparedStatement(ps);
            pool.freeConnection(connection);
        }
    }

    public static boolean emailExists(String email) {
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;

        String query = "SELECT email FROM \"user\" WHERE Email = ?";
        try {
            if (connection == null) {
                return false;
            }
            ps = connection.prepareStatement(query);
            ps.setString(1, email);
            rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            System.err.println("SQLException (emailExists): " + e.getMessage());
            return false;
        } finally {
            DBUtil.closeResultSet(rs);
            DBUtil.closePreparedStatement(ps);
            pool.freeConnection(connection);
        }
    }

    public static User selectUser(String email) {
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        PreparedStatement ps = null;
        ResultSet rs = null;

        String query = "SELECT * FROM \"user\" WHERE Email = ?";
        try {
            if (connection == null) {
                return null;
            }
            ps = connection.prepareStatement(query);
            ps.setString(1, email);
            rs = ps.executeQuery();
            User user = null;
            if (rs.next()) {
                user = new User();
                user.setFirstName(rs.getString("first_name"));
                user.setLastName(rs.getString("last_name"));
                user.setEmail(rs.getString("email"));
            }
            return user;
        } catch (SQLException e) {
            System.err.println("SQLException (selectUser): " + e.getMessage());
            return null;
        } finally {
            DBUtil.closeResultSet(rs);
            DBUtil.closePreparedStatement(ps);
            pool.freeConnection(connection);
        }
    }

    public static String executeSQL(String sqlStatement) {
        ConnectionPool pool = ConnectionPool.getInstance();
        Connection connection = pool.getConnection();
        Statement statement = null;
        ResultSet resultSet = null;
        StringBuilder htmlTable = new StringBuilder();

        try {
            if (connection == null) {
                return "<p><b>Error:</b> Cannot connect to database.</p>";
            }
            statement = connection.createStatement();
            sqlStatement = sqlStatement.trim();

            if (sqlStatement.length() >= 6 &&
                    sqlStatement.substring(0, 6).equalsIgnoreCase("select")) {
                resultSet = statement.executeQuery(sqlStatement);
                ResultSetMetaData metaData = resultSet.getMetaData();
                int columnCount = metaData.getColumnCount();

                htmlTable.append("<table border=\"1\" cellpadding=\"5\" cellspacing=\"0\">");
                htmlTable.append("<tr>");
                for (int i = 1; i <= columnCount; i++) {
                    htmlTable.append("<th>").append(metaData.getColumnName(i)).append("</th>");
                }
                htmlTable.append("</tr>");

                while (resultSet.next()) {
                    htmlTable.append("<tr>");
                    for (int i = 1; i <= columnCount; i++) {
                        htmlTable.append("<td>").append(resultSet.getString(i)).append("</td>");
                    }
                    htmlTable.append("</tr>");
                }
                htmlTable.append("</table>");
            } else {
                int i = statement.executeUpdate(sqlStatement);
                if (i == 0) {
                    htmlTable.append("<p>The statement executed successfully.</p>");
                } else {
                    htmlTable.append("<p>The statement executed successfully.<br>")
                            .append(i).append(" row(s) affected.</p>");
                }
            }
            return htmlTable.toString();
        } catch (SQLException e) {
            return "<p>Error executing the SQL statement: <br>" + e.getMessage() + "</p>";
        } finally {
            DBUtil.closeResultSet(resultSet);
            try {
                if (statement != null) statement.close();
            } catch (SQLException ignored) {}
            pool.freeConnection(connection);
        }
    }

}
