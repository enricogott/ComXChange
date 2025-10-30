<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>Search comic</title>
	<link rel="stylesheet" type="text/css" href="<c:url value="/css/homepage.css" />">
	<link rel="stylesheet" type="text/css" href="<c:url value="/css/filters.css" />">
	<link rel="stylesheet" href="<c:url value="/css/requests_sent.css" />">
	<link rel="stylesheet" type="text/css" href="<c:url value="/css/cards.css" />">
</head>
<body>
<jsp:include page="/jsp/include/header.jsp"/>
	<!-- display the message -->
	<c:import url="/jsp/include/show-message.jsp"/>
	<div class="container adjust-width filters-result">
		<div class="search-container-results">
			<div class="col-md-auto fixing-top">
				<div class="filters">
					<h4 id="filters-text">Filters</h4>
					<div class="dropdown custom-dropdown">
						<button class="btn btn-primary dropdown-toggle custom-button" type="button">
							State of wear
						</button>
						<div class="dropdown-menu-filters">
							<div class="form-check radio-buttons first-item">
								<input class="form-check-input" name="wearCheckbox" type="checkbox" value="Pristine" id="defaultCheckA">
								<label class="form-check-label margin-radio" for="defaultCheckA">
									Pristine
								</label>
							</div>
							<div class="form-check radio-buttons">
								<input class="form-check-input" name="wearCheckbox" type="checkbox" value="Like new" id="defaultCheckB">
								<label class="form-check-label margin-radio" for="defaultCheckB">
									Like new
								</label>
							</div>
							<div class="form-check radio-buttons">
								<input class="form-check-input" name="wearCheckbox" type="checkbox" value="Very good" id="defaultCheckC">
								<label class="form-check-label margin-radio" for="defaultCheckC">
									Very good
								</label>
							</div>
							<div class="form-check radio-buttons">
								<input class="form-check-input" name="wearCheckbox" type="checkbox" value="Good" id="defaultCheckD">
								<label class="form-check-label margin-radio" for="defaultCheckD">
									Good
								</label>
							</div>
							<div class="form-check radio-buttons">
								<input class="form-check-input" name="wearCheckbox" type="checkbox" value="Poor" id="defaultCheckE">
								<label class="form-check-label margin-radio" for="defaultCheckE">
									Poor
								</label>
							</div>
						</div>
					</div>
						<div class="dropdown custom-dropdown">
						<button class="btn btn-primary dropdown-toggle custom-button" type="button">
							Category
						</button>
						<div class="dropdown-menu-filters">
							<div class="form-check radio-buttons first-item">
								<input class="form-check-input" name="categoryCheckbox" type="checkbox" value="comic" id="defaultCheck1">
								<label class="form-check-label margin-radio" for="defaultCheck1">
									Comic
								</label>
							</div>
							<div class="form-check radio-buttons">
								<input class="form-check-input" name="categoryCheckbox" type="checkbox" value="manga" id="defaultCheck2">
								<label class="form-check-label margin-radio" for="defaultCheck2">
									Manga
								</label>
							</div>
							<div class="form-check radio-buttons">
								<input class="form-check-input" name="categoryCheckbox" type="checkbox" value="graphic novel" id="defaultCheck3">
								<label class="form-check-label margin-radio" for="defaultCheck3">
									Graphic novel
								</label>
							</div>
						</div>
					</div>
				</div>
			</div>
			<div class="display-search">
				<div class="search-bar">
					<%--
					<!-- Form for new request -->
					<form action="/search" method="GET">
						<input type="text" name="Search" placeholder="Enter your search" required>
						<button class="button" type="submit">Search</button>
					</form>
					--%>
					<form method="GET" action="/search" id="search-comic-form">
					<div class="search-container">
						<input class="search-field" id="title1" name="Search" type="text" placeholder="Search...">
						<button type="submit" class="search-button">
							<i class="fa-solid fa-magnifying-glass"></i>
						</button>
					</div>
				</form>
				</div>

				<c:if test='${not empty comicsList}'>
					<div class="display-results" id="search-container">
						<c:forEach var="comic" items="${comicsList}">
							<c:if test='${(comic.user.id != actualUser) or (actualUser == -1)}'>
								<div class="col-md-4 col-12 search-card-container" data-wear-state="${comic.wearState}" data-category="${comic.category}">
									<div class="card custom-card">
											<c:choose>
												<c:when test="${not empty comic.album}">
													<div class="card-search">
														<img class="img-search-card"
															 src="<c:url value='/load-photo/comic'><c:param name='id' value='${comic.album[0].id}'/></c:url>" alt="Photo of the book"/>
													</div>
												</c:when>
												<c:otherwise>
													Photo: Not available
												</c:otherwise>
											</c:choose>
											<div class="card-body custom-body-card">
												<h5 class="card-title header-cards">
													<a class="header-cards" href="#"  onclick="document.getElementById('comicForm_${comic.id}').submit(); return false;">
														<c:out value="${comic.title}"/>
														<form id="comicForm_${comic.id}" action="<c:url value="/comic/info"/>" method="get">
															<input type="hidden" name="id" value="${comic.id}">
														</form>
													</a>
												</h5>
												<p class="card-text">
													<a class="custom-card-text" href="#" onclick="document.getElementById('userForm_${comic.user.username}').submit(); return false;">
														<c:out value="${comic.user.username}"/>
														<form id="userForm_${comic.user.username}" action="<c:url value="/user/info"/>" method="post">
															<input type="hidden" name="id" value="${comic.user.username}">
														</form>
													</a>
												</p>
												<p class="card-text">
													<c:out value="${comic.user.city}"/>
													(<c:out value="${comic.user.province}"/>)
												</p>
											</div>

									</div>
								</div>
							</c:if>
						</c:forEach>
					</div>
				</c:if>
				<c:if test='${empty comicsList}'>
					<h2>No result found</h2>
				</c:if>
			</div>
		</div>
	</div>
	<jsp:include page="/jsp/include/footer.jsp"/>
	<script src="https://ajax.googleapis.com/ajax/libs/jquery/3.6.0/jquery.min.js"></script>
	<script type="text/javascript" src="<c:url value="/js/filters.js"/>"></script>
</body>
</html>

