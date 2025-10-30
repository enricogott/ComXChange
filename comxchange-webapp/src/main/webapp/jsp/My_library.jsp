<%@ page contentType="text/html;charset=utf-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Comic's library</title>
    <link rel="stylesheet" href="<c:url value="/css/My_library.css" />">
</head>
<body>
<jsp:include page="include/header.jsp"/>
<div class="title-container">
    <h1>My Comics Library</h1>
</div>
<div class="container">
    <c:if test='${not empty comicsList}'>
        <div class="library-container">
            <div class="library-list">
                <c:forEach var="comic" items="${comicsList}">
                    <div class="comic-item">
                        <div class="col-md-3">
                            <img class="comic-image" src="<c:url value='/load-photo/comic'>
                            <c:param name='id' value='${comic.album[0].id}'/></c:url>" alt=""/>
                        </div>
                        <div class="col-md-3">
                            <a class="comic-name" href="#" onclick="document.getElementById('comicForm_${comic.id}').submit(); return false;">
                                    <c:out value="${comic.title}"/>
                                    <form id="comicForm_${comic.id}" action="/comic/info" method="get">
                                        <input type="hidden" name="id" value="${comic.id}">
                                    </form>
                            </a>
                        </div>
                        <div class="col-md-3">
                            <form action="comic/update" method="get">
                                <button class="button" type="submit" id="pencil-library">
                                    <input type="hidden" name="id" value="${comic.id}">
                                    <i class="fas fa-pencil-alt"></i>
                                </button>
                            </form>
                        </div>
                        <div class="col-md-3">
                            <form id="requests" action="/requests" method="get">
                                <input type="hidden" name="comic" value="${comic.id}">
                                <input type="hidden" name="comic-name" value="${comic.title}">
                                <button class="button" type="submit">Requests</button>
                            </form>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </div>
    </c:if>
</div>

<c:if test='${empty comicsList}'>

<div class="no-result">
    <i class="bi bi-exclamation-triangle-fill"></i>
    <p>Sorry, you've no comics in the library :(</p>
</div>
</c:if>
<jsp:include page="/jsp/include/footer.jsp"/>
</body>
</html>
