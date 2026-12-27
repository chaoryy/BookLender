<#import "components/layout.ftlh" as layout>

<@layout.page title="Loans" activePage="loans">
    <h1>Book loans</h1>
    <#if loans?has_content>
        <div class="card overflow-x-auto">
            <table class="w-full text-left text-sm whitespace-nowrap">
                <thead class="text-slate-500 border-b border-slate-200">
                    <tr>
                        <#list ["ID", "Book", "Employee", "Borrowed", "Due", "Returned", "Status"] as title>
                            <th class="px-3 py-2 font-medium">${title}</th>
                        </#list>
                    </tr>
                </thead>
                <tbody>
                    <#list loans as loan>
                        <tr class="border-b border-slate-100">
                            <td class="px-3 py-3">${loan.id?c}</td>
                            <td class="px-3">
                                <a href="/book?id=${loan.bookId?c}" class="link">${(loan.book.name)!("Book #" + loan.bookId?c)}</a>
                            </td>
                            <td class="px-3">
                                <a href="/employee?id=${loan.employeeId?c}" class="link">
                                    <#if loan.employee??>${loan.employee.name!""} ${loan.employee.lastName!""}<#else>Employee #${loan.employeeId?c}</#if>
                                </a>
                            </td>
                            <td class="px-3">${(loan.borrowedDate)!"—"}</td>
                            <td class="px-3">${(loan.returnDate)!"—"}</td>
                            <td class="px-3">${(loan.realReturnDate)!"—"}</td>
                            <td class="px-3">
                                <#if loan.effectiveStatus??>
                                    <#switch loan.effectiveStatus.name()>
                                        <#case "ACTIVE">
                                            <#assign color = "bg-amber-100 text-amber-800">
                                            <#break>
                                        <#case "OVERDUE">
                                            <#assign color = "bg-red-100 text-red-800">
                                            <#break>
                                        <#default>
                                            <#assign color = "bg-green-100 text-green-800">
                                    </#switch>

                                    <span class="rounded-full px-3 py-1 ${color}">
        ${loan.effectiveStatus.name()}
    </span>
                                <#else>
                                    —
                                </#if>
                            </td>
                        </tr>
                    </#list>
                </tbody>
            </table>
        </div>
    <#else>
        <p class="card text-center text-slate-500">There are no loans.</p>
    </#if>
</@layout.page>
