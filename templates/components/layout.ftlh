<#import "navbar.ftlh" as navbar>

<#macro page title activePage="">
<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${title}</title>
    <script src="https://cdn.jsdelivr.net/npm/@tailwindcss/browser@4"></script>
    <style type="text/tailwindcss">
        h1 { @apply text-3xl font-bold mb-6; }
        .card { @apply bg-white rounded-xl border border-slate-200 shadow-sm p-6; }
        .form-card { @apply bg-white rounded-xl border border-slate-200 shadow-sm p-6 max-w-sm mx-auto space-y-4; }
        label { @apply block text-sm font-medium mb-1; }
        input { @apply w-full rounded-lg border border-slate-300 px-3 py-2 focus:outline-2 focus:outline-sky-500; }
        .btn { @apply inline-block rounded-lg bg-sky-600 px-4 py-2 font-medium text-white hover:bg-sky-700 cursor-pointer; }
        .link { @apply text-sky-700 underline; }
        .error { @apply rounded-lg bg-red-50 px-3 py-2 text-red-700; }
    </style>
</head>
<body class="bg-sky-300 text-slate-900 font-sans">
    <@navbar.render activePage=activePage />
    <main class="max-w-4xl mx-auto px-4 py-8">
        <#nested>
    </main>
</body>
</html>
</#macro>
