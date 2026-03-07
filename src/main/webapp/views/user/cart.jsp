<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<c:set var="ctx" value="${pageContext.request.contextPath}"/>

<!DOCTYPE html>
<html lang="en">

<head>
    <jsp:include page="../common/head.jsp"/>
    <title>Shopping Cart</title>

    <script src="https://cdn.tailwindcss.com"></script>

    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>

    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap"
          rel="stylesheet">

    <script>
        tailwind.config = {
            theme: {
                extend: {
                    colors: {
                        brand: {
                            DEFAULT: '#8B2500',
                            hover: '#7A2C00'
                        },
                        surface: '#F9FAFB'
                    },
                    fontFamily: {
                        sans: ['Inter', 'sans-serif']
                    }
                }
            }
        }
    </script>

    <style>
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
            border: 1px solid #E5E7EB;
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
            transition: background .15s;
        }

        .qty-btn:hover {
            background: #F3F4F6;
        }

        .qty-num {
            min-width: 32px;
            text-align: center;
            font-weight: 500;
        }

        .btn-checkout {
            background: #8B2500;
            color: white;
            font-weight: 600;
            transition: all .2s;
        }

        .btn-checkout:hover {
            background: #7A2C00;
            transform: translateY(-1px);
            box-shadow: 0 8px 18px rgba(139, 37, 0, .25);
        }
    </style>

</head>

<body class="min-h-screen bg-surface text-gray-800 font-sans">

<jsp:include page="../common/navbar.jsp"/>

<main class="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-10 lg:py-14">

    <div class="mb-8 fade-up">
        <h1 class="text-3xl sm:text-4xl font-bold text-gray-900">
            Shopping Cart
        </h1>

        <p class="text-gray-500 text-sm mt-1">
            <c:choose>
                <c:when test="${itemCount == 1}">
                    1 item in cart
                </c:when>
                <c:when test="${itemCount > 1}">
                    ${itemCount} items in cart
                </c:when>
                <c:otherwise>
                    Your cart is empty
                </c:otherwise>
            </c:choose>
        </p>
    </div>

    <c:if test="${empty cartItems}">
        <div class="flex flex-col items-center justify-center py-24 text-center fade-up">
            <svg class="w-16 h-16 text-gray-300 mb-4" fill="none" stroke="currentColor"
                 stroke-width="1.5" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round"
                      d="M16 11V7a4 4 0 00-8 0v4M5 9h14l1 12H4L5 9z"/>
            </svg>

            <h2 class="text-xl font-semibold text-gray-900 mb-2">
                Your cart is empty
            </h2>

            <p class="text-gray-500 mb-6 max-w-sm">
                Looks like you haven't added anything yet.
            </p>

            <a href="${ctx}/shop" class="btn-checkout px-6 py-2.5 rounded-lg">
                Browse Products
            </a>
        </div>
    </c:if>

    <c:if test="${not empty cartItems}">
        <div class="flex flex-col lg:flex-row gap-8 items-start">

            <div class="flex-1 w-full space-y-4">
                <c:forEach var="item" items="${cartItems}" varStatus="st">
                    <div class="bg-white rounded-xl border border-gray-200 p-5 flex flex-col sm:flex-row gap-5 hover:shadow-md transition fade-up">

                        <div class="w-24 h-24 bg-gray-100 rounded-lg overflow-hidden">
                            <img src="${ctx}${item.imageUrl}" alt="${item.name}"
                                 class="w-full h-full object-cover"
                                 onerror="this.src='https://placehold.co/96x96/f3f4f6/9ca3af?text=IMG'">
                        </div>

                        <div class="flex-1 flex flex-col justify-between">
                            <div class="flex justify-between gap-4">
                                <div>
                                    <h3 class="font-semibold text-gray-900">
                                            ${item.name}
                                    </h3>
                                    <p class="text-gray-500 text-sm">
                                            ${item.category}
                                    </p>
                                </div>

                                <div class="text-right">
                                    <p class="font-bold text-brand text-lg">
                                        $<fmt:formatNumber value="${item.price * item.quantity}" pattern="#,##0.00"/>
                                    </p>
                                    <p class="text-gray-400 text-xs">
                                        $<fmt:formatNumber value="${item.price}" pattern="#,##0.00"/> each
                                    </p>
                                </div>
                            </div>

                            <div class="flex items-center justify-between mt-4">
                                <div class="qty-box">
                                    <form method="post" action="${ctx}/cart/update">
                                        <input type="hidden" name="action" value="decrease">
                                        <input type="hidden" name="productId" value="${item.productId}">
                                        <button class="qty-btn">&minus;</button>
                                    </form>

                                    <span class="qty-num">
                                            ${item.quantity}
                                    </span>

                                    <form method="post" action="${ctx}/cart/update">
                                        <input type="hidden" name="action" value="increase">
                                        <input type="hidden" name="productId" value="${item.productId}">
                                        <button class="qty-btn">&#43;</button>
                                    </form>
                                </div>

                                <form method="post" action="${ctx}/cart/remove">
                                    <input type="hidden" name="productId" value="${item.productId}">
                                    <button class="text-red-500 hover:text-red-700">
                                        <svg class="w-5 h-5" fill="none" stroke="currentColor"
                                             stroke-width="2" viewBox="0 0 24 24">
                                            <path stroke-linecap="round" stroke-linejoin="round"
                                                  d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6"/>
                                        </svg>
                                    </button>
                                </form>
                            </div>
                        </div>

                    </div>
                </c:forEach>
            </div>

            <div class="w-full lg:w-80 shrink-0">
                <div class="bg-white rounded-xl border border-gray-200 p-6 shadow-sm sticky top-8">

                    <h2 class="text-lg font-bold mb-6">
                        Order Summary
                    </h2>

                    <div class="space-y-3 text-sm">
                        <div class="flex justify-between">
                            <span>Subtotal</span>
                            <span class="font-medium">
                                    $<fmt:formatNumber value="${subtotal}" pattern="#,##0.00"/>
                                </span>
                        </div>

                        <div class="flex justify-between">
                            <span>Shipping</span>
                            <span>
                                    <c:choose>
                                        <c:when test="${shipping == 'Free' || shipping == 0}">
                                            Free
                                        </c:when>
                                        <c:otherwise>
                                            $<fmt:formatNumber value="${shipping}" pattern="#,##0.00"/>
                                        </c:otherwise>
                                    </c:choose>
                                </span>
                        </div>

                        <div class="flex justify-between">
                            <span>Tax</span>
                            <span>
                                    $<fmt:formatNumber value="${tax}" pattern="#,##0.00"/>
                                </span>
                        </div>
                    </div>

                    <div class="border-t mt-6 pt-6 flex justify-between font-bold">
                        <span>Total</span>
                        <span class="text-brand text-xl">
                                $<fmt:formatNumber value="${total}" pattern="#,##0.00"/>
                            </span>
                    </div>

                    <div class="mt-8 space-y-3">
                        <a href="${ctx}/checkout" class="btn-checkout block w-full text-center py-3 rounded-lg">
                            Proceed to Checkout
                        </a>

                        <form method="post" action="${ctx}/cart/clear">
                            <button class="w-full border border-brand text-brand py-3 rounded-lg hover:bg-brand hover:text-white transition">
                                Clear Cart
                            </button>
                        </form>
                    </div>

                    <div class="mt-6 text-center">
                        <a href="${ctx}/shop" class="text-sm text-gray-700 hover:text-brand">
                            &larr; Continue Shopping
                        </a>
                    </div>

                </div>
            </div>

        </div>
    </c:if>

</main>

<jsp:include page="../common/footer.jsp"/>

</body>

</html>
