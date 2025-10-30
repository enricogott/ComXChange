<%@ page contentType="text/html;charset=utf-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <title>Requests sent</title>


    <link rel="stylesheet" type="text/css" href="<c:url value="/css/requests_sent.css" />">
</head>
<body>
<jsp:include page="/jsp/include/header.jsp"/>
<!-- Navigation bar -->
<ul class="nav nav-tabs nav-fill my-nav" role="tablist">
    <li role="presentation" class="nav-item">
        <a href="/my-interests/requests-sent" aria-controls="requests_sent" role="tab" class="nav-link active">REQUESTS SENT</a>
    </li>
    <li role="presentation" class="nav-item">
        <a href="/my-interests/in-progress" aria-controls="in_progress" role="tab" class="nav-link">IN PROGRESS</a>
    </li>
    <li role="presentation" class="nav-item">
        <a href="/my-interests/final-status" aria-controls="final_status" role="tab" class="nav-link">FINAL STATUS</a>
    </li>
</ul>

<div class="tab-content">
    <!-- Content for "Requests sent" tab -->
    <div role="tabpanel" class="tab-pane fade show active">

        <!-- display the message -->
        <c:import url="/jsp/include/show-message.jsp"/>

        <!-- Form for new request -->
        <!--<button class="button" onclick="window.location.href='/my-interests/in-progress'">Exchanges in progress</button>-->

        <!-- display the list of found comics, if any -->
        <c:if test='${not empty requestsList}'>
        <div class="row h-50 my-row">
            <c:forEach var="request" items="${requestsList}">
                <div class="col-lg-3 col-md-6 col-sm-6">
                    <div class="card custom-card">


                        <c:choose>
                            <c:when test="${not empty request.comic.album}">
                                    <img class="class-img-top my-img"
                                         src="<c:url value='/load-photo/comic'><c:param name='id' value='${request.comic.album[0].id}'/></c:url>"/>

                            </c:when>
                            <c:otherwise>
                                Photo: Not available
                            </c:otherwise>
                        </c:choose>
                        <div class="overlay">
                            <!-- Button "delete" -->
                          <input type="hidden" id="id_${request.id}" value="${user_id}">
                            <button type="submit" name="remove" class="btn btn-custom" id="deleteButton_${request.id}" value="${request.id}">
                                <i class="fa fa-trash" aria-hidden="true"></i>
                            </button>
                        </div>


                        <div class="card-body">
                            <h5 class="card-title">
                                <input type="hidden" name="id" value="${request.comic.id}">
                                <a href="/comic/info?id=${request.comic.id}">
                                        ${request.comic.title}
                                </a>
                            </h5>



                                <a href="#" onclick="document.getElementById('userForm_${request.lender.username}').submit(); return false;">
                                        ${request.lender.username}
                                </a>
                            <form id="userForm_${request.lender.username}" action="/user/info" method="post" style="display: none;">
                                <input type="hidden" name="id" value="${request.lender.username}">
                            </form>

                        </div>
                    </div>
                </div>
            </c:forEach>
        </div>
    </div>
    </c:if>

    <!-- Content for other tabs can be added similarly -->

</div>

<c:if test='${empty requestsList}'>
    <div class="no-result">
        <i class="bi bi-exclamation-triangle-fill"></i>
        <p>Sorry, No Result Found :(</p>
    </div>
</c:if>
<!-- Include jQuery -->
<script src="https://ajax.googleapis.com/ajax/libs/jquery/3.6.0/jquery.min.js"></script>
<!-- Bootstrap JavaScript -->
<script src="https://maxcdn.bootstrapcdn.com/bootstrap/4.5.2/js/bootstrap.min.js"></script>
<!-- Include altri script JavaScript se necessario -->
<script type="text/javascript" src="<c:url value="/js/message.js"/>"></script>
<script type="text/javascript" src="<c:url value="/js/ajax-requests.js"/>"></script>
<script type="text/javascript" src="<c:url value="/js/homepage.js"/>"></script>

<jsp:include page="/jsp/include/footer.jsp"/>
</body>
</html>
