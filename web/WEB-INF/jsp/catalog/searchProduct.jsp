<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ include file="../common/top.jsp"%>

<div id="BackLink">
    <a href="mainForm">Return to Menu</a>
</div>

<div id="Catalog">
    <table>
        <tr>
            <th>&nbsp;</th>
            <th>Product ID</th>
            <th>Name</th>
        </tr>
        <c:forEach var="product" items="${productList}">
            <tr>
                <td>
                    <a href="${pageContext.request.contextPath}/productForm?productId=${product.productId}">
                            ${product.description}
                    </a>
                </td>
                <td><b>
                    <a href="${pageContext.request.contextPath}/productForm?productId=${product.productId}">
                        <font color="BLACK">${product.productId}</font>
                    </a>
                </b></td>
                <td>${product.name}</td>
            </tr>
        </c:forEach>
        <tr>
            <td></td>
        </tr>
    </table>
</div>

<%@ include file="../common/bottom.jsp"%>






