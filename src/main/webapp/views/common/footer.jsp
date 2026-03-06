<%@ page isELIgnored="false" contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>SunGlaze</title>
</head>
 <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/output.css">
<body class="flex flex-col min-h-screen bg-gray-100">



    <footer class="bg-orange-700 text-white py-5">
        <div class="max-w-7xl mx-auto px-6">

            <div class="flex flex-col md:flex-row items-center text-sm">

                <!-- LEFT -->
              <div class="flex flex-col w-full md:w-1/3 space-y-2">
                 <div class="flex items-center space-x-3">
                                <div class="w-9 h-9 rounded-full bg-gradient-to-tr from-orange-700 to-orange-900"></div>
                                <a href="navbar.jsp" class="text-white
                                 text-2xl font-bold tracking-wide">
                                    SunGlaze
                                </a>
                            </div>
                <div class="w-full md:w-1/3 text-left">
                    premium sunglasses for the modern lifestyle
                </div>
                </div>


                <!-- CENTER -->
                <div class="w-full md:w-1/3 flex justify-center space-x-8 my-3 md:my-0">
                    <a href="#" class="hover:text-gray-200 transition">Privacy</a>
                    <a href="#" class="hover:text-gray-200 transition">Terms</a>
                    <a href="#" class="hover:text-gray-200 transition">Cookies</a>
                </div>

                <!-- RIGHT -->
                <div class="w-full md:w-1/3 text-right">
                    support@sunglaze.com
                </div>

            </div>

        </div>
    </footer>

</body>
</html>