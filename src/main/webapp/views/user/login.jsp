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

    <form id="loginForm" action="login" method="POST" novalidate>
        <div class="mb-5">
            <div class="flex justify-between items-center mb-1">
                <label for="email" class="block text-sm font-semibold text-gray-700">Email Address</label>
                <span id="emailError" class="hidden text-xs font-medium text-red-600">Please enter a valid email</span>
            </div>
            <input type="email" id="email" name="email" placeholder="you@example.com"
                   class="w-full px-4 py-3 rounded-md bg-gray-100 border-transparent focus:border-gray-500 focus:bg-white focus:ring-0 text-sm transition duration-200">
        </div>

        <div class="mb-6">
            <div class="flex justify-between items-center mb-1">
                <label for="password" class="block text-sm font-semibold text-gray-700 mb-1">Password</label>
                <span id="passEmpty" class="hidden text-xs font-medium text-red-600">Password in empty</span>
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
        Don't have an account? <a href="signup.jsp" class="text-[#8B2E00] font-bold hover:underline">Create One</a>
    </p>
</div>

<script>
    const form = document.getElementById('loginForm');
    const emailInput = document.getElementById('email');
    const emailError = document.getElementById('emailError');

    const passwordInput = document.getElementById('password')
    const passwordEmpty = document.getElementById('passEmpty')

    form.addEventListener('submit', function(event) {

        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        let isValid = true;
        if (!emailRegex.test(emailInput.value)) {
            // Prevent form submission
            isValid = false
            // Show error message
            emailError.classList.remove('hidden');
            // Add red border to input
            emailInput.classList.add('border-red-500', 'bg-red-50');
            emailInput.classList.remove('bg-gray-100');
        } else {
            // Hide error if valid
            emailError.classList.add('hidden');
            emailInput.classList.remove('border-red-500', 'bg-red-50');
            emailInput.classList.add('bg-gray-100');
        }

        if(passwordInput.value.trim() === ""){
            isValid =false
            passwordEmpty.classList.remove('hidden');
            passwordInput.classList.add('border-red-500', 'bg-red-50');
            passwordInput.classList.remove('bg-gray-100');
        }else {
            passwordEmpty.classList.add('hidden');
            passwordInput.classList.remove('border-red-500', 'bg-red-50');
            passwordInput.classList.add('bg-gray-100');
        }

        if (!isValid) {
            event.preventDefault();
        }

    });

    //Hide error as the user types
    emailInput.addEventListener('input', () => {
        emailError.classList.add('hidden');
        emailInput.classList.remove('border-red-500', 'bg-red-50');
        emailInput.classList.add('bg-gray-100');
    });
    passwordInput.addEventListener('input', () => {
        passwordEmpty.classList.add('hidden');
        passwordInput.classList.remove('border-red-500', 'bg-red-50');
        passwordInput.classList.add('bg-gray-100');
    });
</script>
</body>
</html>