$(document).ready(() => {

	let bulkIsLoading = false;
	let bulkCurrentRequest = null;
	let bulkPaginationInitialized = false;

	

	$('#bulkAddShopItemModal').on('show.bs.modal', function() {
		const mainShopId = $('#mainShopSelect').val();
		if (mainShopId) {
			$('#bulkShopId').val(mainShopId);
		}
		loadBulkItems(0);
	});

	// Reset modal state when hidden
	$('#bulkAddShopItemModal').on('hidden.bs.modal', function() {
		$('#bulkSearchForm')[0].reset();
		$('#bulkProductId').val(null).trigger('change');
		$('#bulkItemsTableBody').empty();
		$('#bulkPagination').empty();
		$('#bulkSelectAll').prop('checked', false);
		$('#bulkAddSelectedBtn').prop('disabled', true);
	});

	// Search button click
	$('#bulkSearchBtn').on('click', function() {
		loadBulkItems(0);
	});

	// Enter key in search fields
	$('#bulkSearchForm').on('keypress', 'input, select', function(e) {
		if (e.which === 13) {
			e.preventDefault();
			loadBulkItems(0);
		}
	});

	// Change limit
	$('#bulkLimit').on('change', function() {
		loadBulkItems(0);
	});

	// Select all checkbox
	$('#bulkSelectAll').on('change', function() {
		const checked = $(this).prop('checked');
		$('.bulk-item-checkbox').prop('checked', checked).trigger('change');
	});

	// Add selected button
	$('#bulkAddSelectedBtn').on('click', function() {
		const shopId = $('#bulkShopId').val();
		if (!shopId) {
			showToast('Please select a shop', 'error');
			return;
		}

		// Gather selected rows data
		const selectedItems = [];
		$('.bulk-item-checkbox:checked').each(function() {
			const row = $(this).closest('tr');
			const itemId = $(this).val();
			const quantity = row.find('.bulk-quantity').val();
			const originalPrice = row.find('.bulk-original-price').val();
			const sellPrice = row.find('.bulk-sell-price').val();
			const status = row.find('.bulk-status').val();

			selectedItems.push({
				item: { id: parseInt(itemId) },
				quantity: quantity ? parseFloat(quantity) : 0,
				originalPrice: originalPrice ? parseFloat(originalPrice) : 0,
				sellPrice: sellPrice ? parseFloat(sellPrice) : 0,
				status: status ? parseInt(status) : 1
			});
		});

		if (selectedItems.length === 0) return;

		const payload = {
			shopId: parseInt(shopId),
			items: selectedItems
		};

		$.ajax({
			url: CONTEXT_PATH + 'shop/items/bulk',
			type: 'POST',
			contentType: 'application/json',
			data: JSON.stringify(payload),
			success: function(response) {
				if (response.statusCode === 200) {
					showToast('Items added successfully', 'success');
					$('#bulkAddShopItemModal').modal('hide');
					loadShopItems(currentPage); // refresh main table
				} else {
					showToast(response.message || 'Error adding items', 'error');
				}
			},
			error: function(xhr) {
				const msg = xhr?.responseJSON?.message || 'Error adding items';
				showToast(msg, 'error');
			}
		});
	});

	function buildBulkSearchPayload(page) {
		return {
			name: $('#bulkSearchTerm').val() || null,
			productId: $('#bulkProductId').val() ? parseInt($('#bulkProductId').val()) : null,
			status: $('#bulkStatus').val() ? parseInt($('#bulkStatus').val()) : null,
			pageNo: (page != null) ? (page + 1) : 1,
			limit: $('#bulkLimit').val() ? parseInt($('#bulkLimit').val()) : 10
		};
	}

	function loadBulkItems(page) {
		if (bulkIsLoading) return;
		if (bulkCurrentRequest) bulkCurrentRequest.abort();

		bulkIsLoading = true;
		$('#bulkItemsTableBody').html('<tr><td colspan="9" class="text-center"><div class="spinner-border spinner-border-sm"></div> Loading...</td></tr>');

		const payload = buildBulkSearchPayload(page);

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

		items.forEach((item, idx) => {
			let rowNo = item.rowNo;
			if (!rowNo) {
				const limit = parseInt($('#bulkLimit').val() || '10', 10);
				const pageIndex = (pageNoFromServer ? (pageNoFromServer - 1) : requestedPage || 0);
				rowNo = pageIndex * (limit || items.length) + (idx + 1);
			}

			const row = `
	                        <tr>
	                            <td><input type="checkbox" class="bulk-item-checkbox" value="${item.id}"></td>
	                            <td>${rowNo}</td>
	                            <td>${escapeHtml(item.name ?? '-')} ${item.nameMm ? `<br><small>${escapeHtml(item.nameMm)}</small>` : ''}</td>
	                            <td>${escapeHtml(item.code ?? '-')}</td>
	                            <td>${escapeHtml(item.productDTO?.name ?? '-')}</td>
	                            <td>
	                                <input type="number" class="form-control form-control-sm bulk-quantity" value="0" min="0" step="1">
	                            </td>
	                            <td>
	                                <input type="number" class="form-control form-control-sm bulk-original-price" value="${item.originalPrice}" min="0" step="0.01">
	                            </td>
	                            <td>
	                                <input type="number" class="form-control form-control-sm bulk-sell-price" value="${item.sellPrice}" min="0" step="0.01">
	                            </td>
	                            <td>
	                                <select class="form-select form-select-sm bulk-status">
	                                    <option value="1" selected>Active</option>
	                                    <option value="2">Inactive</option>
	                                </select>
	                            </td>
	                        </tr>
	                    `;
			tbody.append(row);
		});

		// Attach change event to checkboxes to enable/disable add button
		$('.bulk-item-checkbox').on('change', function() {
			const anyChecked = $('.bulk-item-checkbox:checked').length > 0;
			$('#bulkAddSelectedBtn').prop('disabled', !anyChecked);
			// Update select all checkbox state
			const totalCheckboxes = $('.bulk-item-checkbox').length;
			const checkedCount = $('.bulk-item-checkbox:checked').length;
			$('#bulkSelectAll').prop('checked', totalCheckboxes > 0 && checkedCount === totalCheckboxes);
			$('#bulkSelectAll').prop('indeterminate', checkedCount > 0 && checkedCount < totalCheckboxes);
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

		if (!bulkPaginationInitialized) {
			$('#bulkPagination').twbsPagination('destroy');
			$('#bulkPagination').twbsPagination({
				totalPages: totalPageCount,
				visiblePages: 5,
				startPage: (activePageZeroBased != null) ? (activePageZeroBased + 1) : 1,
				first: 'First',
				prev: 'Prev',
				next: 'Next',
				last: 'Last',
				onPageClick: function(event, page) {
					if (!bulkIsLoading) loadBulkItems(page - 1);
				}
			});
			bulkPaginationInitialized = true;
		} else {
			// If already initialized, update start page
			$('#bulkPagination').twbsPagination('destroy');
			$('#bulkPagination').twbsPagination({
				totalPages: totalPageCount,
				visiblePages: 5,
				startPage: (activePageZeroBased != null) ? (activePageZeroBased + 1) : 1,
				first: 'First',
				prev: 'Prev',
				next: 'Next',
				last: 'Last',
				onPageClick: function(event, page) {
					if (!bulkIsLoading) loadBulkItems(page - 1);
				}
			});
		}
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

})