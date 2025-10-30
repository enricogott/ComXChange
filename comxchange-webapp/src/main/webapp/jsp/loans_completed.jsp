<%@ page contentType="text/html;charset=utf-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Loans completed</title>
    <link rel="stylesheet" href="<c:url value="/css/table.css" />">
</head>

<body>
<c:import url="/jsp/include/show-message.jsp"/>
<jsp:include page="/jsp/include/header.jsp"/>
<!-- display the list of found comics, if any -->
<!-- Navigation bar -->
<ul class="nav nav-tabs nav-fill my-nav" role="tablist">
    <li role="presentation" class="nav-item">
        <a href="/requests?comic=${comicId}&comic-name=${comicName}" aria-controls="requests-received" role="tab" class="nav-link">REQUESTS RECEIVED</a>
    </li>
    <li role="presentation" class="nav-item">
        <a href="/loans-completed?comic=${comicId}&comic-name=${comicName}" aria-controls="loans-completed" role="tab" class="nav-link active">LOANS COMPLETED</a>
    </li>
</ul>


<c:if test='${not empty finalStatusList}'>
<div class="div-container-table">
    <table class="my-table">
        <thead>
        <tr>
            <th>BORROWER</th>
            <th>FINAL STATUS</th>
            <th>REVIEW HERE</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="finalStatus" items="${finalStatusList}">
            <tr>

                <td>
                    <a href="#" onclick="document.getElementById('userForm_${finalStatus.borrower.username}').submit(); return false;">
                        <c:out value="${finalStatus.borrower.username}"/>
                        <form id="userForm_${finalStatus.borrower.username}" action="/user/info" method="post">
                            <input type="hidden" name="id" value="${finalStatus.borrower.username}">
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
                            <div class="div-fail">Failed: you've not delivered the comic!</div>
                        </c:when>
                        <c:when test="${finalStatus.exchangeCompleted eq false}">
                            <div class="div-fail">Failed: the borrower hasn't returned the comic</div>
                        </c:when>
                        <c:when test="${finalStatus.exchangeCompleted eq true}">
                            <div class="div-ok">Completed</div>
                        </c:when>
                    </c:choose>
                </td>
                <td>
                <c:if test="${finalStatus.approvalStatus == true and finalStatus.comicDelivery == true and finalStatus.deliveryAck != false}">

                    <c:choose>
                        <c:when test='${finalStatus.leReview == null or finalStatus.leReview < 0 }'>
                            <!-- Display review button -->
                            <button  id="review_btn_${finalStatus.id}_${user_id}"  data-toggle="popover" class="button-review">REVIEW</button>
                        </c:when>
                        <c:otherwise>
                            <c:choose>
                                <c:when test="${finalStatus.leReview == 0}">
                                    <c:forEach var="j" begin="0" end="4">
                                        <i class="fa-regular fa-star"></i>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <c:forEach var="i" begin="0" end="${finalStatus.leReview - 1}">
                                        <i class="fa-solid fa-star"></i>
                                    </c:forEach>
                                    <c:forEach var="j" begin="1" end="${5-finalStatus.leReview}">
                                        <i class="fa-regular fa-star"></i>
                                    </c:forEach>
                                </c:otherwise>
                            </c:choose>
                        </c:otherwise>
                    </c:choose>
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
    <p>Sorry, there're no finished exchanges :(</p>
</div>
</c:if>
<jsp:include page="/jsp/include/footer.jsp"/>
<!-- Our JavaScript -->
<script type="text/javascript" src="<c:url value="/js/ajax-loans-completed.js"/>"></script>
</body>
</html>

