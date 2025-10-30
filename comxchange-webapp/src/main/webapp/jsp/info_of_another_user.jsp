<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<html>
<head>
    <meta charset="UTF-8">
    <title>Info user</title>
    <link rel="stylesheet" href="<c:url value='/css/info_another_user.css' />">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
</head>
<body>
<jsp:include page="include/header.jsp"/>
<div class="container-info-another-user">
    <div class="comics">
        <!-- display the list of found comics, if any -->
        <c:if test='${not empty comics}'>
            <div class="comic-list">
                <c:forEach var="comic" items="${comics}">
                    <div class="comic-item">
                        <img class="comic-image"
                             src="<c:url value='/load-photo/comic'>
                             <c:param name='id' value='${comic.album[0].id}'/></c:url>" alt=""/>
                        <a href="#" onclick="document.getElementById('comicForm_${comic.id}').submit(); return false;">
                            <c:out value="${comic.title}"/>
                            <form id="comicForm_${comic.id}" action="/comic/info" method="get">
                                <input type="hidden" name="id" value="${comic.id}">
                            </form>
                        </a>
                            <form class="save-button-form" action="/saved" method="post">
                                <input type="hidden" name="id" value="${comic.id}">
                                <button type="submit" class="save-button">Save</button>
                            </form>

                    </div>
                </c:forEach>
            </div>
        </c:if>
    </div>
    <div class="user-info">
        <c:if test="${empty comics}">
            <p>This user has not visible comics, so profile can't be seen.</p>
        </c:if>
        <c:if test="${not empty comics}">
            <table>
                <thead>

                <h3>${comics[0].user.username}</h3>
                </thead>
                <tr>
                    <th>First Name:</th>
                    <td>${comics[0].user.name}</td>
                </tr>
                <tr>
                    <th>Last Name:</th>
                    <td>${comics[0].user.surname}</td>
                </tr>
                <tr>
                    <th>Email:</th>
                    <td>${comics[0].user.mail}</td>
                </tr>
                <tr>
                    <th>City:</th>
                    <td>${comics[0].user.city}</td>
                </tr>
                <tr>
                    <th>Province:</th>
                    <td>${comics[0].user.province}</td>
                </tr>
                <tr>
                    <th>Reputation as a lender:</th>
                    <td>
                        <div class="lender_rep">
                            <div class="stars" id="lender_reputation_container"></div>
                            <!-- span class="w-100">No reputation as lender</span -->
                        </div>
                        <input type="hidden" id="borrower_reputation_input" value="${reputations.get(0)}">
                        <input type="hidden" id="lender_reputation_input" value="${reputations.get(1)}">

                    </td>

                </tr>
                <tr>
                    <th>Reputation as a borrower:</th>
                    <td>
                        <div class="borrower_rep">
                            <div class="stars" id="borrower_reputation_container"></div>
                            <!-- span class="w-100">No reputation as borrower</span -->
                        </div>
                    </td>

                </tr>
                <tr>
                    <th>Photo:</th>
                    <td>
                        <c:choose>
                            <c:when test="${comics[0].user.hasPhoto()}">
                                <img class="user-photo"
                                     src="<c:url value='/load-photo/user'><c:param name='id' value='${comics[0].user.id}'/></c:url>" alt="">
                            </c:when>
                            <c:otherwise>
                                Photo: Not available
                            </c:otherwise>
                        </c:choose>
                    </td>
                </tr>
            </table>
        </c:if>
    </div>
</div>
<jsp:include page="/jsp/include/footer.jsp"/>
<script src="<c:url value='/js/info_another_user.js' />"></script>
</body>
</html>
