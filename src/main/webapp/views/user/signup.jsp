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

    <% if (request.getAttribute("errorMessage") != null) { %>
    <div class="bg-red-50 text-red-700 text-sm px-4 py-3 rounded-md mb-4">
        <%= request.getAttribute("errorMessage") %>
    </div>
    <% } %>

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
                <span id="emailTaken" class="hidden text-xs font-medium text-red-600">Email already registered</span>
            </div>
            <input type="email" id="email" name="email" placeholder="you@example.com"
                   class="w-full px-4 py-3 rounded-md bg-gray-100 border-transparent focus:border-gray-500 focus:bg-white focus:ring-0 text-sm transition duration-200">
        </div>

        <div>
            <div class="flex justify-between items-center mb-1">
                <label for="phone" class="block text-sm font-semibold text-gray-700">Phone Number</label>
                <span id="phoneError" class="hidden text-xs font-medium text-red-600">Invalid phone number</span>
            </div>
            <input type="tel" id="phone" name="phone" placeholder="+1 234 567 8900"
                   class="w-full px-4 py-3 rounded-md bg-gray-100 border-transparent focus:border-gray-500 focus:bg-white focus:ring-0 text-sm transition duration-200">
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
                <span id="passError" class="hidden text-xs font-medium text-red-600">8+ chars, 1 Cap, 1 Symbol</span>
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
        name:    document.getElementById('fullName'),
        email:   document.getElementById('email'),
        phone:   document.getElementById('phone'),
        address: document.getElementById('address'),
        pass:    document.getElementById('password'),
        confirm: document.getElementById('confirmPassword')
    };

    const errors = {
        name:    document.getElementById('nameError'),
        email:   document.getElementById('emailError'),
        phone:   document.getElementById('phoneError'),
        address: document.getElementById('addressError'),
        pass:    document.getElementById('passError'),
        match:   document.getElementById('matchError')
    };

    const emailTakenEl = document.getElementById('emailTaken');
    let emailIsTaken = false;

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

    const validateName    = () => !/^[A-Za-z\s]+$/.test(inputs.name.value) || inputs.name.value.trim() === '';
    const validateEmail   = () => !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(inputs.email.value.trim());
    const validatePhone   = () => !/^[\d\s\+\-\(\)]{7,20}$/.test(inputs.phone.value.trim());
    const validateAddress = () => inputs.address.value.trim() === '';
    const validatePass    = () => !/^(?=.*[A-Z])(?=.*[!@#$%^&*(),.?":{}|<>]).{8,}$/.test(inputs.pass.value);
    const validateMatch   = () => inputs.confirm.value !== inputs.pass.value || inputs.confirm.value === '';


    inputs.name.addEventListener('blur', () => {
        setUI(inputs.name, errors.name, validateName());
    });

    inputs.email.addEventListener('blur', () => {
        const invalid = validateEmail();
        setUI(inputs.email, errors.email, invalid);

        if (!invalid) {
            const email = inputs.email.value.trim();
            fetch("${pageContext.request.contextPath}/check-email?email=" + encodeURIComponent(email))
                .then(res => res.json())
                .then(data => {
                    emailIsTaken = data.taken;
                    emailTakenEl.classList.toggle('hidden', !data.taken);
                    if (data.taken) {
                        inputs.email.classList.add('border-red-500', 'bg-red-50');
                        inputs.email.classList.remove('bg-gray-100');
                    }
                });
        }
    });

    inputs.phone.addEventListener('blur', () => {
        setUI(inputs.phone, errors.phone, validatePhone());
    });

    inputs.pass.addEventListener('blur', () => {
        setUI(inputs.pass, errors.pass, validatePass());
    });

    inputs.confirm.addEventListener('blur', () => {
        setUI(inputs.confirm, errors.match, validateMatch());
    });


    form.addEventListener('submit', function(e) {
        let isValid = true;

        if (validateName())    { setUI(inputs.name,    errors.name,    true); isValid = false; }
        if (validateEmail())   { setUI(inputs.email,   errors.email,   true); isValid = false; }
        if (emailIsTaken)      { isValid = false; }
        if (validatePhone())   { setUI(inputs.phone,   errors.phone,   true); isValid = false; }
        if (validateAddress()) { setUI(inputs.address, errors.address, true); isValid = false; }
        if (validatePass())    { setUI(inputs.pass,    errors.pass,    true); isValid = false; }
        if (validateMatch())   { setUI(inputs.confirm, errors.match,   true); isValid = false; }

        if (!isValid) e.preventDefault();
    });


    inputs.name.addEventListener('input',    () => setUI(inputs.name,    errors.name,    false));
    inputs.email.addEventListener('input',   () => {
        setUI(inputs.email, errors.email, false);
        emailIsTaken = false;
        emailTakenEl.classList.add('hidden');
    });
    inputs.phone.addEventListener('input',   () => setUI(inputs.phone,   errors.phone,   false));
    inputs.address.addEventListener('input', () => setUI(inputs.address, errors.address, false));
    inputs.pass.addEventListener('input',    () => setUI(inputs.pass,    errors.pass,    false));
    inputs.confirm.addEventListener('input', () => setUI(inputs.confirm, errors.match,   false));
</script>
</body>
</html>