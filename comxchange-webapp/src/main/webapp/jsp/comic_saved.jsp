<%@ page contentType="text/html;charset=utf-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>ComicSaved</title>
    <link rel="stylesheet" href="<c:url value="/css/comic_saved.css" />">
</head>
<body>
<h1>Comics Saved</h1>
<hr/>

<!-- display the message -->
<c:import url="/jsp/include/show-message.jsp"/>
<!-- Form for new request -->

<!-- display the list of found comics, if any -->
<c:if test='${not empty savedList}'>
    <table>
        <thead>
        <tr>
            <th>Image</th>
            <th>Title</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="request" items="${savedList}">
            <tr>
                <td>
                    <c:choose>
                        <c:when test="${not empty request.comic.album}">
                            <div style="display: inline-block">
                                <img width="150" height="150" style="margin-left: 20px"
                                     src="<c:url value='/load-photo/comic'><c:param name='id' value='${request.comic.album[0].id}'/></c:url>"/>
                            </div>


                        </c:when>
                        <c:otherwise>
                            Photo: Not available
                        </c:otherwise>
                    </c:choose>
                </td>
                <td>
                    <a href="#"  onclick="document.getElementById('comicForm_${request.comic.id}').submit(); return false;">
                        <c:out value="${request.comic.title}"/>
                        <form id="comicForm_${request.comic.id}" action="/comic/info" method="get">
                            <input type="hidden" name="id" value="${request.comic.id}">
                        </form>
                    </a>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</c:if>
<c:if test='${empty savedList}'>
    <h2>No result found</h2>
</c:if>
<div class="button-container">
    <button class="button" onclick="window.location.href='/'">back to home</button>
</div>

</body>
</html>