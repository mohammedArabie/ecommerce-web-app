<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Responsive Dashboard</title>
</head>
<body class="bg-orange-90 font-sans">
<div class="flex h-screen">

    <button onclick="toggleSidebar()"
            class="md:hidden fixed top-4 left-4 z-50 bg-orange-800 text-white p-2 rounded-lg shadow-lg">
        <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none"
             viewBox="0 0 24 24" stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                  d="M4 6h16M4 12h16M4 18h16"/>
        </svg>
    </button>

    <!-- Sidebar -->
    <aside id="sidebar"
           class="fixed md:static transform -translate-x-full md:translate-x-0 transition-transform duration-300 w-64 bg-orange-900 text-white flex flex-col p-5 z-40 h-full">

        <h2 class="text-xl font-bold mb-10 mt-8 md:mt-0">Sunglaze</h2>

        <nav class="space-y-4">
            <a href="${pageContext.request.contextPath}/admin/home-dashboard"
               class="block px-4 py-2 hover:bg-orange-400 rounded-lg">Home</a>
            <a href="${pageContext.request.contextPath}/admin/product"
               class="block px-4 py-2 hover:bg-orange-400 rounded-lg">Products</a>
            <a href="${pageContext.request.contextPath}/admin/user"
               class="block px-4 py-2 hover:bg-orange-400 rounded-lg">Customers</a>
            <a href="${pageContext.request.contextPath}/admin/orders"
               class="block px-4 py-2 hover:bg-orange-400 rounded-lg">Orders</a>
            <a href="${pageContext.request.contextPath}/admin/categories"
               class="block px-4 py-2 hover:bg-orange-400 rounded-lg">Categories</a>
            <a href="${pageContext.request.contextPath}/logout"
               class="block px-4 py-2 hover:bg-orange-400 rounded-lg">Logout</a>
            <a href="${pageContext.request.contextPath}/admin/manage-roles"
               class="block px-4 py-2 hover:bg-orange-400 rounded-lg">Manage Roles</a>
        </nav>
    </aside>

    <!-- Overlay (mobile) -->
    <div id="overlay" onclick="toggleSidebar()"
         class="hidden fixed inset-0 bg-black bg-opacity-40 z-30 md:hidden"></div>
</div>
<script>
    function toggleSidebar() {
        const sidebar = document.getElementById('sidebar');
        const overlay = document.getElementById('overlay');

        sidebar.classList.toggle('-translate-x-full');
        overlay.classList.toggle('hidden');
    }
</script>

</body>
</html>
