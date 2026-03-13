<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>SunGlaze</title>
</head>
 <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/output.css">
<body class="bg-gray-50">
 <%@ include file="../common/navbar.jsp" %>

<section class="bg-gradient-to-r from-orange-700 to-orange-900 text-white">

    <div class="max-w-7xl mx-auto px-6 py-20 flex flex-col md:flex-row items-center">

        <!-- Left Text -->
        <div class="md:w-1/2 space-y-6">

            <h1 class="text-4xl md:text-5xl font-bold leading-tight">
                Discover Your Perfect Sunglasses
            </h1>

            <p class="text-lg text-orange-100">
                Premium quality sunglasses designed for confidence and style.
            </p>

            <div class="space-x-4">
                <a href="shop.jsp"
                   class="bg-white text-orange-800 px-6 py-3 rounded-lg font-semibold hover:bg-gray-100 transition">
                    Shop Now
                </a>

                <a href="about.jsp"
                   class="border border-white px-6 py-3 rounded-lg hover:bg-white hover:text-orange-800 transition">
                    Learn More
                </a>
            </div>

        </div>

        <!-- right image -->
        <div class="md:w-1/2 mt-10 md:mt-0 flex justify-center">
            <img src="images/sunglasses.png"
                 alt="Sunglasses"
                 class="w-80 drop-shadow-2xl">
        </div>

    </div>
</section>

<section class="max-w-7xl mx-auto px-6 py-16">

    <h2 class="text-3xl font-bold text-center text-gray-800 mb-12">
        Featured Collection
    </h2>

    <div class="grid grid-cols-1 md:grid-cols-3 gap-8">

        <!-- Product -->
        <div class="bg-white shadow-lg rounded-xl p-6 text-center hover:shadow-xl transition">
            <img src="images/product1.png" class="w-48 mx-auto mb-4">
            <h3 class="font-semibold text-lg">Classic Black</h3>
            <p class="text-orange-600 font-bold mt-2">$89</p>
            <button class="mt-4 bg-orange-600 text-white px-5 py-2 rounded-lg hover:bg-orange-700 transition">
                Add to Cart
            </button>
        </div>

        <!-- Product -->
        <div class="bg-white shadow-lg rounded-xl p-6 text-center hover:shadow-xl transition">
            <img src="images/product2.png" class="w-48 mx-auto mb-4">
            <h3 class="font-semibold text-lg">Ocean Blue</h3>
            <p class="text-orange-600 font-bold mt-2">$99</p>
            <button class="mt-4 bg-orange-600 text-white px-5 py-2 rounded-lg hover:bg-orange-700 transition">
                Add to Cart
            </button>
        </div>

        <!-- Product -->
        <div class="bg-white shadow-lg rounded-xl p-6 text-center hover:shadow-xl transition">
            <img src="images/product3.png" class="w-48 mx-auto mb-4">
            <h3 class="font-semibold text-lg">Golden Frame</h3>
            <p class="text-orange-600 font-bold mt-2">$119</p>
            <button class="mt-4 bg-orange-600 text-white px-5 py-2 rounded-lg hover:bg-orange-700 transition">
                Add to Cart
            </button>
        </div>

      <div class="flex justify-center my-8">

        <button class="border-2 border-orange-700 text-orange-700 px-6 py-3 rounded-lg hover:bg-orange-700 hover:text-white transition">
          View All Products >
        </button>
      </div>

    </div>
</section>
 <%@ include file="../common/footer.jsp" %>



</body>
</html>