<#import "components/layout.ftlh" as layout>
<#import "components/bookList.ftlh" as list>

<@layout.page title="Current books" activePage="profile">
    <h1>${(employee.name)!""} ${(employee.lastName)!""}: current books</h1>
    <@list.render books=books![] />
</@layout.page>
