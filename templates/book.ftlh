<#import "components/layout.ftlh" as layout>

<@layout.page title=(book.name)!"Book" activePage="books">
    <#include "components/flash.ftlh">
    <#include "components/error.ftlh">

    <#if book??>
        <article class="card flex flex-col sm:flex-row gap-6">
            <#if book.cover?has_content>
                <img src="${book.cover}" alt="${book.name!""}" class="sm:w-56 h-80 rounded-lg object-cover">
            </#if>
            <div class="space-y-3">
                <h1>${book.name!""}</h1>
                <p class="text-slate-500">Author: ${book.author!""}</p>
                <span class="inline-block rounded-full bg-sky-100 px-3 py-1 text-sm text-sky-800">${(book.status.status)!""}</span>
                <p class="leading-relaxed whitespace-pre-line">${book.description!""}</p>

                <#if bookView.currentEmployee??>
                    <p class="text-sm text-slate-500">
                        Taken by: ${bookView.currentEmployee.name!""} ${bookView.currentEmployee.lastName!""}
                    </p>
                </#if>

                <div class="flex flex-wrap gap-3 pt-4">
                    <#if !(bookView.currentEmployee??)>
                        <form action="/take" method="post">
                            <input type="hidden" name="bookId" value="${book.id?c}">
                            <button type="submit" class="btn">Take</button>
                        </form>
                    <#elseif bookView.currentEmployee.id == currentEmployee.id>
                        <form action="/return" method="post">
                            <input type="hidden" name="bookId" value="${book.id?c}">
                            <button type="submit" class="btn">Return</button>
                        </form>
                    </#if>
                </div>
            </div>
        </article>
    <#else>
        <p class="card text-center text-slate-500">Book not found.</p>
    </#if>
</@layout.page>