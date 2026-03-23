<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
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
            font-family: 'Inter', sans-serif;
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

        #toast svg {
            shrink: 0;
        }
    </style>
    <script>
        function showToast(message, type) {
            const toast = document.getElementById('toast');
            const icon = document.getElementById('toast-icon');
            const text = document.getElementById('toast-text');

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
                if (res.ok) showToast('Added to cart!', 'success');
                else showToast('Failed to add to cart.', 'error');
            }).catch(() => showToast('Failed to add to cart.', 'error'));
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
<div>
    <%@ include file="../common/navbar.jsp" %>
</div>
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

            <div class="md:w-1/2 mt-10 md:mt-0 flex justify-center">
                <img src="${pageContext.request.contextPath}/images/sunglasses.png"
                     alt="Sunglasses"
                     class="w-80 drop-shadow-2xl">
            </div>
        </div>
    </section>

    <section class="max-w-7xl mx-auto px-6 py-16">

        <h2 class="text-3xl font-bold text-center text-gray-800 mb-12">Featured Collection</h2>

        <div class="grid grid-cols-1 md:grid-cols-3 gap-8">
            <c:forEach items="${products}" var="product">
                <div class="bg-white shadow-lg rounded-xl p-6 text-center hover:shadow-xl transition flex flex-col h-full">

                    <div class="w-full mb-4 flex items-center justify-center overflow-hidden rounded-lg bg-gray-50"
                         style="height: 240px;">
                        <img src="${pageContext.request.contextPath}/images/products/${product.imageURL}"
                             alt="${product.name}"
                             class="w-full h-full mix-blend-multiply"
                             style="object-fit: contain;">
                    </div>

                    <h3 class="font-semibold text-lg">${product.name}</h3>

                    <div class="mt-auto">
                        <p class="text-orange-600 font-bold mt-2">$${product.price}</p>
                        <button onclick="addToCart(${product.id})"
                                class="mt-4 w-full bg-orange-600 text-white px-5 py-2 rounded-lg hover:bg-orange-700 transition">
                            Add to Cart
                        </button>
                    </div>

                </div>
            </c:forEach>
        </div>

        <div class="flex justify-center my-8">
            <button class="border-2 border-orange-700 text-orange-700 px-6 py-3 rounded-lg hover:bg-orange-700 hover:text-white transition">
                View All Products >
            </button>
        </div>

    </section>
</div>

<div class="">
    <%@ include file="../common/footer.jsp" %>
</div>

</body>
</html>