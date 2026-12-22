<#import "components/layout.ftlh" as layout>

<@layout.page title="Login">
    <div class="form-card">
        <h1>Log In</h1>
        <#if error??><div class="error">${error}</div></#if>
        <form action="/login" method="post" class="space-y-4">
            <div>
                <label for="email">Email:</label>
                <input type="email" id="email" name="email" required>
            </div>
            <div>
                <label for="password">Password:</label>
                <input type="password" id="password" name="password" required>
            </div>
            <button type="submit" class="btn w-full">Log In</button>
        </form>
        <a href="/register" class="link">Don't have an account? Register</a>
    </div>
</@layout.page>
