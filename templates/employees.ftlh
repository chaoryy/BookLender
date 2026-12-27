<#import "components/layout.ftlh" as layout>

<@layout.page title="Employees" activePage="employees">
    <h1>Employees</h1>
    <#if employees?has_content>
        <div class="space-y-3">
            <#list employees as employeeView>
                <#assign employee = employeeView.employee>
                <a href="/employee?id=${employee.id?c}" class="card flex items-center gap-4 hover:border-sky-400">
                    <span class="w-6 text-slate-400">${employeeView?counter}</span>
                    <div class="flex-1">
                        <h3 class="text-lg font-semibold">${employee.name!""} ${employee.lastName!""}</h3>
                        <p class="text-sm text-slate-500">${employee.email!""}</p>

                        <#if employeeView.currentBooks?has_content>
                            <p class="text-sm text-slate-500 mt-1">
                                Current books:
                                <#list employeeView.currentBooks as book>
                                    ${book.name!""}<#if book?has_next>, </#if>
                                </#list>
                            </p>
                        <#else>
                            <p class="text-sm text-slate-500 mt-1">No current books</p>
                        </#if>
                    </div>
                    <span class="rounded-full bg-sky-100 px-3 py-1 text-sm text-sky-800">${(employee.role.roleName)!"Not specified"}</span>
                </a>
            </#list>
        </div>
    <#else>
        <p class="card text-center text-slate-500">There are no employees.</p>
    </#if>
</@layout.page>
