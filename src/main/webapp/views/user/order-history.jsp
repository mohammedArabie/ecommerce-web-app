<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>SunGlaze - Order History</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/output.css">
</head>
<body class="bg-gray-100 flex flex-col min-h-screen">

<%@ include file="../common/navbar.jsp" %>
<main class="flex-1">
    <section class="bg-gradient-to-r from-orange-700 to-orange-900 text-white py-12 shadow-inner">
        <div class="max-w-5xl mx-auto px-6">
            <h1 class="text-3xl md:text-4xl font-bold tracking-tight">Your Order History</h1>
            <p class="text-orange-100 mt-2 text-lg">View and track your past purchases.</p>
        </div>
    </section>

    <section class="max-w-5xl mx-auto px-6 py-20 flex-grow w-full">

        <c:choose>
            <%-- Empty State --%>
            <c:when test="${empty orders}">
                <div class="bg-white shadow-sm rounded-2xl border border-gray-200 p-16 text-center">
                    <svg class="mx-auto h-16 w-16 text-gray-400 mb-6" fill="none" viewBox="0 0 24 24"
                         stroke="currentColor" aria-hidden="true">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5"
                              d="M16 11V7a4 4 0 00-8 0v4M5 9h14l1 12H4L5 9z"/>
                    </svg>
                    <h2 class="text-2xl font-bold text-gray-900 mb-2">You haven't placed any orders yet.</h2>
                    <p class="text-gray-500 mb-8 text-lg">Find your perfect pair of sunglasses today!</p>
                    <a href="${pageContext.request.contextPath}/views/user/shop.jsp"
                       class="bg-orange-600 text-white px-8 py-3.5 rounded-xl font-semibold hover:bg-orange-700 transition duration-200 inline-block shadow-sm">
                        Start Shopping
                    </a>
                </div>
            </c:when>

            <%-- Orders List --%>
            <c:otherwise>
                <div class="space-y-12"> <%-- Increased space between different orders --%>
                    <c:forEach items="${orders}" var="order">

                        <div class="bg-white shadow-sm hover:shadow-md transition-shadow duration-300 rounded-2xl overflow-hidden border border-gray-200">

                                <%-- Order Header --%>
                            <div class="bg-gray-50 px-6 py-5 border-b border-gray-200 flex flex-col md:flex-row justify-between items-start md:items-center gap-6">

                                    <%-- FIX 1: Strict flex-row with gap-12 to force them side-by-side beautifully --%>
                                <div class="flex flex-row flex-wrap items-center gap-8 md:gap-16 w-full md:w-auto">
                                    <div>
                                        <p class="text-gray-500 font-medium uppercase tracking-wider text-xs mb-1">Order
                                            Placed</p>
                                        <p class="text-gray-900 font-bold text-base whitespace-nowrap">
                                            <fmt:formatDate value="${order.createdAtAsDate}" pattern="MMM dd, yyyy"/>
                                        </p>
                                    </div>
                                    <div>
                                        <p class="text-gray-500 font-medium uppercase tracking-wider text-xs mb-1">Total
                                            Amount</p>
                                        <p class="text-gray-900 font-bold text-base whitespace-nowrap">
                                            $${order.totalAmount}</p>
                                    </div>
                                    <div>
                                        <p class="text-gray-500 font-medium uppercase tracking-wider text-xs mb-1">Order
                                            Number</p>
                                        <p class="text-gray-900 font-bold text-base whitespace-nowrap">#${order.id}</p>
                                    </div>
                                </div>

                                    <%-- Status Badge --%>
                                <div>
                                    <c:choose>
                                        <c:when test="${order.status == 'PENDING'}">
                                            <span class="bg-yellow-50 text-yellow-700 border border-yellow-200 px-4 py-1.5 rounded-full text-xs font-bold tracking-widest uppercase shadow-sm">PENDING</span>
                                        </c:when>
                                        <c:when test="${order.status == 'SHIPPED'}">
                                            <span class="bg-blue-50 text-blue-700 border border-blue-200 px-4 py-1.5 rounded-full text-xs font-bold tracking-widest uppercase shadow-sm">SHIPPED</span>
                                        </c:when>
                                        <c:when test="${order.status == 'DELIVERED'}">
                                            <span class="bg-green-50 text-green-700 border border-green-200 px-4 py-1.5 rounded-full text-xs font-bold tracking-widest uppercase shadow-sm">DELIVERED</span>
                                        </c:when>
                                        <c:when test="${order.status == 'CANCELLED'}">
                                            <span class="bg-red-50 text-red-700 border border-red-200 px-4 py-1.5 rounded-full text-xs font-bold tracking-widest uppercase shadow-sm">CANCELLED</span>
                                        </c:when>
                                    </c:choose>
                                </div>
                            </div>

                                <%-- Order Items --%>
                            <div class="p-0">
                                <ul class="divide-y divide-gray-100">
                                    <c:forEach items="${order.orderItems}" var="item">

                                        <%-- FIX 2a: gap-8 pushes the text container safely away from the image --%>
                                        <li class="flex flex-col sm:flex-row items-start sm:items-center p-6 sm:p-8 gap-6 sm:gap-8">

                                            <div class="w-24 h-24 flex-shrink-0 bg-white rounded-xl border border-gray-200 shadow-sm overflow-hidden relative">
                                                <img src="${pageContext.request.contextPath}/images/products/${item.product.imageURL}"
                                                     alt="${item.product.name}"
                                                     class="absolute inset-0 w-full h-full object-cover">
                                            </div>

                                            <div class="flex-1 ml-2">
                                                    <%-- FIX 2b: mb-2 pushes the name safely away from the Qty --%>
                                                <h3 class="text-xl font-bold text-gray-900 hover:text-orange-600 transition-colors cursor-pointer mb-2">
                                                        ${item.product.name}
                                                </h3>
                                                <p class="text-gray-500 text-sm font-medium">Qty: ${item.quantity}</p>
                                            </div>

                                            <div class="mt-4 sm:mt-0 sm:text-right">
                                                <p class="text-orange-700 font-extrabold text-2xl">
                                                    $${item.priceAtPurchase}</p>
                                            </div>

                                        </li>
                                    </c:forEach>
                                </ul>
                            </div>

                        </div>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>

    </section>
</main>

<%@ include file="../common/footer.jsp" %>

</body>
</html>