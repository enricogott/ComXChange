<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <title>comXchange - Sign In</title>
    <link rel="stylesheet" href="<c:url value="/css/login.css" />">

</head>
<body>

    <!-- display the message -->
    <c:import url="/jsp/include/show-message.jsp"/>
    <div class="container">
        <h1>comXchange</h1>
        <h2>Login</h2>

        <form action="" method="POST">
            <input type="text" name="username" placeholder="Username" required>
            <br>
            <input type="password" name="password" id="password" placeholder="Password" required>
            <br>
            <br>
            <button type="submit">Login</button>
            <br>
            <br>
            <p>Nuovo su Comxchange? <a href="/user/signup">Join now</a></p>
        </form>
    </div>
</body>
</html>
