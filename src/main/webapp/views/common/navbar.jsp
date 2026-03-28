<%@ page isELIgnored="false" contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/output.css">

<nav class="bg-gradient-to-r from-grey-700 to-grey-900 shadow-md">
    <div class="max-w-7xl mx-auto px-6">
        <div class="flex justify-between items-center h-16">

            <div class="flex items-center space-x-3">
                <div class="w-12 h-12">
                    <img src="${pageContext.request.contextPath}/images/icon2.png"
                         alt="SunGlaze Logo"
                         class="size-full object-contain">
                </div>
                <a href="home" class="text-orange text-2xl font-bold tracking-wide">
                    SunGlaze
                </a>
            </div>

            <div class="hidden md:flex items-center space-x-10 text-black font-medium">
                <a href="shop" class="hover:text-orange-200 transition duration-300">
                    Shop
                </a>

                <a href="about" class="hover:text-orange-200 transition duration-300">
                    About
                </a>
            </div>

            <div class="flex items-center space-x-6">

                <a href="cart" class="relative inline-flex text-black hover:text-orange-200 transition duration-300">
                    <svg xmlns="http://www.w3.org/2000/svg"
                         fill="none" viewBox="0 0 24 24"
                         stroke-width="1.5" stroke="currentColor"
                         class="size-6">
                        <path stroke-linecap="round" stroke-linejoin="round"
                              d="M15.75 10.5V6a3.75 3.75 0 1 0-7.5 0v4.5m11.356-1.993 1.263 12c.07.665-.45 1.243-1.119 1.243H4.25a1.125 1.125 0 0 1-1.12-1.243l1.264-12A1.125 1.125 0 0 1 5.513 7.5h12.974c.576 0 1.059.435 1.119 1.007ZM8.625 10.5a.375.375 0 1 1-.75 0 .375.375 0 0 1 .75 0Zm7.5 0a.375.375 0 1 1-.75 0 .375.375 0 0 1 .75 0Z"/>
                    </svg>

                    <span id="cart-badge"
                          class="absolute -top-2 -right-2 min-w-[18px] h-[18px] px-1
                 bg-orange-500 text-white text-[10px] font-bold
                 rounded-full flex items-center justify-center leading-none
                 ${empty sessionScope.cartCount or sessionScope.cartCount == 0 ? 'hidden' : ''}">
                        ${not empty sessionScope.cartCount ? sessionScope.cartCount : 0}
                    </span>
                </a>

                <button id="menu-button" class="md:hidden text-black focus:outline-none ml-2">
                    <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none" viewBox="0 0 24 24"
                         stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2"
                              d="M4 6h16M4 12h16M4 18h16"/>
                    </svg>
                </button>

                <c:choose>

                    <c:when test="${not empty sessionScope.user}">
                        <div class="items-center space-x-4 font-medium hidden md:flex">
                            <a href="profile"
                               class="hover:text-orange-600 transition duration-300 font-semibold">
                                Hello, ${sessionScope.user.firstName}
                            </a>

                            <a href="logout"
                               class="bg-orange text-white-800 px-4 py-1 rounded-lg hover:bg-gray-100 transition duration-300">
                                Logout
                            </a>
                        </div>
                    </c:when>

                    <c:otherwise>
                        <div class="hidden md:flex items-center space-x-4">
                            <a href="login"
                               class="text-black font-medium hover:text-orange-200 transition duration-300">
                                Sign In
                            </a>

                            <a href="signup"
                               class="bg-orange text-white-800 px-4 py-1 rounded-lg font-medium hover:bg-orange-100 transition duration-300">
                                Sign Up
                            </a>
                        </div>
                    </c:otherwise>

                </c:choose>


            </div>
        </div>


        <!-- Mobile menu -->
        <div id="mobile-menu" class="hidden bg-grey-800 md:hidden">
            <nav class="px-4 pt-2 pb-4 space-y-1">
                <a href="shop"
                   class="block px-3 py-2 rounded-md text-black hover:bg-orange-500 hover:text-white font-medium">Shop</a>
                <a href="about"
                   class="block px-3 py-2 rounded-md text-black hover:bg-orange-500 hover:text-white font-medium">About</a>

                <c:choose>
                    <c:when test="${not empty sessionScope.user}">

                        <a href="profile"
                           class="block px-3 py-2 rounded-md text-orange-600 font-semibold hover:bg-orange-50">
                            Hello, ${sessionScope.user.firstName}
                        </a>

                        <a href="logout"
                           class="block px-3 py-2 rounded-md bg-orange-500 text-black font-medium hover:bg-orange-600">
                            Logout
                        </a>
                    </c:when>
                    <c:otherwise>
                        <a href="login" class="block px-3 py-2 rounded-md text-black hover:bg-orange-500 font-medium">Sign
                            In</a>
                        <a href="signup"
                           class="block px-3 py-2 rounded-md bg-orange-500 text-black font-medium hover:bg-orange-600">Sign
                            Up</a>
                    </c:otherwise>
                </c:choose>
            </nav>
        </div>

    </div>
</nav>
<script>
    const mobileBtn = document.getElementById('menu-button');
    const mobileMenu = document.getElementById('mobile-menu');

    mobileBtn.addEventListener('click', () => {
        mobileMenu.classList.toggle('hidden');
    });

    function updateCartBadge(count) {
        const badge = document.getElementById('cart-badge');
        if (!badge) return;
        badge.textContent = count;
        badge.classList.toggle('hidden', count === 0);
    }
</script>