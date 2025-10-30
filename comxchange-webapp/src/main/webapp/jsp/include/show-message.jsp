<%@ page contentType="text/html;charset=utf-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>




<div id="info-mex-container" class="info-mex-container">
    <c:choose>
        <c:when test="${message ne null and message.isError()}">
            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                <strong>Error!</strong> ${message.getMessage()}
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
            </div>
        </c:when>

        <c:otherwise>
            <c:if test="${message ne null}">
                <div id="message" class="alert alert-success alert-dismissible fade show">
                    <strong>Success!</strong> ${message.getMessage()}
                    <button id="succButton" type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                </div>
            </c:if>
            <c:if test="${param.error eq '1'}">
                <div class="alert alert-danger alert-dismissible fade show" role="alert">
                    <strong>Error!</strong> Unauthorized user: please login
                    <button id="failButton" type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                </div>
            </c:if>
        </c:otherwise>
    </c:choose>
</div>


