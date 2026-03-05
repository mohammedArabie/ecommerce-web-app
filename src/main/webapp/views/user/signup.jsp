<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Create Account - SunGlaze</title>
    <link href="${pageContext.request.contextPath}/assets/css/output.css" rel="stylesheet">
</head>
<body class="bg-gray-50 flex items-center justify-center min-h-screen p-4">

<div class="w-full max-w-md bg-white p-8 rounded-lg shadow-sm my-8">
    <div class="text-center mb-8">
        <h1 class="text-3xl font-bold text-gray-900">Create Account</h1>
        <p class="text-gray-500 mt-2">Join SunGlaze today</p>
    </div>

    <form id="signupForm" action="signup" method="POST" novalidate class="space-y-4">

        <div>
            <div class="flex justify-between items-center mb-1">
                <label for="fullName" class="block text-sm font-semibold text-gray-700">Full Name</label>
                <span id="nameError" class="hidden text-xs font-medium text-red-600">Letters only</span>
            </div>
            <input type="text" id="fullName" name="fullName" placeholder="John Doe"
                   class="w-full px-4 py-3 rounded-md bg-gray-100 border-transparent focus:border-gray-500 focus:bg-white focus:ring-0 text-sm transition duration-200">
        </div>

        <div>
            <div class="flex justify-between items-center mb-1">
                <label for="email" class="block text-sm font-semibold text-gray-700">Email Address</label>
                <span id="emailError" class="hidden text-xs font-medium text-red-600">Invalid email</span>
            </div>
            <input type="email" id="email" name="email" placeholder="you@example.com"
                   class="w-full px-4 py-3 rounded-md bg-gray-100 border-transparent focus:border-gray-500 focus:bg-white focus:ring-0 text-sm transition duration-200">
        </div>

        <div>
            <div class="flex justify-between items-center mb-1">
                <label for="birthday" class="block text-sm font-semibold text-gray-700">Birthday</label>
                <span id="dateError" class="hidden text-xs font-medium text-red-600">Must be 16+ years old</span>
            </div>
            <input type="date" id="birthday" name="birthday"
                   class="w-full px-4 py-3 rounded-md bg-gray-100 border-transparent focus:border-gray-500 focus:bg-white focus:ring-0 text-sm transition duration-200 text-gray-500">
        </div>

        <div>
            <div class="flex justify-between items-center mb-1">
                <label for="address" class="block text-sm font-semibold text-gray-700">Address</label>
                <span id="addressError" class="hidden text-xs font-medium text-red-600">Required</span>
            </div>
            <input type="text" id="address" name="address" placeholder="123 Main St, City"
                   class="w-full px-4 py-3 rounded-md bg-gray-100 border-transparent focus:border-gray-500 focus:bg-white focus:ring-0 text-sm transition duration-200">
        </div>

        <div>
            <div class="flex justify-between items-center mb-1">
                <label for="password" class="block text-sm font-semibold text-gray-700">Password</label>
                <span id="passError" class="hidden text-xs font-medium text-red-600 text-right">8+ chars, 1 Cap, 1 Symbol</span>
            </div>
            <input type="password" id="password" name="password" placeholder="••••••••"
                   class="w-full px-4 py-3 rounded-md bg-gray-100 border-transparent focus:border-gray-500 focus:bg-white focus:ring-0 text-sm transition duration-200">
        </div>

        <div>
            <div class="flex justify-between items-center mb-1">
                <label for="confirmPassword" class="block text-sm font-semibold text-gray-700">Confirm Password</label>
                <span id="matchError" class="hidden text-xs font-medium text-red-600">Passwords don't match</span>
            </div>
            <input type="password" id="confirmPassword" name="confirmPassword" placeholder="••••••••"
                   class="w-full px-4 py-3 rounded-md bg-gray-100 border-transparent focus:border-gray-500 focus:bg-white focus:ring-0 text-sm transition duration-200">
        </div>

        <button type="submit"
                class="w-full bg-[#8B2E00] hover:bg-[#6D2400] text-white font-bold py-3 rounded-md transition duration-200 shadow-md mt-4">
            Create Account
        </button>
    </form>

    <p class="text-center text-sm text-gray-500 mt-8">
        Already have an account? <a href="login.jsp" class="text-[#8B2E00] font-bold hover:underline">Sign In</a>
    </p>
</div>

<script>
    const form = document.getElementById('signupForm');

    const inputs = {
        name: document.getElementById('fullName'),
        email: document.getElementById('email'),
        date: document.getElementById('birthday'),
        address: document.getElementById('address'),
        pass: document.getElementById('password'),
        confirm: document.getElementById('confirmPassword')
    };

    const errors = {
        name: document.getElementById('nameError'),
        email: document.getElementById('emailError'),
        date: document.getElementById('dateError'),
        address: document.getElementById('addressError'),
        pass: document.getElementById('passError'),
        match: document.getElementById('matchError')
    };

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

    form.addEventListener('submit', function(e) {
        let isValid = true;

        // 1. Name: Letters only & not empty
        if (!/^[A-Za-z\s]+$/.test(inputs.name.value) || inputs.name.value.trim() === "") {
            setUI(inputs.name, errors.name, true);
            isValid = false;
        }

        // 2. Email: Valid format
        if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(inputs.email.value)) {
            setUI(inputs.email, errors.email, true);
            isValid = false;
        }

        // 3. Birthday: Must be 16+ years old
        const birth = new Date(inputs.date.value);
        const now = new Date();
        let age = now.getFullYear() - birth.getFullYear();
        if (now.getMonth() < birth.getMonth() || (now.getMonth() === birth.getMonth() && now.getDate() < birth.getDate())) {
            age--;
        }
        if (isNaN(birth.getTime()) || age < 16 || birth > now) {
            setUI(inputs.date, errors.date, true);
            isValid = false;
        }

        // 4. Address: Not empty
        if (inputs.address.value.trim() === "") {
            setUI(inputs.address, errors.address, true);
            isValid = false;
        }

        // 5. Password: 8+ chars, 1 Capital, 1 Special
        const passRegex = /^(?=.*[A-Z])(?=.*[!@#$%^&*(),.?":{}|<>]).{8,}$/;
        if (!passRegex.test(inputs.pass.value)) {
            setUI(inputs.pass, errors.pass, true);
            isValid = false;
        }

        // 6. Confirm: Match
        if (inputs.confirm.value !== inputs.pass.value || inputs.confirm.value === "") {
            setUI(inputs.confirm, errors.match, true);
            isValid = false;
        }

        if (!isValid) e.preventDefault();
    });

    // Clear errors as user types
    Object.keys(inputs).forEach(key => {
        inputs[key].addEventListener('input', () => {
            let err = errors[key] || (key === 'confirm' ? errors.match : null);
            if (err) setUI(inputs[key], err, false);
        });
    });
</script>
</body>
</html>