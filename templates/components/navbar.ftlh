<#macro render activePage="">
    <nav class="sticky top-0 z-10 bg-white border-b border-slate-200 shadow-sm">
        <div class="max-w-4xl mx-auto flex flex-wrap items-center justify-between gap-3 px-4 py-3">
            <a href="/books" class="text-xl font-bold text-sky-700">Booklender</a>
            <div class="flex gap-1">
                <#list [["books", "Books"], ["employees", "Employees"], ["loans", "Loans"], ["profile", "Profile"] , ["login", "Log In"]] as item>
                    <a href="/${item[0]}"
                       class="rounded-full px-4 py-2 text-sm font-medium ${(activePage == item[0])?then('bg-sky-600 text-white', 'text-slate-600 hover:bg-sky-100')}">${item[1]}</a>
                </#list>
            </div>
        </div>
    </nav>
</#macro>
