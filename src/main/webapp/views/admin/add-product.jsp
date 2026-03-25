<%@ page isELIgnored="false" contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Products</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/output.css">
</head>

<body class="bg-orange-95 font-sans">

<div class="flex min-h-screen">

    <%@ include file="sidebar.jsp" %>

    <main class="flex-1 p-6">

        <div class="flex justify-between items-center mb-6">
            <h1 class="text-2xl font-bold text-orange-500">Products</h1>
        </div>

        <div class="bg-white p-6 rounded-xl shadow mb-6">
            <h2 class="text-lg font-semibold mb-4">Add Product</h2>

            <form action="${pageContext.request.contextPath}/admin/add-product" method="post"
                  enctype="multipart/form-data" class="grid grid-cols-1 md:grid-cols-2 gap-4">

                <input type="text" name="name" placeholder="Product Name"
                       class="p-2 border rounded-lg" required>

                <input type="number" name="price" placeholder="Price"
                       class="p-2 border rounded-lg" required>

                <textarea name="description" placeholder="Description"
                          class="p-2 border rounded-lg md:col-span-2"></textarea>

                <input type="number" name="stockQuantity" placeholder="Quantity"
                       class="p-2 border rounded-lg" required>

                <select name="categoryName" class="p-2 border rounded-lg" required>
                    <option value="">-- Select Category --</option>
                    <c:forEach var="cat" items="${categories}">
                        <option value="${cat.name}">${cat.name}</option>
                    </c:forEach>
                </select>

                <input type="file" id="imageInput" name="imageFile">
                <img id="preview" class="w-20 mt-2 hidden">

                <button type="submit"
                        class="bg-orange-800 text-white px-4 py-2 rounded-lg md:col-span-2">
                    Add Product
                </button>

            </form>
        </div>
    </main>

</div>

</body>
</html>
<script>
    document.getElementById("imageInput").addEventListener("change", function (e) {
        const file = e.target.files[0];
        const preview = document.getElementById("preview");

        if (file) {
            preview.src = URL.createObjectURL(file);
            preview.classList.remove("hidden");
        }
    });
</script>