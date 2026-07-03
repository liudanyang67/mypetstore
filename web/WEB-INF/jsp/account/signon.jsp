<%@ include file="../common/top.jsp"%>

<div id="Catalog">
    <form action="signOn" method="post">
        <p>Please enter your username and password.</p>
        <c:if test="${requestScope.signOnMsg != null}">
            <p> <font color="red">${requestScope.signOnMsg}</font> </p>
        </c:if>
        <p>
            Username:<input type="text" name="username"> <br />
            Password:<input type="password" name="password"><br />
            Captcha:<input type="text" name="captcha" id="captcha" maxlength="4" required><br />
            <img src="captcha" id="captchaImage" alt="Captcha" style="vertical-align: middle;">
            <a href="javascript:refreshCaptcha()">Refresh</a>
        </p>
        <input type="submit" value="Login">
    </form>
    Need a user name and password?
    <a href="registerForm">Register Now!</a>

</div>

<script>
    function refreshCaptcha() {
        document.getElementById('captchaImage').src = 'captcha?' + new Date().getTime();
    }
</script>

<%@ include file="../common/bottom.jsp"%>


