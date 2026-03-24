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

    <jsp:include page="sidebar.jsp"/>

    <div class="flex-1 p-8">

        <h1 class="text-3xl font-bold text-orange-800 mb-6">User Details</h1>

        <div class="grid grid-cols-1 md:grid-cols-2 gap-6 mb-8">

            <div class="bg-white shadow-md rounded-lg p-6">
                <h2 class="text-xl font-semibold text-gray-800 mb-4">Personal Information</h2>
                <hr class="my-6 border-gray-300"/>
                <div class="space-y-3 text-gray-700">
                    <p><span class="font-semibold">Full Name:</span> ${user.firstName} ${user.lastName}</p>
                    <p><span class="font-semibold">Email Address:</span> ${user.email}</p>
                    <p><span class="font-semibold">Phone Number:</span> ${user.phone}</p>
                    <p><span class="font-semibold">Address:</span> ${user.address}</p>
                </div>
            </div>

            <div class="bg-white shadow-md rounded-lg p-6">
                <h2 class="text-xl font-semibold text-gray-800 mb-4">Account Information</h2>
                <hr class="my-6 border-gray-300"/>
                <div class="space-y-3 text-gray-700">
                    <p><span class="font-semibold">Registration Date:</span> ${user.createdAt}</p>
                    <p><span class="font-semibold">Account Type:</span> <span
                            class="text-blue-600 font-semibold">${user.role}</span></p>

                </div>
            </div>

        </div>

        <h2 class="text-2xl font-bold text orange-800 mb-4">Orders</h2>
        <div class="overflow-x-auto bg-white shadow-md rounded-lg">
            <table class="min-w-full divide-y divide-gray-200">
                <thead class="bg-orange-100">
                <tr>
                    <th class="px-6 py-3 text-left text-xs font-medium text-gray-700 uppercase tracking-wider">Order
                        ID
                    </th>
                    <th class="px-6 py-3 text-left text-xs font-medium text-gray-700 uppercase tracking-wider">Date</th>
                    <th class="px-6 py-3 text-left text-xs font-medium text-gray-700 uppercase tracking-wider">Total
                    </th>
                    <th class="px-6 py-3 text-left text-xs font-medium text-gray-700 uppercase tracking-wider">Status
                    </th>
                </tr>
                </thead>
                <tbody class="bg-white divide-y divide-gray-200">
                <c:forEach var="order" items="${user.orders}">
                    <tr class="hover:bg-gray-50">
                        <td class="px-6 py-4">${order.id}</td>
                        <td class="px-6 py-4">${order.createdAt}</td>
                        <td class="px-6 py-4">${order.totalAmount}</td>
                        <td class="px-6 py-4">${order.status}</td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>

    </div>
</div>
</body>
</html>