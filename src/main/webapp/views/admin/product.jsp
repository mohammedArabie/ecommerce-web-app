<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Products</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/output.css">
</head>
<body class="bg-white-100 min-h-screen flex">

<%@ include file="sidebar.jsp" %>

<div class="flex-1 p-6">

    <div class="flex justify-between items-center mb-6">
        <h1 class="text-3xl font-bold text-orange-800">Products Dashboard</h1>
        <a href="${pageContext.request.contextPath}/admin/add-product"
           class="flex items-center bg-orange-300 hover:bg-white-700 text-white px-4 py-2 rounded shadow">
            <i class="fa fa-plus mr-2"></i> Add Product
        </a>
    </div>

    <div class="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-6">
        <c:forEach var="product" items="${products}">
            <div class="bg-white rounded-lg shadow hover:shadow-lg transition duration-300 overflow-hidden">
                <div class="h-40 w-full bg-gray-200 flex items-center justify-center overflow-hidden">
                    <img src="${pageContext.request.contextPath}/images/products/${product.imageURL}" alt="${product.name}"
                         class="object-cover h-full w-full">
                </div>

                <div class="p-4">
                    <h2 class="text-lg font-semibold text-gray-800">${product.name}</h2>
                    <p class="text-gray-600 mt-1">$${product.price}</p>
                    <p class="text-gray-500 text-sm mt-2 truncate">${product.description}</p>
                    <c:choose>
                        <c:when test="${product.stockQuantity != null && product.stockQuantity > 0}">
                            <p class="text-green-700  hover:text-grey-500 transition duration-300">in stock(${product.stockQuantity})</p>
                        </c:when>
                        <c:otherwise>
                            <p class="text-red-700  hover:text-grey-500 transition duration-300">out of stock</p>
                        </c:otherwise>
                    </c:choose>
                    <p class="inline-flex items-center gap-1 text-xs bg-orange-100 text-orange-600 px-2 py-1 rounded-md">
                        <c:choose>
                            <c:when test="${not empty product.categoryName}">
                                ${product.categoryName}
                            </c:when>
                            <c:otherwise>
                                uncategorized
                            </c:otherwise>
                        </c:choose>
                    </p>
                    <div class="border-t border-gray-200 my-3"></div>

                    <div class="mt-4 flex justify-between">
                        <a href="${pageContext.request.contextPath}/admin/edit-product?id=${product.id}"
                           class="text-indigo-600 hover:text-indigo-900 font-semibold text-sm">
                            <i class="fa fa-edit"></i> Edit
                        </a>
                        <form action="${pageContext.request.contextPath}/admin/delete-product" method="post"
                              style="display:inline;">
                            <input type="hidden" name="id" value="${product.id}">
                            <button type="submit"
                                    class="text-red-600 hover:text-red-900 font-semibold text-sm bg-transparent border-none cursor-pointer">
                                <i class="fa fa-trash"></i> Delete
                            </button>
                        </form>
                    </div>
                </div>
            </div>
        </c:forEach>
    </div>

</div>
</body>
</html>