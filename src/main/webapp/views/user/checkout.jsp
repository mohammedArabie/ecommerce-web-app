<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>SunGlaze – Checkout</title>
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

        .brand-price {
            color: #8B2500;
        }

        .btn-place-order {
            display: block;
            width: 100%;
            text-align: center;
            background: #8B2500;
            color: white;
            font-weight: 600;
            padding: .85rem 0;
            border-radius: .5rem;
            border: none;
            cursor: pointer;
            transition: all .2s;
            font-size: 1rem;
        }

        .btn-place-order:hover {
            background: #7A2C00;
            transform: translateY(-1px);
            box-shadow: 0 8px 18px rgba(139, 37, 0, .25);
        }

        .btn-place-order:disabled {
            opacity: .6;
            cursor: not-allowed;
            transform: none;
            box-shadow: none;
        }

        .step-badge {
            width: 28px;
            height: 28px;
            border-radius: 50%;
            background: #8B2500;
            color: white;
            display: inline-flex;
            align-items: center;
            justify-content: center;
            font-weight: 700;
            font-size: .8rem;
        }
    </style>
</head>
<body class="bg-gray-50 min-h-screen text-gray-800 flex flex-col">
<div>
    <%@ include file="../common/navbar.jsp" %>
</div>

<main class="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-10 flex-1">

    <!-- Heading -->
    <div class="mb-8 fade-up">
        <h1 class="text-3xl sm:text-4xl font-bold text-gray-900">Checkout</h1>
        <p class="text-gray-500 text-sm mt-1">Review your order and confirm</p>
    </div>

    <c:if test="${not empty errorMessage}">
        <div class="mb-6 bg-red-50 border border-red-200 text-red-700 px-5 py-4 rounded-xl fade-up">
                ${errorMessage}
        </div>
    </c:if>

    <div class="flex flex-col lg:flex-row gap-8 items-start">

        <!-- Left — Order items -->
        <div class="flex-1 w-full space-y-6 fade-up">

            <div class="flex items-center gap-3">
                <span class="step-badge">1</span>
                <h2 class="text-lg font-bold text-gray-900">Order Items</h2>
            </div>

            <div class="space-y-3">
                <c:forEach var="item" items="${cartItems}" varStatus="loop">
                    <%
                        try {
                    %>
                    <div class="bg-white rounded-xl border border-gray-200 p-4 flex gap-4 items-center hover:shadow-sm transition fade-up"
                         style="animation-delay: ${loop.index * 0.06}s">

                        <div class="w-16 h-16 bg-gray-100 rounded-lg overflow-hidden shrink-0">
                            <img src="${pageContext.request.contextPath}/images/products/${item.imageUrl}"
                                 alt="${item.name}"
                                 class="w-full h-full object-cover"
                                 onerror="this.src='https://placehold.co/64x64/8B2500/white?text=IMG'">
                        </div>

                        <div class="flex-1 min-w-0">
                            <p class="font-semibold text-gray-900 truncate">${item.name}</p>
                            <p class="text-gray-400 text-xs">${item.category}</p>
                        </div>

                        <div class="text-right shrink-0">
                            <p class="font-bold brand-price">
                                $<fmt:formatNumber value="${item.lineTotal}" pattern="#,##0.00"/>
                            </p>
                            <p class="text-gray-400 text-xs">
                                    ${item.quantity} &times;
                                $<fmt:formatNumber value="${item.price}" pattern="#,##0.00"/>
                            </p>
                        </div>
                    </div>
                    <%
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    %>
                </c:forEach>
            </div>

            <div class="pt-2">
                <a href="${pageContext.request.contextPath}/cart"
                   class="text-sm text-gray-500 hover:text-gray-800 transition">
                    &larr; Back to cart
                </a>
            </div>
        </div>

        <!-- Right — Summary + confirm -->
        <div class="w-full lg:w-80 shrink-0 fade-up" style="animation-delay: 0.1s;">
            <div class="bg-white rounded-xl border border-gray-200 p-6 shadow-sm sticky top-8">

                <div class="flex items-center gap-3 mb-6">
                    <span class="step-badge">2</span>
                    <h2 class="text-lg font-bold text-gray-900">Order Summary</h2>
                </div>

                <div class="space-y-3 text-sm">
                    <div class="flex justify-between">
                        <span class="text-gray-600">
                            Subtotal
                            <span class="text-gray-400">(${itemCount} item<c:if
                                    test="${itemCount != 1}">s</c:if>)</span>
                        </span>
                        <span class="font-medium">$<fmt:formatNumber value="${subtotal}" pattern="#,##0.00"/></span>
                    </div>
                    <div class="flex justify-between">
                        <span class="text-gray-600">Shipping</span>
                        <span>
                            <c:choose>
                                <c:when test="${shipping == 0}">
                                    <span class="text-green-600 font-medium">Free</span>
                                </c:when>
                                <c:otherwise>
                                    $<fmt:formatNumber value="${shipping}" pattern="#,##0.00"/>
                                </c:otherwise>
                            </c:choose>
                        </span>
                    </div>
                    <div class="flex justify-between">
                        <span class="text-gray-600">Tax (8%)</span>
                        <span>$<fmt:formatNumber value="${tax}" pattern="#,##0.00"/></span>
                    </div>
                </div>

                <div class="border-t mt-6 pt-6 flex justify-between font-bold text-gray-900">
                    <span class="text-base">Total</span>
                    <span class="brand-price text-xl">$<fmt:formatNumber value="${total}" pattern="#,##0.00"/></span>
                </div>

                <form method="post" action="${pageContext.request.contextPath}/checkout" class="mt-8">
                    <button type="submit" class="btn-place-order" id="placeOrderBtn"
                            onclick="this.disabled=true; this.innerText='Placing order…'; this.form.submit();">
                        Place Order
                    </button>
                </form>

                <p class="text-xs text-gray-400 text-center mt-4">
                    By placing your order you agree to our
                    <span class="underline cursor-pointer">Terms of Service</span>.
                </p>

            </div>
        </div>

    </div>
</main>
<div>
    <%@ include file="../common/footer.jsp" %>
</div>
</body>
</html>