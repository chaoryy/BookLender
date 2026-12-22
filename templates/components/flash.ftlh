<#if flash?? && flash.message??>
    <#assign flashType = (flash.type)!"">
    <#assign bannerClass = (flashType == "success")?then(
    "border-emerald-200 bg-emerald-50 text-emerald-800",
    "border-red-200 bg-red-50 text-red-800"
    )>
    <div id="flashBanner"
         role="status"
         class="mb-4 flex items-center justify-between gap-4 rounded-lg border px-4 py-3 text-sm ${bannerClass}">
        <span>${flash.message}</span>
        <button type="button"
                onclick="document.getElementById('flashBanner').remove()"
                aria-label="Close"
                class="rounded px-2 py-0.5 text-xs font-semibold opacity-70 hover:opacity-100">
            ×
        </button>
    </div>
</#if>