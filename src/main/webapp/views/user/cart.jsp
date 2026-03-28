<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>SunGlaze – Shopping Cart</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/output.css">
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet">
    <style>
        body {
            font-family: 'Inter', sans-serif;
        }

        @keyframes fadeUp {
            from {
                opacity: 0;
                transform: translateY(12px);
            }
            to {
                opacity: 1;
                transform: translateY(0);
            }
        }

        .fade-up {
            animation: fadeUp .45s ease forwards;
        }

        .qty-box {
            display: inline-flex;
            align-items: center;
            border: 1px solid #e5e7eb;
            border-radius: 8px;
            overflow: hidden;
        }

        .qty-btn {
            width: 34px;
            height: 34px;
            display: flex;
            align-items: center;
            justify-content: center;
            font-weight: 600;
            color: #444;
            background: white;
            border: none;
            cursor: pointer;
            transition: background .15s;
        }

        .qty-btn:hover {
            background: #f3f4f6;
        }

        .qty-num {
            min-width: 32px;
            text-align: center;
            font-weight: 500;
        }

        .btn-checkout {
            display: block;
            width: 100%;
            text-align: center;
            background: #8B2500;
            color: white;
            font-weight: 600;
            padding: .75rem 0;
            border-radius: .5rem;
            border: none;
            cursor: pointer;
            transition: all .2s;
            text-decoration: none;
        }

        .btn-checkout:hover {
            background: #7A2C00;
            transform: translateY(-1px);
            box-shadow: 0 8px 18px rgba(139, 37, 0, .25);
        }

        .btn-clear {
            width: 100%;
            padding: .75rem 0;
            border: 2px solid #8B2500;
            color: #8B2500;
            border-radius: .5rem;
            background: white;
            font-weight: 600;
            cursor: pointer;
            transition: all .2s;
        }

        .btn-clear:hover {
            background: #8B2500;
            color: white;
        }

        .brand-price {
            color: #8B2500;
        }

        /* Toast */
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
</head>
<body class="bg-gray-50 min-h-screen text-gray-800 flex flex-col">

<%@ include file="../common/navbar.jsp" %>

<!-- Toast -->
<div id="toast">
    <span id="toast-icon"></span>
    <span id="toast-text"></span>
</div>

<main class="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-10 flex-1">

    <!-- Page heading -->
    <div class="mb-8 fade-up">
        <h1 class="text-3xl sm:text-4xl font-bold text-gray-900">Shopping Cart</h1>
        <p class="text-gray-500 text-sm mt-1">
            <c:choose>
                <c:when test="${itemCount == 1}">1 item in cart</c:when>
                <c:when test="${itemCount > 1}">${itemCount} items in cart</c:when>
                <c:otherwise>Your cart is empty</c:otherwise>
            </c:choose>
        </p>
    </div>

    <!-- Empty state -->
    <c:if test="${empty cartItems}">
        <div class="flex flex-col items-center justify-center py-24 text-center fade-up">
            <svg class="w-16 h-16 text-gray-300 mb-4" fill="none" stroke="currentColor" stroke-width="1.5"
                 viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" d="M16 11V7a4 4 0 00-8 0v4M5 9h14l1 12H4L5 9z"/>
            </svg>
            <h2 class="text-xl font-semibold text-gray-900 mb-2">Your cart is empty</h2>
            <p class="text-gray-500 mb-6 max-w-sm">Looks like you haven't added anything yet.</p>
            <a href="${pageContext.request.contextPath}/shop" class="btn-checkout"
               style="width:auto; padding:.625rem 1.5rem;">
                Browse Products
            </a>
        </div>
    </c:if>

    <!-- Cart content -->
    <c:if test="${not empty cartItems}">
        <div class="flex flex-col lg:flex-row gap-8 items-start">

            <!-- Items list -->
            <div class="flex-1 w-full space-y-4">
                <c:forEach var="item" items="${cartItems}" varStatus="loop">
                    <%
                        try {
                    %>
                    <div class="bg-white rounded-xl border border-gray-200 p-5 flex flex-col sm:flex-row gap-5 hover:shadow-md transition fade-up"
                         style="animation-delay: ${loop.index * 0.07}s">

                        <!-- Product image -->
                        <div class="w-24 h-24 bg-gray-100 rounded-lg overflow-hidden shrink-0">
                            <img src="${pageContext.request.contextPath}/images/products/${item.imageUrl}"
                                 alt="${item.name}"
                                 class="w-full h-full object-cover"
                                 onerror="this.src='https://placehold.co/96x96/8B2500/white?text=IMG'">
                        </div>

                        <!-- Product details -->
                        <div class="flex-1 flex flex-col justify-between">

                            <div class="flex justify-between gap-4">
                                <div>
                                    <h3 class="font-semibold text-gray-900">${item.name}</h3>
                                    <p class="text-gray-500 text-sm">${item.category}</p>
                                </div>
                                <div class="text-right shrink-0">
                                    <p class="font-bold brand-price text-lg">
                                        $<fmt:formatNumber value="${item.lineTotal}" pattern="#,##0.00"/>
                                    </p>
                                    <p class="text-gray-400 text-xs">
                                        $<fmt:formatNumber value="${item.price}" pattern="#,##0.00"/> each
                                    </p>
                                </div>
                            </div>

                            <!-- Quantity + remove -->
                            <div class="flex items-center justify-between mt-4">

                                <div class="qty-box">
                                    <form method="post"
                                          action="${pageContext.request.contextPath}/cart/update"
                                          onsubmit="return submitQty(event, this)">
                                        <input type="hidden" name="action" value="decrease">
                                        <input type="hidden" name="productId" value="${item.productId}">
                                        <button type="submit" class="qty-btn">&minus;</button>
                                    </form>
                                    <span class="qty-num">${item.quantity}</span>
                                    <form method="post"
                                          action="${pageContext.request.contextPath}/cart/update"
                                          onsubmit="return submitQty(event, this)">
                                        <input type="hidden" name="action" value="increase">
                                        <input type="hidden" name="productId" value="${item.productId}">
                                        <button type="submit" class="qty-btn">&#43;</button>
                                    </form>
                                </div>

                                <form method="post" action="${pageContext.request.contextPath}/cart/remove">
                                    <input type="hidden" name="productId" value="${item.productId}">
                                    <button type="submit" class="text-red-500 hover:text-red-700 transition">
                                        <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2"
                                             viewBox="0 0 24 24">
                                            <path stroke-linecap="round" stroke-linejoin="round"
                                                  d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"/>
                                        </svg>
                                    </button>
                                </form>
                            </div>
                        </div>
                    </div>
                    <%
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    %>
                </c:forEach>
            </div>

            <!-- Order summary -->
            <div class="w-full lg:w-80 shrink-0 fade-up" style="animation-delay: 0.1s;">
                <div class="bg-white rounded-xl border border-gray-200 p-6 shadow-sm sticky top-8">

                    <h2 class="text-lg font-bold mb-6">Order Summary</h2>

                    <div class="space-y-3 text-sm">
                        <div class="flex justify-between">
                            <span class="text-gray-600">Subtotal</span>
                            <span class="font-medium">$<fmt:formatNumber value="${subtotal}" pattern="#,##0.00"/></span>
                        </div>
                        <div class="flex justify-between">
                            <span class="text-gray-600">Shipping</span>
                            <span>
                                <c:choose>
                                    <c:when test="${shipping == 0}">Free</c:when>
                                    <c:otherwise>
                                        $<fmt:formatNumber value="${shipping}" pattern="#,##0.00"/>
                                    </c:otherwise>
                                </c:choose>
                            </span>
                        </div>
                        <div class="flex justify-between">
                            <span class="text-gray-600">Tax</span>
                            <span>$<fmt:formatNumber value="${tax}" pattern="#,##0.00"/></span>
                        </div>
                    </div>

                    <div class="border-t mt-6 pt-6 flex justify-between font-bold text-gray-900">
                        <span>Total</span>
                        <span class="brand-price text-xl">
                            $<fmt:formatNumber value="${total}" pattern="#,##0.00"/>
                        </span>
                    </div>

                    <div class="mt-8 space-y-3">
                        <a href="${pageContext.request.contextPath}/checkout" class="btn-checkout">
                            Proceed to Checkout
                        </a>
                        <form method="post" action="${pageContext.request.contextPath}/cart/clear">
                            <button type="submit" class="btn-clear">Clear Cart</button>
                        </form>
                    </div>

                    <div class="mt-6 text-center">
                        <a href="${pageContext.request.contextPath}/shop"
                           class="text-sm text-gray-600 hover:underline transition"
                           style="transition: color .2s;"
                           onmouseover="this.style.color='#8B2500'" onmouseout="this.style.color=''">
                            &larr; Continue Shopping
                        </a>
                    </div>

                </div>
            </div>

        </div>
    </c:if>

</main>
<%@ include file="../common/footer.jsp" %>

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
        window._toastTimer = setTimeout(() => toast.classList.remove('show'), 3000);
    }

    function submitQty(e, form) {
        e.preventDefault();
        const url = form.getAttribute('action');
        const data = new URLSearchParams(new FormData(form)).toString();

        fetch(url, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
                'X-Requested-With': 'XMLHttpRequest'
            },
            body: data
        }).then(res => {
            if (res.ok) {
                res.json().then(data => {
                    updateCartBadge(data.count);
                    location.reload();
                });
            } else if (res.status === 409) {
                res.text().then(msg => showToast(msg, 'error'));
            } else {
                showToast('Something went wrong.', 'error');
            }
        }).catch(() => showToast('Something went wrong.', 'error'));

        return false;
    }

    <c:if test="${not empty errorMessage}">
    window.addEventListener('DOMContentLoaded', function () {
        showToast('${errorMessage}', 'error');
    });
    </c:if>
</script>

</body>
</html>