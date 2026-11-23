<%@ page contentType="text/html;charset=UTF-8" %>
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Sign in · Banque Misr Operations Copilot</title>
    <link rel="stylesheet" href="/css/app.css">
</head>
<body class="login-page">
<main class="login-shell">
    <form class="login-card" action="/login" method="post">
        <a class="brand login-brand" href="/sign-in">
            <span class="brand-mark">BM</span>
            <span>Operations<br><b>Copilot</b></span>
        </a>

        <p class="eyebrow">SECURE SIGN IN</p>
        <h1>Welcome back</h1>
        <p class="muted">Use your authorized internal account to continue.</p>

        <% if (request.getParameter("error") != null) { %>
        <div class="login-alert error">Incorrect username or password. Please try again.</div>
        <% } %>
        <% if (request.getParameter("logout") != null) { %>
        <div class="login-alert success-alert">You have signed out securely.</div>
        <% } %>

        <label for="username">Username</label>
        <input id="username" name="username" type="text" autocomplete="username" required autofocus>

        <label for="password">Password</label>
        <input id="password" name="password" type="password" autocomplete="current-password" required>

        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}">
        <button class="login-submit" type="submit">Sign in <span>→</span></button>

        <div class="demo-credentials">
            <b>Development accounts</b>
            <span><code>employee</code> / <code>Employee@123</code></span>
            <span><code>supervisor</code> / <code>Supervisor@123</code></span>
        </div>
    </form>
</main>
</body>
</html>
