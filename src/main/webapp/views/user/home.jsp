<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>SunGlaze</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/output.css">
    <style>
        #toast {
            position: fixed;
            bottom: 1.5rem;
            right: 1.5rem;
            z-index: 9999;
            display: flex;
            align-items: center;
            gap: .75rem;
            padding: .85rem 1.25rem;
            border-radius: .75rem;
            font-size: .9rem;
            font-weight: 500;
            box-shadow: 0 8px 24px rgba(0, 0, 0, .12);
            transform: translateY(6px);
            opacity: 0;
            transition: opacity .3s ease, transform .3s ease;
            pointer-events: none;
            max-width: 320px;
        }

        #toast.show {
            opacity: 1;
            transform: translateY(0);
        }

        #toast.success {
            background: #fff;
            border-left: 4px solid #8B2500;
            color: #1f2937;
        }

        #toast.error {
            background: #fff;
            border-left: 4px solid #dc2626;
            color: #1f2937;
        }
    </style>
    <script>
        function showToast(message, type) {
            const toast = document.getElementById('toast');
            const icon  = document.getElementById('toast-icon');
            const text  = document.getElementById('toast-text');

            toast.className = 'show ' + type;
            text.textContent = message;

            icon.innerHTML = type === 'success'
                ? '<svg width="20" height="20" fill="none" stroke="#8B2500" stroke-width="2" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" d="M5 13l4 4L19 7"/></svg>'
                : '<svg width="20" height="20" fill="none" stroke="#dc2626" stroke-width="2" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" d="M6 18L18 6M6 6l12 12"/></svg>';

            clearTimeout(window._toastTimer);
            window._toastTimer = setTimeout(() => {
                toast.classList.remove('show');
            }, 3000);
        }

        function addToCart(productId) {
            fetch('${pageContext.request.contextPath}/cart/add', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                    'X-Requested-With': 'XMLHttpRequest'
                },
                body: 'productId=' + productId
            }).then(res => {
                if (res.ok) {
                    res.json().then(data => {
                        showToast('Added to cart!', 'success');
                        updateCartBadge(data.count);
                    });
                } else if (res.status === 409) {
                    res.text().then(msg => showToast(msg, 'error'));
                } else {
                    showToast('Failed to add to cart.', 'error');
                }
            });
        }

        window.addEventListener('DOMContentLoaded', () => {
            const params = new URLSearchParams(window.location.search);
            if (params.get('orderSuccess') === 'true') {
                showToast('Order placed successfully!', 'success');
                history.replaceState(null, '', window.location.pathname);
            }
        });
    </script>
</head>
<body class="bg-gray-50 flex flex-col min-h-screen">

<%@ include file="../common/navbar.jsp" %>

<div id="toast">
    <span id="toast-icon"></span>
    <span id="toast-text"></span>
</div>

<div class="flex-1">
    <section class="bg-gradient-to-r from-orange-700 to-orange-900 text-white">
        <div class="max-w-7xl mx-auto px-6 py-20 flex flex-col md:flex-row items-center">

            <div class="md:w-1/2 space-y-6">
                <h1 class="text-4xl md:text-5xl font-bold leading-tight">
                    Discover Your Perfect Sunglasses
                </h1>
                <p class="text-lg text-orange-100">
                    Premium quality sunglasses designed for confidence and style.
                </p>
                <div class="space-x-4">
                    <a href="shop"
                       class="bg-white text-orange-800 px-6 py-3 rounded-lg font-semibold
                              hover:bg-gray-100 transition">
                        Shop Now
                    </a>
                    <a href="about"
                       class="border border-white px-6 py-3 rounded-lg
                              hover:bg-white hover:text-orange-800 transition">
                        Learn More
                    </a>
                </div>
            </div>

            <div class="md:w-1/2 mt-10 md:mt-0 flex justify-center">
                <img src="${pageContext.request.contextPath}/images/sunglasses.png"
                     alt="Sunglasses"
                     class="w-80 drop-shadow-2xl">
            </div>
        </div>
    </section>

    <section class="max-w-7xl mx-auto px-6 py-16">

        <h2 class="text-3xl font-bold text-center text-gray-800 mb-12">Featured Collection</h2>

        <div class="grid grid-cols-1 md:grid-cols-3 gap-5">
            <c:forEach items="${products}" var="product">

                <div class="bg-white rounded-2xl border border-gray-200 shadow-sm
                            hover:shadow-md hover:border-orange-200
                            transition-all duration-200 flex flex-col overflow-hidden group">

                    <div class="w-full bg-gray-50 overflow-hidden flex items-center
                                justify-center" style="height:200px;">
                        <img src="${pageContext.request.contextPath}/images/products/${product.imageURL}"
                             alt="${product.name}"
                             class="w-full h-full object-contain mix-blend-multiply p-4
                                    group-hover:scale-105 transition-transform duration-300">
                    </div>

                    <div class="flex flex-col flex-1 p-4">
                        <h3 class="text-sm font-semibold text-gray-800 leading-snug mb-1 truncate">
                                ${product.name}
                        </h3>
                        <p class="text-xs text-gray-400 leading-relaxed mb-3"
                           style="display:-webkit-box;-webkit-line-clamp:2;
                                  -webkit-box-orient:vertical;overflow:hidden;">
                                ${product.description}
                        </p>
                        <div class="mt-auto flex items-center justify-between gap-3">
                            <span class="text-base font-bold text-orange-600">
                                $<fmt:formatNumber value="${product.price}" pattern="#,##0.00"/>
                            </span>
                            <button onclick="addToCart(${product.id})"
                                    class="flex items-center gap-1.5 bg-orange-600 hover:bg-orange-700
                                           text-white text-xs font-semibold px-4 py-2 rounded-lg
                                           transition-colors duration-150 flex-shrink-0">
                                <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor"
                                     stroke-width="2" stroke-linecap="round" stroke-linejoin="round"
                                     viewBox="0 0 24 24">
                                    <path d="M6 2L3 6v14a2 2 0 002 2h14a2 2 0 002-2V6l-3-4z"/>
                                    <line x1="3" y1="6" x2="21" y2="6"/>
                                    <path d="M16 10a4 4 0 01-8 0"/>
                                </svg>
                                Add to Cart
                            </button>
                        </div>
                    </div>
                </div>

            </c:forEach>
        </div>

        <a href="shop" class="flex justify-center my-8">
            <button class="border-2 border-orange-700 text-orange-700 px-6 py-3 rounded-lg
                           hover:bg-orange-700 hover:text-white transition">
                View All Products &gt;
            </button>
        </a>

    </section>
</div>

<%@ include file="../common/footer.jsp" %>

</body>
</html>
