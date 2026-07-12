const BulkRewardManager = (function ($) {
    const RewardTypes = {
        DISCOUNT: 1,
        CASHBACK: 2,
        FREE_GIFT: 3,
        TIERED: 4
    };

    let state = {
        isLoading: false,
        currentRequest: null,
        itemRewardStates: {},
        currentPage: 0,
        paginationInitialized: false,
        editContext: null
    };

    let settings = {
        contextPath: typeof CONTEXT_PATH !== 'undefined' ? CONTEXT_PATH : '/',
        selectors: {
            promotionId: '#promotionId',
            searchBtn: '#bulkSearchBtn',
            searchForm: '#bulkSearchForm',
            searchTerm: '#bulkSearchTerm',
            categoryId: '#bulkProductCategoryId',
            limit: '#bulkLimit',
            selectAll: '#bulkSelectAll',
            tableBody: '#bulkItemsTableBody',
            addSelectedBtn: '#bulkAddSelectedBtn',
            configModal: '#rewardConfigModal',
            targetItemId: '#configTargetItemId',
            saveConfigBtn: '#saveRewardConfigBtn',
            addTierBtn: '#addTierRowBtn',
            tieredContainer: '#tieredRulesContainer',
            pagination: '#bulkPagination',
            pageInfo: '#bulkPageInfo',
            spinner: '#bulkLoadingSpinner',
            tableContainer: '#bulkTableContainer'
        }
    };

    function init(options) {
        if (options) {
            settings = $.extend(true, {}, settings, options);
        }

        bindEvents();

        if ($(settings.selectors.promotionId).val()) {
            loadBulkItems(0);
        }
    }

    function bindEvents() {
        const sel = settings.selectors;

        $(sel.searchBtn).on('click', () => loadBulkItems(0));
        $(sel.limit).on('change', () => loadBulkItems(0));

        $(sel.searchForm).on('keypress', 'input, select', function (e) {
            if (e.which === 13) {
                e.preventDefault();
                loadBulkItems(0);
            }
        });

        $(sel.selectAll).on('change', function () {
            const checked = $(this).prop('checked');
            $('.bulk-item-checkbox').prop('checked', checked).trigger('change');
        });

        $(document).on('change', '.bulk-reward-type-select', handleRewardTypeChange);
        $(document).on('click', '.open-config-btn', handleOpenConfigModal);
        $(document).on('click', '.remove-tier-btn', function () { $(this).closest('tr').remove(); });
		$(document).on('change', '#modalRewardTypeSelect', function() {
		    const newType = parseInt($(this).val(), 10);
		    if (isNaN(newType) || newType <= 0) {
		        $('.reward-fields-group').addClass('d-none');
		        return;
		    }

		    $('.reward-fields-group').addClass('d-none');
		    $(`#rewardFields_${newType}`).removeClass('d-none');

		    if (state.editContext) {
		        state.editContext.rewardType = newType;
		    }
		});
		
		
        $(sel.addTierBtn).on('click', () => appendTierRow(null, null));
        $(sel.saveConfigBtn).on('click', handleSaveModalConfig);
        $(sel.addSelectedBtn).on('click', handleSubmitBulkData);
    }

    function handleRewardTypeChange() {
        const row = $(this).closest('tr');
        const itemId = row.find('.bulk-item-checkbox').val();
        const selectedType = parseInt($(this).val(), 10);
        
        state.itemRewardStates[itemId] = { type: selectedType, config: null };
        updateRowConfigButtonState(row, state.itemRewardStates[itemId]);
    }

	function handleOpenConfigModal() {
	    const row = $(this).closest('tr');
	    const itemId = row.find('.bulk-item-checkbox').val();
	    const rewardType = parseInt(row.find('.bulk-reward-type-select').val(), 10);

	    if (isNaN(rewardType) || rewardType <= 0) {
	        showToast('Please select a valid Reward Type rule before configuring properties.', 'error');
	        return;
	    }

	    state.editContext = null;
	    $(settings.selectors.targetItemId).val(itemId);
	    $('.reward-fields-group').addClass('d-none');
	    
	    resetRewardModalInputs();

	    if (!state.itemRewardStates[itemId]) {
	        state.itemRewardStates[itemId] = { type: rewardType, config: null };
	    }

	    $('#modalRewardTypeSelect').val(rewardType).prop('disabled', true);

	    populateRewardModalFields(rewardType, state.itemRewardStates[itemId].config);
	    $(`#rewardFields_${rewardType}`).removeClass('d-none');
	    $(settings.selectors.configModal).modal('show');
	}

	function openExternalEdit(itemId, rewardType, currentConfig, onSaveCallback) {
	    state.editContext = { itemId: itemId, rewardType: rewardType, callback: onSaveCallback };
	    
	    $(settings.selectors.targetItemId).val(itemId);
	    $('.reward-fields-group').addClass('d-none');
	    
	    resetRewardModalInputs();
	    
	    $('#modalRewardTypeSelect').val(rewardType).prop('disabled', false);
	    
	    populateRewardModalFields(rewardType, currentConfig);
	    
	    $(`#rewardFields_${rewardType}`).removeClass('d-none');
	    $(settings.selectors.configModal).modal('show');
	}

	function handleSaveModalConfig() {
	    if (state.editContext) {
	        const activeType = state.editContext.rewardType;
	        const parsedConfig = captureModalConfigData(activeType);
	        if (!parsedConfig) return;
	        
	        // Return both parameters back to the calling controller
	        state.editContext.callback(activeType, parsedConfig);
	        $(settings.selectors.configModal).modal('hide');
	        state.editContext = null;
	        return;
	    }

	    const itemId = $(settings.selectors.targetItemId).val();
	    const row = $(`.bulk-item-checkbox[value="${itemId}"]`).closest('tr');
	    const rewardType = parseInt(row.find('.bulk-reward-type-select').val(), 10);

	    const parsedConfig = captureModalConfigData(rewardType);
	    if (!parsedConfig) return;

	    state.itemRewardStates[itemId] = {
	        type: rewardType,
	        config: parsedConfig
	    };

	    updateRowConfigButtonState(row, state.itemRewardStates[itemId]);
	    $(settings.selectors.configModal).modal('hide');
	}

    function handleSubmitBulkData() {
        const promoId = $(settings.selectors.promotionId).val();
        if (!promoId) return;

        const selectedItems = [];
        let validationPassed = true;

        $('.bulk-item-checkbox:checked').each(function () {
            const row = $(this).closest('tr');
            const itemId = $(this).val();
            const rewardType = parseInt(row.find('.bulk-reward-type-select').val(), 10);
            const sequence = row.find('.bulk-sequence').val();
            const itemState = state.itemRewardStates[itemId];

            if (isNaN(rewardType) || rewardType <= 0) {
                row.find('.bulk-reward-type-select').addClass('is-invalid');
                validationPassed = false;
                return;
            }
            row.find('.bulk-reward-type-select').removeClass('is-invalid');

            if (!itemState || !itemState.config) {
                row.find('.open-config-btn').addClass('btn-outline-danger').removeClass('btn-outline-primary');
                validationPassed = false;
                return;
            }
            row.find('.open-config-btn').removeClass('btn-outline-danger');

            selectedItems.push({
                promotionId: parseInt(promoId, 10),
                itemId: parseInt(itemId, 10),
                rewardType: rewardType,
                sequence: parseInt(sequence || 0, 10),
                rewardConfig: itemState.config
            });
        });

        if (!validationPassed) {
            showToast('Please confirm all designated rule settings selections and ensure parameters are filled.', 'error');
            return;
        }

        if (selectedItems.length === 0) return;

        $.ajax({
            url: settings.contextPath + 'promotions/items/bulk',
            type: 'POST',
            contentType: 'application/json',
            data: JSON.stringify(selectedItems),
            success: function () {
                showToast('Items mapped to campaign workflow settings successfully', 'success');
                $(settings.selectors.selectAll).prop('checked', false);
                loadBulkItems(state.currentPage);
            },
            error: function (xhr) {
                showToast(xhr?.responseJSON?.message || 'Error executing items properties update pipeline.', 'error');
            }
        });
    }

    function loadBulkItems(page) {
        if (state.isLoading) return;
        if (state.currentRequest) state.currentRequest.abort();

        state.isLoading = true;
        showBulkLoading(true);

        const sel = settings.selectors;
        const payload = {
            name: $(sel.searchTerm).val() || null,
            productCategoryId: $(sel.categoryId).val() ? parseInt($(sel.categoryId).val(), 10) : null,
			excludePromotionItem: 1,
            pageNo: page + 1,
            limit: $(sel.limit).val() ? parseInt($(sel.limit).val(), 10) : 10
        };

        state.currentRequest = $.ajax({
            url: settings.contextPath + 'products/items/search',
            type: 'POST',
            contentType: 'application/json',
            data: JSON.stringify(payload),
            success: function (response) {
                const items = response?.results || [];
                const pageNoFromServer = response?.pageNo || 1;
                const totalPage = response?.totalPage || 1;
                const totalRecord = response?.totalRecords || 0;

                renderBulkItemsTable(items, page, pageNoFromServer);
                updateBulkPageInfo(items.length, totalRecord, pageNoFromServer, totalPage);
                setupBulkPagination(pageNoFromServer - 1, totalPage);

                state.isLoading = false;
                state.currentRequest = null;
                showBulkLoading(false);
            },
            error: function (xhr, status, err) {
                if (status !== 'abort') {
                    $(sel.tableBody).html(`<tr><td colspan="9" class="text-center text-danger">Data sync failed: ${escapeHtml(err)}</td></tr>`);
                }
                state.isLoading = false;
                state.currentRequest = null;
                showBulkLoading(false);
            }
        });
    }

    function renderBulkItemsTable(items, requestedPage, pageNoFromServer) {
        const tbody = $(settings.selectors.tableBody);
        tbody.empty();

        if (!items || items.length === 0) {
            tbody.append('<tr><td colspan="9" class="text-center text-muted py-4">No matching stock matrix records found</td></tr>');
            return;
        }

        items.forEach((item, idx) => {
            const limit = parseInt($(settings.selectors.limit).val() || '10', 10);
            const pageIndex = (pageNoFromServer ? (pageNoFromServer - 1) : requestedPage || 0);
            const rowNo = pageIndex * limit + (idx + 1);
            const existingState = state.itemRewardStates[item.id] || { type: '', config: null };

            const row = `
                <tr>
                    <td><input type="checkbox" class="bulk-item-checkbox" value="${item.id}"></td>
                    <td class="text-muted">${rowNo}</td>
                    <td>
                        <span class="fw-bold text-dark">${escapeHtml(item.name || '-')}</span>
                        ${item.nameMm ? `<br><small class="text-muted">${escapeHtml(item.nameMm)}</small>` : ''}
                    </td>
                    <td class="small fw-semibold">${escapeHtml(item.code || '-')}</td>
                    <td class="text-muted">${item.originalPrice || '0.00'}</td>
                    <td class="text-dark fw-bold">${item.sellPrice || '0.00'}</td>
                    <td>
                        <select class="form-select form-select-sm bulk-reward-type-select">
                            <option value="">-- Choose Type --</option>
                            <option value="${RewardTypes.DISCOUNT}" ${existingState.type === RewardTypes.DISCOUNT ? 'selected' : ''}>Discount</option>
                            <option value="${RewardTypes.CASHBACK}" ${existingState.type === RewardTypes.CASHBACK ? 'selected' : ''}>Cashback</option>
                            <option value="${RewardTypes.FREE_GIFT}" ${existingState.type === RewardTypes.FREE_GIFT ? 'selected' : ''}>Free Gift</option>
                            <option value="${RewardTypes.TIERED}" ${existingState.type === RewardTypes.TIERED ? 'selected' : ''}>Tiered Reward</option>
                        </select>
                    </td>
                    <td>
                        <button type="button" class="btn btn-sm w-100 open-config-btn ${existingState.config ? 'btn-success text-white' : 'btn-outline-primary'}">
                            <i class="fas ${existingState.config ? 'fa-check-circle' : 'fa-sliders-h'} me-1"></i>
                            <span>${existingState.config ? 'Configured' : 'Setup Parameters'}</span>
                        </button>
                    </td>
                    <td>
                        <input type="number" class="form-control form-control-sm bulk-sequence" value="0" min="0" style="width: 80px;">
                    </td>
                </tr>
            `;
            tbody.append(row);
        });

        $('.bulk-item-checkbox').on('change', function () {
            const anyChecked = $('.bulk-item-checkbox:checked').length > 0;
            $(settings.selectors.addSelectedBtn).prop('disabled', !anyChecked);
            
            const totalCheckboxes = $('.bulk-item-checkbox').length;
            const checkedCount = $('.bulk-item-checkbox:checked').length;
            $(settings.selectors.selectAll).prop('checked', totalCheckboxes > 0 && checkedCount === totalCheckboxes);
            $(settings.selectors.selectAll).prop('indeterminate', checkedCount > 0 && checkedCount < totalCheckboxes);
        });
    }

    function updateRowConfigButtonState(row, itemState) {
        const btn = row.find('.open-config-btn');
        if (itemState && itemState.config) {
            btn.removeClass('btn-outline-primary btn-outline-danger').addClass('btn-success text-white');
            btn.find('i').removeClass('fa-sliders-h').addClass('fa-check-circle');
            btn.find('span').text('Configured');
        } else {
            btn.removeClass('btn-success text-white btn-outline-danger').addClass('btn-outline-primary');
            btn.find('i').removeClass('fa-check-circle').addClass('fa-sliders-h');
            btn.find('span').text('Setup Parameters');
        }
    }

    function resetRewardModalInputs() {
        $('#cfg_discount_currency').val('MMK');
        $('#cfg_discount_cashValue').val('');
        $('#cfg_discount_loyaltyPoints').val('');
        $('#cfg_discount_expireInDays').val('');
        
        $('#cfg_cashback_method').val('PERCENTAGE');
        $('#cfg_cashback_value').val('');
        $('#cfg_cashback_maxLimit').val('');
        
        $('#cfg_gift_sku').val('');
        $('#cfg_gift_qty').val('');
        $('#cfg_gift_replacement').prop('checked', false);
        
        $(settings.selectors.tieredContainer).empty();
    }

    function populateRewardModalFields(type, config) {
        if (!config) {
            if (type === RewardTypes.TIERED) appendTierRow(null, null);
            return;
        }
        
        switch (type) {
            case RewardTypes.DISCOUNT:
                $('#cfg_discount_currency').val(config.currency || 'MMK');
                $('#cfg_discount_cashValue').val(config.cashValue || '');
                $('#cfg_discount_loyaltyPoints').val(config.loyaltyPoints || '');
                $('#cfg_discount_expireInDays').val(config.expireInDays || '');
                break;
            case RewardTypes.CASHBACK:
                $('#cfg_cashback_method').val(config.discountMethod || 'PERCENTAGE');
                $('#cfg_cashback_value').val(config.discountValue || '');
                $('#cfg_cashback_maxLimit').val(config.maxDiscountLimit || '');
                break;
            case RewardTypes.FREE_GIFT:
                $('#cfg_gift_sku').val(config.giftItemSku || '');
                $('#cfg_gift_qty').val(config.quantity || '');
                $('#cfg_gift_replacement').prop('checked', !!config.allowOutOfStockReplacement);
                break;
            case RewardTypes.TIERED:
                if (config.tiers) {
                    config.tiers.forEach(t => appendTierRow(t.minQty, t.discountPercent));
                }
                break;
        }
    }

    function appendTierRow(minQty, discountPercent) {
        const rowHtml = `
            <tr>
                <td><input type="number" class="form-control form-control-sm tier-minQty" value="${minQty !== null ? minQty : ''}" min="1" step="1"></td>
                <td><input type="number" class="form-control form-control-sm tier-percent" value="${discountPercent !== null ? discountPercent : ''}" min="1" max="100" step="1"></td>
                <td class="text-center"><button type="button" class="btn btn-sm text-danger remove-tier-btn"><i class="fas fa-trash-alt"></i></button></td>
            </tr>
        `;
        $(settings.selectors.tieredContainer).append(rowHtml);
    }

    function captureModalConfigData(type) {
        let configObj = { type: type.toString() };

        if (type === RewardTypes.DISCOUNT) {
            const cashValue = $('#cfg_discount_cashValue').val();
            const loyaltyPoints = $('#cfg_discount_loyaltyPoints').val();

            if (!cashValue && !loyaltyPoints) {
                showToast('Either Cash Value or Loyalty Points must be designated for Discount rules.', 'error');
                return null;
            }
            configObj.currency = $('#cfg_discount_currency').val() || 'MMK';
            configObj.cashValue = cashValue ? parseFloat(cashValue) : null;
            configObj.loyaltyPoints = loyaltyPoints ? parseInt(loyaltyPoints, 10) : null;
            configObj.expireInDays = $('#cfg_discount_expireInDays').val() ? parseInt($('#cfg_discount_expireInDays').val(), 10) : null;
            
        } else if (type === RewardTypes.CASHBACK) {
            const val = $('#cfg_cashback_value').val();
            if (!val || parseFloat(val) <= 0) {
                showToast('Please declare a valid positive Cashback value metric.', 'error');
                return null;
            }
            configObj.discountMethod = $('#cfg_cashback_method').val();
            configObj.discountValue = parseFloat(val);
            const maxLim = $('#cfg_cashback_maxLimit').val();
            configObj.maxDiscountLimit = maxLim ? parseFloat(maxLim) : null;
            
        } else if (type === RewardTypes.FREE_GIFT) {
            const sku = $('#cfg_gift_sku').val();
            const qty = $('#cfg_gift_qty').val();
            if (!sku || !qty || parseInt(qty, 10) <= 0) {
                showToast('Please state a valid gift sku code reference identifier and required distribution volume units count.', 'error');
                return null;
            }
            configObj.giftItemSku = sku;
            configObj.quantity = parseInt(qty, 10);
            configObj.allowOutOfStockReplacement = $('#cfg_gift_replacement').is(':checked');
            
        } else if (type === RewardTypes.TIERED) {
            const tiersList = [];
            let validation = true;

            $(`${settings.selectors.tieredContainer} tr`).each(function () {
                const minQty = $(this).find('.tier-minQty').val();
                const pct = $(this).find('.tier-percent').val();

                if (!minQty || !pct || parseInt(minQty, 10) <= 0 || parseInt(pct, 10) <= 0 || parseInt(pct, 10) > 100) {
                    validation = false;
                    return false;
                }
                tiersList.push({
                    minQty: parseInt(minQty, 10),
                    discountPercent: parseInt(pct, 10)
                });
            });

            if (!validation || tiersList.length === 0) {
                showToast('Please check Tier assignments variables. Matrix fields cannot be null or empty values.', 'error');
                return null;
            }
            configObj.tiers = tiersList;
        }

        return configObj;
    }

    function updateBulkPageInfo(pageCount, totalRecord, pageNo, totalPage) {
        $(settings.selectors.pageInfo).text(`Showing ${pageCount} of ${totalRecord} items · Page ${pageNo} of ${totalPage}`);
    }

    function setupBulkPagination(activePageZeroBased, totalPageCount) {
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
                onPageClick: function (event, page) {
                    if (!state.isLoading) loadBulkItems(page - 1);
                }
            });
            state.paginationInitialized = true;
        }
    }

    function showBulkLoading(show) {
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
        load: loadBulkItems,
        openExternalEdit: openExternalEdit,
        getState: () => state.itemRewardStates
    };

})(jQuery);