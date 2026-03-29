<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>SunGlaze - Shop</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/output.css">
    <style>
        .range-wrap {
            position: relative;
            height: 18px;
            margin-bottom: 4px;
        }
        .range-wrap .track-bg,
        .range-wrap .track-fill {
            position: absolute;
            top: 50%;
            transform: translateY(-50%);
            height: 4px;
            border-radius: 9999px;
            pointer-events: none;
        }
        .range-wrap .track-bg   { left: 0; right: 0; background: #e5e7eb; }
        .range-wrap .track-fill { background: #c2410c; }

        .range-wrap input[type=range] {
            -webkit-appearance: none;
            appearance: none;
            position: absolute;
            top: 0; left: 0;
            width: 100%;
            height: 100%;
            background: transparent;
            pointer-events: none;
            outline: none;
            margin: 0; padding: 0;
        }
        .range-wrap input[type=range]::-webkit-slider-runnable-track {
            height: 18px;
            background: transparent;
        }
        .range-wrap input[type=range]::-webkit-slider-thumb {
            -webkit-appearance: none;
            width: 18px;
            height: 18px;
            border-radius: 50%;
            background: #c2410c;
            border: 2px solid #fff;
            box-shadow: 0 1px 4px rgba(0,0,0,.25);
            cursor: pointer;
            pointer-events: all;
        }
        .range-wrap input[type=range]::-moz-range-track {
            height: 4px;
            background: transparent;
        }
        .range-wrap input[type=range]::-moz-range-thumb {
            width: 18px;
            height: 18px;
            border-radius: 50%;
            background: #c2410c;
            border: 2px solid #fff;
            box-shadow: 0 1px 4px rgba(0,0,0,.25);
            cursor: pointer;
            pointer-events: all;
        }

        #sidebar-drawer {
            transform: translateX(-100%);
            transition: transform .3s ease;
        }
        #sidebar-drawer.open { transform: translateX(0); }

        #toast {
            position: fixed; bottom: 1.5rem; right: 1.5rem; z-index: 9999;
            display: flex; align-items: center; gap: .75rem;
            padding: .85rem 1.25rem; border-radius: .75rem;
            font-size: .85rem; font-weight: 500;
            box-shadow: 0 8px 24px rgba(0,0,0,.12);
            transform: translateY(6px); opacity: 0;
            transition: opacity .3s ease, transform .3s ease;
            pointer-events: none; max-width: 300px;
        }
        #toast.show    { opacity: 1; transform: translateY(0); }
        #toast.success { background: #fff; border-left: 4px solid #c2410c; color: #1f2937; }
        #toast.error   { background: #fff; border-left: 4px solid #dc2626; color: #1f2937; }
    </style>
</head>
<body class="bg-gray-100 flex flex-col min-h-screen">

<%@ include file="/views/common/navbar.jsp" %>

<div id="toast">
    <span id="toast-icon"></span>
    <span id="toast-text"></span>
</div>

<div id="overlay"
     class="fixed inset-0 bg-black/40 z-30 hidden lg:hidden"
     onclick="closeSidebar()"></div>

<section class="bg-gradient-to-r from-orange-700 to-orange-900 text-white py-10 shadow-inner">
    <div class="max-w-7xl mx-auto px-6">
        <h1 class="text-3xl md:text-4xl font-bold tracking-tight">Our Collection</h1>
        <p class="text-orange-200 mt-1 text-base font-light">
            Browse our premium collection of sunglasses.
        </p>
    </div>
</section>

<div class="max-w-7xl mx-auto px-4 sm:px-6 py-8 flex-grow w-full flex gap-6 items-start">

    <aside class="hidden lg:block w-60 flex-shrink-0 sticky top-6">
        <div class="bg-white rounded-2xl border border-gray-200 shadow-sm p-5">
            <form action="${pageContext.request.contextPath}/shop" method="GET"
                  class="flex flex-col gap-6">

                <div>
                    <label class="text-xs font-semibold text-gray-500 uppercase tracking-wider mb-2 block">Search</label>
                    <div class="relative">
                        <svg class="w-4 h-4 text-gray-400 absolute left-3 top-1/2 -translate-y-1/2 pointer-events-none"
                             fill="none" stroke="currentColor" stroke-width="2"
                             stroke-linecap="round" stroke-linejoin="round" viewBox="0 0 24 24">
                            <circle cx="11" cy="11" r="8"/><path d="M21 21l-4.35-4.35"/>
                        </svg>
                        <input type="text" name="search" value="${searchQuery}"
                               placeholder="Search products…"
                               class="w-full pl-9 pr-3 py-2.5 text-sm bg-gray-50 border border-gray-200
                                      rounded-xl focus:outline-none focus:border-orange-400 focus:bg-white transition">
                    </div>
                </div>

                <div>
                    <label class="text-xs font-semibold text-gray-500 uppercase tracking-wider mb-2 block">Category</label>
                    <div class="flex flex-col gap-2">
                        <label class="flex items-center gap-2.5 cursor-pointer group">
                            <input type="radio" name="categoryId" value=""
                                   class="accent-orange-600 w-3.5 h-3.5 flex-shrink-0"
                                   <c:if test="${selectedCat == null}">checked</c:if>>
                            <span class="text-sm text-gray-600 group-hover:text-orange-600 transition
                                         <c:if test="${selectedCat == null}">font-semibold text-orange-700</c:if>">
                                All Categories
                            </span>
                        </label>
                        <c:forEach items="${categories}" var="cat">
                            <label class="flex items-center gap-2.5 cursor-pointer group">
                                <input type="radio" name="categoryId" value="${cat.id}"
                                       class="accent-orange-600 w-3.5 h-3.5 flex-shrink-0"
                                       <c:if test="${selectedCat == cat.id}">checked</c:if>>
                                <span class="text-sm text-gray-600 group-hover:text-orange-600 transition
                                             <c:if test="${selectedCat == cat.id}">font-semibold text-orange-700</c:if>">
                                    ${cat.name}
                                </span>
                            </label>
                        </c:forEach>
                    </div>
                </div>

                <div>
                    <label class="text-xs font-semibold text-gray-500 uppercase tracking-wider mb-3 block">Price Range</label>
                    <div class="flex justify-between text-xs font-medium text-gray-600 mb-3">
                        <span id="minDisplay">$${selectedMin}</span>
                        <span id="maxDisplay">$${selectedMax}</span>
                    </div>
                    <div class="range-wrap">
                        <div class="track-bg"></div>
                        <div class="track-fill" id="range-fill"></div>
                        <input type="range" id="minSlider" min="0" max="${maxPossible}" step="1" value="${selectedMin}">
                        <input type="range" id="maxSlider" min="0" max="${maxPossible}" step="1" value="${selectedMax}">
                    </div>
                    <input type="hidden" id="minHidden" name="minPrice" value="${selectedMin}">
                    <input type="hidden" id="maxHidden" name="maxPrice" value="${selectedMax}">
                </div>

                <button type="submit"
                        class="w-full bg-orange-600 hover:bg-orange-700 text-white text-sm
                               font-semibold py-2.5 rounded-xl transition-colors duration-150">
                    Apply Filters
                </button>
                <a href="${pageContext.request.contextPath}/shop"
                   class="w-full text-center text-xs text-gray-400 hover:text-orange-600 transition">
                    Reset all filters
                </a>
            </form>
        </div>
    </aside>


    <aside id="sidebar-drawer"
           class="fixed top-0 left-0 h-full w-72 bg-white shadow-xl z-40 lg:hidden overflow-y-auto">

        <div class="flex items-center justify-between px-5 py-4 border-b border-gray-100">
            <span class="text-sm font-bold text-gray-700">Filters</span>
            <button onclick="closeSidebar()"
                    class="text-gray-400 hover:text-gray-600 p-1 rounded transition">
                <svg class="w-5 h-5" fill="none" stroke="currentColor" stroke-width="2"
                     stroke-linecap="round" stroke-linejoin="round" viewBox="0 0 24 24">
                    <path d="M6 18L18 6M6 6l12 12"/>
                </svg>
            </button>
        </div>

        <div class="p-5">
            <form action="${pageContext.request.contextPath}/shop" method="GET"
                  class="flex flex-col gap-6">

                <div>
                    <label class="text-xs font-semibold text-gray-500 uppercase tracking-wider mb-2 block">Search</label>
                    <div class="relative">
                        <svg class="w-4 h-4 text-gray-400 absolute left-3 top-1/2 -translate-y-1/2 pointer-events-none"
                             fill="none" stroke="currentColor" stroke-width="2"
                             stroke-linecap="round" stroke-linejoin="round" viewBox="0 0 24 24">
                            <circle cx="11" cy="11" r="8"/><path d="M21 21l-4.35-4.35"/>
                        </svg>
                        <input type="text" name="search" value="${searchQuery}"
                               placeholder="Search products…"
                               class="w-full pl-9 pr-3 py-2.5 text-sm bg-gray-50 border border-gray-200
                                      rounded-xl focus:outline-none focus:border-orange-400 focus:bg-white transition">
                    </div>
                </div>

                <div>
                    <label class="text-xs font-semibold text-gray-500 uppercase tracking-wider mb-2 block">Category</label>
                    <div class="flex flex-col gap-2">
                        <label class="flex items-center gap-2.5 cursor-pointer group">
                            <input type="radio" name="categoryId" value=""
                                   class="accent-orange-600 w-3.5 h-3.5 flex-shrink-0"
                                   <c:if test="${selectedCat == null}">checked</c:if>>
                            <span class="text-sm text-gray-600 group-hover:text-orange-600 transition
                                         <c:if test="${selectedCat == null}">font-semibold text-orange-700</c:if>">
                                All Categories
                            </span>
                        </label>
                        <c:forEach items="${categories}" var="cat">
                            <label class="flex items-center gap-2.5 cursor-pointer group">
                                <input type="radio" name="categoryId" value="${cat.id}"
                                       class="accent-orange-600 w-3.5 h-3.5 flex-shrink-0"
                                       <c:if test="${selectedCat == cat.id}">checked</c:if>>
                                <span class="text-sm text-gray-600 group-hover:text-orange-600 transition
                                             <c:if test="${selectedCat == cat.id}">font-semibold text-orange-700</c:if>">
                                    ${cat.name}
                                </span>
                            </label>
                        </c:forEach>
                    </div>
                </div>

                <div>
                    <label class="text-xs font-semibold text-gray-500 uppercase tracking-wider mb-3 block">Price Range</label>
                    <div class="flex justify-between text-xs font-medium text-gray-600 mb-3">
                        <span id="mobileMinDisplay">$${selectedMin}</span>
                        <span id="mobileMaxDisplay">$${selectedMax}</span>
                    </div>
                    <div class="range-wrap">
                        <div class="track-bg"></div>
                        <div class="track-fill" id="mobile-range-fill"></div>
                        <input type="range" id="mobileMinSlider" min="0" max="${maxPossible}" step="1" value="${selectedMin}">
                        <input type="range" id="mobileMaxSlider" min="0" max="${maxPossible}" step="1" value="${selectedMax}">
                    </div>
                    <input type="hidden" id="mobileMinHidden" name="minPrice" value="${selectedMin}">
                    <input type="hidden" id="mobileMaxHidden" name="maxPrice" value="${selectedMax}">
                </div>

                <button type="submit"
                        class="w-full bg-orange-600 hover:bg-orange-700 text-white text-sm
                               font-semibold py-2.5 rounded-xl transition-colors duration-150">
                    Apply Filters
                </button>
                <a href="${pageContext.request.contextPath}/shop"
                   class="w-full text-center text-xs text-gray-400 hover:text-orange-600 transition">
                    Reset all filters
                </a>
            </form>
        </div>
    </aside>


    <div class="flex-1 min-w-0">

        <div class="flex items-center justify-between mb-5 gap-3 flex-wrap">
            <p class="text-sm text-gray-500">
                <span class="font-semibold text-gray-800">${products.size()}</span>
                product<c:if test="${products.size() != 1}">s</c:if> found
            </p>
            <button onclick="openSidebar()"
                    class="lg:hidden flex items-center gap-2 bg-white border border-gray-200
                           text-sm font-medium text-gray-700 px-4 py-2 rounded-xl shadow-sm
                           hover:border-orange-300 transition">
                <svg class="w-4 h-4 text-orange-600" fill="none" stroke="currentColor"
                     stroke-width="2" stroke-linecap="round" stroke-linejoin="round" viewBox="0 0 24 24">
                    <line x1="4" y1="6"  x2="20" y2="6"/>
                    <line x1="4" y1="12" x2="14" y2="12"/>
                    <line x1="4" y1="18" x2="11" y2="18"/>
                </svg>
                Filters
            </button>
        </div>

        <c:if test="${not empty searchQuery or selectedCat != null}">
            <div class="flex flex-wrap gap-2 mb-5">
                <c:if test="${not empty searchQuery}">
                    <span class="inline-flex items-center gap-1.5 bg-orange-50 text-orange-700
                                 border border-orange-200 text-xs font-medium px-3 py-1.5 rounded-full">
                        "${searchQuery}"
                    </span>
                </c:if>
                <c:if test="${selectedCat != null}">
                    <c:forEach items="${categories}" var="cat">
                        <c:if test="${cat.id == selectedCat}">
                            <span class="inline-flex items-center gap-1.5 bg-orange-50 text-orange-700
                                         border border-orange-200 text-xs font-medium px-3 py-1.5 rounded-full">
                                ${cat.name}
                            </span>
                        </c:if>
                    </c:forEach>
                </c:if>
                <a href="${pageContext.request.contextPath}/shop"
                   class="inline-flex items-center gap-1 text-xs text-gray-400 hover:text-red-500 transition">
                    Clear all ×
                </a>
            </div>
        </c:if>

        <c:choose>
            <c:when test="${empty products}">
                <div class="bg-white rounded-2xl border border-gray-200 shadow-sm p-16 text-center">
                    <div class="w-14 h-14 rounded-full bg-orange-50 flex items-center justify-center mx-auto mb-4">
                        <svg class="w-6 h-6 text-orange-300" fill="none" stroke="currentColor"
                             stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" viewBox="0 0 24 24">
                            <circle cx="11" cy="11" r="8"/><path d="M21 21l-4.35-4.35"/>
                        </svg>
                    </div>
                    <h3 class="text-base font-semibold text-gray-700 mb-1">No products found</h3>
                    <p class="text-sm text-gray-400 mb-5">Try adjusting your filters or search term.</p>
                    <a href="${pageContext.request.contextPath}/shop"
                       class="inline-block bg-orange-600 hover:bg-orange-700 text-white
                              text-sm font-medium px-6 py-2.5 rounded-xl transition">
                        Clear Filters
                    </a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-3 gap-5">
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
                                   style="display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical;overflow:hidden;">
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
            </c:otherwise>
        </c:choose>

    </div>
</div>

<%@ include file="/views/common/footer.jsp" %>

<script>
    const ctx = '${pageContext.request.contextPath}';

    function showToast(message, type) {
        const toast = document.getElementById('toast');
        const icon  = document.getElementById('toast-icon');
        const text  = document.getElementById('toast-text');
        toast.className = 'show ' + type;
        text.textContent = message;
        icon.innerHTML = type === 'success'
            ? '<svg width="18" height="18" fill="none" stroke="#c2410c" stroke-width="2" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" d="M5 13l4 4L19 7"/></svg>'
            : '<svg width="18" height="18" fill="none" stroke="#dc2626" stroke-width="2" viewBox="0 0 24 24"><path stroke-linecap="round" stroke-linejoin="round" d="M6 18L18 6M6 6l12 12"/></svg>';
        clearTimeout(window._toastTimer);
        window._toastTimer = setTimeout(() => toast.classList.remove('show'), 3000);
    }

    function addToCart(productId) {
        fetch(ctx + '/cart/add', {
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
            } else {
                res.text().then(msg => showToast(msg || 'Failed to add to cart.', 'error'));
            }
        }).catch(() => showToast('Failed to add to cart.', 'error'));
    }

    function openSidebar() {
        document.getElementById('sidebar-drawer').classList.add('open');
        document.getElementById('overlay').classList.remove('hidden');
        document.body.style.overflow = 'hidden';
    }
    function closeSidebar() {
        document.getElementById('sidebar-drawer').classList.remove('open');
        document.getElementById('overlay').classList.add('hidden');
        document.body.style.overflow = '';
    }

    function initRange(minId, maxId, fillId, minDisplayId, maxDisplayId, minHiddenId, maxHiddenId) {
        const minSlider  = document.getElementById(minId);
        const maxSlider  = document.getElementById(maxId);
        const fill       = document.getElementById(fillId);
        const minDisplay = document.getElementById(minDisplayId);
        const maxDisplay = document.getElementById(maxDisplayId);
        const minHidden  = document.getElementById(minHiddenId);
        const maxHidden  = document.getElementById(maxHiddenId);

        if (!minSlider || !maxSlider) return;

        function update(changed) {
            let minVal = parseInt(minSlider.value);
            let maxVal = parseInt(maxSlider.value);
            const total = parseInt(minSlider.max);

            if (minVal >= maxVal) {
                if (changed === 'min') minSlider.value = maxVal - 1;
                else                   maxSlider.value = minVal + 1;
                minVal = parseInt(minSlider.value);
                maxVal = parseInt(maxSlider.value);
            }

            fill.style.left  = (minVal / total * 100) + '%';
            fill.style.width = ((maxVal - minVal) / total * 100) + '%';
            minDisplay.textContent = '$' + minVal;
            maxDisplay.textContent = '$' + maxVal;
            minHidden.value = minVal;
            maxHidden.value = maxVal;
        }

        minSlider.addEventListener('input', () => update('min'));
        maxSlider.addEventListener('input', () => update('max'));
        update('min');
    }

    initRange('minSlider',       'maxSlider',       'range-fill',
              'minDisplay',      'maxDisplay',      'minHidden',        'maxHidden');

    initRange('mobileMinSlider', 'mobileMaxSlider', 'mobile-range-fill',
              'mobileMinDisplay','mobileMaxDisplay','mobileMinHidden',  'mobileMaxHidden');
</script>

</body>
</html>
