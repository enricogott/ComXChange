<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>My Profile</title>
    <link rel="stylesheet" href="<c:url value="/css/update.css" />">
</head>
<body>
<h1>User Profile</h1>

<form action="/user/update" method="POST" enctype="multipart/form-data">

<c:if test="${empty user}">
    <p>User not found.</p>
</c:if>
<c:if test="${not empty user}">
    <table>
        <tr>
            <th>Username:</th>
            <td><input type="text" id="username" name="username" value="${user.username}"/></td>
        </tr>
        <tr>
            <th>First Name:</th>
            <td>${user.name}</td>
        </tr>
        <tr>
            <th>Last Name:</th>
            <td>${user.surname}</td>
        </tr>
        <tr>
            <th>Email:</th>
            <td><input type="email" id="email" name="email" value="${user.mail}"/></td>
        </tr>
        <tr>
            <th>Password:</th>
            <td>
                <div class="password-container">
                    <input type="password" class="icon-rtl" id="password" name="password" required>
                    <div class="icon-text">
                        In order to be accepted the password must contain:<br>
                        - at least 8 characters<br>
                        - one upper case letter<br>
                        - one symbol
                    </div>
                </div>
            </td>
        </tr>
        <tr>
            <th>City:</th>
            <td><input type="text" id="city" name="city" value="${user.city}"/></td>
        </tr>
        <tr>
            <th>CAP:</th>
            <td><input type="number" id="cap" name="cap" value="${user.CAP}"/></td>
        </tr>
        <tr>
            <th>Province:</th>
            <td><select id="province" name="province" value="${user.province}" required>

                <option value="">Select your province</option>
                <option value="AG">AL</option>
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
            </td>
        </tr>
        <tr>
            <th>Phone Number:</th>
            <td><input type="tel" id="phone_number" name="phone_number" value="${user.phone}"/></td>
        </tr>
        <tr>
            <th>Reputation as a lender:</th>
            <c:choose>
                <c:when test="${reputations.get(1) >= 0}">
                    <td>${reputations.get(1)}</td>
                </c:when>

                <c:otherwise>
                    <td>Null</td>
                </c:otherwise>
            </c:choose>

        </tr>
        <tr>
            <th>Reputation as a borrower:</th>
            <c:choose>
                <c:when test="${reputations.get(0) >= 0}">
                    <td>${reputations.get(0)}</td>
                </c:when>

                <c:otherwise>
                    <td>Null</td>
                </c:otherwise>
            </c:choose>
        </tr>
        <tr>
            <th>Photo:</th>
                <input type="file" id="photo" name="photo" accept="image/*">
            </td>
        </tr>
    </table>
    <div class="button-container">
        <button class="button" onclick="window.location.href='/'">back to home</button>
        <form action="/user/update" method="post" style="display: inline-block;">
            <button type="submit" class="button">Apply</button>
        </form>
    </c:if>
</body>
</html>
