$(document).ready(function() {
   /* $('.datepicker').flatpickr({
        dateFormat: "Y-m-d",
        allowInput: true
    });*/

    $('#customerSelect').select2({
        ajax: {
            url: CONTEXT_PATH + 'customers/search',
            type: 'POST',
            contentType: 'application/json',
            delay: 250,
            data: function(params) {
                var searchData = {
                    name: params.term,
                    pageNo: params.page || 1
                };
                return JSON.stringify(searchData);
            },
            processResults: function(response, params) {
                params.page = params.page || 1;
                return {
                    results: response.results.map(function(customer) {
                        return {
                            id: customer.id,
                            text: customer.name + ' (' + customer.email + ')'
                        };
                    }),
                    pagination: {
                        more: (params.page * response.pageCount) < response.totalRecords
                    }
                };
            },
            cache: true
        },
        minimumInputLength: 1,
        placeholder: 'Search by name, email or phone',
        allowClear: true
    });

    $('#customerSelect').on('change', function() {
        var selectedVal = $(this).val();
        $('#customerIdField').val(selectedVal || '');
        if (!selectedVal) {
            $('#customerIdField').val('');
        }
    });

    var initialCustomerId = $('#customerIdField').val();
    if (initialCustomerId) {
    }

    $('#searchBtn').off('click').on('click', function() {
        loadOrders(0);
    });
    $('#resetBtn').off('click').on('click', function() {
        $('#searchForm')[0].reset();
        $('#customerSelect').val(null).trigger('change');
        $('#customerIdField').val('');
        $('.datepicker').val('');
        loadOrders(0);
    });

    $('#searchForm').on('keypress change', 'input, select', function(e) {
        if (e.type === 'keypress' && e.which === 13) {
            e.preventDefault();
            loadOrders(0);
        } else if (e.type === 'change' && $(this).attr('id') === 'limit') {
            loadOrders(0);
        }
    });

    loadOrders(0);
});

function buildSearchPayload(page) {
    return {
        code: $('#code').val() || null,
        startDate: $('#startDate').val() || null,
        endDate: $('#endDate').val() || null,
        customerId: $('#customerIdField').val() ? parseIntOrNull($('#customerIdField').val()) : null,
        itemName: $('#itemName').val() || null,
        orderStatus: $('#orderStatus').val() ? parseIntOrNull($('#orderStatus').val()) : null,
        paymentStatus: $('#paymentStatus').val() ? parseIntOrNull($('#paymentStatus').val()) : null,
        pageNo: (page != null) ? (page + 1) : 1,
        limit: $('#limit').length ? parseIntOrNull($('#limit').val()) : 10
    };
}

function parseIntOrNull(v) {
    if (v === null || v === undefined || v === '') return null;
    var n = parseInt(v, 10);
    return isNaN(n) ? null : n;
}

function loadOrders(page) {
    if (isLoading) return;
    if (currentRequest) currentRequest.abort();

    isLoading = true;
    showLoading(true);

    var payload = buildSearchPayload(page);

    currentRequest = $.ajax({
        url: CONTEXT_PATH + 'orders/search',
        type: 'POST',
        contentType: 'application/json',
        data: JSON.stringify(payload),
        success: function(response) {
            if (response.success && response.data) {
                var orders = response.data.results || [];
                var pageNo = response.data.pageNo || 1;
                var totalPage = response.data.totalPage || 1;
                var totalRecord = response.data.totalRecords || 0;

                renderTable(orders, pageNo - 1, pageNo);
                renderCount(orders.length, totalRecord, pageNo, totalPage);
                setupPagination(pageNo - 1, totalPage);

                currentPage = pageNo - 1;
                totalPages = totalPage;
            } else {
                showError('Invalid response structure');
                $('#ordersTableBody').html('<tr><td colspan="8" class="text-center text-danger py-4">Invalid response</td></tr>');
            }
            isLoading = false;
            currentRequest = null;
            showLoading(false);
        },
        error: function(xhr, status, err) {
            if (status !== 'abort') {
                var msg = xhr?.responseJSON?.message || err || 'Error loading orders';
                showError(msg);
                $('#ordersTableBody').html('<tr><td colspan="8" class="text-center text-danger py-4">' + escapeHtml(msg) + '</td></tr>');
            }
            isLoading = false;
            currentRequest = null;
            showLoading(false);
        }
    });
}

function renderTable(orders, requestedPage, pageNoFromServer) {
    var tbody = $('#ordersTableBody');
    tbody.empty();

    if (!orders || orders.length === 0) {
        tbody.append(`
            <tr>
                <td colspan="8" class="text-center text-muted py-4">
                    <i class="fas fa-inbox fa-2x mb-2 d-block"></i>No orders found
                </td>
            </tr>
        `);
        return;
    }

    var limit = parseInt($('#limit').val() || '10', 10);
    var pageIndex = (pageNoFromServer ? (pageNoFromServer - 1) : requestedPage || 0);

    orders.forEach(function(order, idx) {
        var rowNo = (pageIndex * limit) + (idx + 1);

        var customerName = order.customer?.name || '-';
        var customerEmail = order.customer?.email || '';
        var customerDisplay = customerName;
        if (customerEmail) customerDisplay += ' <small class="text-muted">(' + customerEmail + ')</small>';

        var statusClass = order.orderStatusClass || 'bg-secondary';
        var statusText = order.orderStatusDesc || '-';
        var statusHtml = '<span class="badge ' + statusClass + '">' + escapeHtml(statusText) + '</span>';

        var paymentText = order.paymentStatusDesc || '-';
        var paymentHtml = '<span class="badge bg-info">' + escapeHtml(paymentText) + '</span>';

        var detailUrl = CONTEXT_PATH + 'orders/' + order.id + '/details';
        var actionsHtml = `
            <div class="btn-group btn-group-sm">
                <a href="${detailUrl}" class="btn btn-outline-primary btn-sm" title="View Details">
                    <i class="fas fa-eye"></i>
                </a>
            </div>
        `;

        tbody.append(`
            <tr>
                <td>${rowNo}</td>
                <td><a href="${detailUrl}"><strong>${escapeHtml(order.orderCodeNumber || '-')}</strong></a></td>
                <td>${escapeHtml(order.orderDateDesc || '-')}</td>
                <td>${customerDisplay}</td>
                <td class="text-end">${escapeHtml(order.totalAmountDesc || '-')} ${CURRENCY_CODE}</td>
                <td class="text-center">${statusHtml}</td>
                <td class="text-center">${paymentHtml}</td>
                <td>${actionsHtml}</td>
            </tr>
        `);
    });
}

function renderCount(pageCount, totalRecord, pageNo, totalPage) {
    $('#resultCount').text('Showing ' + pageCount + ' of ' + totalRecord + ' orders');
    $('#pageInfo').text('Page ' + Math.max((pageNo || 1), 1) + ' of ' + (totalPage || 1));
}

function setupPagination(activePageZeroBased, totalPageCount) {
    if (!totalPageCount || totalPageCount <= 1) {
        $('#pagination').empty();
        paginationInitialized = false;
        return;
    }

    if (!paginationInitialized || totalPages !== totalPageCount) {
        $('#pagination').twbsPagination('destroy');
        $('#pagination').twbsPagination({
            totalPages: totalPageCount,
            visiblePages: 7,
            startPage: (activePageZeroBased != null) ? (activePageZeroBased + 1) : 1,
            first: 'First',
            prev: 'Prev',
            next: 'Next',
            last: 'Last',
            onPageClick: function(event, page) {
                if (!isLoading) loadOrders(page - 1);
            }
        });
        paginationInitialized = true;
    }
}

function showLoading(show) {
    $('#loadingSpinner').toggleClass('d-none', !show);
    $('#tableContainer').toggleClass('d-none', show);
}

function showError(msg) {
    showToast(msg, 'error');
}

function escapeHtml(unsafe) {
    if (unsafe === null || unsafe === undefined) return '';
    return String(unsafe)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#039;');
}