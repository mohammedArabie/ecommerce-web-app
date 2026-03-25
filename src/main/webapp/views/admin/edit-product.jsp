<%@ page isELIgnored="false" contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Edit Product</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/output.css">
</head>

<body class="bg-orange-95 font-sans">

<div class="flex min-h-screen">

    <!-- Sidebar -->
    <%@ include file="sidebar.jsp" %>

    <!-- Main -->
    <main class="flex-1 p-6">

        <!-- Header -->
        <div class="flex justify-between items-center mb-6">
            <h1 class="text-2xl font-bold text-orange-500">Edit Product</h1>
        </div>

        <!-- Edit Form -->
        <div class="bg-white p-6 rounded-xl shadow max-w-2xl">

            <form action="${pageContext.request.contextPath}/admin/edit-product"
                  method="post"
                  enctype="multipart/form-data"
                  class="grid grid-cols-1 md:grid-cols-2 gap-4">

                <!-- Hidden ID -->
                <input type="hidden" name="id" value="${product.id}">

                <!-- Name -->
                <input type="text"
                       name="name"
                       value="${product.name}"
                       placeholder="Product Name"
                       class="p-2 border rounded-lg"
                       required>

                <!-- Price -->
                <input type="number"
                       name="price"
                       value="${product.price}"
                       placeholder="Price"
                       class="p-2 border rounded-lg"
                       required>

                <!-- Description -->
                <textarea name="description"
                          placeholder="Description"
                          class="p-2 border rounded-lg md:col-span-2">${product.description}</textarea>

                <!-- Current Image -->
                <div class="md:col-span-2">
                    <p class="text-sm text-gray-600 mb-2">Current Image:</p>
                    <img src="${pageContext.request.contextPath}/images/products/${product.imageURL}"
                         class="w-32 h-32 object-cover rounded-lg border">
                </div>

                <!-- Upload New Image -->
                <div class="md:col-span-2">
                    <label class="block text-sm text-gray-600 mb-1">Change Image (optional)</label>
                    <input type="file" id="imageInput" name="imageFile"
                           class="p-2 border rounded-lg w-full">
                </div>

                <!-- Preview -->
                <img id="preview"
                     class="w-32 mt-2 hidden rounded-lg border md:col-span-2">

                <!-- Buttons -->
                <div class="md:col-span-2 flex gap-4">

                    <button type="submit"
                            class="bg-orange-800 text-white px-4 py-2 rounded-lg">
                        Update Product
                    </button>

                    <a href="${pageContext.request.contextPath}/admin/product"
                       class="bg-gray-400 text-white px-4 py-2 rounded-lg">
                        Cancel
                    </a>

                </div>

            </form>
        </div>

    </main>
</div>

<!-- Image Preview Script -->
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

</body>
</html>