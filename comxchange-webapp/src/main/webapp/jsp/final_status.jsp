<%@ page contentType="text/html;charset=utf-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Final Status</title>
    <link rel="stylesheet" href="<c:url value="/css/table.css" />">
</head>
<body>
<c:import url="/jsp/include/show-message.jsp"/>
<jsp:include page="/jsp/include/header.jsp"/>
<!-- Navigation bar -->
<ul class="nav nav-tabs nav-fill my-nav" role="tablist">
    <li role="presentation" class="nav-item">
        <a href="/my-interests/requests-sent" aria-controls="requests_sent" role="tab" class="nav-link">REQUESTS SENT</a>
    </li>
    <li role="presentation" class="nav-item">
        <a href="/my-interests/in-progress" aria-controls="in_progress" role="tab" class="nav-link">IN PROGRESS</a>
    </li>
    <li role="presentation" class="nav-item">
        <a href="/my-interests/final-status" aria-controls="final_status" role="tab" class="nav-link active">FINAL STATUS</a>
    </li>
</ul>



<!-- display the list of found comics, if any -->
<c:if test='${not empty finalStatusList}'>
<div class="div-container-table">
    <table class="my-table">
        <thead>
        <tr>
            <th>IMAGE</th>
            <th>TITLE</th>
            <th>LENDER</th>
            <th>FINAL STATUS</th>
            <th>REVIEW HERE</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="finalStatus" items="${finalStatusList}">
            <tr>
                <td>
                    <c:choose>
                        <c:when test="${not empty finalStatus.comic.album}">
                            <div>
                                <img
                                     src="<c:url value='/load-photo/comic'><c:param name='id' value='${finalStatus.comic.album[0].id}'/></c:url>"/>
                            </div>
                        </c:when>
                        <c:otherwise>
                            Photo: Not available
                        </c:otherwise>
                    </c:choose>
                </td>
                <td>
                    <a href="#" onclick="document.getElementById('comicForm_${finalStatus.comic.id}').submit(); return false;">
                        <c:out value="${finalStatus.comic.title}"/>
                        <form id="comicForm_${finalStatus.comic.id}" action="/comic/info" method="get">
                            <input type="hidden" name="id" value="${finalStatus.comic.id}">
                        </form>
                    </a>
                </td>
                <td>
                    <a href="#" onclick="document.getElementById('userForm_${finalStatus.lender.username}').submit(); return false;">
                        <c:out value="${finalStatus.lender.username}"/>
                        <form id="userForm_${finalStatus.lender.username}" action="/user/info" method="post">
                            <input type="hidden" name="id" value="${finalStatus.lender.username}">
                        </form>
                    </a>
                </td>
                <td>
                    <c:choose>
                        <c:when test="${finalStatus.approvalStatus eq false}">
                            <div class="div-fail">Rejected</div>
                        </c:when>
                        <c:when test="${finalStatus.comicDelivery eq false}">
                            <div class="div-fail">Failed: exchange stopped before starting</div>
                        </c:when>
                        <c:when test="${finalStatus.deliveryAck eq false}">
                            <div class="div-fail">Failed: comic has not been delivered</div>
                        </c:when>
                        <c:when test="${finalStatus.exchangeCompleted eq false}">
                            <div class="div-fail">Failed: you have not returned the comic to the lender</div>
                        </c:when>
                        <c:when test="${finalStatus.exchangeCompleted eq true}">
                            <div class="div-ok">Completed</div>
                        </c:when>
                    </c:choose>
                </td>

                <td>
                    <c:if test="${finalStatus.approvalStatus == true and finalStatus.comicDelivery == true and (finalStatus.deliveryAck == false or finalStatus.exchangeCompleted == true)}">

                        <div>
                        <c:choose>
                            <c:when test='${finalStatus.boReview == null or finalStatus.boReview < 0 }'>
                                <!-- Display review button FOR THE LENDER-SCORE -->
                                    <button  id="reviewLender_btn_${finalStatus.id}_${user_id}"  data-toggle="popover" class="button-review">REVIEW LENDER</button>
                            </c:when>
                            <c:otherwise>
                                    <label>Lender's score: </label>
                                    <input  id="lender_score_${finalStatus.id}" type="hidden" value="${finalStatus.boReview}">
                                    <c:choose>
                                        <c:when test="${finalStatus.boReview == 0}">
                                            <c:forEach var="j" begin="0" end="4">
                                                <i class="fa-regular fa-star"></i>
                                            </c:forEach>
                                        </c:when>
                                        <c:otherwise>
                                            <c:forEach var="i" begin="0" end="${finalStatus.boReview - 1}">
                                                <i class="fa-solid fa-star"></i>
                                            </c:forEach>
                                            <c:forEach var="j" begin="1" end="${5-finalStatus.boReview}">
                                                <i class="fa-regular fa-star"></i>
                                            </c:forEach>
                                        </c:otherwise>
                                    </c:choose>
                            </c:otherwise>
                        </c:choose>
                    </div>
                    <div>
                        <c:if test="${finalStatus.deliveryAck}">
                            <c:choose>
                                <c:when test='${finalStatus.comicReview == null or finalStatus.comicReview < 0 }'>
                                        <!-- Display review button FOR THE COMIC -->
                                        <button  id="reviewComic_btn_${finalStatus.id}_${user_id}"  data-toggle="popover" class="button-review">REVIEW COMIC</button>
                                </c:when>
                                <c:otherwise>
                                        <label>Comic's score: </label>
                                        <input id="comic_score_${finalStatus.id}" type="hidden" value="${finalStatus.comicReview}">
                                        <c:choose>
                                            <c:when test="${finalStatus.comicReview == 0}">
                                                <c:forEach var="k" begin="0" end="4">
                                                    <i class="fa-regular fa-star"></i>
                                                </c:forEach>
                                            </c:when>
                                            <c:otherwise>
                                                <c:forEach var="p" begin="0" end="${finalStatus.comicReview - 1}">
                                                    <i class="fa-solid fa-star"></i>
                                                </c:forEach>
                                                <c:forEach var="k" begin="1" end="${5-finalStatus.comicReview}">
                                                    <i class="fa-regular fa-star"></i>
                                                </c:forEach>
                                            </c:otherwise>
                                        </c:choose>
                                </c:otherwise>
                            </c:choose>
                        </c:if>
                    </div>
                </c:if>
                </td>

            </tr>
        </c:forEach>
        </tbody>
    </table>
</div>
</c:if>
<c:if test='${empty finalStatusList}'>
    <div class="no-result">
        <i class="bi bi-exclamation-triangle-fill"></i>
        <p>Sorry, there are no finished exchanges :(</p>
    </div>
</c:if>
<jsp:include page="/jsp/include/footer.jsp"/>
<!-- Our JavaScript -->
<script type="text/javascript" src="<c:url value="/js/ajax-final-status.js"/>"></script>
</body>
</html>