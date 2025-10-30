<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Comic Info</title>

    <link rel="stylesheet" href="<c:url value="/css/info_comic.css" />">

</head>
<body>
<jsp:include page="/jsp/include/header.jsp"/>
<c:import url="/jsp/include/show-message.jsp"/>

<div class="centering">
    <div id="background-width">
        <!--modal-->
        <div class="modal fade" id="modal_${comic.id}" tabindex="-1" role="dialog">
            <div class="modal-dialog" role="document">
                <div class="modal-content">
                    <div class="modal-header">
                        <h5 class="modal-title"  id="replyHeader" style="text-transform: uppercase;">${comic.title}</h5>
                        <button type="button" class="btn-close" id = "close_${comic.id}" data-bs-dismiss="modal" aria-label="Close">
                        </button>
                    </div>
                    <div class="modal-body">
                        <p>Do you want to send a request for ${comic.title}?</p>
                    </div>
                    <div class="modal-footer">
                        <form action="/comic/request" method="post" >
                            <input type="hidden" name="comic_id" value="${comic.id}">
                            <input type="hidden" name="lender_id" value="${comic.user.id}">
                            <button class="button_positive_response" type="submit" name="status" id="accept_${request.id}" value="True"> Send </button>
                        </form>
                    </div>
                </div>
            </div>
        </div>



        <div class="comic-info">
            <div class="comic-header">
                <div class="comic-image">
                    <c:forEach items="${comic.getAlbum()}" var="image" varStatus="loop">
                        <img src="<c:url value="/load-photo/comic"><c:param name="id" value="${image.getId()}"/></c:url>" alt="Book Icon" />
                    </c:forEach>
                <div class="availability">
                    <c:choose>
                        <c:when test="${not comic.onLoan}">Available</c:when>
                        <c:otherwise>Not Available</c:otherwise>
                    </c:choose>
                </div>
                </div>

                <div class="comic-details">
                    <div class="comic-meta">
                        <h1>${comic.title}</h1>
                        <p> <b>ISBN:</b> ${comic.isbn}</p>
                        <p> <b>Publishing House:</b> ${comic.publishingHouse}</p>
                        <p> <b>Year:</b> ${comic.year}</p>
                        <p> <b>Wear State:</b> ${comic.wearState}</p>
                        <p> <b>Province:</b> ${comic.user.province}</p>
                    </div>
                </div>
            </div>

            <div class="comic-footer">
                <form action="/user/info" method="post" class="no-margin-top">
                    <input type="hidden" name="id" value="${comic.user.username}">
                    <button type="submit" class="comic-button" id="button-profile">
                        <div class="user-info">
                            <div class="user-avatar">
                                <c:choose>
                                    <c:when test="${comic.user.hasPhoto()}">
                                        <img class="user-photo"
                                             src="<c:url value='/load-photo/user'><c:param name='id' value='${comic.user.id}'/></c:url>" alt="">
                                    </c:when>
                                    <c:otherwise>
                                        <img class="user-photo" src="../html/media/Generic_user.png">
                                    </c:otherwise>
                                </c:choose>
                            </div>
                            <div class="user-name">
                                <p>${comic.user.username}</p>
                            </div>
                        </div>
                    </button>
                </form>
                <form action="/saved" method="post" class="no-margin-top">
                    <input type="hidden" name="id" value="${comic.id}">
                    <button type="submit" class="comic-button button-padded" id="save-button">Save</button>
                </form>
                <button type="button" class="comic-button button-padded send-button" id="send_${comic.id}"> Send a request </button>
            </div>
        </div>
    </div>
</div>
<jsp:include page="/jsp/include/footer.jsp"/>
<script type="text/javascript" src="<c:url value='/js/ajax-info-comic.js'/>"></script>
<!-- Bootstrap JavaScript DON'T REMOVE THIS SCRIPT!!!!!-->
<script src="https://maxcdn.bootstrapcdn.com/bootstrap/4.0.0/js/bootstrap.min.js" integrity="sha384-JZR6Spejh4U02d8jOt6vLEHfe/JQGiRRSQQxSfFWpi1MquVdAyjUar5+76PVCmYl" crossorigin="anonymous"></script>
<script type="text/javascript" src="<c:url value="/js/message.js"/>"></script>
</body>
</html>



