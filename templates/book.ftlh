<#import "components/layout.ftlh" as layout>

<@layout.page title=(book.name)!"Book" activePage="books">
    <#if book??>
        <article class="card flex flex-col sm:flex-row gap-6">
            <#if book.cover?has_content>
                <img src="${book.cover}" alt="${book.name!""}" class="sm:w-56 h-80 rounded-lg object-cover">
            </#if>
            <div class="space-y-3">
                <h1>${book.name!""}</h1>
                <p class="text-slate-500">Author: ${book.author!""}</p>
                <p class="leading-relaxed whitespace-pre-line">${book.description!""}</p>
            </div>
        </article>
    <#else>
        <p class="card text-center text-slate-500">Book not found.</p>
    </#if>
</@layout.page>
