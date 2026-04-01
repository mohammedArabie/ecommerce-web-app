<%@ page isELIgnored="false" contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Manage Roles - Admin</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/output.css">
</head>

<body class="bg-gray-50 font-sans text-gray-900">

<div class="flex min-h-screen">

    <%@ include file="sidebar.jsp" %>

    <main class="flex-1 p-6 md:p-10">

        <div class="mb-8">
            <h1 class="text-3xl font-bold text-orange-800">Manage Admins & Roles</h1>
            <p class="text-gray-500 mt-1">Promote customers to Admin or demote them back to Customer.</p>
        </div>

        <c:if test="${param.success == 'true'}">
            <div class="bg-green-100 border-l-4 border-green-500 text-green-700 p-4 mb-6 rounded shadow-sm">
                <p class="font-bold">Success</p>
                <p>User role updated successfully.</p>
            </div>
        </c:if>
        <c:if test="${param.error == 'true'}">
            <div class="bg-red-100 border-l-4 border-red-500 text-red-700 p-4 mb-6 rounded shadow-sm">
                <p class="font-bold">Error</p>
                <p>Failed to update user role. Please try again.</p>
            </div>
        </c:if>

        <div class="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
            <div class="overflow-x-auto">
                <table class="w-full text-left border-collapse">
                    <thead>
                    <tr class="bg-orange-900 text-white">
                        <th class="p-4 font-semibold text-sm">ID</th>
                        <th class="p-4 font-semibold text-sm">Name</th>
                        <th class="p-4 font-semibold text-sm">Email</th>
                        <th class="p-4 font-semibold text-sm text-center">Current Role</th>
                        <th class="p-4 font-semibold text-sm text-center">Action</th>
                    </tr>
                    </thead>
                    <tbody class="divide-y divide-gray-200">
                    <c:forEach var="user" items="${users}">
                        <tr class="hover:bg-gray-50 transition duration-150">
                            <td class="p-4 text-sm text-gray-600">${user.id}</td>
                            <td class="p-4 text-sm font-medium text-gray-900">${user.firstName} ${user.lastName}</td>
                            <td class="p-4 text-sm text-gray-600">${user.email}</td>

                            <form action="${pageContext.request.contextPath}/admin/manage-roles" method="post">
                                <input type="hidden" name="userId" value="${user.id}">

                                <td class="p-4 text-center">
                                    <select name="role" class="p-2 border border-gray-300 rounded-lg bg-white focus:ring-2 focus:ring-orange-500 outline-none text-sm cursor-pointer shadow-sm">
                                        <option value="CUSTOMER" ${user.role == 'CUSTOMER' ? 'selected' : ''}>Customer</option>
                                        <option value="ADMIN" ${user.role == 'ADMIN' ? 'selected' : ''}>Admin</option>
                                    </select>
                                </td>

                                <td class="p-4 text-center">
                                    <button type="submit"
                                            class="bg-orange-600 hover:bg-orange-700 text-white px-4 py-2 rounded-lg text-sm font-medium transition shadow-sm">
                                        Update Role
                                    </button>
                                </td>
                            </form>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>

    </main>
</div>
</body>
</html>