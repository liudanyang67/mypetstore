<%@ include file="../common/top.jsp"%>

<div id="Catalog">

    <c:if test="${not empty successMsg}">
        <div class="alert alert-success" id="successMessage" style="color: #28a745">
                ${successMsg}
        </div>
        <script>
            setTimeout(function() {
                window.location.href = 'mainForm';
            }, 3000); // 3秒后跳转
        </script>
    </c:if>

    <form action="myAccount" method="post">
        <h3>User Information</h3>

        <table>
            <tr>
                <td>User ID:</td>
                <td>${sessionScope.loginAccount.username}</td>
            </tr>
            <tr>
                <td>New password:</td>
                <td><input type="password" name="password" /></td>
            </tr>
            <tr>
                <td>Repeat password:</td>
                <td><input type="password" name="repeatedPassword" /></td>
            </tr>
        </table>

        <%@ include file="accountField.jsp"%>

        <input type="submit" name="editAccount" value="Save Account Information" />
    </form>

    <a href="listOrders">My Orders</a>
</div>

<%@ include file="../common/bottom.jsp"%>
