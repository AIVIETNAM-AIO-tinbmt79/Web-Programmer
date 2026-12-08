package org.example.demo.controller;

import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.example.demo.dao.ConnectionPool;
import org.example.demo.dao.DBUtil;
import org.example.demo.dao.SQLUtil;

public class SqlGatewayServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String sqlStatement = request.getParameter("sqlStatement");
        String sqlResult = "";

        if (sqlStatement != null && !sqlStatement.trim().isEmpty()) {
            ConnectionPool pool = ConnectionPool.getInstance();
            Connection connection = pool.getConnection();
            Statement statement = null;
            ResultSet resultSet = null;

            try {
                if (connection == null) {
                    throw new SQLException("Cannot establish database connection. Check context.xml and PostgreSQL driver.");
                }

                statement = connection.createStatement();
                sqlStatement = sqlStatement.trim();

                if (sqlStatement.length() >= 6
                        && sqlStatement.substring(0, 6).equalsIgnoreCase("select")) {
                    resultSet = statement.executeQuery(sqlStatement);
                    sqlResult = SQLUtil.getHtmlTable(resultSet);
                } else {
                    int i = statement.executeUpdate(sqlStatement);
                    if (i == 0) {
                        sqlResult = "<p>The statement executed successfully.</p>";
                    } else {
                        sqlResult = "<p>The statement executed successfully.<br>"
                                + i + " row(s) affected.</p>";
                    }
                }
            } catch (SQLException e) {
                sqlResult = "<p>Error executing the SQL statement: <br>"
                        + e.getMessage() + "</p>";
            } finally {
                DBUtil.closeResultSet(resultSet);
                DBUtil.closeStatement(statement);
                pool.freeConnection(connection);
            }
        }

        HttpSession session = request.getSession();
        session.setAttribute("sqlResult", sqlResult);
        session.setAttribute("sqlStatement", sqlStatement);

        String url = "/index.jsp";
        getServletContext()
                .getRequestDispatcher(url)
                .forward(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {
        String url = "/index.jsp";
        getServletContext()
                .getRequestDispatcher(url)
                .forward(request, response);
    }
}
