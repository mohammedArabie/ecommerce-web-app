<%@ page isELIgnored="false" contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Categories Dashboard</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/output.css">

    <script>
        function toggleForm() {
            const form = document.getElementById("categoryForm");
            form.classList.toggle("hidden");

            document.getElementById("formTitle").innerText = "Add New Category";
            document.getElementById("submitBtn").innerText = "Save";
            document.getElementById("actionInput").value = "add";

            document.getElementById("categoryId").value = "";
            document.getElementById("name").value = "";
            document.getElementById("description").value = "";
        }

        function editCategory(id, name, description) {
            const form = document.getElementById("categoryForm");
            form.classList.remove("hidden");

            document.getElementById("formTitle").innerText = "Edit Category";
            document.getElementById("submitBtn").innerText = "Update";
            document.getElementById("actionInput").value = "update";

            document.getElementById("categoryId").value = id;
            document.getElementById("name").value = name;
            document.getElementById("description").value = description;
        }
    </script>
</head>

<body class="bg-white-100">

<div class="flex">

    <jsp:include page="sidebar.jsp"/>

    <div class="flex-1 p-8">

        <div class="flex justify-between items-center mb-6">
            <h1 class="text-2xl font-bold text-orange-800">Categories</h1>

            <button onclick="toggleForm()"
                    class="bg-orange-500 text-white px-4 py-2 rounded-lg hover:bg-orange-600">
                + Add Category
            </button>
        </div>

        <div id="categoryForm" class="hidden bg-grey-100 p-6 rounded-lg shadow-md mb-6">

            <h2 id="formTitle" class="text-lg font-semibold mb-4">Add New Category</h2>

            <form action="${pageContext.request.contextPath}/admin/categories" method="post">

                <input type="hidden" name="action" id="actionInput" value="add"/>
                <input type="hidden" name="id" id="categoryId"/>

                <div class="mb-4">
                    <label class="block text-gray-700">Name</label>
                    <input type="text" id="name" name="name" required
                           class="w-full border rounded px-3 py-2">
                </div>

                <div class="mb-4">
                    <label class="block text-gray-700">Description</label>
                    <textarea id="description" name="description"
                              class="w-full border rounded px-3 py-2"></textarea>
                </div>

                <div class="flex gap-3">
                    <button type="submit" id="submitBtn"
                            class="bg-green-800 text-white px-4 py-2 rounded hover:bg-green-500">
                        Save
                    </button>

                    <button type="button" onclick="toggleForm()"
                            class="bg-gray-700 text-white px-4 py-2 rounded hover:bg-gray-400">
                        Cancel
                    </button>
                </div>

            </form>
        </div>

        <div class="bg-orange-300 shadow-md rounded-lg overflow-hidden">

            <table class="min-w-full divide-y divide-orange-200">

                <thead class="bg-gray-50">
                <tr>
                    <th class="px-6 py-3 text-left">ID</th>
                    <th class="px-6 py-3 text-left">Name</th>
                    <th class="px-6 py-3 text-left">Description</th>
                    <th class="px-6 py-3 text-left">Actions</th>
                </tr>
                </thead>

                <tbody class="bg-white divide-y divide-gray-200">

                <c:if test="${empty categories}">
                    <tr>
                        <td colspan="4" class="text-center py-6 text-gray-500">
                            No categories found
                        </td>
                    </tr>
                </c:if>

                <c:forEach var="category" items="${categories}">
                    <tr class="hover:bg-gray-50">

                        <td class="px-6 py-4">${category.id}</td>

                        <td class="px-6 py-4 font-medium">
                                ${category.name}
                        </td>

                        <td class="px-6 py-4">
                                ${category.description}
                        </td>

                        <td class="px-6 py-4 flex gap-3">

                            <button onclick="editCategory('${category.id}', '${category.name}', '${category.description}')"
                                    class="text-blue-500 hover:underline">
                                Edit
                            </button>

                            <a href="${pageContext.request.contextPath}/admin/categories?action=delete&id=${category.id}"
                               class="text-red-500 hover:underline"
                               onclick="return confirm('Delete this category?');">
                                Delete
                            </a>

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