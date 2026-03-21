<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Responsive Dashboard</title>
</head>
<body class="bg-orange-90 font-sans">

<div class="flex h-screen">
    <%@ include file="../common/sidebar.jsp" %>

    <button onclick="toggleSidebar()"
            class="md:hidden fixed top-4 left-4 z-50 bg-orange-800 text-white p-2 rounded-lg shadow-lg">
        <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none"
             viewBox="0 0 24 24" stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                  d="M4 6h16M4 12h16M4 18h16"/>
        </svg>
    </button>


    <!-- Main Content -->
    <main class="flex-1 p-6 w-full mt-12 md:mt-0">

        <!-- Header -->
        <div class="flex justify-between items-center mb-6">
            <h1 class="text-2xl font-bold text-orange-500">Dashboard</h1>
            <input type="text" placeholder="Search..." class="px-4 py-2 border rounded-lg">
        </div>

        <!-- Stats -->
        <div class="grid md:grid-cols-3 gap-6 mb-6">
            <div class="bg-white p-4 rounded-xl shadow">
                <p>Total Sales</p>
                <h2 class="text-xl font-bold">$8,434</h2>
            </div>
            <div class="bg-white p-4 rounded-xl shadow">
                <p>Total Orders</p>
                <h2 class="text-xl font-bold">1,981</h2>
            </div>
            <div class="bg-white p-4 rounded-xl shadow">
                <p>Total Visitors</p>
                <h2 class="text-xl font-bold">35,984</h2>
            </div>
        </div>

        <!-- Chart + Target -->
        <div class="grid md:grid-cols-3 gap-6">

            <div class="md:col-span-2 bg-white p-6 rounded-xl shadow">
                <h3 class="mb-4 font-semibold">Performance</h3>
                <div class="h-40 flex items-end gap-2">
                    <div class="w-6 bg-orange-300 h-10"></div>
                    <div class="w-6 bg-orange-400 h-20"></div>
                    <div class="w-6 bg-orange-500 h-32"></div>
                    <div class="w-6 bg-orange-300 h-16"></div>
                    <div class="w-6 bg-orange-500 h-28"></div>
                </div>
            </div>

            <div class="bg-white p-6 rounded-xl shadow flex flex-col items-center justify-center">
                <p class="mb-2">Monthly Target</p>
                <div class="w-24 h-24 rounded-full border-8 border-orange-400 flex items-center justify-center">
                    <span class="font-bold">90%</span>
                </div>
                <p class="mt-4 text-sm">Revenue: $4,654</p>
            </div>

        </div>

    </main>
</div>

</body>
</html>
