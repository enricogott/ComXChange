<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Add a New Comic</title>
    <link rel="stylesheet" href="<c:url value="/css/add_comics.css" />">
</head>
<body>
<jsp:include page="/jsp/include/header.jsp"/>
<c:import url="/jsp/include/show-message.jsp"/>
<form class=add-form action="/comic/add" method="POST" enctype="multipart/form-data">
    <h2>Add a New Comic</h2>
    <div class="form-group">
        <div style="position: relative">
            <div>
                <input type="file" id="comicimageUpload" class="icon-rtl" name="comicimageUpload" required multiple accept="image/png, image/jpeg" placeholder="Upload Image (PNG or JPEG only)">
                    <span id="change-photo" class="tooltip-custom" data-bs-toggle="tooltip" data-bs-placement="bottom" data-bs-title="Upload Image (PNG or JPEG only).">
                        <i class="bi bi-info-circle"></i>
                    </span>
            </div>
        </div>
    </div>
    <div class="form-group">
        <input type="text" id="title-comic" name="title" placeholder="Title⁺" required>
    </div>
    <div class="form-group">
        <input type="text" id="comic_number" name="comic_number" placeholder="Comic Number" >
    </div>
    <div class="form-group">
        <input type="text" id="collection" name="collection" placeholder="Collection" >
    </div>
    <div class="form-group">
        <div style="position: relative">
        <div>
            <input type="text" class="icon-rtl" id="isbn" name="isbn" placeholder="ISBN⁺" required>
            <span id="isbn-custom" class="tooltip-custom" data-bs-toggle="tooltip" data-bs-html="true" data-bs-placement="bottom" data-bs-title="The value of the ISBN should be reported without dashes (-).<br>
                The value must be between 13 and 18 number.">
                <i class="bi bi-info-circle"></i>
            </span>
        </div>
        </div>
    </div>
    <div class="form-group">
        <input type="text" id="publishing_house" name="publishing_house" placeholder="Publishing House">
    </div>
    <div class="form-group">
        <input type="text" id="publishing_year" name="publishing_year" placeholder="Publishing Year⁺" required>
    </div>
    <div class="form-group">
        <select id="category" name="category" placeholder="category" required>
            <option value="">Category⁺</option>
            <option value="comic">Comic</option>
            <option value="manga">Manga</option>
            <option value="graphic novel">Graphic novel</option>
            <option value="other">Other</option>
        </select>
    </div>
    <div class="form-group">
        <select id="wear_state" name="wear_state" placeholder="wear_state⁺" required>
            <option value="">Status of the book⁺</option>
            <option value="pristine">Pristine</option>
            <option value="like new">Like New</option>
            <option value="very good">Very Good</option>
            <option value="good">Good</option>
            <option value="poor">Poor</option>
        </select>
    </div>
    <div class="form-group note">
        <p><span class="required">⁺</span> All fields are mandatory</p>
    </div>

    <div class="button-container">
        <button class="add-comic-button" type="submit">Add comic</button>
    </div>
</form>
<jsp:include page="/jsp/include/footer.jsp"/>
<script type="text/javascript" src="<c:url value="/js/message.js"/>"></script>
<script type="text/javascript" src="<c:url value='/js/add-comic.js'/>"></script>
</body>
</html>