<%@ page contentType="text/html;charset=utf-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Saved Comics</title>

    <link rel="stylesheet" href="<c:url value="/css/table.css" />">
</head>
<body>
<!-- display the message -->
<c:import url="/jsp/include/show-message.jsp"/>
<jsp:include page="/jsp/include/header.jsp"/>
<div class="title-container">
    <h1>Saved Comics</h1>
</div>
<!-- display the list of found comics, if any -->
<c:if test='${not empty comicsList}'>

<div class="div-container-table">
    <table class="my-table">
        <thead>
        <tr>
            <th>IMAGE</th>
            <th>TITLE</th>
            <th>LENDER</th>
            <th>PROVINCE</th>
            <th>CITY</th>
            <th>COLLECTION</th>
            <th>WEAR'S STATE</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="comic" items="${comicsList}">

            <c:if test='${(comic.user.id != actualUser) or (actualUser == -1)}'>
                <tr>
                    <td>
                        <c:choose>
                            <c:when test="${not empty comic.album}">
                                <div style="display: inline-block">
                                    <img width="150" height="150" style="margin-left: 20px"
                                         src="<c:url value='/load-photo/comic'><c:param name='id' value='${comic.album[0].id}'/></c:url>"/>
                                </div>


                            </c:when>
                            <c:otherwise>
                                Photo: Not available
                            </c:otherwise>
                        </c:choose>
                    </td>
                    <td>
                        <a href="#"  onclick="document.getElementById('comicForm_${comic.id}').submit(); return false;">
                            <c:out value="${comic.title}"/>
                            <form id="comicForm_${comic.id}" action="/comic/info" method="get">
                                <input type="hidden" name="id" value="${comic.id}">
                            </form>
                        </a>
                    </td>
                    <td>
                        <a href="#" onclick="document.getElementById('userForm_${comic.user.username}').submit(); return false;">
                            <c:out value="${comic.user.username}"/>
                            <form id="userForm_${comic.user.username}" action="/user/info" method="post">
                                <input type="hidden" name="id" value="${comic.user.username}">
                            </form>
                        </a>
                    </td>
                    <td><c:out value="${comic.user.province}"/></td>
                    <td><c:out value="${comic.user.city}"/></td>
                    <td><c:out value="${comic.collection}"/></td>
                    <td><c:out value="${comic.wearState}"/></td>
                </tr>
            </c:if>
        </c:forEach>
        </tbody>
    </table>
</div>
</c:if>
<c:if test='${empty comicsList}'>
<div class="no-result">
    <i class="bi bi-exclamation-triangle-fill"></i>
    <p>Sorry, you've never saved a comic :(</p>
</div>
</c:if>
<jsp:include page="/jsp/include/footer.jsp"/>
</body>
</html>

