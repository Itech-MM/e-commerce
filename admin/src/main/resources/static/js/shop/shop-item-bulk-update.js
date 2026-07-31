let bulkIsLoading = false;
let bulkCurrentRequest = null;
let bulkPaginationInitialized = false;

$(document).ready(function() {
    $('#bulkAddShopItemModal').on('show.bs.modal', function() {
        const mainShopId = $('#mainShopSelect').val();
        if (mainShopId) $('#bulkShopId').val(mainShopId);
        loadBulkItems(0);
    });

    $('#bulkAddShopItemModal').on('hidden.bs.modal', function() {
        $('#bulkSearchForm')[0].reset();
        $('#bulkProductId').val(null).trigger('change');
        $('#bulkItemsTableBody').empty();
        $('#bulkPagination').empty();
        $('#bulkSelectAll').prop('checked', false);
        $('#bulkAddSelectedBtn').prop('disabled', true);
    });

    $('#bulkSearchBtn').on('click', () => loadBulkItems(0));

    $('#bulkSearchForm').on('keypress', 'input, select', function(e) {
        if (e.which === 13) { e.preventDefault(); loadBulkItems(0); }
    });

    $('#bulkLimit').on('change', () => loadBulkItems(0));

    $('#bulkSelectAll').on('change', function() {
        const checked = $(this).prop('checked');
        $('.bulk-item-checkbox').prop('checked', checked).trigger('change');
    });

    $('#bulkAddSelectedBtn').on('click', function() {
        const shopId = $('#bulkShopId').val();
        if (!shopId) { showToast('Please select a shop', 'error'); return; }

        const selectedItems = [];
        $('.bulk-item-checkbox:checked').each(function() {
            const row = $(this).closest('tr');
            selectedItems.push({
                item: { id: parseInt($(this).val()) },
                quantity: parseFloat(row.find('.bulk-quantity').val()) || 0,
                originalPrice: parseFloat(row.find('.bulk-original-price').val()) || 0,
                sellPrice: parseFloat(row.find('.bulk-sell-price').val()) || 0,
                status: parseInt(row.find('.bulk-status').val()) || 1
            });
        });
        if (selectedItems.length === 0) return;

        $.ajax({
            url: CONTEXT_PATH + 'shop/items/bulk',
            type: 'POST',
            contentType: 'application/json',
            data: JSON.stringify({ shopId: parseInt(shopId), items: selectedItems }),
            success: function(response) {
                if (response.statusCode === 200) {
                    showToast('Items added successfully', 'success');
                    $('#bulkAddShopItemModal').modal('hide');
                    if (typeof loadShopItems === 'function') loadShopItems(currentPage);
                } else {
                    showToast(response.message || 'Error adding items', 'error');
                }
            },
            error: function(xhr) {
                showToast(xhr?.responseJSON?.message || 'Error adding items', 'error');
            }
        });
    });

    $(".search-select2-modal").select2({
        dropdownParent: $('#bulkAddShopItemModal'),
        ajax: {
            url: CONTEXT_PATH + 'products/search',
            type: 'POST',
            contentType: 'application/json',
            delay: 250,
            data: function(params) {
                return JSON.stringify({ name: params.term, pageNo: params.page || 1 });
            },
            processResults: function(response, params) {
                params.page = params.page || 1;
                return {
                    results: response.results.map(p => ({ id: p.id, text: p.name })),
                    pagination: { more: (params.page * response.pageCount) < response.totalRecords }
                };
            },
            cache: true
        },
        minimumInputLength: 1,
        placeholder: 'Search for products...',
        allowClear: true
    });
});

function loadBulkItems(page) {
    if (bulkIsLoading) return;
    if (bulkCurrentRequest) bulkCurrentRequest.abort();

    bulkIsLoading = true;
    $('#bulkItemsTableBody').html('<tr><td colspan="9" class="text-center"><div class="spinner-border spinner-border-sm"></div> Loading...</td></tr>');

    const payload = {
        name: $('#bulkSearchTerm').val() || null,
        productId: $('#bulkProductId').val() ? parseInt($('#bulkProductId').val()) : null,
        status: $('#bulkStatus').val() ? parseInt($('#bulkStatus').val()) : null,
        pageNo: (page != null) ? (page + 1) : 1,
        limit: $('#bulkLimit').val() ? parseInt($('#bulkLimit').val()) : 10
    };

    bulkCurrentRequest = $.ajax({
        url: CONTEXT_PATH + 'products/items/search',
        type: 'POST',
        contentType: 'application/json',
        data: JSON.stringify(payload),
        success: function(response) {
            const items = response?.results ?? response?.data ?? response?.items ?? [];
            const pageNo = response?.pageNo ?? response?.pageNumber ?? response?.page ?? (payload.pageNo || 1);
            const totalPage = response?.totalPage ?? response?.totalPages ?? response?.totalPageCount ?? 1;
            const totalRecord = response?.totalRecord ?? response?.totalRecords ?? response?.total ?? (items.length || 0);

            renderBulkItemsTable(items, page, pageNo);
            updateBulkPageInfo(items.length, totalRecord, pageNo, totalPage);
            setupBulkPagination(pageNo - 1, totalPage);
            bulkIsLoading = false;
            bulkCurrentRequest = null;
        },
        error: function(xhr, status, err) {
            if (status !== 'abort') {
                const msg = xhr?.responseJSON?.message || err || 'Error loading items';
                $('#bulkItemsTableBody').html(`<tr><td colspan="9" class="text-center text-danger">${escapeHtml(msg)}</td></tr>`);
            }
            bulkIsLoading = false;
            bulkCurrentRequest = null;
        }
    });
}

function renderBulkItemsTable(items, requestedPage, pageNoFromServer) {
    const tbody = $('#bulkItemsTableBody');
    tbody.empty();
    if (!items || items.length === 0) {
        tbody.append('<tr><td colspan="9" class="text-center text-muted">No items found</td></tr>');
        return;
    }

    const limit = parseInt($('#bulkLimit').val() || '10', 10);
    const pageIndex = pageNoFromServer ? (pageNoFromServer - 1) : (requestedPage || 0);

    items.forEach((item, idx) => {
        const rowNo = pageIndex * limit + (idx + 1);
        tbody.append(`
            <tr>
                <td><input type="checkbox" class="bulk-item-checkbox" value="${item.id}"></td>
                <td>${rowNo}</td>
                <td>${escapeHtml(item.name ?? '-')} ${item.nameMm ? `<br><small>${escapeHtml(item.nameMm)}</small>` : ''}</td>
                <td>${escapeHtml(item.code ?? '-')}</td>
                <td>${escapeHtml(item.productDTO?.name ?? '-')}</td>
                <td><input type="number" class="form-control form-control-sm bulk-quantity" value="0" min="0" step="1"></td>
                <td><input type="number" class="form-control form-control-sm bulk-original-price" value="${item.originalPrice}" min="0" step="0.01"></td>
                <td><input type="number" class="form-control form-control-sm bulk-sell-price" value="${item.sellPrice}" min="0" step="0.01"></td>
                <td>
                    <select class="form-select form-select-sm bulk-status">
                        <option value="1" selected>Active</option>
                        <option value="2">Inactive</option>
                    </select>
                </td>
            </tr>
        `);
    });

    $('.bulk-item-checkbox').on('change', function() {
        const anyChecked = $('.bulk-item-checkbox:checked').length > 0;
        $('#bulkAddSelectedBtn').prop('disabled', !anyChecked);
        const total = $('.bulk-item-checkbox').length;
        const checked = $('.bulk-item-checkbox:checked').length;
        $('#bulkSelectAll').prop('checked', total > 0 && checked === total);
        $('#bulkSelectAll').prop('indeterminate', checked > 0 && checked < total);
    });
}

function updateBulkPageInfo(pageCount, totalRecord, pageNo, totalPage) {
    $('#bulkPageInfo').text(`Showing ${pageCount} of ${totalRecord} items · Page ${pageNo} of ${totalPage}`);
}

function setupBulkPagination(activePageZeroBased, totalPageCount) {
    if (!totalPageCount || totalPageCount <= 1) {
        $('#bulkPagination').empty();
        bulkPaginationInitialized = false;
        return;
    }
    $('#bulkPagination').twbsPagination('destroy');
    $('#bulkPagination').twbsPagination({
        totalPages: totalPageCount,
        visiblePages: 5,
        startPage: (activePageZeroBased != null) ? (activePageZeroBased + 1) : 1,
        first: 'First', prev: 'Prev', next: 'Next', last: 'Last',
        onPageClick: function(event, page) { if (!bulkIsLoading) loadBulkItems(page - 1); }
    });
    bulkPaginationInitialized = true;
}