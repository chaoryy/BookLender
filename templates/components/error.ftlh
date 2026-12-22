<#if error??>
    <div id="errorModal" class="fixed inset-0 z-50 flex items-center justify-center bg-black/50">
        <div class="w-full max-w-md rounded-lg bg-white p-6 shadow-xl">
            <h3 class="text-lg font-bold text-red-600">Error</h3>
            <p class="mt-2 text-sm text-gray-700">${error}</p>
            <div class="mt-4 flex justify-end">
                <button onclick="document.getElementById('errorModal').remove()"
                        class="rounded bg-red-600 px-4 py-2 text-white hover:bg-red-700">
                    OK
                </button>
            </div>
        </div>
    </div>
</#if>
