<#import "components/layout.ftlh" as layout>

<@layout.page title="Registration">
    <div class="form-card">
        <h1>Registration</h1>
        <#if error??><div class="error">${error}</div></#if>
        <form action="/register" method="post" class="space-y-4">
            <div>
                <label for="name">First name:</label>
                <input type="text" id="name" name="name" required>
            </div>
            <div>
                <label for="lastName">Last name:</label>
                <input type="text" id="lastName" name="lastName" required>
            </div>
            <div>
                <label for="email">Email:</label>
                <input type="email" id="email" name="email" required>
            </div>
            <div>
                <label for="password">Password:</label>
                <input type="password" id="password" name="password" required>
            </div>
            <button type="submit" class="btn w-full">Register</button>
        </form>
        <a href="/login" class="link">Already have an account? Log in</a>
    </div>
</@layout.page>
