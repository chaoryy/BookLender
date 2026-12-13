<#import "components/layout.ftlh" as layout>
<#import "components/bookList.ftlh" as list>

<@layout.page title="Previous books" activePage="profile">
    <h1>${(employee.name)!""} ${(employee.lastName)!""}: previous books</h1>
    <@list.render books=books![] />
</@layout.page>
