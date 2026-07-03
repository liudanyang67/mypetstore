<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ include file="../common/top.jsp"%>

<div id="BackLink">
    <a href="${pageContext.request.contextPath}/mainForm">Return to Main Menu</a>
</div>

<div id="Catalog">
    <h2>Order Confirmed</h2>

    <p>Thank you, <strong>${order.billToFirstName} ${order.billToLastName}</strong>, for your order.</p>

    <p>Your Order ID is: <strong>${order.orderId}</strong></p>

    <p>Total Amount: <strong><fmt:formatNumber value="${order.totalPrice}" pattern="$#,##0.00" /></strong></p>

    <p>Your order will be shipped to:</p>
    <p>
        ${order.shipToFirstName} ${order.shipToLastName}<br>
        ${order.shipAddress1}<br>
        <c:if test="${order.shipAddress2 != null && order.shipAddress2 != ''}">
            ${order.shipAddress2}<br>
        </c:if>
        ${order.shipCity}, ${order.shipState} ${order.shipZip}<br>
        ${order.shipCountry}
    </p>

    <p>Thank you for shopping with us!</p>

    <a href="${pageContext.request.contextPath}/mainForm">Continue Shopping</a>
</div>

<%@ include file="../common/bottom.jsp"%>

