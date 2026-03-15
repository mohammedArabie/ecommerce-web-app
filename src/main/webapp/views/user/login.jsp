<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Welcome Back</title>
    <link href="${pageContext.request.contextPath}/assets/css/output.css" rel="stylesheet">
</head>
<body class="bg-gray-50 flex items-center justify-center min-h-screen p-4">

<div class="w-full max-w-md bg-white p-8 rounded-lg shadow-sm">
    <div class="text-center mb-8">
        <h1 class="text-3xl font-bold text-gray-900">Welcome Back</h1>
        <p class="text-gray-500 mt-2">Sign in to your SunGlaze account</p>
    </div>


    <% if (request.getAttribute("errorMessage") != null) { %>
    <div class="bg-red-50 border border-red-200 text-red-700 text-sm px-4 py-3 rounded-md mb-6">
        <%= request.getAttribute("errorMessage") %>
    </div>
    <% } %>

    <form id="loginForm" action="login" method="POST" novalidate>
        <div class="mb-5">
            <div class="flex justify-between items-center mb-1">
                <label for="email" class="block text-sm font-semibold text-gray-700">Email Address</label>
                <span id="emailError" class="hidden text-xs font-medium text-red-600">Please enter a valid email</span>
            </div>
            <input type="email" id="email" name="email" placeholder="you@example.com"
                   value="<%= request.getParameter("email") != null ? request.getParameter("email") : "" %>"
                   class="w-full px-4 py-3 rounded-md bg-gray-100 border-transparent focus:border-gray-500 focus:bg-white focus:ring-0 text-sm transition duration-200">
        </div>

        <div class="mb-6">
            <div class="flex justify-between items-center mb-1">
                <label for="password" class="block text-sm font-semibold text-gray-700">Password</label>
                <span id="passEmpty" class="hidden text-xs font-medium text-red-600">Password is empty</span>
            </div>
            <input type="password" id="password" name="password" placeholder="••••••••"
                   class="w-full px-4 py-3 rounded-md bg-gray-100 border-transparent focus:border-gray-500 focus:bg-white focus:ring-0 text-sm transition duration-200">
        </div>

        <button type="submit"
                class="w-full bg-[#8B2E00] hover:bg-[#6D2400] text-white font-bold py-3 rounded-md transition duration-200 shadow-md">
            Sign In
        </button>
    </form>

    <div class="relative flex items-center py-8">
        <div class="flex-grow border-t border-gray-200"></div>
    </div>

    <p class="text-center text-sm text-gray-500">
        Don't have an account? <a href="signup" class="text-[#8B2E00] font-bold hover:underline">Create One</a>
    </p>
</div>

<script>
    const form = document.getElementById('loginForm');
    const emailInput = document.getElementById('email');
    const emailError = document.getElementById('emailError');
    const passwordInput = document.getElementById('password');
    const passwordEmpty = document.getElementById('passEmpty');

    const setUI = (input, errorEl, isInvalid) => {
        if (isInvalid) {
            errorEl.classList.remove('hidden');
            input.classList.add('border-red-500', 'bg-red-50');
            input.classList.remove('bg-gray-100');
        } else {
            errorEl.classList.add('hidden');
            input.classList.remove('border-red-500', 'bg-red-50');
            input.classList.add('bg-gray-100');
        }
    };


    emailInput.addEventListener('blur', () => {
        const invalid = !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(emailInput.value.trim());
        setUI(emailInput, emailError, invalid);
    });

    passwordInput.addEventListener('blur', () => {
        setUI(passwordInput, passwordEmpty, passwordInput.value.trim() === '');
    });


    form.addEventListener('submit', function(e) {
        let isValid = true;

        if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(emailInput.value.trim())) {
            setUI(emailInput, emailError, true); isValid = false;
        }
        if (passwordInput.value.trim() === '') {
            setUI(passwordInput, passwordEmpty, true); isValid = false;
        }

        if (!isValid) e.preventDefault();
    });


    emailInput.addEventListener('input', () => setUI(emailInput, emailError, false));
    passwordInput.addEventListener('input', () => setUI(passwordInput, passwordEmpty, false));
</script>
</body>
</html>