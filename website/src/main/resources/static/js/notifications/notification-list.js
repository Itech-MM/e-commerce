$(document).ready(function() {
    let currentPage = 0;
    let totalPages = 1;
    const pageSize = 10;
    let isLoading = false;
    let currentRequest = null;

    const currencyCode = typeof CURRENCY_CODE !== 'undefined' ? CURRENCY_CODE : 'MMK';

    const orderStatusClassMap = {
        1: 'finished',
        2: 'pending',
        3: 'delivery',
        4: 'ship',
        5: 'cancel'
    };
    const paymentStatusClassMap = {
        1: 'paid',
        2: 'unpaid'
    };

    loadOrders(0);

    $('#searchBtn').click(function() { loadOrders(0); });
    $('#resetBtn').click(function() {
        $('#searchCode').val('');
        $('#searchStartDate').val('');
        $('#searchEndDate').val('');
        loadOrders(0);
    });

    $('#searchForm input').keypress(function(e) {
        if (e.which === 13) {
            e.preventDefault();
            loadOrders(0);
        }
    });

    function loadOrders(page) {
        if (isLoading) return;
        if (currentRequest) currentRequest.abort();

        showLoading(true);
        isLoading = true;

        const searchData = {
            code: $('#searchCode').val(),
            startDate: $('#searchStartDate').val() || null,
            endDate: $('#searchEndDate').val() || null,
            pageNo: page,
            limit: pageSize
        };

        currentRequest = $.ajax({
            url: window.CONTEXT_PATH + 'customer-page/notifications/search',
            type: 'POST',
            contentType: 'application/json',
            data: JSON.stringify(searchData),
            success: function(resp) {
                if (resp.success) {
                    const data = resp.data;
                    renderOrders(data.results);
                    updatePagination(data.pageNo, data.totalPage);
                    updateResultInfo(data.pageCount, data.totalRecords);
                    currentPage = data.pageNo;
                    totalPages = data.totalPage;
                } else {
                    showError(resp.message || 'Error loading orders');
                }
                showLoading(false);
                isLoading = false;
                currentRequest = null;
            },
            error: function(xhr, status) {
                showLoading(false);
                isLoading = false;
                currentRequest = null;
                if (status !== 'abort') {
                    showError('Error loading orders');
                }
            }
        });
    }

    function renderOrders(orders) {
        const container = $('#notiList');
        container.empty();

        if (!orders || orders.length === 0) {
            container.html(`
                <div class="text-center py-5 text-muted">
                    <i class="fas fa-shopping-bag fa-3x mb-3 opacity-50"></i>
                    <p>No orders found.</p>
                </div>
            `);
            return;
        }

		orders.forEach(order => {
		    const orderStatusText = order.orderStatusDesc || 'Unknown';
		    const orderStatusIcon = order.orderStatusIconClass || 'fas fa-tag';
		    const orderStatusClass = orderStatusClassMap[order.orderStatus] || 'secondary';
		    const paymentStatusText = order.paymentStatusDesc || 'Unknown';
		    const paymentStatusClass = paymentStatusClassMap[order.paymentStatus] || 'secondary';

		    const totalAmountFormatted = order.totalAmountDesc ? `${order.totalAmountDesc} ${currencyCode}` : formatMoney(order.totalAmount);
		    const orderDateFormatted = order.orderDateDesc || formatDate(order.orderDate);

			const detailUrl = CONTEXT_PATH + "customer-page/notifications/"+ escapeHtml(order.orderCodeNumber);
			
		    const card = $(`
		        <div class="order-card mb-3">
		            <div class="order-header" data-order-id="${order.id}">
		                <div class="row align-items-center">
		                    <div class="col-md-4 col-6">
		                        <div class="fw-semibold text-truncate">${escapeHtml(order.orderCodeNumber)}</div>
		                        <div class="small text-muted">${escapeHtml(orderDateFormatted)}</div>
		                    </div>
		                    <div class="col-md-4 col-6 text-md-start">
		                        <span class="order-summary-total">${escapeHtml(totalAmountFormatted)}</span>
		                    </div>
		                    <div class="col-md-4 col-12 text-md-end mt-2 mt-md-0">
		                        <div class="d-flex flex-wrap justify-content-md-end gap-2">
		                        	<a href="${detailUrl}" class="status-badge bg-primary">
										<i class="fas fa-eye text-white"></i>
									</a>    
								
									<span class="status-badge ${orderStatusClass}">
		                                <i class="${orderStatusIcon}"></i>
		                            </span>
		                            <span class="status-badge ${paymentStatusClass}">
		                                <i class="fas fa-credit-card me-1"></i>${escapeHtml(paymentStatusText)}
		                            </span>
		                            <i class="fas fa-chevron-down expand-icon ms-2"></i>
		                        </div>
		                    </div>
		                </div>
		            </div>
		            <div class="order-body" style="display: none;">
		                <div class="order-items">
		                    <div class="row g-3">
		                        ${renderOrderItems(order.orderItems)}
		                    </div>
		                </div>
		            </div>
		        </div>
		    `);
		    container.append(card);
		});

        $('.order-header').off('click').on('click', function() {
            const body = $(this).next('.order-body');
            const parentCard = $(this).closest('.order-card');
            if (body.is(':visible')) {
                body.slideUp(200);
                parentCard.removeClass('expanded');
            } else {
                body.slideDown(200);
                parentCard.addClass('expanded');
            }
        });
    }

    function renderOrderItems(items) {
        if (!items || items.length === 0) {
            return '<div class="col-12 text-muted">No items</div>';
        }
        let html = '';
        items.forEach(item => {
            const itemName = item.itemDTO?.name || 'Product';
            const color = item.itemDTO?.colorTemplateDTO?.name || '';
            const size = item.itemDTO?.sizeTemplateItemDTO?.name || '';
            const image = item.itemImage || '';
            const qty = item.quantity || 1;
            const price = item.price || 0;
            const subtotal = item.subtotal || 0;

            const priceFormatted = item.priceDesc ? `${item.priceDesc} ${currencyCode}` : formatMoney(price);
            const subtotalFormatted = item.subtotalDesc ? `${item.subtotalDesc} ${currencyCode}` : formatMoney(subtotal);

            html += `
                <div class="col-md-6">
                    <div class="d-flex gap-3 align-items-start">
                        <img src="${escapeHtml(image)}" class="order-item-img" alt="Product">
                        <div class="flex-grow-1">
                            <div class="fw-semibold">${escapeHtml(itemName)}</div>
                            <div class="small text-muted">
                                ${color ? `<span>Color: ${escapeHtml(color)}</span>` : ''}
                                ${size ? `<span>Size: ${escapeHtml(size)}</span>` : ''}
                            </div>
                            <div class="small mt-1">
                                Qty: ${qty} × ${escapeHtml(priceFormatted)}
                            </div>
                        </div>
                        <div class="fw-semibold">${escapeHtml(subtotalFormatted)}</div>
                    </div>
                </div>
            `;
        });
        return html;
    }

    function updatePagination(newCurrentPage, newTotalPages) {
        if (totalPages !== newTotalPages || currentPage !== newCurrentPage) {
            totalPages = newTotalPages;
            currentPage = newCurrentPage;
            if ($('#pagination').data('twbs-pagination')) {
                $('#pagination').twbsPagination('destroy');
            }
            if (totalPages > 0) {
                $('#pagination').twbsPagination({
                    totalPages: totalPages,
                    visiblePages: 5,
                    startPage: currentPage + 1,
                    first: 'First',
                    prev: 'Previous',
                    next: 'Next',
                    last: 'Last',
                    onPageClick: function(event, page) {
                        if (!isLoading) {
                            loadOrders(page - 1);
                        }
                    }
                });
            } else {
                $('#pagination').empty();
            }
        }
    }

    function updateResultInfo(pageCount, totalRecords) {
        const info = `Showing ${pageCount} of ${totalRecords} orders`;
        $('#resultInfo').text(info);
    }

    function formatMoney(amount, decimals = 2) {
        if (amount === undefined || amount === null || isNaN(parseFloat(amount))) {
            return `0.00 ${currencyCode}`;
        }
        const num = parseFloat(amount);
        const formatted = num.toLocaleString(undefined, {
            minimumFractionDigits: decimals,
            maximumFractionDigits: decimals
        });
        return `${formatted} ${currencyCode}`;
    }

    function formatDate(dateStr) {
        if (!dateStr) return '';
        const date = new Date(dateStr);
        return date.toLocaleDateString();
    }

    function showLoading(show) {
        if (show) {
            $('#loadingSpinner').removeClass('d-none');
            $('#ordersList').addClass('d-none');
        } else {
            $('#loadingSpinner').addClass('d-none');
            $('#ordersList').removeClass('d-none');
        }
    }

    function escapeHtml(str) {
        if (!str) return '';
        return str.replace(/[&<>]/g, function(m) {
            if (m === '&') return '&amp;';
            if (m === '<') return '&lt;';
            if (m === '>') return '&gt;';
            return m;
        });
    }

    function showError(msg) {
        alert(msg);
    }
});