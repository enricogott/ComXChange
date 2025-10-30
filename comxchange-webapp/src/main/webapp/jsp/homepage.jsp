<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fcn" uri="http://java.sun.com/jsp/jstl/core" %>


<!DOCTYPE html>
<html lang="en">
<head>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>comXchange</title>
</head>
<body>
<jsp:include page="/jsp/include/header.jsp"/>
<jsp:include page="/jsp/include/show-message.jsp"/>
    <div class="container mt-5">
        <h3>Category: Comic</h3>
        <div id="comicCarousel" class="carousel slide" data-bs-ride="carousel">
            <div class="carousel-inner">
                <c:forEach var="comic" items="${comicSet}" varStatus="status">
                    <c:if test="${status.index % 4 == 0}">
                        <div class="carousel-item <c:if test='${status.index == 0}'>active</c:if>">
                        <div class="row">
                    </c:if>

                    <div class="col-md-3">
                        <a href="/comic/info?id=${comic.id}">
                        <div class="card h-100">
                            <c:choose>
                                <c:when test="${not empty comic.album}">
                                    <img src="<c:url value='/load-photo/comic'><c:param name='id' value='${comic.album[0].id}'/></c:url>" class="card-img-top" alt="Comic Image">
                                </c:when>
                                <c:otherwise>
                                    <img src="/images/default_comic.jpg" class="card-img-top" alt="No Image Available">
                                </c:otherwise>
                            </c:choose>
                            <div class="card-body mt-auto">
                                <h5 class="card-title" style="text-decoration: none">${comic.title}</h5>
                            </div>
                        </div>
                        </a>
                    </div>

                    <c:if test="${status.index % 4 == 3 || status.last}">
                        </div>
                        </div>
                    </c:if>

                </c:forEach>
            </div>
            <button class="carousel-control-prev" type="button" data-bs-target="#comicCarousel" data-bs-slide="prev">
                <span class="carousel-control-prev-icon" aria-hidden="true"></span>
                <span class="visually-hidden">Previous</span>
            </button>
            <button class="carousel-control-next" type="button" data-bs-target="#comicCarousel" data-bs-slide="next">
                <span class="carousel-control-next-icon" aria-hidden="true"></span>
                <span class="visually-hidden">Next</span>
            </button>
        </div>
    </div>

    <div class="container mt-5">
        <h3>Category: Manga</h3>
        <div id="mangaCarousel" class="carousel slide" data-bs-ride="carousel">
            <div class="carousel-inner">
                <c:forEach var="comic" items="${mangaSet}" varStatus="status">
                    <c:if test="${status.index % 4 == 0}">
                        <div class="carousel-item <c:if test='${status.index == 0}'>active</c:if>">
                        <div class="row">
                    </c:if>
                    <div class="col-md-3">
                        <a href="/comic/info?id=${comic.id}">
                        <div class="card h-100">
                            <c:choose>
                                <c:when test="${not empty comic.album}">
                                    <img src="<c:url value='/load-photo/comic'><c:param name='id' value='${comic.album[0].id}'/></c:url>" class="card-img-top" alt="Comic Image">
                                </c:when>
                                <c:otherwise>
                                    <img src="/images/default_comic.jpg" class="card-img-top" alt="No Image Available">
                                </c:otherwise>
                            </c:choose>
                            <div class="card-body">
                                <h5 class="card-title">${comic.title}</h5>
                            </div>
                        </div>
                        </a>
                    </div>
                    <c:if test="${status.index % 4 == 3 || status.last}">
                        </div>
                        </div>
                    </c:if>
                </c:forEach>
            </div>
            <button class="carousel-control-prev" type="button" data-bs-target="#mangaCarousel" data-bs-slide="prev">
                <span class="carousel-control-prev-icon" aria-hidden="true"></span>
                <span class="visually-hidden">Previous</span>
            </button>
            <button class="carousel-control-next" type="button" data-bs-target="#mangaCarousel" data-bs-slide="next">
                <span class="carousel-control-next-icon" aria-hidden="true"></span>
                <span class="visually-hidden">Next</span>
            </button>
        </div>
    </div>
    <div class="container mt-5">
        <h3>Category: Graphic Novel</h3>
        <div id="graphicNovelCarousel" class="carousel slide" data-bs-ride="carousel">
            <div class="carousel-inner">
                <c:forEach var="comic" items="${graphicNovelSet}" varStatus="status">
                    <c:if test="${status.index % 4 == 0}">
                        <div class="carousel-item <c:if test='${status.index == 0}'>active</c:if>">
                        <div class="row">
                    </c:if>
                    <div class="col-md-3">
                        <a href="/comic/info?id=${comic.id}">
                        <div class="card h-100">
                            <c:choose>
                                <c:when test="${not empty comic.album}">
                                    <img src="<c:url value='/load-photo/comic'><c:param name='id' value='${comic.album[0].id}'/></c:url>" class="card-img-top" alt="Comic Image">
                                </c:when>
                                <c:otherwise>
                                    <img src="/images/default_comic.jpg" class="card-img-top" alt="No Image Available">
                                </c:otherwise>
                            </c:choose>
                            <div class="card-body">
                                <h5 class="card-title">${comic.title}</h5>
                            </div>
                        </div>
                        </a>
                    </div>
                    <c:if test="${status.index % 4 == 3 || status.last}">
                        </div>
                        </div>
                    </c:if>
                </c:forEach>
            </div>
            <button class="carousel-control-prev" type="button" data-bs-target="#graphicNovelCarousel" data-bs-slide="prev">
                <span class="carousel-control-prev-icon" aria-hidden="true"></span>
                <span class="visually-hidden">Previous</span>
            </button>
            <button class="carousel-control-next" type="button" data-bs-target="#graphicNovelCarousel" data-bs-slide="next">
                <span class="carousel-control-next-icon" aria-hidden="true"></span>
                <span class="visually-hidden">Next</span>
            </button>
        </div>
    </div>
<jsp:include page="/jsp/include/footer.jsp"/>
<script type="text/javascript" src="<c:url value="/js/homepage.js"/>"></script>
<script type="text/javascript" src="<c:url value="/js/message.js"/>"></script>
</body>
</html>

