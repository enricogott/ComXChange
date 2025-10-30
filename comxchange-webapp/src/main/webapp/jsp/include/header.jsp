<%@ page contentType="text/html;charset=utf-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title></title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="<c:url value="/css/homepage.css" />">
    <!-- Bootstrap CSS -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet" integrity="sha384-QWTKZyjpPEjISv5WaRU9OFeRpok6YctnYmDr5pNlyT2bRjXh0JMhjY6hW+ALEwIH"
          crossorigin="anonymous">
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
    <!-- Font awesome link -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">

    <!-- Nabla font -->
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Nabla&display=swap" rel="stylesheet">
    <!-- Overriding the Bootstrap classes -->
    <link rel="stylesheet" type="text/css" href="<c:url value="/css/header.css" />">
    <link rel="stylesheet" type="text/css" href="<c:url value="/css/style.css" />">
</head>
<body>
<header>
    <nav class="left-buttons-header">
        <c:choose>
            <c:when test="${empty sessionScope.user}">
                <img src="../html/media/Generic_user.png" class="user-dropbtn" id="open-popup" />
                <div id="overlay"></div>
                <div class="popup" id="popup">
                    <div class="button-login-together">
                        <div id="close-button"><span class="close-button" id="close-popup">&times;</span></div>
                        <div class="pop-header">
                            <div class="login">
                                <button id="login" class="login">Login</button>
                            </div>
                            <div class="signup">
                                <button id="signup" class="signup">Sign Up</button>
                            </div>
                        </div>
                    </div>
                    <form aria-hidden="true " class="pop-body" action="/user/login" method="POST" >
                        <div class="login-form">
                            <input class="form-field" type="text" name="username" placeholder="Username" required>
                            <input class="form-field" type="password" name="password" placeholder="Password" required>
                            <!--<p>hai dimenticato la password?</p>-->
                            <button class="submit" type="submit">Login</button>
                        </div>
                        <br>
                    </form>
                    <form class="pop-body needs-validation" action="/user/signup" method="POST" enctype="multipart/form-data" novalidate>
                        <div class="signup-form">
                            <div>
                                <input class="form-control" type="text" name="username"  pattern="^[a-zA-Z\d]+$" placeholder="Username" required>
                                <div class="valid-feedback">OK</div>
                                <div class="invalid-feedback">Provide a valid username</div>
                            </div>
                            <div>
                                <input class="form-control" type="password" name="password" pattern="^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)[a-zA-Z\d]{8,}$" placeholder="Password" required>
                                <div class="valid-feedback">OK</div>
                                <div class="invalid-feedback">Passwords should be a minimum of 8 characters and include at
                                    least one upper case letter, one lower case letter and one
                                    number.</div>
                            </div>
                            <div>
                                <input class="form-control" type="text" id="first_name" name="first_name" pattern="^[a-zA-ZÀ-ÿ\s]+$" placeholder="First Name" required>
                                <div class="valid-feedback">OK</div>
                                <div class="invalid-feedback">Provide a valid name</div>
                            </div>
                            <div>
                                <input class="form-control" type="text" id="last_name" name="last_name" pattern="^[a-zA-ZÀ-ÿ\s]+$" placeholder="Last Name" required>
                                <div class="valid-feedback">OK</div>
                                <div class="invalid-feedback">Provide a valid surname</div>
                            </div>
                            <div>
                                <input class="form-control" type="text" id="email" name="email" pattern="^[\w-\.]+@([\w-]+\.)+[\w-]{2,4}$" placeholder="Email" required>
                                <div class="valid-feedback">OK</div>
                                <div class="invalid-feedback">Provide a valid email address</div>
                            </div>
                            <div>
                                <input class="form-control" type="text" id="phone_number" name="phone_number" pattern="^\d{10}$" placeholder="Phone Number" required>
                                <div class="valid-feedback">OK</div>
                                <div class="invalid-feedback">Provide a valid phone number</div>
                            </div>
                            <div>
                                <input class="form-control" type="text" id="city" name="city" placeholder="City" required>
                                <div class="valid-feedback">OK</div>
                                <div class="invalid-feedback">Define the city</div>
                            </div>
                            <div>
                                <input class="form-control" type="text" id="cap" name="cap" pattern="^\d{5}$" placeholder="CAP" required>
                                <div class="valid-feedback">OK</div>
                                <div class="invalid-feedback">Define the CAP</div>
                            </div>
                            <div>
                                <select class="form-control" id="province" name="province" required>
                                    <option value="" disabled selected>Select your province</option>
                                    <option value="AG">AG</option>
                                    <option value="AL">AL</option>
                                    <option value="AN">AN</option>
                                    <option value="AO">AO</option>
                                    <option value="AR">AR</option>
                                    <option value="AP">AP</option>
                                    <option value="AT">AT</option>
                                    <option value="AV">AV</option>
                                    <option value="BA">BA</option>
                                    <option value="BL">BL</option>
                                    <option value="BN">BN</option>
                                    <option value="BG">BG</option>
                                    <option value="BI">BI</option>
                                    <option value="BO">BO</option>
                                    <option value="BZ">BZ</option>
                                    <option value="BS">BS</option>
                                    <option value="BR">BR</option>
                                    <option value="CA">CA</option>
                                    <option value="CL">CL</option>
                                    <option value="CE">CE</option>
                                    <option value="CB">CB</option>
                                    <option value="CT">CT</option>
                                    <option value="CZ">CZ</option>
                                    <option value="CH">CH</option>
                                    <option value="CO">CO</option>
                                    <option value="CS">CS</option>
                                    <option value="CR">CR</option>
                                    <option value="KR">KR</option>
                                    <option value="CN">CN</option>
                                    <option value="EN">EN</option>
                                    <option value="FE">FE</option>
                                    <option value="FI">FI</option>
                                    <option value="FG">FG</option>
                                    <option value="FO">FO</option>
                                    <option value="FR">FR</option>
                                    <option value="GE">GE</option>
                                    <option value="GO">GO</option>
                                    <option value="GR">GR</option>
                                    <option value="IM">IM</option>
                                    <option value="IS">IS</option>
                                    <option value="SP">SP</option>
                                    <option value="AQ">AQ</option>
                                    <option value="LT">LT</option>
                                    <option value="LE">LE</option>
                                    <option value="LC">LC</option>
                                    <option value="LI">LI</option>
                                    <option value="LO">LO</option>
                                    <option value="LU">LU</option>
                                    <option value="MC">MC</option>
                                    <option value="MN">MN</option>
                                    <option value="MS">MS</option>
                                    <option value="MT">MT</option>
                                    <option value="ME">ME</option>
                                    <option value="MI">MI</option>
                                    <option value="MO">MO</option>
                                    <option value="NA">NA</option>
                                    <option value="NO">NO</option>
                                    <option value="NU">NU</option>
                                    <option value="OR">OR</option>
                                    <option value="PD">PD</option>
                                    <option value="PA">PA</option>
                                    <option value="PR">PR</option>
                                    <option value="PV">PV</option>
                                    <option value="PG">PG</option>
                                    <option value="PS">PS</option>
                                    <option value="PE">PE</option>
                                    <option value="PC">PC</option>
                                    <option value="PI">PI</option>
                                    <option value="PT">PT</option>
                                    <option value="PN">PN</option>
                                    <option value="PZ">PZ</option>
                                    <option value="PO">PO</option>
                                    <option value="RG">RG</option>
                                    <option value="RA">RA</option>
                                    <option value="RC">RC</option>
                                    <option value="RE">RE</option>
                                    <option value="RI">RI</option>
                                    <option value="RN">RN</option>
                                    <option value="RM">RM</option>
                                    <option value="RO">RO</option>
                                    <option value="SA">SA</option>
                                    <option value="SS">SS</option>
                                    <option value="SV">SV</option>
                                    <option value="SI">SI</option>
                                    <option value="SR">SR</option>
                                    <option value="SO">SO</option>
                                    <option value="TA">TA</option>
                                    <option value="TE">TE</option>
                                    <option value="TR">TR</option>
                                    <option value="TO">TO</option>
                                    <option value="TP">TP</option>
                                    <option value="TN">TN</option>
                                    <option value="TV">TV</option>
                                    <option value="TS">TS</option>
                                    <option value="UD">UD</option>
                                    <option value="VA">VA</option>
                                    <option value="VE">VE</option>
                                    <option value="VB">VB</option>
                                    <option value="VC">VC</option>
                                    <option value="VR">VR</option>
                                    <option value="VV">VV</option>
                                    <option value="VI">VI</option>
                                    <option value="VT">VT</option>

                                </select>
                                <div class="valid-feedback">OK</div>
                                <div class="invalid-feedback">Select a province</div>
                            </div>
                            <input class="form-control" type="file" id="photo" name="photo" accept="image/*" />
                            <button class="submit" type="submit">Sign Up</button>
                        </div>
                        <br>
                    </form>
                </div>
            </c:when>

            <c:otherwise>

                <div class="dropdown">
                    <a class="btn btn-secondary header no-shadow" href="#" role="button" data-bs-toggle="dropdown" aria-expanded="false" id="user-menu">
                        <c:choose>
                            <c:when test="${null!=userPhoto}">
                                <img src="<c:url value='/load-photo/user'><c:param name='id' value='${userID}'/></c:url>" class="user-dropbtn" id="open-popup">
                            </c:when>
                            <c:otherwise>
                                <img src="../html/media/Generic_user.png" class="user-dropbtn" id="open-popup">
                            </c:otherwise>
                        </c:choose>
                        <i class="bi bi-list" id="menu-icon"></i>
                    </a>
                    <ul class="dropdown-menu">
                        <li><a class="dropdown-item" href="/logout"><i class="fa-solid fa-right-from-bracket"></i> Logout</a></li>
                        <li><a class="dropdown-item" href="/library"><i class="fa-solid fa-book-open"></i> My library</a></li>
                        <li><a class="dropdown-item" href="/my-interests/requests-sent"><i class="bi bi-bookmark-star-fill"></i> My interests</a></li>
                        <li><a class="dropdown-item" href="/saved"><i class="fa-solid fa-heart"></i> Saved comics</a></li>
                        <li><a class="dropdown-item" href="/comic/add"><i class="fa-solid fa-circle-plus"></i> Add a new comic</a></li>
                        <li>
                            <form method="POST" action="/user/profile">
                                <button type="submit" class="btn btn-link dropdown-item"><i class="fa-solid fa-user"></i> Profile</button>
                            </form>
                        </li>
                    </ul>
                </div>
            </c:otherwise>
        </c:choose>
        <a href="<c:url value="/"/>" class="homepage-link-icon rounded-circle" data-bs-toggle="tooltip" data-bs-placement="bottom" data-bs-title="Go to homepage"><i class="bi bi-house"></i></a>
        <button id="goback" class="homepage-link-icon rounded-circle hBack" type="button" data-bs-toggle="tooltip" data-bs-placement="bottom" data-bs-title="Go to the previous page"><i class="bi bi-chevron-left"></i></button>
        <button id="go-forward" class="homepage-link-icon rounded-circle hForward" type="button" data-bs-toggle="tooltip" data-bs-placement="bottom" data-bs-title="Go to next page"><i class="bi bi-chevron-right"></i></button>
    </nav>
    <h1 id="home-title"><a href="<c:url value="/"/>" class="homepage-link">comXchange</a></h1>
    <form class="form-search" method="GET" action="/search">
        <div class="search-container">
            <input class="search-field" id="title" name="Search" type="text" placeholder="Search...">
            <button type="submit" class="search-button">
                <i class="fa-solid fa-magnifying-glass"></i>
            </button>
        </div>
    </form>
</header>
<script src="https://ajax.googleapis.com/ajax/libs/jquery/3.6.0/jquery.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/@popperjs/core@2.11.8/dist/umd/popper.min.js" integrity="sha384-I7E8VVD/ismYTF4hNIPjVp/Zjvgyol6VFvRkX/vR+Vc4jQkC+hVqc2pM8ODewa9r" crossorigin="anonymous"></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.min.js" integrity="sha384-0pUGZvbkm6XF6gxjEnlmuGrJXVbNuzT9qBBavbLwCsOGabYfZo0T0to5eqruptLy" crossorigin="anonymous"></script>
<script type="text/javascript" src="<c:url value="/js/header.js"/>"></script>
<script type="text/javascript" src="<c:url value="/js/validation.js"/>"></script>
<script type="text/javascript" src="<c:url value="/js/login.js"/>"></script>
</body>
</html></html>