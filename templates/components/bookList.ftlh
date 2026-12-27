
<#macro render books>
    <#if books?has_content>
        <div class="space-y-3">
            <#list books as item>
                <#if item.book??>
                    <#assign book = item.book>
                <#else>
                    <#assign book = item>
                </#if>

                <a href="/book?id=${book.id?c}" class="card flex items-center gap-4 hover:border-sky-400">
                    <span class="w-6 text-slate-400">${item?counter}</span>
                    <div class="w-16 h-24 shrink-0 rounded bg-slate-200 overflow-hidden">
                        <#if book.cover?has_content>
                            <img src="${book.cover}" alt="${book.name!""}" class="w-full h-full object-cover">
                        </#if>
                    </div>
                    <div class="flex-1">
                        <h3 class="text-lg font-semibold">${book.name!""}</h3>
                        <p class="text-sm text-slate-500">Author: ${book.author!""}</p>

                        <#if item.book??>
                            <#if item.currentEmployee??>
                                <p class="text-sm text-slate-500">
                                    Taken by: ${item.currentEmployee.name!""} ${item.currentEmployee.lastName!""}
                                </p>
                            </#if>
                        </#if>
                    </div>
                    <span class="rounded-full bg-sky-100 px-3 py-1 text-sm text-sky-800">${(book.status.status)!""}</span>
                </a>
            </#list>
        </div>
    <#else>
        <p class="card text-center text-slate-500">There are no books :(((</p>
    </#if>
</#macro>
