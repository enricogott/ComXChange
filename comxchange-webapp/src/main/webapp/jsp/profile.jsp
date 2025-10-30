<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>My Profile</title>

    <link rel="stylesheet" type="text/css" href="<c:url value="/css/profile.css" />">
</head>
<body>
<jsp:include page="/jsp/include/header.jsp"/>
<form action="/user/update" method="post" enctype="multipart/form-data">

    <c:if test="${empty user}">
    <p>User not found.</p>
    </c:if>
    <c:if test="${not empty user}">
    <div class="container">
        <div class="info-user">
            <div class="row small-device-profile">
                <div class="col-md-10 col-12 username-container">
                    <div class="username-profile"> Username: </div>
                    <input class="w-100 editable mt-4" placeholder="username" type="text" id="username" name="username" value="${user.username}" disabled/>
                </div>
                <div class="col-12 col-md-8 inside-profile">
                    <div class="row">
                        <div class="col-12 col-md-6 mt-4 name_surname row-profile">
                            Name:
                            <span class="w-100">${user.name}</span>
                        </div>
                        <div class="col-12 col-md-6 mt-4 name_surname row-profile">
                            Surname:
                            <span class="w-100">${user.surname}</span>
                        </div>

                        <div class="col-12 col-md-6 mt-4 row-profile">
                            Email:
                            <input class="w-100 editable" placeholder="email" type="email" id="email" name="email" value="${user.mail}" disabled/>
                        </div>
                        <div class="col-12 col-md-6 mt-4 row-profile">
                            Phone number:
                            <input class="w-100 editable" placeholder="phone number" type="tel" id="phone_number" name="phone_number" value="${user.phone}" disabled/>
                        </div>
                        <div class="col-12 col-md-6 mt-4 row-profile">
                            City:
                            <input class="w-100 editable" placeholder="city" type="text" id="city" name="city" value="${user.city}" disabled/>
                        </div>
                        <div class="col-12 col-md-6 mt-4 row-profile">
                            Postal code:
                            <input class="w-100 editable" placeholder="CAP" type="number" id="cap" name="cap" value="${user.CAP}" disabled/>
                        </div>

                        <div class="col-12 col-md-6 mt-4 row-profile">
                            Province:
                            <select class="w-100 editable" id="province" name="province" value="${user.province}" disabled required>
                                <!-- option value="">${user.province}</option -->
                                <option value="AG" ${user.province.equals("AG") ? "selected": ""}>AG</option>
                                <option value="AL" ${user.province.equals("AL") ? "selected": ""}>AL</option>
                                <option value="AN" ${user.province.equals("AN") ? "selected": ""}>AN</option>
                                <option value="AO" ${user.province.equals("AN") ? "selected": ""}>AO</option>
                                <option value="AR" ${user.province.equals("AR") ? "selected": ""}>AR</option>
                                <option value="AP" ${user.province.equals("AP") ? "selected": ""}>AP</option>
                                <option value="AT" ${user.province.equals("AT") ? "selected": ""}>AT</option>
                                <option value="AV" ${user.province.equals("AV") ? "selected": ""}>AV</option>
                                <option value="BA" ${user.province.equals("BA") ? "selected": ""}>BA</option>
                                <option value="BL" ${user.province.equals("BL") ? "selected": ""}>BL</option>
                                <option value="BN" ${user.province.equals("BN") ? "selected": ""}>BN</option>
                                <option value="BG" ${user.province.equals("BG") ? "selected": ""}>BG</option>
                                <option value="BI" ${user.province.equals("BI") ? "selected": ""}>BI</option>
                                <option value="BO" ${user.province.equals("BO") ? "selected": ""}>BO</option>
                                <option value="BZ" ${user.province.equals("BZ") ? "selected": ""}>BZ</option>
                                <option value="BS" ${user.province.equals("BS") ? "selected": ""}>BS</option>
                                <option value="BR" ${user.province.equals("BR") ? "selected": ""}>BR</option>
                                <option value="CA" ${user.province.equals("CA") ? "selected": ""}>CA</option>
                                <option value="CL" ${user.province.equals("CL") ? "selected": ""}>CL</option>
                                <option value="CE" ${user.province.equals("CE") ? "selected": ""}>CE</option>
                                <option value="CB" ${user.province.equals("CB") ? "selected": ""}>CB</option>
                                <option value="CT" ${user.province.equals("CT") ? "selected": ""}>CT</option>
                                <option value="CZ" ${user.province.equals("CZ") ? "selected": ""}>CZ</option>
                                <option value="CH" ${user.province.equals("CH") ? "selected": ""}>CH</option>
                                <option value="CO" ${user.province.equals("CO") ? "selected": ""}>CO</option>
                                <option value="CS" ${user.province.equals("CS") ? "selected": ""}>CS</option>
                                <option value="CR" ${user.province.equals("CR") ? "selected": ""}>CR</option>
                                <option value="KR" ${user.province.equals("KR") ? "selected": ""}>KR</option>
                                <option value="CN" ${user.province.equals("CN") ? "selected": ""}>CN</option>
                                <option value="EN" ${user.province.equals("EN") ? "selected": ""}>EN</option>
                                <option value="FE" ${user.province.equals("FE") ? "selected": ""}>FE</option>
                                <option value="FI" ${user.province.equals("FI") ? "selected": ""}>FI</option>
                                <option value="FG" ${user.province.equals("FG") ? "selected": ""}>FG</option>
                                <option value="FO" ${user.province.equals("FO") ? "selected": ""}>FO</option>
                                <option value="FR" ${user.province.equals("FR") ? "selected": ""}>FR</option>
                                <option value="GE" ${user.province.equals("GE") ? "selected": ""}>GE</option>
                                <option value="GO" ${user.province.equals("GO") ? "selected": ""}>GO</option>
                                <option value="GR" ${user.province.equals("GR") ? "selected": ""}>GR</option>
                                <option value="IM" ${user.province.equals("IM") ? "selected": ""}>IM</option>
                                <option value="IS" ${user.province.equals("IS") ? "selected": ""}>IS</option>
                                <option value="SP" ${user.province.equals("SP") ? "selected": ""}>SP</option>
                                <option value="AQ" ${user.province.equals("AQ") ? "selected": ""}>AQ</option>
                                <option value="LT" ${user.province.equals("LT") ? "selected": ""}>LT</option>
                                <option value="LE" ${user.province.equals("LE") ? "selected": ""}>LE</option>
                                <option value="LC" ${user.province.equals("LC") ? "selected": ""}>LC</option>
                                <option value="LI" ${user.province.equals("LI") ? "selected": ""}>LI</option>
                                <option value="LO" ${user.province.equals("LO") ? "selected": ""}>LO</option>
                                <option value="LU" ${user.province.equals("LU") ? "selected": ""}>LU</option>
                                <option value="MC" ${user.province.equals("MC") ? "selected": ""}>MC</option>
                                <option value="MN" ${user.province.equals("MN") ? "selected": ""}>MN</option>
                                <option value="MS" ${user.province.equals("MS") ? "selected": ""}>MS</option>
                                <option value="MT" ${user.province.equals("MT") ? "selected": ""}>MT</option>
                                <option value="ME" ${user.province.equals("ME") ? "selected": ""}>ME</option>
                                <option value="MI" ${user.province.equals("MI") ? "selected": ""}>MI</option>
                                <option value="MO" ${user.province.equals("MO") ? "selected": ""}>MO</option>
                                <option value="NA" ${user.province.equals("NA") ? "selected": ""}>NA</option>
                                <option value="NO" ${user.province.equals("NO") ? "selected": ""}>NO</option>
                                <option value="NU" ${user.province.equals("NU") ? "selected": ""}>NU</option>
                                <option value="OR" ${user.province.equals("OR") ? "selected": ""}>OR</option>
                                <option value="PD" ${user.province.equals("PD") ? "selected": ""}>PD</option>
                                <option value="PA" ${user.province.equals("PA") ? "selected": ""}>PA</option>
                                <option value="PR" ${user.province.equals("PR") ? "selected": ""}>PR</option>
                                <option value="PV" ${user.province.equals("PV") ? "selected": ""}>PV</option>
                                <option value="PG" ${user.province.equals("PG") ? "selected": ""}>PG</option>
                                <option value="PS" ${user.province.equals("PS") ? "selected": ""}>PS</option>
                                <option value="PE" ${user.province.equals("PE") ? "selected": ""}>PE</option>
                                <option value="PC" ${user.province.equals("PC") ? "selected": ""}>PC</option>
                                <option value="PI" ${user.province.equals("PI") ? "selected": ""}>PI</option>
                                <option value="PT" ${user.province.equals("PT") ? "selected": ""}>PT</option>
                                <option value="PN" ${user.province.equals("PN") ? "selected": ""}>PN</option>
                                <option value="PZ" ${user.province.equals("PZ") ? "selected": ""}>PZ</option>
                                <option value="PO" ${user.province.equals("PO") ? "selected": ""}>PO</option>
                                <option value="RG" ${user.province.equals("RG") ? "selected": ""}>RG</option>
                                <option value="RA" ${user.province.equals("RA") ? "selected": ""}>RA</option>
                                <option value="RC" ${user.province.equals("RC") ? "selected": ""}>RC</option>
                                <option value="RE" ${user.province.equals("RE") ? "selected": ""}>RE</option>
                                <option value="RI" ${user.province.equals("RI") ? "selected": ""}>RI</option>
                                <option value="RN" ${user.province.equals("RN") ? "selected": ""}>RN</option>
                                <option value="RM" ${user.province.equals("RM") ? "selected": ""}>RM</option>
                                <option value="RO" ${user.province.equals("RO") ? "selected": ""}>RO</option>
                                <option value="SA" ${user.province.equals("SA") ? "selected": ""}>SA</option>
                                <option value="SS" ${user.province.equals("SS") ? "selected": ""}>SS</option>
                                <option value="SV" ${user.province.equals("SV") ? "selected": ""}>SV</option>
                                <option value="SI" ${user.province.equals("SI") ? "selected": ""}>SI</option>
                                <option value="SR" ${user.province.equals("SR") ? "selected": ""}>SR</option>
                                <option value="SO" ${user.province.equals("SO") ? "selected": ""}>SO</option>
                                <option value="TA" ${user.province.equals("TA") ? "selected": ""}>TA</option>
                                <option value="TE" ${user.province.equals("TE") ? "selected": ""}>TE</option>
                                <option value="TR" ${user.province.equals("TR") ? "selected": ""}>TR</option>
                                <option value="TO" ${user.province.equals("TO") ? "selected": ""}>TO</option>
                                <option value="TP" ${user.province.equals("TP") ? "selected": ""}>TP</option>
                                <option value="TN" ${user.province.equals("TN") ? "selected": ""}>TN</option>
                                <option value="TV" ${user.province.equals("TV") ? "selected": ""}>TV</option>
                                <option value="TS" ${user.province.equals("TS") ? "selected": ""}>TS</option>
                                <option value="UD" ${user.province.equals("UD") ? "selected": ""}>UD</option>
                                <option value="VA" ${user.province.equals("VA") ? "selected": ""}>VA</option>
                                <option value="VE" ${user.province.equals("VE") ? "selected": ""}>VE</option>
                                <option value="VB" ${user.province.equals("VB") ? "selected": ""}>VB</option>
                                <option value="VC" ${user.province.equals("VC") ? "selected": ""}>VC</option>
                                <option value="VR" ${user.province.equals("VR") ? "selected": ""}>VR</option>
                                <option value="VV" ${user.province.equals("VV") ? "selected": ""}>VV</option>
                                <option value="VI" ${user.province.equals("VI") ? "selected": ""}>VI</option>
                                <option value="VT" ${user.province.equals("VT") ? "selected": ""}>VT</option>
                            </select>
                        </div>
                        <div class="col-12 col-md-6 mt-4 row-profile">
                            Password:
                            <div class="password-container">
                                <input type="password" placeholder="password" class="editable" id="password" name="password" disabled required>
                                <div class="editable icon-text" disabled>
                                    <i class="editable bi bi-info-circle padded" data-bs-html="true" data-bs-toggle="tooltip" data-bs-placement="right" data-bs-title="In order to be accepted the password must contain:
                                                <br>- at least 8 characters</br>
                                                <br>- one upper case letter</br>
                                                <br>- one symbol</br>">
                                    </i>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="col-12 col-md-4" id="column-reviews">
                    <div class="row photo">
                        <div class="col-12 photo-aligned" style = "position:relative">
                            <label>
                                <input class="w-75 editable photo" type="file" id="photo" name="photo" accept="image/*" style="display: none;" disabled>
                                <c:choose>
                                    <c:when test="${user.hasPhoto()}">
                                        <img alt="Profile image" class="w-100 img-round"  id="img-profile" src="<c:url value='/load-photo/user'><c:param name='id' value='${user.id}'/></c:url>">
                                    </c:when>
                                    <c:otherwise>
                                        <img alt="Profile image" class="w-100 img-round" id="img-profile" src="../html/media/Generic_user.png"/>
                                    </c:otherwise>
                                </c:choose>
                            </label>
                            <button id="removeButton" class="button removeButton" type="button" style="display: none;"><i class="fa-solid fa-trash"></i></button>
                        </div>
                    </div>
                    <div class="row coins">
                        <div class="col-12">
                            <div class="w-75 coins" id="coins"><p id="coins-amount">${user.getCoinsCounter()} <i class="fa-solid fa-bitcoin-sign" id="coins-symbol"></i></p></div>
                        </div>
                    </div>
                    <div class="row borrower_rep bottom-margin">
                        <div class="col-12">
                            As borrower:
                            <div class="stars" id="borrower_reputation_container"></div>
                            <!-- span class="w-100">No reputation as borrower</span -->
                        </div>
                    </div>
                    <div class="row lender_rep bottom-margin">
                        <div class="col-12">
                            As lender:
                            <div class="stars" id="lender_reputation_container"></div>
                            <!-- span class="w-100">No reputation as lender</span -->
                        </div>
                    </div>
                    <input type="hidden" id="borrower_reputation_input" value="${reputations.get(0)}">
                    <input type="hidden" id="lender_reputation_input" value="${reputations.get(1)}">
                </div>
                <div class="row button-container">
                    <div class="col-12">
                        <button id="modifyButton" class="button" type="button"><i class="fa-solid fa-pen"></i></button>
                        <form action="/user/update" method="POST" enctype="multipart/form-data">
                            <input type="hidden" id = "rmv_id" name="rmv_id" value="0">
                            <button id="applyButton" class="button" type="submit" style="display: none;"><i class="fa-solid fa-check"></i></button>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    </div>
    </c:if>
    <jsp:include page="/jsp/include/footer.jsp"/>
    <script type="text/javascript" src="<c:url value='/js/profile.js'/>"></script>
</body>
</html>