<%@ include file="../common/top.jsp"%>

<div id="Catalog">
    <h3>User Information</h3>

    <form id="regForm" action="${pageContext.request.contextPath}/registerForm" method="post">
        <table>
            <tr>
                <td>User ID:</td>
                <td>
                    <input type="text" name="username" id="username" required>
                    <span id="userMsg" style="color:red;display:none;">用户名已存在</span>
                </td>
            </tr>
            <tr>
                <td>New password:</td>
                <td><input type="password" name="password"  id="password" disabled required></td>
            </tr>
            <tr>
                <td>Repeat password:</td>
                <td><input type="password" name="repeatedPassword" id="repeatedPassword" disabled required></td>
            </tr>
            <tr>
                <td>Email：<span style="color:red;">*</span></td>
                <td><input type="email" name="email" required placeholder="example@domain.com"/></td>
            </tr>

            <tr>
                <td>Captcha：<span style="color:red;">*</span></td>
                <td>
                    <input type="text" name="captcha" id="registerCaptcha" maxlength="4" required>
                    <img src="captcha" id="registerCaptchaImage" alt="Captcha" style="vertical-align: middle;">
                    <a href="javascript:refreshRegisterCaptcha()">Refresh</a>
                </td>
            </tr>

            <%@ include file="accountField.jsp"%>

            <tr>
                <td colspan="2">
                    <input type="submit" value="Save Account Information" disabled>
                </td>
            </tr>
        </table>


    </form>
</div>
<script>
    function refreshRegisterCaptcha() {
        document.getElementById('registerCaptchaImage').src = 'captcha?' + new Date().getTime();
    }

    window.onload = function() {
        refreshRegisterCaptcha();
    };
</script>

<script src="${pageContext.request.contextPath}/js/checkAccountAjax.js"></script>
<%@ include file="../common/bottom.jsp"%>
