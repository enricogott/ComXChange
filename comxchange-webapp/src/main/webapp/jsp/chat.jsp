<%@ page import="it.unipd.dei.webapp.resources.Message" %>
<%@ page import="it.unipd.dei.webapp.resources.User" %>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!-- display the message -->
<!-- Form for new request -->

<html>
<head>
    <title>Chat</title>
    <link rel="stylesheet" href="<c:url value="/css/style.css" />">
    <link rel="stylesheet" href="<c:url value="/css/chat.css" />">
</head>
<body>
<div class="chat-header">
    <button id="close-popup" class="back-button">
        <i class="fas fa-arrow-left"></i>
    </button>
    <h1 class="user-name"></h1>
</div>
<div class="chat-container">

</div>
<div class="message-input-container">
    <input type="hidden" name="negotiation_id" id="negotiation_id" />
    <input type="hidden" name="user_id" id="user_id" />
    <input type="hidden" name="borrower_id" id="borrower_id" />
    <input type="hidden" name="lender_id" id="lender_id" />
    <input type="hidden" name="username" id="username" />

    <input class="message-input" name="textMessage" id="textMessage" type="text"/>
    <button class="send-button" name="submit" id="submitButton">Send</button>
</div>
<script type="text/javascript" src="<c:url value="/js/ajax-chat.js"/>"></script>
<script type="text/javascript" src="<c:url value="/js/chat.js"/>"></script>
</body>
</html>
