<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <meta charset="UTF-8">
    <title>Update Comic</title>
    <%--
        This jsp file is intended to be implemented on the info_user html, which is the page returned
        when clicking on a user profile. It represents how a user is shown to the others. The main
        differences with respect to the profile page is that now there are much less personal information
        and there is a library showcasing the books uploaded by such user, and whether or not they are
        available.
    --%>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet"
          integrity="sha384-QWTKZyjpPEjISv5WaRU9OFeRpok6YctnYmDr5pNlyT2bRjXh0JMhjY6hW+ALEwIH" crossorigin="anonymous">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">


    <link rel="stylesheet" href="<c:url value="/css/update_comic.css" />">
    <!--<link rel="stylesheet" href="<c:url value="/css/update.css" />"-->
    <link rel="stylesheet" href="<c:url value='/css/header.css' />">
</head>
<body>
<jsp:include page="/jsp/include/header.jsp"/>
<h1>Update Comic</h1>

<form action="/comic/update" method="POST" enctype="multipart/form-data">

    <c:if test="${empty comic}">
        <p>Comic not found.</p>
    </c:if>
    <c:if test="${not empty comic}">
    <div class="container-form">
        <div class="container-form-update">
            <div class="row">
                <div class="col-12">
                    <div class="input-data">
                            <span>Title</span>
                            <input type="text" id="title" name="title" value="${comic.title}"/>
                    </div>
                </div>
                <div class="col-12">
                    <div class="input-data">
                        <span>Publishing house:</span>
                        <input type="text" id="publishing_house" name="publishing_house"
                               value="${comic.publishingHouse}"/>
                    </div>
                </div>
                <div class="col-12">
                    <div class="input-data">
                        <span>ISBN:</span>
                        <input type="text" id="isbn" name="isbn" value="${comic.isbn}"/>
                    </div>
                </div>
                <div class="col-12">
                    <div class="input-data">
                        <span>Year of publication</span>
                        <input type="text" id="publishing_year" name="publishing_year" value="${comic.year}"/>
                    </div>
                </div>

                <div class="col-12">
                    <div class="input-data">
                        <span>Comic number</span>
                        <input type="text" id="comic_number" name="comic_number" value="${comic.comic_number}"/>
                    </div>
                </div>
                <!--
                <div class="col-12 col-lg-6">
                    <div class="input-data">
                        <span>Score</span>
                        <span><c:out value="${comic.score}"/></span>
                    </div>
                </div>
                <div class="col-12 col-lg-6">
                    <div class="input-data">
                        <span>State of wear of the article:</span>
                        <span><c:out value="${comic.wearState}"/></span>
                    </div>
                </div>

                <div class="col-12 col-lg-6">
                    <div class="input-data">
                        <span>Category:</span>
                        <span><c:out value="${comic.category}"/></span>
                    </div>
                </div>

                <div class="col-12 col-lg-6">
                    <div class="input-data">
                        <span>Available:</span>
                        <span><c:out value="${comic.onLoan}"/></span>
                    </div>
                </div>

                <div class="col-12 col-lg-6">
                    <div class="input-data">
                        <span>User:</span>
                        <span><c:out value="${comic.user.username}"/></span>
                    </div>
                </div>-->

                <div class="col-12">
                    <div class="input-data">
                        <span>Photo:</span>
                        <input type="file" id="comicimageUpload" name="comicimageUpload" multiple
                               accept="image/png, image/jpeg" placeholder="Add one or more images">
                    </div>
                </div>
                <div class="col-12">
                    <input type="hidden" name="id" value="${comic.id}">
                    <button id="apply-button" type="submit" class="button">Apply</button>
                </div>
            </div>
        </div>
    </div>
</form>
</c:if>
<jsp:include page="/jsp/include/footer.jsp"/>
<script type="text/javascript" src="<c:url value='/js/header.js'/>"></script>
</body>
</html>
