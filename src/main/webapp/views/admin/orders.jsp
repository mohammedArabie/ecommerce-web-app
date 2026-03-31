<%@ page isELIgnored="false" contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Orders</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/output.css">
</head>
<body class="bg-orange-90 font-sans">

<div class="flex min-h-screen">
    <%@ include file="sidebar.jsp" %>
    <!-- Mobile menu button -->
    <button onclick="toggleSidebar()"
            class="md:hidden fixed top-4 left-4 z-50 bg-orange-800 text-white p-2 rounded-lg shadow-lg">
        <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none"
             viewBox="0 0 24 24" stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                  d="M4 6h16M4 12h16M4 18h16"/>
        </svg>
    </button>

    <main class="flex-1 p-6 w-full mt-12 md:mt-0 overflow-x-auto">

        <!-- Header -->
        <div class="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4 mb-6">
            <h1 class="text-3xl font-bold text-orange-800">Orders Dashboard</h1>

            <!-- Search -->
            <form method="get" action="${pageContext.request.contextPath}/admin/orders"
                  class="flex items-center gap-2 w-full sm:w-auto">
                <input type="email"
                       name="email"
                       value="${searchEmail}"
                       placeholder="Search by customer email..."
                       class="px-4 py-2 border border-orange-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-orange-400 w-full sm:w-72">
                <button type="submit"
                        class="bg-orange-800 hover:bg-orange-700 text-white px-4 py-2 rounded-lg whitespace-nowrap">
                    Search
                </button>
                <c:if test="${not empty searchEmail}">
                    <a href="${pageContext.request.contextPath}/admin/orders"
                       class="bg-gray-400 hover:bg-gray-500 text-white px-4 py-2 rounded-lg whitespace-nowrap">
                        Clear
                    </a>
                </c:if>
            </form>
        </div>

        <!-- Flash error -->
        <c:if test="${not empty sessionScope.flashError}">
            <div class="mb-4 p-3 bg-red-100 text-red-700 rounded-lg border border-red-300">
                    ${sessionScope.flashError}
            </div>
            <c:remove var="flashError" scope="session"/>
        </c:if>

        <!-- Result summary -->
        <c:if test="${not empty searchEmail}">
            <p class="mb-4 text-sm text-gray-500">
                Showing results for <span class="font-semibold text-orange-700">${searchEmail}</span>
                — ${fn:length(orders)} order(s) found.
            </p>
        </c:if>

        <!-- Table -->
        <c:choose>
            <c:when test="${empty orders}">
                <div class="bg-white rounded-xl shadow p-12 text-center text-gray-400">
                    <p class="text-xl">No orders found.</p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="bg-white rounded-xl shadow overflow-hidden">
                    <table class="min-w-full text-sm text-left">
                        <thead class="bg-orange-800 text-white">
                        <tr>
                            <th class="px-5 py-3 font-semibold">#</th>
                            <th class="px-5 py-3 font-semibold">Customer</th>
                            <th class="px-5 py-3 font-semibold">Items</th>
                            <th class="px-5 py-3 font-semibold">Total</th>
                            <th class="px-5 py-3 font-semibold">Date</th>
                            <th class="px-5 py-3 font-semibold">Status</th>
                            <th class="px-5 py-3 font-semibold">Action</th>
                        </tr>
                        </thead>
                        <tbody class="divide-y divide-gray-100">
                        <c:forEach var="order" items="${orders}" varStatus="loop">
                            <tr class="hover:bg-orange-50 transition duration-150">

                                <!-- Order ID -->
                                <td class="px-5 py-4 font-mono text-gray-500">#${order.id}</td>

                                <!-- Customer email -->
                                <td class="px-5 py-4 text-gray-700">
                                    <c:choose>
                                        <c:when test="${not empty order.user}">
                                            ${order.user.email}
                                        </c:when>
                                        <c:otherwise>
                                            <span class="text-gray-400 italic">—</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>

                                <!-- Items summary -->
                                <td class="px-5 py-4">
                                    <button onclick="toggleItems('items-${order.id}')"
                                            class="text-orange-700 hover:text-orange-900 font-medium underline underline-offset-2">
                                            ${fn:length(order.orderItems)} item(s)
                                    </button>
                                </td>

                                <!-- Total -->
                                <td class="px-5 py-4 font-semibold text-gray-800">
                                    $<fmt:formatNumber value="${order.totalAmount}" pattern="#,##0.00"/>
                                </td>

                                <!-- Date -->
                                <td class="px-5 py-4 text-gray-500">
                                    <fmt:formatDate value="${order.createdAtAsDate}"
                                                    pattern="MMM dd, yyyy"/>
                                </td>

                                <!-- Status badge -->
                                <td class="px-5 py-4">
                                        <span class="px-2 py-1 rounded-full text-xs font-semibold
                                            ${order.status == 'PENDING'   ? 'bg-yellow-100 text-yellow-700' : ''}
                                            ${order.status == 'SHIPPED'   ? 'bg-indigo-100 text-indigo-700': ''}
                                            ${order.status == 'DELIVERED' ? 'bg-green-100 text-green-700'  : ''}
                                            ${order.status == 'CANCELLED' ? 'bg-red-100 text-red-700'      : ''}">
                                                ${order.status}
                                        </span>
                                </td>

                                <!-- Status update form -->
                                <td class="px-5 py-4">
                                    <form action="${pageContext.request.contextPath}/admin/orders"
                                          method="post"
                                          class="flex items-center gap-2">
                                        <input type="hidden" name="orderId" value="${order.id}">
                                        <input type="hidden" name="searchEmail" value="${searchEmail}">

                                        <select name="status"
                                                class="text-sm border border-gray-300 rounded-lg px-2 py-1
                                                           focus:outline-none focus:ring-2 focus:ring-orange-400">
                                            <c:forEach var="s" items="${statuses}">
                                                <option value="${s}"
                                                    ${order.status == s ? 'selected' : ''}>
                                                        ${s}
                                                </option>
                                            </c:forEach>
                                        </select>

                                        <button type="submit"
                                                class="bg-orange-700 hover:bg-orange-600 text-white
                                                           text-xs px-3 py-1.5 rounded-lg whitespace-nowrap">
                                            Update
                                        </button>
                                    </form>
                                </td>
                            </tr>

                            <!-- Expandable items row -->
                            <tr id="items-${order.id}" class="hidden bg-orange-50">
                                <td colspan="7" class="px-8 py-4">
                                    <p class="text-xs font-semibold text-gray-500 uppercase mb-2">Order Items</p>
                                    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3">
                                        <c:forEach var="item" items="${order.orderItems}">
                                            <div class="flex items-center gap-3 bg-white rounded-lg p-3 shadow-sm border border-orange-100">
                                                <img src="${pageContext.request.contextPath}/images/products/${item.product.imageURL}"
                                                     alt="${item.product.name}"
                                                     class="w-12 h-12 object-cover rounded-md border">
                                                <div>
                                                    <p class="font-medium text-gray-800">${item.product.name}</p>
                                                    <p class="text-xs text-gray-500">
                                                        Qty: ${item.quantity} &times;
                                                        $<fmt:formatNumber value="${item.priceAtPurchase}"
                                                                           pattern="#,##0.00"/>
                                                    </p>
                                                </div>
                                            </div>
                                        </c:forEach>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>

    </main>
</div>

<script>
    function toggleItems(id) {
        const row = document.getElementById(id);
        row.classList.toggle('hidden');
    }
</script>

</body>
</html>