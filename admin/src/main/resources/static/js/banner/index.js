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
	searchBanners(0);
	updateResultCount(window.INITIAL_PAGE_DATA.pageCount, window.INITIAL_PAGE_DATA.totalRecords);

	$('#searchBtn').click(function() {
		searchBanners(0);
	});

	$('#resetBtn').click(function() {
		$('#searchForm')[0].reset();
		searchBanners(0);
	});

	$('#searchForm input, #searchForm select').keypress(function(e) {
		if (e.which === 13) {
			e.preventDefault();
			searchBanners(0);
		}
	});

	$('#imageFile').on('change', function(e) {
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
                        <label class="form-label fw-bold small text-dark">New Image Preview:</label>
                        <div class="border rounded p-2 bg-light" style="width: fit-content;">
                            <img src="${e.target.result}" alt="Preview" class="img-thumbnail"
                                 style="max-height: 80px; max-width: 150px;">
                        </div>
                    </div>`;
				$('#imageFile').after(previewHtml);
			};
			reader.readAsDataURL(file);
		}
	});

	$('#type').on('change', toggleFieldsByType).trigger('change');

	initProductSelect2();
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
				searchBanners(page - 1);
			}
		}
	});
}

function searchBanners(page) {
	if (isLoading) return;
	if (currentRequest) currentRequest.abort();

	showLoading(true);
	isLoading = true;

	const searchData = {
		name: $('#searchName').val(),
		type: $('#searchType').val() || null,
		platformType: $('#searchPlatformType').val() || null,
		page: page,
		size: pageSize
	};

	currentRequest = $.ajax({
		url: window.CONTEXT_PATH + 'banners/search',
		type: 'POST',
		contentType: 'application/json',
		data: JSON.stringify(searchData),
		success: function(response) {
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
				showError('Error searching banners: ' + (xhr.responseJSON?.message || error));
			}
		}
	});
}

function updateTable(banners) {
	const tbody = $('#bannersTableBody');
	tbody.empty();

	if (banners && banners.length > 0) {
		banners.forEach(function(b) {
			const imageHtml = b.imageUrl
				? `<img src="${b.imageUrl}" alt="Banner" class="img-thumbnail" style="max-height: 50px; max-width: 80px;">`
				: '<span class="text-muted">No Image</span>';

			let actionButtons = '';
			if (canEdit) {
				actionButtons += `<a href="${window.CONTEXT_PATH}banners?id=${b.id}" class="btn btn-outline-primary"><i class="fas fa-edit"></i></a>`;
			}
			if (canDelete) {
				actionButtons += `<button class="btn btn-outline-danger ms-1" onclick="deleteBanner(${b.id}, '${escapeHtml(b.name)}')"><i class="fas fa-trash"></i></button>`;
			}
			if (!canEdit && !canDelete) {
				actionButtons = '<span class="text-muted">No actions</span>';
			}

			const row = `
                <tr>
                    <td>${imageHtml}</td>
                    <td>${escapeHtml(b.name) || '-'}</td>
                    <td>${escapeHtml(b.typeDesc) || '-'}</td>
                    <td>${escapeHtml(b.platformTypeDesc) || '-'}</td>
                    <td>${b.link ? '<a href="' + escapeHtml(b.link) + '" target="_blank">Link</a>' : '-'}</td>
                    <td>${b.sequence || '-'}</td>
                    <td>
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
                    <i class="fas fa-image fa-2x mb-2 d-block"></i>
                    No banners found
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
	$('#resultCount').html(`Showing ${pageCount} of ${totalRecords} banners`);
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

function showError(message) {
	showToast(message, 'error');
}

function deleteBanner(id, name) {
	$('#deleteModalForm').attr('action', window.CONTEXT_PATH + 'banners/delete?id=' + id);
	$('#deleteBannerName').text(name);
	$('#deleteBannerModal').modal('show');
}

function clearForm() {
	$('#bannerForm')[0].reset();
	$('input, select, textarea').removeClass('is-invalid');
	$('.image-preview').remove();
	showToast('Form cleared', 'info');
}

function toggleFieldsByType() {
	const type = parseInt($('#type').val());
	const isNormal = type === window.BANNER_TYPE.NORMAL;
	const isWebsite = type === window.BANNER_TYPE.WEBSITE;
	const isProduct = type === window.BANNER_TYPE.PRODUCT;

	$('#linkFieldContainer').toggle(isWebsite);
	$('#productFieldContainer').toggle(isProduct);

	if (!isProduct) {
		$('#productId').val(null).trigger('change');
	}
	if (!isWebsite) {
		$('#link').val('');
	}
}

function initProductSelect2() {
	const $productSelect = $('#productId');

	$productSelect.select2({
		ajax: {
			url: window.PRODUCT_SEARCH_URL,
			type: 'POST',
			contentType: 'application/json',
			dataType: 'json',
			delay: 250,
			data: function(params) {
				return JSON.stringify({
					name: params.term,
					pageNo: params.page || 1,
					limit: 10
				});
			},
			processResults: function(data, params) {
				params.page = params.page || 1;
				const results = data.results.map(p => ({ id: p.id, text: p.name }));
				return {
					results: results,
					pagination: {
						more: (params.page * 10) < data.totalRecords
					}
				};
			},
			cache: true
		},
		placeholder: 'Search for a product...',
		allowClear: true,
		minimumInputLength: 2
	});

	if (window.EDIT_DATA.productId) {
		const option = new Option(window.EDIT_DATA.productName, window.EDIT_DATA.productId, true, true);
		$productSelect.append(option).trigger('change');
	}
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

window.deleteBanner = deleteBanner;
window.clearForm = clearForm;