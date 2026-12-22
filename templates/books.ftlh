<#import "components/layout.ftlh" as layout>
<#import "components/bookList.ftlh" as list>

<@layout.page title="Books" activePage="books">
    <h1>Books</h1>
    <@list.render books=books![] />
</@layout.page>
