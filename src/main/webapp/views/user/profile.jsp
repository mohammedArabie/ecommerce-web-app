<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>SunGlaze – My Profile</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/output.css">
</head>
<body class="bg-gray-100 flex flex-col min-h-screen">

<%@ include file="../common/navbar.jsp" %>

<section class="bg-gradient-to-r from-orange-700 to-orange-900 text-white py-14 shadow-inner">
    <div class="max-w-5xl mx-auto px-6 flex items-center gap-6">
        <div class="w-20 h-20 rounded-full bg-white/20 border-2 border-white/40 flex items-center justify-center text-3xl font-bold tracking-wide select-none flex-shrink-0">
            ${fn:substring(sessionScope.user.firstName, 0, 1)}${fn:substring(sessionScope.user.lastName, 0, 1)}
        </div>
        <div>
            <h1 class="text-3xl md:text-4xl font-bold tracking-tight">
                ${sessionScope.user.firstName} ${sessionScope.user.lastName}
            </h1>
            <p class="text-orange-100 mt-1 text-base">${sessionScope.user.email}</p>
        </div>
    </div>
</section>

<main class="flex-1 max-w-5xl mx-auto px-6 py-12 w-full">

    <%-- ── Flash messages ───────────────────────────────────────────────── --%>
    <c:if test="${param.profileSuccess eq 'true'}">
        <div id="successBanner"
             class="mb-6 flex items-center gap-3 bg-green-50 border border-green-200 text-green-800 rounded-xl px-5 py-3.5 text-sm font-medium">
            <svg class="w-5 h-5 text-green-500 flex-shrink-0" fill="none" viewBox="0 0 24 24" stroke="currentColor"
                 stroke-width="2">
                <path stroke-linecap="round" stroke-linejoin="round" d="M5 13l4 4L19 7"/>
            </svg>
            Profile updated successfully.
        </div>
    </c:if>
    <c:if test="${param.passwordSuccess eq 'true'}">
        <div id="successBanner"
             class="mb-6 flex items-center gap-3 bg-green-50 border border-green-200 text-green-800 rounded-xl px-5 py-3.5 text-sm font-medium">
            <svg class="w-5 h-5 text-green-500 flex-shrink-0" fill="none" viewBox="0 0 24 24" stroke="currentColor"
                 stroke-width="2">
                <path stroke-linecap="round" stroke-linejoin="round" d="M5 13l4 4L19 7"/>
            </svg>
            Password changed successfully.
        </div>
    </c:if>

    <div class="grid grid-cols-1 md:grid-cols-3 gap-8">

        <%-- ══════════════════════════════════════════════════════════════════
             LEFT COLUMN  (spans 2): Account Details + Change Password
             ══════════════════════════════════════════════════════════════════ --%>
        <div class="md:col-span-2 flex flex-col gap-8">

            <%-- ── Account Details Card ─────────────────────────────────── --%>
            <div class="bg-white rounded-2xl shadow-sm border border-gray-200 p-8">

                <%-- Card header --%>
                <div class="flex items-center justify-between mb-6">
                    <h2 class="text-xl font-bold text-gray-800">Account Details</h2>
                    <button id="editProfileBtn" type="button"
                            onclick="toggleSection('profileView','profileForm','editProfileBtn','cancelProfileBtn')"
                            class="inline-flex items-center gap-1.5 text-sm font-semibold text-orange-600 hover:text-orange-700 transition-colors">
                        <svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                            <path stroke-linecap="round" stroke-linejoin="round"
                                  d="M15.232 5.232l3.536 3.536M9 13l6.586-6.586a2 2 0 112.828 2.828L11.828 15.828a4 4 0 01-1.414.928l-3.414 1.172 1.172-3.414a4 4 0 01.928-1.414z"/>
                        </svg>
                        Edit
                    </button>
                </div>

                <%-- ── READ view ─────────────────────────────────────────── --%>
                <dl id="profileView" class="divide-y divide-gray-100">
                    <div class="py-4 flex flex-col sm:flex-row sm:items-center gap-1 sm:gap-0">
                        <dt class="sm:w-40 text-sm font-semibold text-gray-500 uppercase tracking-wider">First Name</dt>
                        <dd class="text-gray-900 font-medium">${sessionScope.user.firstName}</dd>
                    </div>
                    <div class="py-4 flex flex-col sm:flex-row sm:items-center gap-1 sm:gap-0">
                        <dt class="sm:w-40 text-sm font-semibold text-gray-500 uppercase tracking-wider">Last Name</dt>
                        <dd class="text-gray-900 font-medium">${sessionScope.user.lastName}</dd>
                    </div>
                    <div class="py-4 flex flex-col sm:flex-row sm:items-center gap-1 sm:gap-0">
                        <dt class="sm:w-40 text-sm font-semibold text-gray-500 uppercase tracking-wider">Email</dt>
                        <dd class="text-gray-900 font-medium">${sessionScope.user.email}</dd>
                    </div>
                    <c:if test="${not empty sessionScope.user.phone}">
                        <div class="py-4 flex flex-col sm:flex-row sm:items-center gap-1 sm:gap-0">
                            <dt class="sm:w-40 text-sm font-semibold text-gray-500 uppercase tracking-wider">Phone</dt>
                            <dd class="text-gray-900 font-medium">${sessionScope.user.phone}</dd>
                        </div>
                    </c:if>
                    <c:if test="${not empty sessionScope.user.address}">
                        <div class="py-4 flex flex-col sm:flex-row sm:items-center gap-1 sm:gap-0">
                            <dt class="sm:w-40 text-sm font-semibold text-gray-500 uppercase tracking-wider">Address
                            </dt>
                            <dd class="text-gray-900 font-medium">${sessionScope.user.address}</dd>
                        </div>
                    </c:if>
                </dl>

                <%-- ── EDIT form (hidden by default, shown on error too) ── --%>
                <form id="profileForm"
                      action="${pageContext.request.contextPath}/profile"
                      method="post"
                      class="hidden divide-y divide-gray-100">

                    <input type="hidden" name="action" value="updateProfile">

                    <%-- Server-side validation error --%>
                    <c:if test="${not empty profileError}">
                        <div class="mb-4 flex items-center gap-2 bg-red-50 border border-red-200 text-red-700 rounded-xl px-4 py-3 text-sm font-medium">
                            <svg class="w-4 h-4 flex-shrink-0" fill="none" viewBox="0 0 24 24" stroke="currentColor"
                                 stroke-width="2">
                                <path stroke-linecap="round" stroke-linejoin="round"
                                      d="M12 9v2m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"/>
                            </svg>
                                ${profileError}
                        </div>
                    </c:if>

                    <%-- First Name --%>
                    <div class="py-4 flex flex-col sm:flex-row sm:items-center gap-2 sm:gap-4">
                        <label for="firstName"
                               class="sm:w-40 text-sm font-semibold text-gray-500 uppercase tracking-wider flex-shrink-0">First
                            Name</label>
                        <input id="firstName" name="firstName" type="text" required
                               value="${fn:escapeXml(sessionScope.user.firstName)}"
                               class="flex-1 rounded-lg border border-gray-300 px-3 py-2 text-sm text-gray-900 focus:outline-none focus:ring-2 focus:ring-orange-400 focus:border-transparent transition">
                    </div>

                    <%-- Last Name --%>
                    <div class="py-4 flex flex-col sm:flex-row sm:items-center gap-2 sm:gap-4">
                        <label for="lastName"
                               class="sm:w-40 text-sm font-semibold text-gray-500 uppercase tracking-wider flex-shrink-0">Last
                            Name</label>
                        <input id="lastName" name="lastName" type="text" required
                               value="${fn:escapeXml(sessionScope.user.lastName)}"
                               class="flex-1 rounded-lg border border-gray-300 px-3 py-2 text-sm text-gray-900 focus:outline-none focus:ring-2 focus:ring-orange-400 focus:border-transparent transition">
                    </div>

                    <%-- Email (read-only) --%>
                    <div class="py-4 flex flex-col sm:flex-row sm:items-center gap-2 sm:gap-4">
                        <span class="sm:w-40 text-sm font-semibold text-gray-500 uppercase tracking-wider flex-shrink-0">Email</span>
                        <div class="flex-1 flex items-center gap-2">
                            <span class="text-gray-400 text-sm font-medium">${sessionScope.user.email}</span>
                            <span class="text-xs text-gray-400 bg-gray-100 rounded-full px-2 py-0.5 font-medium">Not editable</span>
                        </div>
                    </div>

                    <%-- Phone --%>
                    <div class="py-4 flex flex-col sm:flex-row sm:items-center gap-2 sm:gap-4">
                        <label for="phone"
                               class="sm:w-40 text-sm font-semibold text-gray-500 uppercase tracking-wider flex-shrink-0">Phone</label>
                        <input id="phone" name="phone" type="tel"
                               value="${fn:escapeXml(sessionScope.user.phone)}"
                               placeholder="e.g. +20 100 000 0000"
                               class="flex-1 rounded-lg border border-gray-300 px-3 py-2 text-sm text-gray-900 focus:outline-none focus:ring-2 focus:ring-orange-400 focus:border-transparent transition">
                    </div>

                    <%-- Address --%>
                    <div class="py-4 flex flex-col sm:flex-row sm:items-start gap-2 sm:gap-4">
                        <label for="address"
                               class="sm:w-40 text-sm font-semibold text-gray-500 uppercase tracking-wider flex-shrink-0 pt-2">Address</label>
                        <textarea id="address" name="address" rows="2"
                                  placeholder="Your delivery address"
                                  class="flex-1 rounded-lg border border-gray-300 px-3 py-2 text-sm text-gray-900 focus:outline-none focus:ring-2 focus:ring-orange-400 focus:border-transparent transition resize-none">${fn:escapeXml(sessionScope.user.address)}</textarea>
                    </div>

                    <%-- Actions --%>
                    <div class="pt-5 flex items-center gap-3">
                        <button type="submit"
                                class="px-5 py-2 rounded-lg bg-orange-600 hover:bg-orange-700 text-white text-sm font-semibold transition-colors shadow-sm">
                            Save Changes
                        </button>
                        <button id="cancelProfileBtn" type="button"
                                onclick="toggleSection('profileView','profileForm','editProfileBtn','cancelProfileBtn')"
                                class="px-5 py-2 rounded-lg border border-gray-300 text-gray-700 text-sm font-semibold hover:bg-gray-50 transition-colors">
                            Cancel
                        </button>
                    </div>
                </form>

            </div>
            <%-- /Account Details Card --%>

            <%-- ── Change Password Card ─────────────────────────────────── --%>
            <div class="bg-white rounded-2xl shadow-sm border border-gray-200 p-8">

                <div class="flex items-center justify-between mb-6">
                    <h2 class="text-xl font-bold text-gray-800">Password</h2>
                    <button id="editPasswordBtn" type="button"
                            onclick="toggleSection('passwordPlaceholder','passwordForm','editPasswordBtn','cancelPasswordBtn')"
                            class="inline-flex items-center gap-1.5 text-sm font-semibold text-orange-600 hover:text-orange-700 transition-colors">
                        <svg class="w-4 h-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                            <path stroke-linecap="round" stroke-linejoin="round"
                                  d="M15.232 5.232l3.536 3.536M9 13l6.586-6.586a2 2 0 112.828 2.828L11.828 15.828a4 4 0 01-1.414.928l-3.414 1.172 1.172-3.414a4 4 0 01.928-1.414z"/>
                        </svg>
                        Change
                    </button>
                </div>

                <%-- Placeholder when form is hidden --%>
                <div id="passwordPlaceholder" class="flex items-center gap-3 text-gray-500 text-sm">
                    <div class="flex gap-1">
                        <span class="w-2 h-2 rounded-full bg-gray-400 mt-0.5"></span>
                        <span class="w-2 h-2 rounded-full bg-gray-400 mt-0.5"></span>
                        <span class="w-2 h-2 rounded-full bg-gray-400 mt-0.5"></span>
                        <span class="w-2 h-2 rounded-full bg-gray-400 mt-0.5"></span>
                        <span class="w-2 h-2 rounded-full bg-gray-400 mt-0.5"></span>
                        <span class="w-2 h-2 rounded-full bg-gray-400 mt-0.5"></span>
                        <span class="w-2 h-2 rounded-full bg-gray-400 mt-0.5"></span>
                        <span class="w-2 h-2 rounded-full bg-gray-400 mt-0.5"></span>
                    </div>
                    <span class="text-gray-400">Password is set</span>
                </div>

                <%-- Change password form --%>
                <form id="passwordForm"
                      action="${pageContext.request.contextPath}/profile"
                      method="post"
                      class="hidden divide-y divide-gray-100">

                    <input type="hidden" name="action" value="changePassword">

                    <%-- Server-side error --%>
                    <c:if test="${not empty passwordError}">
                        <div class="mb-4 flex items-center gap-2 bg-red-50 border border-red-200 text-red-700 rounded-xl px-4 py-3 text-sm font-medium">
                            <svg class="w-4 h-4 flex-shrink-0" fill="none" viewBox="0 0 24 24" stroke="currentColor"
                                 stroke-width="2">
                                <path stroke-linecap="round" stroke-linejoin="round"
                                      d="M12 9v2m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"/>
                            </svg>
                                ${passwordError}
                        </div>
                    </c:if>

                    <%-- Current password --%>
                    <div class="py-4 flex flex-col sm:flex-row sm:items-center gap-2 sm:gap-4">
                        <label for="oldPassword"
                               class="sm:w-44 text-sm font-semibold text-gray-500 uppercase tracking-wider flex-shrink-0">Current
                            Password</label>
                        <input id="oldPassword" name="oldPassword" type="password" required
                               autocomplete="current-password"
                               placeholder="Enter your current password"
                               class="flex-1 rounded-lg border border-gray-300 px-3 py-2 text-sm text-gray-900 focus:outline-none focus:ring-2 focus:ring-orange-400 focus:border-transparent transition">
                    </div>

                    <%-- New password --%>
                    <div class="py-4 flex flex-col sm:flex-row sm:items-center gap-2 sm:gap-4">
                        <label for="newPassword"
                               class="sm:w-44 text-sm font-semibold text-gray-500 uppercase tracking-wider flex-shrink-0">New
                            Password</label>
                        <div class="flex-1">
                            <input id="newPassword" name="newPassword" type="password" required
                                   autocomplete="new-password"
                                   placeholder="At least 8 characters"
                                   oninput="checkStrength(this.value)"
                                   class="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm text-gray-900 focus:outline-none focus:ring-2 focus:ring-orange-400 focus:border-transparent transition">
                            <%-- Strength bar --%>
                            <div class="mt-2 flex gap-1 h-1">
                                <div id="s1"
                                     class="flex-1 rounded-full bg-gray-200 transition-colors duration-300"></div>
                                <div id="s2"
                                     class="flex-1 rounded-full bg-gray-200 transition-colors duration-300"></div>
                                <div id="s3"
                                     class="flex-1 rounded-full bg-gray-200 transition-colors duration-300"></div>
                                <div id="s4"
                                     class="flex-1 rounded-full bg-gray-200 transition-colors duration-300"></div>
                            </div>
                            <p id="strengthLabel" class="mt-1 text-xs text-gray-400"></p>
                        </div>
                    </div>

                    <%-- Confirm new password --%>
                    <div class="py-4 flex flex-col sm:flex-row sm:items-center gap-2 sm:gap-4">
                        <label for="confirmPassword"
                               class="sm:w-44 text-sm font-semibold text-gray-500 uppercase tracking-wider flex-shrink-0">Confirm
                            Password</label>
                        <div class="flex-1">
                            <input id="confirmPassword" name="confirmPassword" type="password" required
                                   autocomplete="new-password"
                                   placeholder="Repeat new password"
                                   oninput="checkMatch()"
                                   class="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm text-gray-900 focus:outline-none focus:ring-2 focus:ring-orange-400 focus:border-transparent transition">
                            <p id="matchLabel" class="mt-1 text-xs hidden"></p>
                        </div>
                    </div>

                    <%-- Actions --%>
                    <div class="pt-5 flex items-center gap-3">
                        <button type="submit"
                                class="px-5 py-2 rounded-lg bg-orange-600 hover:bg-orange-700 text-white text-sm font-semibold transition-colors shadow-sm">
                            Update Password
                        </button>
                        <button id="cancelPasswordBtn" type="button"
                                onclick="toggleSection('passwordPlaceholder','passwordForm','editPasswordBtn','cancelPasswordBtn')"
                                class="px-5 py-2 rounded-lg border border-gray-300 text-gray-700 text-sm font-semibold hover:bg-gray-50 transition-colors">
                            Cancel
                        </button>
                    </div>

                </form>
            </div>
            <%-- /Change Password Card --%>

        </div>
        <%-- /left column --%>

        <%-- ══════════════════════════════════════════════════════════════════
             RIGHT COLUMN: Quick Actions Sidebar
             ══════════════════════════════════════════════════════════════════ --%>
        <div class="flex flex-col gap-5">

            <%-- Order History --%>
            <a href="${pageContext.request.contextPath}/order-history"
               class="group bg-white rounded-2xl shadow-sm border border-gray-200 p-6 hover:shadow-md hover:border-orange-300 transition-all duration-200 flex items-start gap-4">
                <div class="w-12 h-12 rounded-xl bg-orange-50 border border-orange-100 flex items-center justify-center flex-shrink-0 group-hover:bg-orange-100 transition">
                    <svg class="w-6 h-6 text-orange-600" fill="none" viewBox="0 0 24 24" stroke="currentColor"
                         stroke-width="1.8">
                        <path stroke-linecap="round" stroke-linejoin="round"
                              d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"/>
                    </svg>
                </div>
                <div>
                    <p class="font-bold text-gray-800 group-hover:text-orange-700 transition-colors">Order History</p>
                    <p class="text-sm text-gray-500 mt-0.5">View and track your past purchases</p>
                </div>
                <svg class="w-5 h-5 text-gray-400 ml-auto self-center group-hover:text-orange-500 group-hover:translate-x-0.5 transition-all"
                     fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M9 5l7 7-7 7"/>
                </svg>
            </a>

            <%-- Continue Shopping --%>
            <a href="${pageContext.request.contextPath}/shop"
               class="group bg-white rounded-2xl shadow-sm border border-gray-200 p-6 hover:shadow-md hover:border-orange-300 transition-all duration-200 flex items-start gap-4">
                <div class="w-12 h-12 rounded-xl bg-orange-50 border border-orange-100 flex items-center justify-center flex-shrink-0 group-hover:bg-orange-100 transition">
                    <svg class="w-6 h-6 text-orange-600" fill="none" viewBox="0 0 24 24" stroke="currentColor"
                         stroke-width="1.8">
                        <path stroke-linecap="round" stroke-linejoin="round"
                              d="M16 11V7a4 4 0 00-8 0v4M5 9h14l1 12H4L5 9z"/>
                    </svg>
                </div>
                <div>
                    <p class="font-bold text-gray-800 group-hover:text-orange-700 transition-colors">Shop</p>
                    <p class="text-sm text-gray-500 mt-0.5">Browse the full collection</p>
                </div>
                <svg class="w-5 h-5 text-gray-400 ml-auto self-center group-hover:text-orange-500 group-hover:translate-x-0.5 transition-all"
                     fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M9 5l7 7-7 7"/>
                </svg>
            </a>

            <%-- Logout --%>
            <a href="${pageContext.request.contextPath}/logout"
               class="group bg-white rounded-2xl shadow-sm border border-gray-200 p-6 hover:shadow-md hover:border-red-200 transition-all duration-200 flex items-start gap-4">
                <div class="w-12 h-12 rounded-xl bg-red-50 border border-red-100 flex items-center justify-center flex-shrink-0 group-hover:bg-red-100 transition">
                    <svg class="w-6 h-6 text-red-500" fill="none" viewBox="0 0 24 24" stroke="currentColor"
                         stroke-width="1.8">
                        <path stroke-linecap="round" stroke-linejoin="round"
                              d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1"/>
                    </svg>
                </div>
                <div>
                    <p class="font-bold text-gray-800 group-hover:text-red-600 transition-colors">Sign Out</p>
                    <p class="text-sm text-gray-500 mt-0.5">Log out of your account</p>
                </div>
                <svg class="w-5 h-5 text-gray-400 ml-auto self-center group-hover:text-red-400 group-hover:translate-x-0.5 transition-all"
                     fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M9 5l7 7-7 7"/>
                </svg>
            </a>

        </div>
        <%-- /sidebar --%>
    </div>
</main>

<%@ include file="../common/footer.jsp" %>

<script>
    // ── Toggle between read-view and edit-form ────────────────────────────────
    function toggleSection(viewId, formId, editBtnId, cancelBtnId) {
        const view = document.getElementById(viewId);
        const form = document.getElementById(formId);
        const editBtn = document.getElementById(editBtnId);

        const isOpening = form.classList.contains('hidden');

        view.classList.toggle('hidden', isOpening);
        form.classList.toggle('hidden', !isOpening);

        if (editBtn) editBtn.style.display = isOpening ? 'none' : '';
    }

    // ── On load: re-open forms if server sent back validation errors ──────────
    (function () {
        <c:if test="${openProfileEdit eq true}">
        toggleSection('profileView', 'profileForm', 'editProfileBtn', 'cancelProfileBtn');
        </c:if>
        <c:if test="${openPasswordEdit eq true}">
        toggleSection('passwordPlaceholder', 'passwordForm', 'editPasswordBtn', 'cancelPasswordBtn');
        </c:if>
    })();

    // ── Password strength meter ───────────────────────────────────────────────
    function checkStrength(val) {
        const bars = [1, 2, 3, 4].map(n => document.getElementById('s' + n));
        const label = document.getElementById('strengthLabel');
        let score = 0;
        if (val.length >= 8) score++;
        if (/[A-Z]/.test(val)) score++;
        if (/[0-9]/.test(val)) score++;
        if (/[^A-Za-z0-9]/.test(val)) score++;

        const colors = ['bg-red-400', 'bg-orange-400', 'bg-yellow-400', 'bg-green-500'];
        const labels = ['Weak', 'Fair', 'Good', 'Strong'];
        const textColors = ['text-red-500', 'text-orange-500', 'text-yellow-600', 'text-green-600'];

        bars.forEach((b, i) => {
            b.className = 'flex-1 rounded-full transition-colors duration-300 ' +
                (i < score ? colors[score - 1] : 'bg-gray-200');
        });

        label.textContent = val.length ? labels[score - 1] || '' : '';
        label.className = 'mt-1 text-xs ' + (val.length ? textColors[score - 1] || '' : 'text-gray-400');
    }

    // ── Confirm-password match indicator ─────────────────────────────────────
    function checkMatch() {
        const pw = document.getElementById('newPassword').value;
        const confirm = document.getElementById('confirmPassword').value;
        const label = document.getElementById('matchLabel');
        if (!confirm) {
            label.classList.add('hidden');
            return;
        }
        const match = pw === confirm;
        label.textContent = match ? '✓ Passwords match' : '✗ Passwords do not match';
        label.className = 'mt-1 text-xs ' + (match ? 'text-green-600' : 'text-red-500');
        label.classList.remove('hidden');
    }

    // ── Auto-dismiss success banner after 4 s ─────────────────────────────────
    const banner = document.getElementById('successBanner');
    if (banner) setTimeout(() => banner.style.display = 'none', 4000);
</script>

</body>
</html>
