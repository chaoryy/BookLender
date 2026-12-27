<#import "components/layout.ftlh" as layout>

<@layout.page title="Profile" activePage="profile">
    <#if employee??>
        <div class="card max-w-md mx-auto space-y-2">
            <h1>${(employee.name)!""} ${(employee.lastName)!""}</h1>
            <p>ID: ${(employee.id)!"ID not found"}</p>
            <p>Email: ${(employee.email)!"Email not found"}</p>
            <p>Role: ${(employee.role.roleName)!"Not specified"}</p>
            <div class="flex flex-wrap gap-3 pt-4">
                <a href="/employee/current?id=${employee.id?c}" class="btn">
                    Current books
                </a>

                <a href="/employee/prev?id=${employee.id?c}" class="btn">
                    Previous books
                </a>
            </div>
            <form action="/logout" method="post" class="space-y-4">
                <button type="submit" class="btn w-full !bg-red-600 hover:!bg-red-700 text-white transition-colors">
                    Log Out
                </button>
            </form>
        </div>
    <#else>
        <p class="card text-center">Employee not found.</p>
    </#if>
</@layout.page>
