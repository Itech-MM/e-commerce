let currentPage = window.INITIAL_PAGE_DATA.pageNo;
let totalPages = window.INITIAL_PAGE_DATA.totalPages;
const pageSize = window.INITIAL_PAGE_DATA.limit;
let isLoading = false;
let currentRequest = null;

let canEdit = $('#canEdit').val() === 'true';
let canDelete = $('#canDelete').val() === 'true';

$(document).ready(function() {
	if (totalPages > 0) {
		initPagination(currentPage, totalPages);
	}
	searchPaymentTypes(0);
	updateResultCount(window.INITIAL_PAGE_DATA.pageCount, window.INITIAL_PAGE_DATA.totalRecords);

	$('#searchBtn').click(function() {
		searchPaymentTypes(0);
	});

	$('#resetBtn').click(function() {
		$('#searchForm')[0].reset();
		searchPaymentTypes(0);
	});

	$('#searchForm input, #searchForm select').keypress(function(e) {
		if (e.which === 13) {
			e.preventDefault();
			searchPaymentTypes(0);
		}
	});

	$('#logoFile').on('change', function(e) {
		const file = e.target.files[0];
		if (file) {
			if (!file.type.match('image.*')) {
				showToast('Please select a valid image file', 'error');
				$(this).val('');
				return;
			}
			const reader = new FileReader();
			reader.onload = function(e) {
				$('.image-preview').remove();
				const previewHtml = `
                    <div class="image-preview mt-2">
                        <label class="form-label fw-bold small text-dark">New Logo Preview:</label>
                        <div class="border rounded p-2 bg-light" style="width: fit-content;">
                            <img src="${e.target.result}" alt="Preview" class="img-thumbnail"
                                 style="max-height: 80px; max-width: 150px;">
                        </div>
                    </div>`;
				$('#logoFile').after(previewHtml);
			};
			reader.readAsDataURL(file);
		}
	});
	$('#qrImageFile').on('change', function(e) {
		const file = e.target.files[0];
		if (file) {
			if (!file.type.match('image.*')) {
				showToast('Please select a valid image file', 'error');
				$(this).val('');
				return;
			}
			const reader = new FileReader();
			reader.onload = function(e) {
				$('.qr-preview').remove();
				const previewHtml = `
	                    <div class="qr-preview mt-2">
	                        <label class="form-label fw-bold small text-dark">New QR Image Preview:</label>
	                        <div class="border rounded p-2 bg-light" style="width: fit-content;">
	                            <img src="${e.target.result}" alt="QR Preview" class="img-thumbnail"
	                                 style="max-height: 80px; max-width: 150px;">
	                        </div>
	                    </div>`;
				$('#qrImageFile').after(previewHtml);
			};
			reader.readAsDataURL(file);
		}
	});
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
				searchPaymentTypes(page - 1);
			}
		}
	});
}

function searchPaymentTypes(page) {
	if (isLoading) return;
	if (currentRequest) currentRequest.abort();

	showLoading(true);
	isLoading = true;

	const searchData = {
		name: $('#searchName').val(),
		code: $('#searchCode').val() || null,
		status: $('#searchStatus').val() || null,
		onlineStatus: $('#searchOnlineStatus').val() || null,
		pageNo: page,
		limit: pageSize
	};

	currentRequest = $.ajax({
		url: window.CONTEXT_PATH + 'payment-types/search',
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
				showError('Error searching payment types: ' + (xhr.responseJSON?.message || error));
			}
		}
	});
}

function updateTable(paymentTypes) {
	const tbody = $('#paymentTypesTableBody');
	tbody.empty();

	if (paymentTypes && paymentTypes.length > 0) {
		paymentTypes.forEach(function(pt) {
			const logoHtml = pt.logo
				? `<img src="${pt.logo}" alt="Logo" class="img-thumbnail" style="max-height: 50px; max-width: 80px;">`
				: '<span class="text-muted">No Logo</span>';

			const statusHtml = pt.status === 1
				? '<span class="badge bg-success">Active</span>'
				: '<span class="badge bg-secondary">Inactive</span>';

			const onlineStatusHtml = pt.onlineStatus === 1
				? '<span class="badge bg-info">Online</span>'
				: '<span class="badge bg-secondary">Offline</span>';

			let actionButtons = '';
			if (canEdit) {
				actionButtons += `<a href="${window.CONTEXT_PATH}payment-types?id=${pt.id}" class="btn btn-outline-primary"><i class="fas fa-edit"></i></a>`;
			}
			if (canDelete) {
				actionButtons += `<button class="btn btn-outline-danger ms-1" onclick="deletePaymentType(${pt.id}, '${escapeHtml(pt.name)}')"><i class="fas fa-trash"></i></button>`;
			}
			if (!canEdit && !canDelete) {
				actionButtons = '<span class="text-muted">No actions</span>';
			}

			const row = `
                <tr>
                    <td class="align-middle">${logoHtml}</td>
                    <td class="align-middle">${escapeHtml(pt.name || '-')}</td>
                    <td class="align-middle">${escapeHtml(pt.codeDesc || '-')}</td>
                    <td class="align-middle">${statusHtml}</td>
                    <td class="align-middle">${onlineStatusHtml}</td>
                    <td class="align-middle">${pt.sequence || '-'}</td>
                    <td class="align-middle">
                        <div class="btn-group btn-group-sm">
                            ${actionButtons}
                        </div>
                    </td>
                 </tr>`;
			tbody.append(row);
		});
	} else {
		tbody.append(`
            <tr>
                <td colspan="7" class="text-center text-muted py-4">
                    <i class="fas fa-credit-card fa-2x mb-2 d-block"></i>
                    No payment types found
                </td>
            </tr>`);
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
	$('#resultCount').html(`Showing ${pageCount} of ${totalRecords} payment types`);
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

function deletePaymentType(id, name) {
	$('#deleteModalForm').attr('action', window.CONTEXT_PATH + 'payment-types/delete?id=' + id);
	$('#deletePaymentTypeName').text(name);
	$('#deletePaymentTypeModal').modal('show');
}

function clearForm() {
    $('#paymentTypeForm')[0].reset();
    $('input, select, textarea').removeClass('is-invalid');
    $('.image-preview').remove();
    $('.qr-preview').remove();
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

window.deletePaymentType = deletePaymentType;
window.clearForm = clearForm;