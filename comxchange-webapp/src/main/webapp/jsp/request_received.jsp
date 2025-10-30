<%@ page contentType="text/html;charset=utf-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
	<meta charset="UTF-8">
	<title>Requests received</title>
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<link rel="stylesheet" type="text/css" href="<c:url value="/css/accordion.css" />">
	<link rel="stylesheet" type="text/css" href="<c:url value="/css/requests_sent.css" />">
	<link rel="stylesheet" href="<c:url value="/css/request_received.css" />">

</head>


<body>
<jsp:include page="include/header.jsp"/>
<!-- display the message -->

<!-- Navigation bar -->
<ul class="nav nav-tabs nav-fill my-nav" role="tablist">
	<li role="presentation" class="nav-item">
		<a href="/requests?comic=${comicId}&comic-name=${comicName}" aria-controls="requests-received" role="tab" class="nav-link active">REQUESTS RECEIVED</a>
	</li>
	<li role="presentation" class="nav-item">
		<a href="/loans-completed?comic=${comicId}&comic-name=${comicName}" aria-controls="loans-completed" role="tab" class="nav-link">LOANS COMPLETED</a>
	</li>
</ul>

<c:import url="/jsp/include/show-message.jsp"/>

<c:if test='${not empty requestsList}'>
	<div id="accordion">
	<!-- <h2>Requests</h2> -->
	<c:forEach var="request" items="${requestsList}">
	<!--modal-->
	<div class="modal fade" id="modal_${request.id}" tabindex="-1" role="dialog">
		<div class="modal-dialog" role="document">
			<div class="modal-content">
				<div class="modal-header">
					<h5 class="modal-title"  id="replyHeader" style="text-transform: uppercase;">${comicName}</h5>
					<button type="button" class="btn-close" id = "close_${request.id}" data-bs-dismiss="modal" aria-label="Close">
					</button>
				</div>
				<div class="modal-body">
					<p>How do you reply to ${request.borrower.username}'s request?</p>
				</div>
				<div class="modal-footer">
					<form id="approval_true_${request.id}" method="post">
						<input type="hidden" id="user_reply_${request.id}" value="${user_id}"><input type="hidden" name="status_id" value="${request.id}">
						<input type="hidden" name="comic_id" value="${comic}">
						<input type="hidden" name="comic-name" value="${comicName}">
						<input type="hidden" name="operation" value="approvalStatus">
						<!-- Button reject -->
						<button class="button_negative_response" type="submit" name="status" id="reject_${request.id}" value="False"> Reject </button>
						<!-- Button accept -->
						<button class="button_positive_response" type="submit" name="status" id="accept_${request.id}" value="True"> Accept </button>
					</form>
				</div>
			</div>
		</div>
	</div>

<!-- COLLAPSE -->

	<div class="card" id="card_${request.id}" >

			<c:choose>
				<c:when test='${request.approvalStatus == null}'>
					<div class="card-header d-flex justify-content-between align-items-center" id="heading_${request.id}">
						<h5 class="mb-0" >${request.borrower.username}	</h5>
						<button type="button" class="button" id="reply_${request.id}" >REPLY </button>
					</div>
				</c:when>
				<c:otherwise>
					<div class="card-header d-flex justify-content-between align-items-center" data-toggle="collapse" data-target="#collapse_${request.id}" aria-controls="collapse_${request.id}" id="heading_${request.id}" aria-expanded="true">
					<h5 class="mb-0" >${request.borrower.username}	</h5>
						<button type="button" class="button_after_approval" >
							<span class="triangle-down"></span>
						</button>
					</div>
				</c:otherwise>
			</c:choose>


			<div id="collapse_${request.id}" class="collapse" >
				<div class="card-body">
					<c:if test='${request.deliveryAck == null and request.comicDelivery != null}'>
						<p id="mex_${request.id}">Waiting for confirmation of comic's delivery...</p>
					</c:if>
					<c:if test='${request.comicDelivery == null}'>
						<p id="mex_${request.id}">Have you delivered the comic?</p>
						<div>
							<input type="hidden" id="user_delivery_${request.id}" value="${user_id}">
							<input type="hidden" name="delivery_id" value="${request.id}">
							<input type="hidden" name="operation" value="setDelivery">
							<input type="hidden" name="comic-name" value="${comicName}">
							<button class="button_positive_response" type="submit" name="delivery" id="comicDelivery_true_${request.id}" value="True"> YES </button>
							<button class="button_negative_response" type="submit" name="delivery" id="comicDelivery_false_${request.id}" value="False"> NO </button>
						</div>

					</c:if>

					<c:if test='${request.deliveryAck}'>
						<p id="mex2_${request.id}">The comic has been returned?</p>
						<div class="center-yes-no">
							<input type="hidden" id="user_completed_${request.id}" value="${user_id}">
							<input type="hidden" name="status_id" value="${request.id}">
							<input type="hidden" name="operation" value="finalStatus">
							<button class="button_positive_response" type="submit" name="completed" id="exchangeCompleted_true_${request.id}" value="True"> YES </button>
							<button class="button_negative_response" type="submit" name="completed" id="exchangeCompleted_false_${request.id}" value="False"> NO </button>

						</div>
					</c:if>
				</div>

				<div class="panel-footer center-chat">
					<!-- it should be not necessary, since the panel opens only if request has been accepted-->
					<c:if test='${request.approvalStatus}'>
						<input type="hidden" name="lender_username" id="lender_username" value="${request.lender.username}" />
						<input type="hidden" name="borrower_username" id="borrower_username" value="${request.borrower.username}" />
						<%-- <button class="chat-button" type="button" onclick="getMessages(${request.id}, ${user_id}, ${request.lender.id}, ${request.borrower.id})" name="chat" id="chatButton_${request.id}">CHAT</button> --%>
						<button class="linkChat chat-request-received" type="button" onclick="getMessages(${request.id}, ${user_id}, ${request.lender.id}, ${request.borrower.id})" name="chat" id="chatButton_${request.id}">
							<i class="bi bi-chat-dots-fill"></i>
						</button>
						<%--
						<button type="button" class="linkChat" onclick="getMessages(${inProgress.id}, ${user_id}, ${inProgress.lender.id}, ${user_id})">
							<i class="bi bi-chat-dots-fill"></i>
						</button>
						--%>
					</c:if>
				</div>
			</div>
	</div>

</c:forEach>
</div>
</c:if>
<div class="popup-chat">
	<jsp:include page="chat.jsp"/>
</div>
<c:if test='${empty requestsList}'>

<div class="no-result">
	<i class="bi bi-exclamation-triangle-fill"></i>
	<p>Sorry, you've not received requests :(</p>
</div>
</c:if>
<jsp:include  page="/jsp/include/footer.jsp"/>

<!-- our javascrpt -->
<script type="text/javascript" src="<c:url value="/js/ajax-requests-received.js"/>"></script>
<script type="text/javascript" src="<c:url value="/js/message.js"/>"></script>
<!-- Bootstrap JavaScript DON'T REMOVE THIS SCRIPT!!!!!-->
<script src="https://maxcdn.bootstrapcdn.com/bootstrap/4.0.0/js/bootstrap.min.js" integrity="sha384-JZR6Spejh4U02d8jOt6vLEHfe/JQGiRRSQQxSfFWpi1MquVdAyjUar5+76PVCmYl" crossorigin="anonymous"></script>

</body>
</html>