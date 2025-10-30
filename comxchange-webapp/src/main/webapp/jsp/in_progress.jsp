

<%@ page contentType="text/html;charset=utf-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>In progress</title>
    <link rel="stylesheet" type="text/css" href="<c:url value="/css/requests_sent.css" />">
    <link rel="stylesheet" type="text/css" href="<c:url value="/css/chat.css" />">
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
        <a href="/my-interests/in-progress" aria-controls="in_progress" role="tab" class="nav-link  active">IN PROGRESS</a>
    </li>
    <li role="presentation" class="nav-item">
        <a href="/my-interests/final-status" aria-controls="final_status" role="tab" class="nav-link">FINAL STATUS</a>
    </li>
</ul>
<!-- display the message -->
<c:import url="/jsp/include/show-message.jsp"/>

<div class="tab-content">
    <!-- Content for "Requests sent" tab -->
    <div role="tabpanel" class="tab-pane fade show active">

        <!-- display the message -->
        <c:import url="/jsp/include/show-message.jsp"/>

        <!-- Form for new request -->
        <!--<button class="button" onclick="window.location.href='/my-interests/in-progress'">Exchanges in progress</button>-->

        <!-- display the list of found comics, if any -->
        <c:if test='${not empty inProgressList}'>
        <div class="row h-50 my-row">
            <c:forEach var="inProgress" items="${inProgressList}">
                <div class="col-lg-3 col-md-6 col-sm-6">
                    <div class="card custom-card">


                        <c:choose>
                            <c:when test="${not empty inProgress.comic.album}">
                                <div style="display: inline-block">
                                    <img class="class-img-top my-img"
                                         src="<c:url value='/load-photo/comic'><c:param name='id' value='${inProgress.comic.album[0].id}'/></c:url>"/>
                                </div>


                            </c:when>
                            <c:otherwise>
                                Photo: Not available
                            </c:otherwise>
                        </c:choose>


                        <div class="card-body">
                            <h5 class="card-title">
                                <input type="hidden" name="id" value="${inProgress.comic.id}">
                                <a href="/comic/info?id=${inProgress.comic.id}">
                                        ${inProgress.comic.title}
                                </a>
                            </h5>



                            <a href="#" onclick="document.getElementById('userForm_${inProgress.lender.username}').submit(); return false;">
                                    ${inProgress.lender.username}
                            </a>
                            <form id="userForm_${inProgress.lender.username}" action="/user/info" method="post" style="display: none;">
                                <input type="hidden" name="id" value="${inProgress.lender.username}">
                            </form>
                                <input type="hidden" name="borrower_username" id="borrower_username" value="${inProgress.borrower.username}" />
                                <input type="hidden" name="lender_username" id="lender_username" value="${inProgress.lender.username}" />

                                <!--The parameters of sendMessage(negotiation_id, currentUser_id, lender_id, borrower_id)-->
                                <button type="button" class="linkChat" onclick="getMessages(${inProgress.id}, ${user_id}, ${inProgress.lender.id}, ${user_id})">
                                    <i class="bi bi-chat-dots-fill"></i>
                                </button>

                            <div class="deliveryAck">

                                <c:if test='${inProgress.comicDelivery}'>
                                    <c:if test='${inProgress.deliveryAck == null}'>
                                        Delivered?
                                        <div class="button-container">
                                            <!-- Buttons to set delivery ack "Yes" e "No" -->
                                            <input type="hidden" id="id_${inProgress.id}" value="${user_id}">
                                            <input type="hidden" name="in_progress_id" value="${inProgress.id}">
                                            <button type="submit" name="delivery_ack_true" id="delivery_ack_true_${inProgress.id}" value="True">
                                                <i class="bi bi-check-lg"></i>
                                            </button>


                                            <input type="hidden" id="id_${inProgress.id}" value="${user_id}">
                                            <input type="hidden" name="in_progress_id" value="${inProgress.id}">
                                            <button type="submit" name="delivery_ack_false" id="delivery_ack_false_${inProgress.id}" value="False">
                                                <i class="bi bi-x-lg"></i>
                                            </button>

                                        </div>
                                    </c:if>
                                    <c:if test='${inProgress.deliveryAck}'>
                                        <h3>YES</h3>
                                    </c:if>
                                    <c:if test='${inProgress.deliveryAck == false}'>
                                        <h3>NO</h3>
                                    </c:if>
                                </c:if>
                            </div>


                        </div>
                    </div>
                </div>
            </c:forEach>
        </div>
    </div>
    </c:if>
    <div class="popup-chat">
        <jsp:include page="chat.jsp"/>
    </div>
    <c:if test='${empty inProgressList}'>
            <div class="no-result">
                <i class="bi bi-exclamation-triangle-fill"></i>
                <p>Sorry, there're no exchanges in progress :(</p>
            </div>
    </c:if>
</div>


<!-- Include jQuery -->
<script src="https://ajax.googleapis.com/ajax/libs/jquery/3.6.0/jquery.min.js"></script>
<!-- Bootstrap JavaScript -->
<script src="https://maxcdn.bootstrapcdn.com/bootstrap/4.5.2/js/bootstrap.min.js"></script>
<!-- Include altri script JavaScript se necessario -->
<script type="text/javascript" src="<c:url value="/js/ajax-requests.js"/>"></script>
<script type="text/javascript" src="<c:url value="/js/chat.js"/>"></script>
<script type="text/javascript" src="<c:url value="/js/ajax-chat.js"/>"></script>
<script type="text/javascript" src="<c:url value="/js/homepage.js"/>"></script>

<jsp:include page="/jsp/include/footer.jsp"/>
</body>
</html>
