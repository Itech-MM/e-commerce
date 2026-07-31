let isLoading = false;
let currentRequest = null;
let paginationInitialized = false;
let currentShareItemId = null;
let currentBaseShareLink = '';

let canEdit = $('#canEdit').val() === 'true';
let canDelete = $('#canDelete').val() === 'true';

$(document).ready(function() {

	loadItems(0);

	$('#searchBtn').off('click').on('click', () => loadItems(0));
	$('#resetBtn').off('click').on('click', () => {
		$('#searchForm')[0].reset();
		loadItems(0);
	});

	$('#searchForm').on('keypress change', 'input, select', function(e) {
		if (e.type === 'keypress' && e.which === 13) {
			e.preventDefault();
			loadItems(0);
		} else if (e.type === 'change' && $(this).attr('id') === 'limit') {
			loadItems(0);
		}
	});

	$(".search-select2").select2({
		ajax: {
			url: CONTEXT_PATH + 'products/search',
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
					results: response.results.map(function(product) {
						return {
							id: product.id,
							text: product.name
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
		placeholder: 'Search for products...',
		allowClear: true
	});

	$('#btnGenerateShare').on('click', function() {
		if (!currentShareItemId) return;
		
		const $btn = $(this);
		$btn.prop('disabled', true).html('<span class="spinner-border spinner-border-sm me-1"></span> Generating...');
		
		$.ajax({
			url: CONTEXT_PATH + 'content/share/generate',
			type: 'POST',
			contentType: 'application/json',
			data: JSON.stringify({ itemId: currentShareItemId }),
			success: function(response) {
				if (response && response.success && response.data) {
					displayShareLink(response.data.shareLink);
				} else {
					showError('Failed to generate link');
				}
			},
			error: function() {
				showError('Error generating link');
			},
			complete: function() {
				$btn.prop('disabled', false).html('<i class="fas fa-magic me-1"></i> Generate Link');
			}
		});
	});

	$('#shareTargetSelect').on('change', function() {
		updateTargetedLink();
	});

	$('#btnCopyShare').on('click', function() {
		const linkText = $('#shareLinkInput').val();
		if (!linkText) return;
		
		navigator.clipboard.writeText(linkText).then(() => {
			const $btn = $(this);
			const originalHtml = $btn.html();
			$btn.removeClass('btn-outline-secondary').addClass('btn-success').html('<i class="fas fa-check"></i> Copied!');
			setTimeout(() => {
				$btn.removeClass('btn-success').addClass('btn-outline-secondary').html(originalHtml);
			}, 2000);
		}).catch(() => {
			showError('Failed to copy to clipboard');
		});
	});

});

function buildSearchPayload(page) {
	return {
		name: $('#searchTerm').val() || null,
		code: $('#code').val() || null,
		productId: $('#productId').length ? parseLongOrNull($('#productId').val()) : null,
		status: $('#status').length ? parseIntOrNull($('#status').val()) : null,
		newArrivalStatus: $('#newArrivalStatus').length ? parseIntOrNull($('#newArrivalStatus').val()) : null,
		popularStatus: $('#popularStatus').length ? parseIntOrNull($('#popularStatus').val()) : null,
		promotionStatus: $('#promotionStatus').length ? parseIntOrNull($('#promotionStatus').val()) : null,
		pageNo: (page != null) ? (page + 1) : 1,
		limit: $('#limit').length ? parseIntOrNull($('#limit').val()) : 10
	};
}

function parseIntOrNull(v) {
	if (v === null || v === undefined || v === '') return null;
	const n = parseInt(v, 10);
	return isNaN(n) ? null : n;
}

function parseLongOrNull(v) {
	if (v === null || v === undefined || v === '') return null;
	const n = Number(v);
	return isNaN(n) ? null : n;
}

function loadItems(page) {
	if (isLoading) return;
	if (currentRequest) currentRequest.abort();

	isLoading = true;
	showLoading(true);

	const payload = buildSearchPayload(page);

	currentRequest = $.ajax({
		url: CONTEXT_PATH + 'products/items/search',
		type: 'POST',
		contentType: 'application/json',
		data: JSON.stringify(payload),
		success: function(response) {
			const items = response?.results ?? response?.data ?? response?.items ?? [];
			const pageNo = response?.pageNo ?? response?.pageNumber ?? response?.page ?? (payload.pageNo || 1);
			const totalPage = response?.totalPage ?? response?.totalPages ?? response?.totalPageCount ?? 1;
			const totalRecord = response?.totalRecord ?? response?.totalRecords ?? response?.total ?? (items.length || 0);

			renderTable(items, page, pageNo);
			renderCount(items.length, totalRecord, pageNo, totalPage);
			setupPagination(pageNo - 1, totalPage);

			currentPage = (pageNo - 1);
			totalPages = totalPage;
			isLoading = false;
			currentRequest = null;
			showLoading(false);
		},
		error: function(xhr, status, err) {
			if (status !== 'abort') {
				const msg = xhr?.responseJSON?.message || err || 'Error loading items';
				showError(msg);
				$('#itemsTableBody').html(`<tr><td colspan="10" class="text-center text-danger py-4">${escapeHtml(msg)}</td></tr>`);
			}
			isLoading = false;
			currentRequest = null;
			showLoading(false);
		}
	});
}

function renderTable(items, requestedPage, pageNoFromServer) {
	const tbody = $('#itemsTableBody');
	tbody.empty();

	if (!items || items.length === 0) {
		tbody.append(`
            <tr>
                <td colspan="10" class="text-center text-muted py-4">
                    <i class="fas fa-inbox fa-2x mb-2 d-block"></i>No items found
                </td>
            </tr>
        `);
		return;
	}

	items.forEach((item, idx) => {
		let rowNo = item.rowNo;
		if (!rowNo) {
			const limit = parseInt($('#limit').val() || '10', 10);
			const pageIndex = (pageNoFromServer ? (pageNoFromServer - 1) : requestedPage || 0);
			rowNo = pageIndex * (limit || items.length) + (idx + 1);
		}

		const imageHtml = item.defaultImage
			? `<img src="${escapeHtml(item.defaultImage)}" class="img-thumbnail" style="width:50px;height:50px;object-fit:cover;">`
			: `<div class="text-center"><i class="fas fa-image text-muted"></i></div>`;

		const originalPrice = item.originalPriceDesc ?? item.originalPrice ?? '-';
		const sellPrice = item.sellPriceDesc ?? item.sellPrice ?? '-';
		const productName = item.productName ?? item.productDTO?.name ?? '-';
		const statusHtml = (item.status === 1) ? '<span class="badge bg-success">Active</span>' :
			(item.status === 0 || item.status === 2) ? '<span class="badge bg-secondary">Inactive</span>' :
				'<span class="text-muted">-</span>';

		let actionButtons = '';
		if (canEdit) {
			actionButtons += `<a href="${CONTEXT_PATH}product/${item.productId ?? (item.product?.id ?? '')}/items/${item.id}/edit" class="btn btn-outline-primary btn-sm"><i class="fas fa-edit"></i></a>`;
		}
		actionButtons += `<button type="button" class="btn btn-outline-success btn-sm ms-1" onclick="openShareModal(${item.id}, '${escapeJs(item.name ?? '')}')"><i class="fas fa-share-alt"></i></button>`;
		if (canDelete) {
			actionButtons += `<button type="button" class="btn btn-outline-danger btn-sm ms-1" onclick="openDeleteItemModal(${item.id}, '${escapeJs(item.name ?? '')}', ${item.productId ?? (item.product?.id ?? 'null')})"><i class="fas fa-trash"></i></button>`;
		}
		if (!canEdit && !canDelete) {
			actionButtons += '<span class="text-muted ms-1">No actions</span>';
		}

		tbody.append(`
            <tr>
                <td>${rowNo}</td>
                <td>${imageHtml}</td>
                <td>${escapeHtml(item.name ?? '-')} ${item.nameMm ? `<br><small class="text-muted">${escapeHtml(item.nameMm)}</small>` : ''}</td>
                <td>${escapeHtml(item.code ?? '-')}</td>
                <td>${escapeHtml(originalPrice)}</td>
                <td>${escapeHtml(sellPrice)}</td>
                <td>${escapeHtml(productName)}</td>
                <td>${escapeHtml(item.sequence ?? '-')}</td>
                <td>${statusHtml}</td>
                <td>
                    <div class="btn-group btn-group-sm">
                        ${actionButtons}
                    </div>
                </td>
            </tr>
        `);
	});
}

function renderCount(pageCount, totalRecord, pageNo, totalPage) {
	$('#resultCount').text(`Showing ${pageCount} of ${totalRecord} items`);
	$('#pageInfo').text(`Page ${Math.max((pageNo || 1), 1)} of ${totalPage || 1}`);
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
				if (!isLoading) loadItems(page - 1);
			}
		});
		paginationInitialized = true;
	}
}

function openShareModal(itemId, itemName) {
	currentShareItemId = itemId;
	$('#shareItemName').text(itemName || '');
	$('#shareTargetSelect').val('tiktok');
	
	$('#shareModalLoading').removeClass('d-none');
	$('#shareModalEmptyState').addClass('d-none');
	$('#shareModalLinkState').addClass('d-none');
	
	$('#shareItemModal').modal('show');
	
	$.ajax({
		url: CONTEXT_PATH + 'content/share/item/' + itemId,
		type: 'GET',
		success: function(response) {
			$('#shareModalLoading').addClass('d-none');
			if (response && response.success && response.data && response.data.length > 0) {
				displayShareLink(response.data[0].shareLink);
			} else {
				$('#shareModalEmptyState').removeClass('d-none');
			}
		},
		error: function() {
			$('#shareModalLoading').addClass('d-none');
			showError('Failed to fetch share details');
			$('#shareItemModal').modal('hide');
		}
	});
}

function displayShareLink(link) {
	$('#shareModalEmptyState').addClass('d-none');
	$('#shareModalLoading').addClass('d-none');
	currentBaseShareLink = link;
	updateTargetedLink();
	$('#shareModalLinkState').removeClass('d-none');
}

function updateTargetedLink() {
	const target = $('#shareTargetSelect').val();
	if (target) {
		$('#shareLinkInput').val(currentBaseShareLink + '?target=' + target);
	} else {
		$('#shareLinkInput').val(currentBaseShareLink);
	}
}

function openDeleteItemModal(itemId, itemName, productId) {
	$('#deleteItemForm').attr('action', `${CONTEXT_PATH}product/${productId}/items/${itemId}/delete`);
	$('#deleteItemName').text(itemName || '');
	const $modal = $('#deleteItemModal');
	if ($modal.length) $modal.modal('show');
	else alert('Delete modal not found. Please add the delete modal markup with id #deleteItemModal.');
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

function escapeJs(s) {
	if (s === null || s === undefined) return '';
	return String(s).replace(/\\/g, '\\\\').replace(/'/g, "\\'").replace(/\r?\n/g, ' ');
}

window.openDeleteItemModal = openDeleteItemModal;
window.openShareModal = openShareModal;