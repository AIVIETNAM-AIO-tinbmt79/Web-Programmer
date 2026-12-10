<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="org.example.demo.dao.UserDB" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>The SQL Gateway</title>
    <link rel="stylesheet" href="styles/main.css" type="text/css"/>
</head>
<body>

<c:if test="${empty sqlStatement}">
    <c:set var="sqlStatement" value='SELECT * FROM "user" ORDER BY id ASC' scope="session" />
</c:if>

<%
    String stmt = (String) session.getAttribute("sqlStatement");
    if (stmt == null || stmt.trim().isEmpty()) {
        stmt = "SELECT * FROM \"user\" ORDER BY id ASC";
        session.setAttribute("sqlStatement", stmt);
    }
    // Luôn truy vấn lại DB mỗi lần mở trang để đồng bộ dữ liệu mới nhất
    String freshResult = UserDB.executeSQL(stmt);
    session.setAttribute("sqlResult", freshResult);
%>

<h1>The SQL Gateway</h1>
<p>Enter an SQL statement and click the Execute button.</p>

<p><b>SQL statement:</b></p>
<form action="sqlGateway" method="post">
    <textarea name="sqlStatement" cols="60" rows="8">${sqlStatement}</textarea><br>
    <input type="submit" value="Execute">
</form>

<p><b>SQL result:</b></p>
${sqlResult}

<br>
<form action="index.jsp" method="get">
    <input type="submit" value="Back to Email List">
</form>

</body>
</html>
