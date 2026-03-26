<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Responsive Dashboard</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/output.css">
</head>
<body class="bg-orange-90 font-sans">

<div class="flex h-screen">
    <%@ include file="sidebar.jsp" %>

    <button onclick="toggleSidebar()"
            class="md:hidden fixed top-4 left-4 z-50 bg-orange-800 text-white p-2 rounded-lg shadow-lg">
        <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none"
             viewBox="0 0 24 24" stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                  d="M4 6h16M4 12h16M4 18h16"/>
        </svg>
    </button>


    <main class="flex-1 p-6 w-full mt-12 md:mt-0">

        <div class="flex justify-between items-center mb-6">
            <h1 class="text-2xl font-bold text-orange-500">Dashboard</h1>
        </div>

        <div class="grid md:grid-cols-3 gap-6 mb-6">
            <div class="bg-white p-4 rounded-xl shadow">
                <p>Total Sales</p>
                <h2 class="text-xl font-bold">$${performance.totalRevenue}</h2>
            </div>
            <div class="bg-white p-4 rounded-xl shadow">
                <p>Total Orders</p>
                <h2 class="text-xl font-bold">${performance.totalOrder}</h2>
            </div>
            <div class="bg-white p-4 rounded-xl shadow">
                <p>Total Visitors</p>
                <h2 class="text-xl font-bold">${performance.totalVisitor}</h2>
            </div>
        </div>

        <div class="grid md:grid-cols-3 gap-6">
            <div class="md:col-span-2 bg-white p-6 rounded-xl shadow">
                <h3 class="mb-4 font-semibold">Performance</h3>

                <c:set var="maxRevenue" value="0"/>
                <c:forEach var="item" items="${monthlyRevenue}">
                    <c:if test="${item.revenue > maxRevenue}">
                        <c:set var="maxRevenue" value="${item.revenue}"/>
                    </c:if>
                </c:forEach>

                <div class="h-40 flex items-end gap-2">
                    <c:forEach var="item" items="${monthlyRevenue}">
                        <div class="flex flex-col items-center">
                            <div class="w-8 bg-orange-700 rounded-t"
                                 style="height: ${item.revenue / maxRevenue * 160}px"
                                 title="${item.month} - $${item.revenue}">
                            </div>
                            <span class="text-xs mt-1 text-gray-700">
                                    ${item.month.substring(0,3)}
                            </span>
                        </div>
                    </c:forEach>
                </div>

                <c:if test="${empty monthlyRevenue}">
                    <p class="text-gray-500">No data available</p>
                </c:if>
            </div>

            <div class="bg-white p-6 rounded-xl shadow flex flex-col items-center justify-center">
                <p class="mb-2">Monthly Target</p>
                <div class="w-24 h-24 rounded-full border-8 border-orange-400 flex items-center justify-center">
        <span class="font-bold">
            <fmt:formatNumber value="${(currentMonthRevenue / 5000) * 100}"
                              maxFractionDigits="2" />%
        </span>
                </div>
                <p class="mt-4 text-sm">
                    Revenue: $
                    <fmt:formatNumber value="${currentMonthRevenue}" maxFractionDigits="2"/>
                </p>
            </div>
        </div>
    </main>
</body>
</html>
