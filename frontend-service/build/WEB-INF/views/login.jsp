<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Login — NUM Library</title>
    <style>
        * { box-sizing: border-box; }
        body { font-family: 'Segoe UI', Arial, sans-serif; margin: 0; padding: 0;
               display: flex; align-items: center; justify-content: center;
               height: 100vh; background: #f5f0e8; }
        .card { background: white; padding: 40px; border-radius: 12px;
                box-shadow: 0 10px 30px rgba(0,0,0,0.2); width: 360px; }
        h2 { margin: 0 0 5px; color: #2c3e50; font-size: 24px; }
        .subtitle { color: #7f8c8d; margin-bottom: 25px; font-size: 14px; }
        label { display: block; margin-top: 12px; font-size: 13px; color: #555; font-weight: 600; }
        input[type=text], input[type=password] {
            width: 100%; padding: 10px; margin-top: 4px;
            border: 1px solid #ddd; border-radius: 6px; font-size: 14px; }
        input:focus { outline: none; border-color: #3498db; }
        button { margin-top: 20px; width: 100%; padding: 12px;
                 background: #402E0D; color: white; border: none;
                 border-radius: 6px; font-size: 15px; cursor: pointer; }
        button:hover { background: #634A1D; }
        .error { color: #e74c3c; background: #fdecea; border: 1px solid #f5c6cb;
                 padding: 10px; border-radius: 6px; margin-bottom: 15px; font-size: 13px; }
    </style>
</head>
<body>
    <div class="card">
        <h2>NUM Library</h2>
        <div class="subtitle">Sign in to your account</div>
        <% if ("true".equals(request.getParameter("error"))) { %>
            <div class="error">Invalid username or password.</div>
        <% } %>
        <form action="login" method="POST">
            <label for="username">Username</label>
            <input type="text" id="username" name="username" required autofocus>
            <label for="password">Password</label>
            <input type="password" id="password" name="password" required>
            <button type="submit">Sign In</button>
        </form>
    </div>
</body>
</html>
