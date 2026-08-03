let isLoading = false;
let currentRequest = null;
let paginationInitialized = false;
let selectedIds = new Set();

$(document).ready(function() {

    loadShopItems(0);

    $('#searchBtn').off('click').on('click', () => loadShopItems(0));
    $('#resetBtn').off('click').on('click', () => {
        $('#searchForm')[0].reset();
        $(".search-select2").val(null).trigger('change');
        loadShopItems(0);
    });

    $('#searchForm').on('keypress change', 'input, select', function(e) {
        if (e.type === 'keypress' && e.which === 13) {
            e.preventDefault();
            loadShopItems(0);
        } else if (e.type === 'change' && $(this).attr('id') === 'limit') {
            loadShopItems(0);
        }
    });

    $('#selectAllCheckbox').on('change', function() {
        const isChecked = $(this).prop('checked');
        $('.item-checkbox').prop('checked', isChecked).trigger('change');
    });

    $('#bulkDeleteBtn').on('click', function() {
        if (selectedIds.size === 0) return;
        $('#bulkDeleteCount').text(selectedIds.size);
        $('#bulkDeleteShopItemModal').modal('show');
    });

    $('#confirmBulkDeleteBtn').on('click', function() {
        if (selectedIds.size === 0) return;
        const ids = Array.from(selectedIds).join(',');
        $.ajax({
            url: CONTEXT_PATH + 'shop/items/bulk-delete',
            type: 'POST',
            data: { ids: ids },
            success: function(response) {
                if (response.statusCode === 200) {
                    showToast(response.message || 'Items deleted successfully', 'success');
                    $('#bulkDeleteShopItemModal').modal('hide');
                    selectedIds.clear();
                    updateBulkDeleteButtonState();
                    loadShopItems(currentPage);
                } else {
                    showToast(response.message || 'Error deleting items', 'error');
                }
            },
            error: function(xhr) {
                const msg = xhr?.responseJSON?.message || 'Error deleting items';
                showToast(msg, 'error');
            }
        });
    });

    $(".search-select2").select2({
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

    $('#shopItemForm').submit(function(e) {
        e.preventDefault();
        var formData = {
            id: $('#itemId').val(),
            shop: { id: $('#modalShopId').val() },
            item: { id: $('#itemIdHidden').val() },
            quantity: $('#shopItemForm input[name="quantity"]').val(),
            originalPrice: $('#shopItemForm input[name="originalPrice"]').val(),
            sellPrice: $('#shopItemForm input[name="sellPrice"]').val(),
            status: $('#shopItemForm select[name="status"]').val()
        };
        $.ajax({
            url: CONTEXT_PATH + 'shop/items/save',
            type: 'POST',
            contentType: 'application/json',
            data: JSON.stringify(formData),
            success: function(response) {
                if (response.success) {
                    showToast('Saved successfully', 'success');
                    $('#addEditShopItemModal').modal('hide');
                    setTimeout(() => loadShopItems(0), 300);
                } else {
                    showToast(response.message, 'error');
                }
            },
            error: function() { showToast('Error saving item', 'error'); }
        });
    });

    $('#addEditShopItemModal').on('hidden.bs.modal', function() {
        $('#shopItemForm')[0].reset();
        $('#itemId').val('');
        $('#modalShopId').val('');
        $('#itemSelect').val(null).trigger('change');
        $('#modalTitle').text('Add Shop Item');
    });
});

function buildSearchPayload(page) {
    return {
        searchTerm: $('#searchTerm').val() || null,
        shopId: $('#mainShopSelect').val() ? parseInt($('#mainShopSelect').val()) : null,
        productId: $('#productId').val() ? parseInt($('#productId').val()) : null,
        status: $('#status').val() ? parseInt($('#status').val()) : null,
        pageNo: (page != null) ? (page + 1) : 1,
        limit: $('#limit').val() ? parseInt($('#limit').val()) : 10
    };
}

function loadShopItems(page) {
    if (isLoading) return;
    if (currentRequest) currentRequest.abort();

    isLoading = true;
    showLoading(true);

    const payload = buildSearchPayload(page);
    currentRequest = $.ajax({
        url: CONTEXT_PATH + 'shop/items/search',
        type: 'POST',
        contentType: 'application/json',
        data: JSON.stringify(payload),
        success: function(response) {
            const items = response?.data?.results ?? [];
            const pageNoZeroBased = response?.data?.pageNo ?? (payload.pageNo ? payload.pageNo - 1 : 0);
            const totalPage = response?.data?.totalPage ?? 1;
            const totalRecord = response?.data?.totalRecord ?? (items.length || 0);

            renderTable(items, page, pageNoZeroBased);
            renderCount(items.length, totalRecord, pageNoZeroBased + 1, totalPage);
            setupPagination(pageNoZeroBased, totalPage);

            currentPage = pageNoZeroBased;
            totalPages = totalPage;
            isLoading = false;
            currentRequest = null;
            showLoading(false);
        },
        error: function(xhr, status, err) {
            if (status !== 'abort') {
                const msg = xhr?.responseJSON?.message || err || 'Error loading shop items';
                showError(msg);
                $('#shopItemsTableBody').html(`<tr><td colspan="11" class="text-center text-danger py-4">${escapeHtml(msg)}</td></tr>`);
            }
            isLoading = false;
            currentRequest = null;
            showLoading(false);
        }
    });
}

function renderTable(items, requestedPage, pageNoFromServer) {
    const tbody = $('#shopItemsTableBody');
    tbody.empty();
    selectedIds.clear();
    $('#selectAllCheckbox').prop('checked', false).prop('indeterminate', false);
    $('#bulkDeleteBtn').prop('disabled', true).html('<i class="fas fa-trash-alt me-1"></i> Delete Selected');

    if (!items || items.length === 0) {
        tbody.append(`<tr><td colspan="11" class="text-center text-muted py-4"><i class="fas fa-inbox fa-2x mb-2 d-block"></i>No shop items found</td></tr>`);
        return;
    }

    const limit = parseInt($('#limit').val() || '10', 10);
    const pageIndex = pageNoFromServer || 0;

    items.forEach((item, idx) => {
        const rowNo = pageIndex * limit + (idx + 1);
        const itemName = item.item?.name ?? item.itemName ?? '-';
        const color = item.item?.colorTemplateDTO?.name ?? '-';
        const size = item.item?.sizeTemplateItemDTO?.name ?? '-';
        const quantity = item.quantity ?? 0;
        const originalPrice = item.originalPrice ?? '-';
        const sellPrice = item.sellPrice ?? '-';
        const shopName = item.shop?.displayName ?? '-';
        const productId = item.item?.productDTO?.id ?? '0';
        const statusHtml = (item.status === 1) ? '<span class="badge bg-success">Active</span>' :
                           (item.status === 2) ? '<span class="badge bg-secondary">Inactive</span>' :
                           '<span class="text-muted">-</span>';

        let actionButtons = '';
        if (canEdit) actionButtons += `<button type="button" class="btn btn-outline-primary btn-sm" onclick="editShopItem(${item.id})"><i class="fas fa-edit"></i></button>`;
        if (canDelete) actionButtons += `<button type="button" class="btn btn-outline-danger btn-sm ms-1" onclick="openDeleteShopItemModal(${item.id})"><i class="fas fa-trash"></i></button>`;
        if (!canEdit && !canDelete) actionButtons = '<span class="text-muted">No actions</span>';

        tbody.append(`
            <tr>
                <td><input type="checkbox" class="item-checkbox" value="${item.id}"></td>
                <td>${rowNo}</td>
                <td><a href="${CONTEXT_PATH}product/${productId}/items/${item.item?.id}/edit">${escapeHtml(itemName)}</a></td>
                <td>${escapeHtml(shopName)}</td>
                <td>${escapeHtml(color)}</td>
                <td>${escapeHtml(size)}</td>
                <td>${escapeHtml(quantity)}</td>
                <td>${escapeHtml(originalPrice)}</td>
                <td>${escapeHtml(sellPrice)}</td>
                <td>${statusHtml}</td>
                <td><div class="btn-group btn-group-sm">${actionButtons}</div></td>
            </tr>
        `);
    });

    $('.item-checkbox').on('change', function() {
        const id = parseInt($(this).val());
        if ($(this).prop('checked')) selectedIds.add(id);
        else selectedIds.delete(id);
        updateBulkDeleteButtonState();
    });
}

function updateBulkDeleteButtonState() {
    const count = selectedIds.size;
    const $btn = $('#bulkDeleteBtn');
    if ($btn.length) {
        $btn.prop('disabled', count === 0);
        $btn.html(`<i class="fas fa-trash-alt me-1"></i> Delete Selected (${count})`);
        const total = $('.item-checkbox').length;
        const checked = $('.item-checkbox:checked').length;
        $('#selectAllCheckbox').prop('checked', total > 0 && checked === total);
        $('#selectAllCheckbox').prop('indeterminate', checked > 0 && checked < total);
    }
}

function renderCount(pageCount, totalRecord, pageNo, totalPage) {
    $('#resultCount').text(`Showing ${pageCount} of ${totalRecord} items`);
    $('#pageInfo').text(`Page ${Math.max((pageNo || 1), 1)} of ${totalPage || 1}`);
}

function setupPagination(activePageZeroBased, totalPageCount) {
    if (!totalPageCount || totalPageCount <= 1) {
        if ($('#pagination').data('twbsPagination')) {
            $('#pagination').twbsPagination('destroy');
        }
        $('#pagination').empty();
        paginationInitialized = false;
        return;
    }
    if (!paginationInitialized || totalPages !== totalPageCount) {
        if ($('#pagination').data('twbsPagination')) {
            $('#pagination').twbsPagination('destroy');
        }
        $('#pagination').twbsPagination({
            totalPages: totalPageCount,
            visiblePages: 7,
            startPage: (activePageZeroBased != null) ? (activePageZeroBased + 1) : 1,
            first: 'First', prev: 'Prev', next: 'Next', last: 'Last',
            onPageClick: function(event, page) { if (!isLoading) loadShopItems(page - 1); }
        });
        paginationInitialized = true;
    }
}

function editShopItem(id) {
    $.get(CONTEXT_PATH + 'shop/items/' + id, function(response) {
        const data = response?.data ?? {};
        if (response?.success) {
            $('#itemId').val(data.id);
            $('#item-name-modal').val(data.item?.name ?? '');
            $('#itemIdHidden').val(data.item?.id);
            $('#modalShopId').val(data.shop?.id);
            $('#itemSelect').val(data.item?.id).trigger('change');
            $('#shopItemForm input[name="quantity"]').val(data.quantity);
            $('#shopItemForm input[name="originalPrice"]').val(data.originalPrice);
            $('#shopItemForm input[name="sellPrice"]').val(data.sellPrice);
            $('#shopItemForm select[name="status"]').val(data.status);
            $('#modalTitle').text('Edit Shop Item');
            $('#addEditShopItemModal').modal('show');
        } else {
            showToast(response?.message || 'Failed to load item details', 'error');
        }
    }).fail(() => showToast('Error loading item details', 'error'));
}

function openDeleteShopItemModal(id) {
    $('#deleteShopItemForm').attr('action', CONTEXT_PATH + 'shop/item/delete?id=' + id);
    $('#deleteShopItemModal').modal('show');
}

function showLoading(show) {
    $('#loadingSpinner').toggleClass('d-none', !show);
    $('#tableContainer').toggleClass('d-none', show);
}

function showError(msg) { showToast(msg, 'error'); }

function escapeHtml(unsafe) {
    if (unsafe === null || unsafe === undefined) return '';
    return String(unsafe)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#039;');
}