<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>User Management</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/output.css">
</head>

<body>

<div class="flex bg-white-100 min-h-screen">

    <jsp:include page="sidebar.jsp" />

    <div class="flex-1 p-8">
        <h1 class="text-3xl font-bold text-orange-800 mb-6">User Management</h1>
        <p class="text-gray-700 mb-4">
            Total Users <span class="font-semibold text-orange-500">(${totalUsers})</span>
        </p>

        <div class="overflow-x-auto bg-white rounded-lg shadow-md">
            <table class="min-w-full divide-y divide-gray-200">
                <thead class="bg-orange-100">
                <tr>
                    <th class="px-6 py-3 text-left text-xs font-medium text-gray-700 uppercase tracking-wider">
                        Full Name
                    </th>
                    <th class="px-6 py-3 text-left text-xs font-medium text-gray-700 uppercase tracking-wider">
                        Email
                    </th>
                    <th class="px-6 py-3 text-left text-xs font-medium text-gray-700 uppercase tracking-wider">
                        Registered On
                    </th>
                    <th class="px-6 py-3 text-left text-xs font-medium text-gray-700 uppercase tracking-wider">
                        Role
                    </th>
                </tr>
                </thead>
                <tbody class="bg-white divide-y divide-gray-200">
                <c:forEach var="user" items="${users}">
                    <tr class="hover:bg-gray-50 cursor-pointer"
                        onclick="window.location='user?userId=${user.id}'">
                        <td class="px-6 py-4 whitespace-nowrap text-gray-900 font-medium">
                                ${user.firstName} ${user.lastName}
                        </td>
                        <td class="px-6 py-4 whitespace-nowrap text-gray-700">
                                ${user.email}
                        </td>
                        <td class="px-6 py-4 whitespace-nowrap text-gray-700">
                                ${user.createdAt}
                        </td>
                        <td class="px-6 py-4 whitespace-nowrap text-gray-700">
                                ${user.role}
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</div>
</body>
</html>