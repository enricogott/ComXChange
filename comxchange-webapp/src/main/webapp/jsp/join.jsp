<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="it">
<head>
  <meta charset="UTF-8">
  <title>Subscription</title>
  <link rel="stylesheet" href="<c:url value="/css/join.css" />">
</head>
<body>

    <c:import url="/jsp/include/show-message.jsp"/>
    <h1>Subscription</h1>
    <form method="POST" action="" enctype="multipart/form-data">
        <div class="form-group">
            <label for="username">Username:<span class="required">*</span></label>
            <input type="text" id="username" name="username" required>
        </div>
        <div class="form-group">
            <label for="first_name">First name:<span class="required">*</span></label>
            <input type="text" id="first_name" name="first_name" required>
        </div>
        <div class="form-group">
            <label for="last_name">Last name:<span class="required">*</span></label>
            <input type="text" id="last_name" name="last_name" required>
        </div>
        <div class="form-group">
            <label for="email">Email:<span class="required">*</span></label>
            <input type="email" id="email" name="email" required>
        </div>
        <div class="form-group">
            <label for="password">Password:<span class="required">*</span></label>
            <div class="password-container">
                <input type="password" class="icon-rtl" id="password" name="password" required>
                <div class="icon-text">
                    In order to be accepted the password:<br>
                -  insert at least 8 characters<br>
                - insert one upper case letter<br>
                - not use special character
                </div>
            </div>
        </div>
        <div class="form-group">
            <label for="city">City:<span class="required">*</span></label>
            <input type="text" id="city" name="city" required>
        </div>
        <div class="form-group">
            <label for="cap">CAP:<span class="required">*</span></label>
            <input type="number" id="cap" name="cap" required>
        </div>
        <div class="form-group">
            <label for="phone_number">Phone number:</label>
            <input type="tel" id="phone_number" name="phone_number">
        </div>
        <div class="form-group">
            <label for="province">Prov:<span class="required">*</span></label>
            <select id="province" name="province" required>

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
        </div>
        <div class="form-group">
            <label for="photo">Photo:</label>
            <input type="file" id="photo" name="photo" accept="image/*">
        </div>
        <div class="form-group note">
            <p><span class="required">*</span> Required fields</p>
        </div>
        <div class="reset-container">
            <button type="reset">Reset form</button>
        </div>
        <div class="button-container">
            <a href="/"><button type="button">Back to homepage</button></a>
            <button type="submit">Subscribe Now</button>
        </div>
    </form>
</body>
</html>