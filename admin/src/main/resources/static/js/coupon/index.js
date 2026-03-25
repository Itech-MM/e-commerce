let currentPage = window.INITIAL_PAGE_DATA.pageNo;
let totalPages = window.INITIAL_PAGE_DATA.totalPages;
const pageSize = window.INITIAL_PAGE_DATA.limit;
let isLoading = false;
let currentRequest = null;

$(document).ready(function() {
	if (totalPages > 0) {
		initPagination(currentPage, totalPages);
	}
	searchCoupons(0);
	updateResultCount(window.INITIAL_PAGE_DATA.pageCount, window.INITIAL_PAGE_DATA.totalRecords);

	$('#searchBtn').click(function() {
		searchCoupons(0);
	});

	$('#resetBtn').click(function() {
		$('#searchForm')[0].reset();
		searchCoupons(0);
	});

	$('#searchForm input, #searchForm select').keypress(function(e) {
		if (e.which === 13) {
			e.preventDefault();
			searchCoupons(0);
		}
	});

	$('#regenerateQrBtn').click(function() {
		const id = $(this).data('id');
		if (id) {
			regenerateQR(id);
		}
	});
	
	$("#type").on('change', function(){
		let code = $(this).val();
		if(code && code != 1){
			$("#customerSelect").removeClass("d-none");
			$("#customerId").attr("required", "required")
		}
	})
	
	
	
	$(".search-select2").select2({
			ajax: {
				url: CONTEXT_PATH + 'customers/search',
				type: 'POST',
				contentType: 'application/json',
				delay: 250,
				data: function(params) {
					// Prepare the search data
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
	
	$("#type").trigger('change');
	
	// preselect customer
	var cusId = $("#customerHelperId").val();
	var cusName = $("#customerHelperName").val();
	if(cusId && cusName){
		var newOption = new Option(cusName, cusId, true, true);
		$('#customerId').append(newOption).trigger('change');
	}
});

function initPagination(currentPage, totalPages) {
	$('#pagination').twbsPagination({
		totalPages: Math.max(totalPages, 1),
		visiblePages: 5,
		startPage: currentPage + 1,
		first: 'First',
		prev: 'Previous',
		next: 'Next',
		last: 'Last',
		onPageClick: function(event, page) {
			if (!isLoading) {
				searchCoupons(page - 1);
			}
		}
	});
}

function searchCoupons(page) {
	if (isLoading) return;
	if (currentRequest) currentRequest.abort();

	showLoading(true);
	isLoading = true;

	const searchData = {
		name: $('#searchName').val(),
		startDate: $('#searchStartDate').val() || null,
		endDate: $('#searchEndDate').val() || null,
		pageNo: page,
		limit: pageSize
	};

	currentRequest = $.ajax({
		url: window.CONTEXT_PATH + 'coupons/search',
		type: 'POST',
		contentType: 'application/json',
		data: JSON.stringify(searchData),
		success: function(resp) {
			let response = resp.data;
			updateTable(response.results);
			updatePagination(response.pageNo, response.totalPage);
			updateResultCount(response.pageCount, response.totalRecords);
			currentPage = response.pageNo;
			showLoading(false);
			isLoading = false;
			currentRequest = null;
		},
		error: function(xhr, status, error) {
			showLoading(false);
			isLoading = false;
			currentRequest = null;
			if (status !== 'abort') {
				console.error('Search error:', error);
				showError('Error searching coupons: ' + (xhr.responseJSON?.message || error));
			}
		}
	});
}

function updateTable(coupons) {
	const tbody = $('#couponsTableBody');
	tbody.empty();

	if (coupons && coupons.length > 0) {
		coupons.forEach(function(c) {
			const typeDesc = c.typeDesc || (c.type === 1 ? 'Normal' : c.type === 2 ? 'Referral' : c.type == 3 ? 'Welcome': '-');
			const discountTypeDesc = c.discountTypeDesc || (c.discountType === 1 ? 'Fixed' : (c.discountType === 2 ? 'Percentage' : '-'));
			const discountValue = c.discountValue !== undefined ? (c.discountType === 2 ? c.discountValue + '%' : formatNumber(c.discountValue)) : '-';
			const startDate = c.startDateDesc || c.startDate || '-';
			const endDate = c.endDateDesc || c.endDate || '-';
			const statusHtml = c.status === 1 ? '<span class="badge bg-success">Active</span>' : '<span class="badge bg-secondary">Inactive</span>';
			const usageHtml = `${c.usedCount || 0} / ${c.maxUses !== null ? c.maxUses : '∞'}`;

			const row = `
				<tr>
					<td class="align-middle">${escapeHtml(c.name || '-')}</td>
					<td class="align-middle">${escapeHtml(c.code || '-')}</td>
					<td class="align-middle">${escapeHtml(typeDesc)}</td>
					<td class="align-middle">${escapeHtml(discountTypeDesc)}</td>
					<td class="align-middle">${escapeHtml(discountValue)}</td>
					<td class="align-middle">${escapeHtml(startDate)}</td>
					<td class="align-middle">${escapeHtml(endDate)}</td>
					<td class="align-middle">${statusHtml}</td>
					<td class="align-middle">${usageHtml}</td>
					<td class="align-middle">
						<div class="btn-group btn-group-sm">
							<a href="${window.CONTEXT_PATH}coupons?id=${c.id}" class="btn btn-outline-primary">
								<i class="fas fa-edit"></i>
							</a>
							<button class="btn btn-outline-danger" onclick="deleteCoupon(${c.id}, '${escapeHtml(c.name)}')">
								<i class="fas fa-trash"></i>
							</button>
							<button class="btn btn-outline-info" onclick="regenerateQR(${c.id})">
								<i class="fas fa-sync-alt"></i>
							</button>
						</div>
					</td>
				</tr>
			`;
			tbody.append(row);
		});
	} else {
		tbody.append(`
			<tr>
				<td colspan="9" class="text-center text-muted py-4">
					<i class="fas fa-tag fa-2x mb-2 d-block"></i>
					No coupons found
				</td>
			</tr>
		`);
	}
}

function updatePagination(newCurrentPage, newTotalPages) {
	if (currentPage !== newCurrentPage || totalPages !== newTotalPages) {
		currentPage = newCurrentPage;
		totalPages = newTotalPages;
		$('#pagination').twbsPagination('destroy');
		if (totalPages > 0) {
			initPagination(currentPage, totalPages);
		} else {
			$('#pagination').empty();
		}
	}
}

function updateResultCount(pageCount, totalRecords) {
	$('#resultCount').html(`Showing ${pageCount} of ${totalRecords} coupons`);
	$('#pageInfo').html(`Page ${currentPage + 1} of ${totalPages}`);
}

function showLoading(show) {
	if (show) {
		$('#loadingSpinner').removeClass('d-none');
		$('#tableContainer').addClass('d-none');
	} else {
		$('#loadingSpinner').addClass('d-none');
		$('#tableContainer').removeClass('d-none');
	}
}

function deleteCoupon(id, name) {
	$('#deleteModalForm').attr('action', window.CONTEXT_PATH + 'coupons/delete?id=' + id);
	$('#deleteCouponName').text(name);
	$('#deleteCouponModal').modal('show');
}

function regenerateQR(id) {
	if (confirm('Regenerate QR code for this coupon?')) {
		$.ajax({
			url: window.CONTEXT_PATH + 'coupons/regenerate-qr',
			type: 'POST',
			data: { id: id },
			success: function() {
				showToast('QR code regenerated successfully', 'success');
				// Refresh the current page to show new QR (if on edit page, we might need to update image)
				if (window.location.search.includes('id=')) {
					location.reload();
				} else {
					searchCoupons(currentPage);
				}
			},
			error: function(xhr) {
				showToast('Failed to regenerate QR code: ' + (xhr.responseJSON?.message || 'Unknown error'), 'error');
			}
		});
	}
}

function clearForm() {
	$('#couponForm')[0].reset();
	$('input, select, textarea').removeClass('is-invalid');
	// If we have a read-only code field, we may need to clear it; but it's read-only, so leave as is.
	$('#code').val('');
	// Also remove any QR preview if present (not needed)
}

function formatNumber(value) {
	if (value === undefined || value === null) return '-';
	// Assuming value is a number or string
	let num = parseFloat(value);
	if (isNaN(num)) return value;
	return num.toLocaleString();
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

window.deleteCoupon = deleteCoupon;
window.regenerateQR = regenerateQR;
window.clearForm = clearForm;