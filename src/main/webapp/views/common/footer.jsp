<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>SunGlaze Footer</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/output.css">
    <style>
        .footer-link {
            transition: color 0.2s ease;
        }
    </style>
</head>
<body class="bg-gray-100 min-h-screen flex flex-col">

<footer class="bg-orange-900 text-white">
    <div class="max-w-7xl mx-auto px-6 py-8 md:py-10">

        <div class="flex flex-col lg:flex-row gap-8 lg:gap-12 mb-6">

            <div class="lg:w-1/4 flex flex-col items-center lg:items-start text-center lg:text-left">
                <div class="flex items-center space-x-3">
                    <div class="w-9 h-9 rounded-full bg-gradient-to-tr from-orange-700 to-orange-900"></div>
                    <a href="navbar.jsp" class="text-white text-2xl font-bold tracking-wide">
                        SunGlaze
                    </a>
                </div>
                <div class="text-left mt-2">
                    <p class="text-sm text-orange-100">premium sunglasses for the modern lifestyle</p>
                </div>
            </div>

            <div class="flex-1 grid grid-cols-1 sm:grid-cols-3 gap-8 text-center sm:text-left">

                <div>
                    <h3 class="text-lg font-semibold mb-3 tracking-wide">SHOP</h3>
                    <ul class="space-y-2 text-sm text-orange-100">
                        <li><a href="#" class="hover:text-white transition footer-link">All Sunglasses</a></li>
                        <li><a href="#" class="hover:text-white transition footer-link">New Arrivals</a></li>
                        <li><a href="#" class="hover:text-white transition footer-link">Best Sellers</a></li>
                        <li><a href="#" class="hover:text-white transition footer-link">Sale</a></li>
                    </ul>
                </div>

                <div>
                    <h3 class="text-lg font-semibold mb-3 tracking-wide">SUPPORT</h3>
                    <ul class="space-y-2 text-sm text-orange-100">
                        <li><a href="#" class="hover:text-white transition footer-link">Contact Us</a></li>
                        <li><a href="#" class="hover:text-white transition footer-link">Shipping Info</a></li>
                        <li><a href="#" class="hover:text-white transition footer-link">Returns</a></li>
                        <li><a href="#" class="hover:text-white transition footer-link">FAQ</a></li>
                    </ul>
                </div>
                <div>
                    <h3 class="text-lg font-semibold mb-3 tracking-wide">CONTACT</h3>
                    <ul class="space-y-2 text-sm text-orange-100">
                        <li class="flex items-center justify-center sm:justify-start gap-2">
                            <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4 text-orange-200" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 5a2 2 0 012-2h3.28a1 1 0 01.948.684l1.498 4.493a1 1 0 01-.502 1.21l-2.257 1.13a11.042 11.042 0 005.516 5.516l1.13-2.257a1 1 0 011.21-.502l4.493 1.498a1 1 0 01.684.949V19a2 2 0 01-2 2h-1C9.716 21 3 14.284 3 6V5z" /></svg>
                            <span>1-800-SUNGLAZE</span>
                        </li>
                        <li class="flex items-center justify-center sm:justify-start gap-2">
                            <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4 text-orange-200" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M3 8l7.89 5.26a2 2 0 002.22 0L21 8M5 19h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z" /></svg>
                            <a href="mailto:support@sunglaze.com" class="hover:text-white">support@sunglaze.com</a>
                        </li>
                        <li class="flex items-center justify-center sm:justify-start gap-2">
                            <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4 text-orange-200" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M17.657 16.657L13.414 20.9a1.998 1.998 0 01-2.827 0l-4.244-4.243a8 8 0 1111.314 0z" /><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 11a3 3 0 11-6 0 3 3 0 016 0z" /></svg>
                            <span>123 Fashion Ave, New York, NY 10001</span>
                        </li>
                    </ul>
                </div>
            </div>
        </div>

        <div class="border-t border-white/20 mb-6"></div>

        <div class="flex flex-col md:flex-row justify-between items-center text-xs text-orange-200/90 gap-3 pt-2">
            <span>© 2024 SunGlaze. All rights reserved.</span>
            <div class="flex gap-5">
                <a href="#" class="hover:text-white transition">Privacy</a>
                <a href="#" class="hover:text-white transition">Terms</a>
                <a href="#" class="hover:text-white transition">Cookies</a>
            </div>
        </div>
    </div>
</footer>
</body>
</html>