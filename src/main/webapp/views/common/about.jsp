<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>SunGlaze - About Us</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/output.css">
</head>
<body class="bg-gray-100 flex flex-col min-h-screen">

<%@ include file="../common/navbar.jsp" %>

<%-- ===== Hero Banner (matches Order History style) ===== --%>
<section class="bg-gradient-to-r from-orange-700 to-orange-900 text-white py-10 shadow-inner">
    <div class="max-w-5xl mx-auto px-6">
        <h1 class="text-3xl md:text-4xl font-bold tracking-tight">About SunGlaze</h1>
        <p class="text-orange-200 mt-1 text-base font-light">
            Crafting eyewear that moves with you, since 2018.
        </p>
    </div>
</section>

<main class="max-w-5xl mx-auto px-6 py-10 flex-grow w-full">

    <%-- ===== Our Story ===== --%>
    <div class="bg-white rounded-2xl border border-gray-200 shadow-sm overflow-hidden mb-6">

        <div class="bg-gray-50 border-b border-gray-200 px-6 py-4">
            <span class="text-xs font-medium text-gray-400 uppercase tracking-wider">Our Story</span>
        </div>

        <div class="px-6 py-8 flex flex-col md:flex-row gap-8 items-center">
            <div class="w-full md:w-2/5 flex-shrink-0">
                <div class="rounded-xl overflow-hidden bg-gradient-to-br from-orange-100 to-orange-50
                            border border-orange-100 aspect-video flex items-center justify-center">
                    <svg class="w-20 h-20 text-orange-300" fill="none" viewBox="0 0 24 24"
                         stroke="currentColor" stroke-width="1" stroke-linecap="round" stroke-linejoin="round">
                        <circle cx="12" cy="12" r="3"/>
                        <path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7z"/>
                    </svg>
                </div>
            </div>
            <div class="flex-1">
                <h2 class="text-xl font-bold text-gray-800 mb-3">Born from the sun</h2>
                <p class="text-sm text-gray-500 leading-relaxed mb-3">
                    SunGlaze started in a small workshop in 2018 with one obsession —
                    sunglasses that look extraordinary and protect even better. Every frame
                    we carry is chosen for UV protection, build quality, and a design that
                    lasts beyond the season.
                </p>
                <p class="text-sm text-gray-500 leading-relaxed">
                    From polarized lenses for the outdoors to sleek everyday frames for the city,
                    we believe the right pair of sunglasses changes how you see the world —
                    literally and figuratively.
                </p>
            </div>
        </div>
    </div>

    <div class="bg-white rounded-2xl border border-gray-200 shadow-sm overflow-hidden mb-6">

        <div class="bg-gray-50 border-b border-gray-200 px-6 py-4">
            <span class="text-xs font-medium text-gray-400 uppercase tracking-wider">What We Stand For</span>
        </div>

        <div class="grid grid-cols-1 sm:grid-cols-3 divide-y sm:divide-y-0 sm:divide-x divide-gray-100">

            <div class="px-6 py-8 flex flex-col items-start gap-3">
                <div class="w-10 h-10 rounded-xl bg-orange-50 border border-orange-100
                            flex items-center justify-center flex-shrink-0">
                    <svg class="w-5 h-5 text-orange-500" fill="none" viewBox="0 0 24 24"
                         stroke="currentColor" stroke-width="1.5"
                         stroke-linecap="round" stroke-linejoin="round">
                        <path d="M12 3v1m0 16v1M4.22 4.22l.71.71m13.44 13.44.71.71M3 12H2m20 0h-1
                                 M4.22 19.78l.71-.71M18.36 5.64l.71-.71"/>
                        <circle cx="12" cy="12" r="4"/>
                    </svg>
                </div>
                <h3 class="text-sm font-bold text-gray-800">100% UV Protection</h3>
                <p class="text-xs text-gray-400 leading-relaxed">
                    Every lens we carry blocks 100% of UVA and UVB rays.
                    Your eyes deserve nothing less.
                </p>
            </div>

            <div class="px-6 py-8 flex flex-col items-start gap-3">
                <div class="w-10 h-10 rounded-xl bg-orange-50 border border-orange-100
                            flex items-center justify-center flex-shrink-0">
                    <svg class="w-5 h-5 text-orange-500" fill="none" viewBox="0 0 24 24"
                         stroke="currentColor" stroke-width="1.5"
                         stroke-linecap="round" stroke-linejoin="round">
                        <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/>
                    </svg>
                </div>
                <h3 class="text-sm font-bold text-gray-800">Built to Last</h3>
                <p class="text-xs text-gray-400 leading-relaxed">
                    Frames engineered from premium materials — acetate, titanium, and bio-based
                    composites — that hold their shape for years.
                </p>
            </div>

            <div class="px-6 py-8 flex flex-col items-start gap-3">
                <div class="w-10 h-10 rounded-xl bg-orange-50 border border-orange-100
                            flex items-center justify-center flex-shrink-0">
                    <svg class="w-5 h-5 text-orange-500" fill="none" viewBox="0 0 24 24"
                         stroke="currentColor" stroke-width="1.5"
                         stroke-linecap="round" stroke-linejoin="round">
                        <path d="M3 9l9-7 9 7v11a2 2 0 01-2 2H5a2 2 0 01-2-2z"/>
                        <polyline points="9 22 9 12 15 12 15 22"/>
                    </svg>
                </div>
                <h3 class="text-sm font-bold text-gray-800">Free Returns</h3>
                <p class="text-xs text-gray-400 leading-relaxed">
                    Not the right fit? Return within 30 days, no questions asked.
                    We want you to love what you wear.
                </p>
            </div>

        </div>
    </div>

    <div class="bg-white rounded-2xl border border-gray-200 shadow-sm overflow-hidden mb-6">

        <div class="bg-gray-50 border-b border-gray-200 px-6 py-4">
            <span class="text-xs font-medium text-gray-400 uppercase tracking-wider">By the Numbers</span>
        </div>

        <div class="grid grid-cols-2 sm:grid-cols-4 divide-x divide-y sm:divide-y-0 divide-gray-100">

            <div class="px-6 py-7 flex flex-col gap-1">
                <span class="text-2xl font-bold text-orange-600">6+</span>
                <span class="text-xs text-gray-400">Years in business</span>
            </div>

            <div class="px-6 py-7 flex flex-col gap-1">
                <span class="text-2xl font-bold text-orange-600">120+</span>
                <span class="text-xs text-gray-400">Frame styles</span>
            </div>

            <div class="px-6 py-7 flex flex-col gap-1">
                <span class="text-2xl font-bold text-orange-600">40k+</span>
                <span class="text-xs text-gray-400">Happy customers</span>
            </div>

            <div class="px-6 py-7 flex flex-col gap-1">
                <span class="text-2xl font-bold text-orange-600">4.8★</span>
                <span class="text-xs text-gray-400">Average rating</span>
            </div>

        </div>
    </div>

    <div class="bg-white rounded-2xl border border-gray-200 shadow-sm overflow-hidden mb-6">

        <div class="bg-gray-50 border-b border-gray-200 px-6 py-4">
            <span class="text-xs font-medium text-gray-400 uppercase tracking-wider">The Team</span>
        </div>

        <div class="grid grid-cols-1 sm:grid-cols-3 divide-y sm:divide-y-0 sm:divide-x divide-gray-100">

            <div class="px-6 py-7 flex items-center gap-4">
                <div class="w-12 h-12 rounded-full bg-orange-100 border border-orange-200
                            flex items-center justify-center flex-shrink-0
                            text-orange-600 font-bold text-base">
                    SA
                </div>
                <div>
                    <p class="text-sm font-semibold text-gray-800">Sara Amara</p>
                    <p class="text-xs text-gray-400 mt-0.5">Founder & CEO</p>
                </div>
            </div>

            <div class="px-6 py-7 flex items-center gap-4">
                <div class="w-12 h-12 rounded-full bg-orange-100 border border-orange-200
                            flex items-center justify-center flex-shrink-0
                            text-orange-600 font-bold text-base">
                    KM
                </div>
                <div>
                    <p class="text-sm font-semibold text-gray-800">Karim Mansour</p>
                    <p class="text-xs text-gray-400 mt-0.5">Head of Design</p>
                </div>
            </div>

            <div class="px-6 py-7 flex items-center gap-4">
                <div class="w-12 h-12 rounded-full bg-orange-100 border border-orange-200
                            flex items-center justify-center flex-shrink-0
                            text-orange-600 font-bold text-base">
                    LB
                </div>
                <div>
                    <p class="text-sm font-semibold text-gray-800">Lina Barakat</p>
                    <p class="text-xs text-gray-400 mt-0.5">Customer Experience</p>
                </div>
            </div>

        </div>
    </div>

    <%-- ===== CTA ===== --%>
    <div class="bg-gradient-to-r from-orange-700 to-orange-900 rounded-2xl
                shadow-sm px-8 py-10 flex flex-col sm:flex-row sm:items-center
                sm:justify-between gap-6">
        <div>
            <h3 class="text-lg font-bold text-white">Ready to find your perfect pair?</h3>
            <p class="text-orange-200 text-sm mt-1 font-light">
                Browse our full collection of polarized and UV-protective frames.
            </p>
        </div>
        <a href="${pageContext.request.contextPath}/home"
           class="inline-block bg-white text-orange-700 font-semibold text-sm
                  px-7 py-3 rounded-xl hover:bg-orange-50 transition duration-200
                  shadow-sm whitespace-nowrap flex-shrink-0">
            Shop Now
        </a>
    </div>

</main>

<%@ include file="../common/footer.jsp" %>

</body>
</html>
