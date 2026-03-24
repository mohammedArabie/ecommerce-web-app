<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>SunGlaze – My Profile</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/output.css">
</head>
<body class="bg-gray-100 flex flex-col min-h-screen">

<%@ include file="../common/navbar.jsp" %>

<%-- Hero Banner --%>
<section class="bg-gradient-to-r from-orange-700 to-orange-900 text-white py-14 shadow-inner">
    <div class="max-w-5xl mx-auto px-6 flex items-center gap-6">
        <%-- Avatar circle with initials --%>
        <div class="w-20 h-20 rounded-full bg-white/20 border-2 border-white/40 flex items-center justify-center text-3xl font-bold tracking-wide select-none flex-shrink-0">
            ${fn:substring(sessionScope.user.firstName, 0, 1)}${fn:substring(sessionScope.user.lastName, 0, 1)}
        </div>
        <div>
            <h1 class="text-3xl md:text-4xl font-bold tracking-tight">
                ${sessionScope.user.firstName} ${sessionScope.user.lastName}
            </h1>
            <p class="text-orange-100 mt-1 text-base">${sessionScope.user.email}</p>
        </div>
    </div>
</section>

<main class="flex-1 max-w-5xl mx-auto px-6 py-12 w-full">
    <div class="grid grid-cols-1 md:grid-cols-3 gap-8">

        <%-- ── Account Details Card ─────────────────────────────── --%>
        <div class="md:col-span-2 bg-white rounded-2xl shadow-sm border border-gray-200 p-8">
            <h2 class="text-xl font-bold text-gray-800 mb-6">Account Details</h2>

            <dl class="divide-y divide-gray-100">

                <div class="py-4 flex flex-col sm:flex-row sm:items-center gap-1 sm:gap-0">
                    <dt class="sm:w-40 text-sm font-semibold text-gray-500 uppercase tracking-wider">First Name</dt>
                    <dd class="text-gray-900 font-medium">${sessionScope.user.firstName}</dd>
                </div>

                <div class="py-4 flex flex-col sm:flex-row sm:items-center gap-1 sm:gap-0">
                    <dt class="sm:w-40 text-sm font-semibold text-gray-500 uppercase tracking-wider">Last Name</dt>
                    <dd class="text-gray-900 font-medium">${sessionScope.user.lastName}</dd>
                </div>

                <div class="py-4 flex flex-col sm:flex-row sm:items-center gap-1 sm:gap-0">
                    <dt class="sm:w-40 text-sm font-semibold text-gray-500 uppercase tracking-wider">Email</dt>
                    <dd class="text-gray-900 font-medium">${sessionScope.user.email}</dd>
                </div>

                <c:if test="${not empty sessionScope.user.phone}">
                    <div class="py-4 flex flex-col sm:flex-row sm:items-center gap-1 sm:gap-0">
                        <dt class="sm:w-40 text-sm font-semibold text-gray-500 uppercase tracking-wider">Phone</dt>
                        <dd class="text-gray-900 font-medium">${sessionScope.user.phone}</dd>
                    </div>
                </c:if>

                <c:if test="${not empty sessionScope.user.address}">
                    <div class="py-4 flex flex-col sm:flex-row sm:items-center gap-1 sm:gap-0">
                        <dt class="sm:w-40 text-sm font-semibold text-gray-500 uppercase tracking-wider">Address</dt>
                        <dd class="text-gray-900 font-medium">${sessionScope.user.address}</dd>
                    </div>
                </c:if>

            </dl>
        </div>

        <%-- ── Quick Actions Sidebar ────────────────────────────── --%>
        <div class="flex flex-col gap-5">

            <%-- Order History Card --%>
            <a href="${pageContext.request.contextPath}/order-history"
               class="group bg-white rounded-2xl shadow-sm border border-gray-200 p-6 hover:shadow-md hover:border-orange-300 transition-all duration-200 flex items-start gap-4">

                <div class="w-12 h-12 rounded-xl bg-orange-50 border border-orange-100 flex items-center justify-center flex-shrink-0 group-hover:bg-orange-100 transition">
                    <svg class="w-6 h-6 text-orange-600" fill="none" viewBox="0 0 24 24" stroke="currentColor"
                         stroke-width="1.8">
                        <path stroke-linecap="round" stroke-linejoin="round"
                              d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"/>
                    </svg>
                </div>

                <div>
                    <p class="font-bold text-gray-800 group-hover:text-orange-700 transition-colors">Order History</p>
                    <p class="text-sm text-gray-500 mt-0.5">View and track your past purchases</p>
                </div>

                <svg class="w-5 h-5 text-gray-400 ml-auto self-center group-hover:text-orange-500 group-hover:translate-x-0.5 transition-all"
                     fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M9 5l7 7-7 7"/>
                </svg>
            </a>

            <%-- Continue Shopping Card --%>
            <a href="${pageContext.request.contextPath}/shop"
               class="group bg-white rounded-2xl shadow-sm border border-gray-200 p-6 hover:shadow-md hover:border-orange-300 transition-all duration-200 flex items-start gap-4">

                <div class="w-12 h-12 rounded-xl bg-orange-50 border border-orange-100 flex items-center justify-center flex-shrink-0 group-hover:bg-orange-100 transition">
                    <svg class="w-6 h-6 text-orange-600" fill="none" viewBox="0 0 24 24" stroke="currentColor"
                         stroke-width="1.8">
                        <path stroke-linecap="round" stroke-linejoin="round"
                              d="M16 11V7a4 4 0 00-8 0v4M5 9h14l1 12H4L5 9z"/>
                    </svg>
                </div>

                <div>
                    <p class="font-bold text-gray-800 group-hover:text-orange-700 transition-colors">Shop</p>
                    <p class="text-sm text-gray-500 mt-0.5">Browse the full collection</p>
                </div>

                <svg class="w-5 h-5 text-gray-400 ml-auto self-center group-hover:text-orange-500 group-hover:translate-x-0.5 transition-all"
                     fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M9 5l7 7-7 7"/>
                </svg>
            </a>

            <%-- Logout Card --%>
            <a href="${pageContext.request.contextPath}/logout"
               class="group bg-white rounded-2xl shadow-sm border border-gray-200 p-6 hover:shadow-md hover:border-red-200 transition-all duration-200 flex items-start gap-4">

                <div class="w-12 h-12 rounded-xl bg-red-50 border border-red-100 flex items-center justify-center flex-shrink-0 group-hover:bg-red-100 transition">
                    <svg class="w-6 h-6 text-red-500" fill="none" viewBox="0 0 24 24" stroke="currentColor"
                         stroke-width="1.8">
                        <path stroke-linecap="round" stroke-linejoin="round"
                              d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1"/>
                    </svg>
                </div>

                <div>
                    <p class="font-bold text-gray-800 group-hover:text-red-600 transition-colors">Sign Out</p>
                    <p class="text-sm text-gray-500 mt-0.5">Log out of your account</p>
                </div>

                <svg class="w-5 h-5 text-gray-400 ml-auto self-center group-hover:text-red-400 group-hover:translate-x-0.5 transition-all"
                     fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M9 5l7 7-7 7"/>
                </svg>
            </a>

        </div>
    </div>
</main>

<%@ include file="../common/footer.jsp" %>

</body>
</html>
