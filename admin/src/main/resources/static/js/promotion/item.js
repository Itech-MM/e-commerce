const PromotionItemManager = (function($) {
    
    let state = {
        isLoading: false,
        currentRequest: null,
        currentPage: 0,
        paginationInitialized: false,
        loadedOnce: false
    };

    let settings = {
        contextPath: typeof CONTEXT_PATH !== 'undefined' ? CONTEXT_PATH : '/',
        selectors: {
            promotionId: '#promotionId',
            itemsTab: '#items-tab',
            searchBtn: '#itemsSearchBtn',
            searchForm: '#itemsSearchForm',
            searchName: '#itemsSearchName',
            categoryId: '#itemsSearchCategoryId',
            tableBody: '#promotionItemsTableBody',
            pagination: '#itemsPagination',
            pageInfo: '#itemsPageInfo',
            spinner: '#itemsLoadingSpinner',
            tableContainer: '#itemsTableContainer',
            addModal: '#addPromotionItemsModal'
        }
    };

    const REWARD_TYPE_LABELS = {
        1: 'Discount',
        2: 'Cashback',
        3: 'Free Gift',
        4: 'Tiered Reward'
    };

    function init(options) {
        if (options) {
            settings = $.extend(true, {}, settings, options);
        }
        bindEvents();
    }

    function bindEvents() {
        const sel = settings.selectors;

        $(sel.itemsTab).on('shown.bs.tab', function() {
            if (!state.loadedOnce) {
                state.loadedOnce = true;
                loadPromotionItems(0);
            }
        });

        $(sel.searchBtn).on('click', () => loadPromotionItems(0));
        $(sel.categoryId).on('change', () => loadPromotionItems(0));

        $(sel.searchForm).on('keypress', 'input, select', function(e) {
            if (e.which === 13) {
                e.preventDefault();
                loadPromotionItems(0);
            }
        });

        $(sel.addModal).on('hidden.bs.modal', function() {
            if (state.loadedOnce) {
                loadPromotionItems(state.currentPage);
            }
        });

        $(document).on('click', '.remove-promotion-item-btn', handleRemoveItem);
        $(document).on('click', '.edit-promotion-item-btn', handleEditItem);
    }

	function handleRemoveItem() {
	    const btn = $(this);
	    const id = btn.data('id');

	    $('#confirmRemoveItemBtn').data('id', id);
	    $('#removeItemModal').modal('show');
	}

	$(document).on('click', '#confirmRemoveItemBtn', function() {
	    const confirmBtn = $(this);
	    const id = confirmBtn.data('id');

	    confirmBtn.prop('disabled', true);

	    $.ajax({
	        url: settings.contextPath + 'promotions/items/remove',
	        type: 'POST',
	        data: { id: id },
	        success: function() {
	            showToast('Item removed from promotion.', 'success');
	            $('#removeItemModal').modal('hide');
	            loadPromotionItems(state.currentPage);
	        },
	        error: function(xhr) {
	            showToast(xhr?.responseJSON?.message || 'Error removing item.', 'error');
	        },
	        complete: function() {
	            confirmBtn.prop('disabled', false);
	        }
	    });
	});

	function handleEditItem() {
	    const btn = $(this);
	    const rowData = btn.closest('tr').data('item-data');
	    const promotionId = $(settings.selectors.promotionId).val();

	    if (typeof BulkRewardManager !== 'undefined' && BulkRewardManager.openExternalEdit) {
	        BulkRewardManager.openExternalEdit(rowData.itemId, rowData.rewardType, rowData.rewardConfig, function(updatedType, updatedConfig) {
	            const payload = [{
	                promotionId: parseInt(promotionId, 10),
	                itemId: parseInt(rowData.itemId, 10),
	                rewardType: parseInt(updatedType, 10), 
	                sequence: parseInt(rowData.sequence || 0, 10),
	                rewardConfig: updatedConfig
	            }];

	            $.ajax({
	                url: settings.contextPath + 'promotions/items/bulk',
	                type: 'POST',
	                contentType: 'application/json',
	                data: JSON.stringify(payload),
	                success: function() {
	                    showToast('Item configuration updated successfully.', 'success');
	                    loadPromotionItems(state.currentPage);
	                },
	                error: function(xhr) {
	                    showToast(xhr?.responseJSON?.message || 'Error updating item configuration.', 'error');
	                }
	            });
	        });
	    }
	}

    function loadPromotionItems(page) {
        const promotionId = $(settings.selectors.promotionId).val();
        if (!promotionId || state.isLoading) return;
        if (state.currentRequest) state.currentRequest.abort();

        state.isLoading = true;
        showItemsLoading(true);

        const sel = settings.selectors;
        const payload = {
            promotionId: parseInt(promotionId, 10),
            name: $(sel.searchName).val() || null,
            categoryId: $(sel.categoryId).val() ? parseInt($(sel.categoryId).val(), 10) : null,
            pageNo: page + 1,
            limit: 10
        };

        state.currentRequest = $.ajax({
            url: `${settings.contextPath}promotions/${promotionId}/items/search`,
            type: 'POST',
            contentType: 'application/json',
            data: JSON.stringify(payload),
            success: function(response) {
                const items = response?.results || [];
                const pageNoFromServer = response?.pageNo || 1;
                const totalPage = response?.totalPage || 1;
                const totalRecord = response?.totalRecords || 0;

                renderPromotionItemsTable(items, page, pageNoFromServer);
                updateItemsPageInfo(items.length, totalRecord, pageNoFromServer, totalPage);
                setupItemsPagination(pageNoFromServer - 1, totalPage);

                state.isLoading = false;
                state.currentRequest = null;
                showItemsLoading(false);
            },
            error: function(xhr, status, err) {
                if (status !== 'abort') {
                    $(sel.tableBody).html(`<tr><td colspan="7" class="text-center text-danger">Failed to load promotion items: ${escapeHtml(err)}</td></tr>`);
                }
                state.isLoading = false;
                state.currentRequest = null;
                showItemsLoading(false);
            }
        });
    }

    function renderPromotionItemsTable(items, requestedPage, pageNoFromServer) {
        const tbody = $(settings.selectors.tableBody);
        tbody.empty();

        if (!items || items.length === 0) {
            tbody.append('<tr><td colspan="7" class="text-center text-muted py-4">No items assigned to this promotion yet</td></tr>');
            return;
        }

        items.forEach((pi, idx) => {
            const limit = 10;
            const pageIndex = pageNoFromServer ? (pageNoFromServer - 1) : (requestedPage || 0);
            const rowNo = pageIndex * limit + (idx + 1);

            const rewardLabel = pi.rewardTypeLabel || REWARD_TYPE_LABELS[pi.rewardType] || '-';
            const configSummary = formatRewardConfigSummary(pi.rewardType, pi.rewardConfig);

            const rowHtml = `
                <tr>
                    <td class="text-muted">${rowNo}</td>
                    <td><span class="fw-bold text-dark">${escapeHtml(pi.itemName || '-')}</span></td>
                    <td class="small fw-semibold">${escapeHtml(pi.itemCode || '-')}</td>
                    <td>${escapeHtml(rewardLabel)}</td>
                    <td class="small text-muted">${configSummary}</td>
                    <td >
                        <div class="d-flex gap-1 align-items-center">
						
						<button type="button" class="btn btn-sm btn-outline-primary edit-promotion-item-btn me-1" title="Edit configuration">
						                            <i class="fas fa-edit"></i>
						                        </button>
						                        <button type="button" class="btn btn-sm btn-outline-danger remove-promotion-item-btn" data-id="${pi.id}" title="Remove from promotion">
						                            <i class="fas fa-trash-alt"></i>
						                        </button>
						
						</div>
                    </td>
                </tr>
            `;
            const rowEl = $(rowHtml);
            rowEl.data('item-data', pi);
            tbody.append(rowEl);
        });
    }

    function formatRewardConfigSummary(type, config) {
        if (!config) return '-';
        try {
            switch (parseInt(type, 10)) {
                case 1:
                    return `${config.cashValue ? config.cashValue + ' ' + (config.currency || 'MMK') : ''}${config.loyaltyPoints ? ' / ' + config.loyaltyPoints + ' pts' : ''}`.trim() || '-';
                case 2:
                    return config.discountMethod === 'PERCENTAGE'
                        ? `${config.discountValue || 0}%${config.maxDiscountLimit ? ' (max ' + config.maxDiscountLimit + ')' : ''}`
                        : `${config.discountValue || 0} fixed`;
                case 3:
                    return `${escapeHtml(config.giftItemSku || '-')} × ${config.quantity || 0}`;
                case 4:
                    return (config.tiers || []).map(t => `${t.minQty}+ → ${t.discountPercent}%`).join(', ') || '-';
                default:
                    return '-';
            }
        } catch (e) {
            return '-';
        }
    }

    function updateItemsPageInfo(pageCount, totalRecord, pageNo, totalPage) {
        $(settings.selectors.pageInfo).text(`Showing ${pageCount} of ${totalRecord} items · Page ${pageNo} of ${totalPage}`);
    }

    function setupItemsPagination(activePageZeroBased, totalPageCount) {
        const pagEl = $(settings.selectors.pagination);
        if (!totalPageCount || totalPageCount <= 1) {
            pagEl.empty();
            state.paginationInitialized = false;
            return;
        }

        if (!state.paginationInitialized || state.currentPage !== activePageZeroBased) {
            state.currentPage = activePageZeroBased;
            pagEl.twbsPagination('destroy');
            pagEl.twbsPagination({
                totalPages: totalPageCount,
                visiblePages: 5,
                startPage: activePageZeroBased + 1,
                first: 'First',
                prev: 'Prev',
                next: 'Next',
                last: 'Last',
                onPageClick: function(event, page) {
                    if (!state.isLoading) loadPromotionItems(page - 1);
                }
            });
            state.paginationInitialized = true;
        }
    }

    function showItemsLoading(show) {
        $(settings.selectors.spinner).toggleClass('d-none', !show);
        $(settings.selectors.tableContainer).toggleClass('d-none', show);
    }

    function escapeHtml(unsafe) {
        if (!unsafe) return '';
        return unsafe.toString()
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;")
            .replace(/'/g, "&#039;");
    }

    return {
        init: init,
        refresh: () => loadPromotionItems(state.currentPage)
    };

})(jQuery);