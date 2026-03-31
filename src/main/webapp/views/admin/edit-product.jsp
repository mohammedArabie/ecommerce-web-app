<%@ page isELIgnored="false" contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Edit Product - Admin</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/output.css">
</head>

<body class="bg-gray-50 font-sans text-gray-900">

<div class="flex min-h-screen">

    <%@ include file="sidebar.jsp" %>

    <main class="flex-1 p-6 md:p-10">

        <div class="mb-8">
            <h1 class="text-3xl font-bold text-orange-800">Edit Product</h1>
            <p class="text-gray-500 mt-1">Update details, stock, and images for this item.</p>
        </div>

        <div class="bg-white p-6 md:p-8 rounded-2xl shadow-sm border border-gray-100 max-w-3xl">

            <form action="${pageContext.request.contextPath}/admin/edit-product"
                  method="post"
                  enctype="multipart/form-data"
                  class="grid grid-cols-1 md:grid-cols-2 gap-6">

                <input type="hidden" name="id" value="${product.id}">

                <div class="md:col-span-2">
                    <label class="block text-sm font-semibold text-gray-700 mb-1">Product Name</label>
                    <input type="text"
                           name="name"
                           value="${product.name}"
                           placeholder="e.g. Classic Gold Aviator"
                           class="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-orange-500 focus:border-orange-500 outline-none transition"
                           required>
                </div>

                <div>
                    <label class="block text-sm font-semibold text-gray-700 mb-1">Price ($)</label>
                    <input type="number"
                           name="price"
                           value="${product.price}"
                           placeholder="0.00"
                           step="0.01"
                           min="0"
                           class="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-orange-500 focus:border-orange-500 outline-none transition"
                           required>
                </div>

                <div>
                    <label class="block text-sm font-semibold text-gray-700 mb-1">Stock Quantity</label>
                    <input type="number"
                           name="stock"
                           value="${product.stockQuantity}"
                           placeholder="0"
                           min="0"
                           class="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-orange-500 focus:border-orange-500 outline-none transition"
                           required>
                </div>

                <div class="md:col-span-2">
                    <label class="block text-sm font-semibold text-gray-700 mb-1">Description</label>
                    <textarea name="description"
                              placeholder="Write a detailed description of the sunglasses..."
                              rows="4"
                              class="w-full p-3 border border-gray-300 rounded-lg focus:ring-2 focus:ring-orange-500 focus:border-orange-500 outline-none transition"
                              required>${product.description}</textarea>
                </div>

                <div class="md:col-span-2 bg-gray-50 p-4 rounded-xl border border-gray-200 flex items-center gap-6">
                    <div>
                        <p class="text-sm font-semibold text-gray-700 mb-2">Current Image</p>
                        <div class="w-24 h-24 bg-white rounded-lg border border-gray-200 flex items-center justify-center p-2 shadow-sm">
                            <img src="${pageContext.request.contextPath}/images/products/${product.imageURL}"
                                 alt="${product.name}"
                                 class="w-full h-full object-contain">
                        </div>
                    </div>

                    <div class="flex-1">
                        <label class="block text-sm font-semibold text-gray-700 mb-2">Upload New Image (Optional)</label>
                        <input type="file" id="imageInput" name="imageFile" accept="image/*"
                               class="w-full text-sm text-gray-500 file:mr-4 file:py-2.5 file:px-4 file:rounded-lg file:border-0 file:text-sm file:font-semibold file:bg-orange-100 file:text-orange-700 hover:file:bg-orange-200 cursor-pointer transition">
                        <p class="text-xs text-gray-400 mt-2">JPEG, PNG, or WEBP. Max size 5MB.</p>
                    </div>
                </div>

                <div class="md:col-span-2 hidden" id="previewContainer">
                    <p class="text-sm font-semibold text-gray-700 mb-2">New Image Preview:</p>
                    <div class="w-24 h-24 bg-white rounded-lg border border-orange-300 flex items-center justify-center p-2 shadow-sm">
                        <img id="preview" class="w-full h-full object-contain">
                    </div>
                </div>

                <div class="md:col-span-2 flex items-center gap-4 mt-4 pt-4 border-t border-gray-100">
                    <button type="submit"
                            class="bg-orange-600 hover:bg-orange-700 text-white px-8 py-3 rounded-xl font-bold shadow-md hover:shadow-lg transition-all transform hover:-translate-y-0.5">
                        Save Changes
                    </button>

                    <a href="${pageContext.request.contextPath}/admin/product"
                       class="bg-gray-200 hover:bg-gray-300 text-gray-800 px-8 py-3 rounded-xl font-bold transition-all">
                        Cancel
                    </a>
                </div>

            </form>
        </div>

    </main>
</div>

<script>
    document.getElementById("imageInput").addEventListener("change", function (e) {
        const file = e.target.files[0];
        const preview = document.getElementById("preview");
        const previewContainer = document.getElementById("previewContainer");

        if (file) {
            preview.src = URL.createObjectURL(file);
            previewContainer.classList.remove("hidden");
        } else {
            preview.src = "";
            previewContainer.classList.add("hidden");
        }
    });
</script>

</body>
</html>