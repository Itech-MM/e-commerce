let isLoading = false;
let currentRequest = null;
$(document).ready(function() {
	$('#searchBtn').off('click').on('click', () => searchCity(0));
	$('#resetBtn').off('click').on('click', () => {
		$('#searchForm')[0].reset();
		searchCity(0);
	});

	$('#searchForm input, #searchForm select').on('keypress change', function(e) {
		if (e.type === 'keypress' && e.which === 13) {
			e.preventDefault();
			searchCity(0);
		} else if (e.type === 'change' && $(this).attr('id') === 'limit') {
			searchCity(0);
		}
	});

	searchCity(0);
});

function searchCity(page) {
	if (isLoading) return;
	if (currentRequest) currentRequest.abort();

	isLoading = true;
	showLoading(true);

	const searchData = {
		name: $('#searchTerm').val(),
		code: $('#code').val(),
		status: $('#status').val(),
		stateId: $('#stateId').val(),
		pageNo: page + 1,
		limit: $('#limit').val()
	};

	currentRequest = $.ajax({
		url: CONTEXT_PATH + 'cities/search',
		type: 'POST',
		contentType: 'application/json',
		data: JSON.stringify(searchData),
		success: function(response) {
			updateTable(response.results);
			updatePagination(response.pageNo - 1, response.totalPage);
			updateResultCount(response.pageCount, response.totalRecords);
			currentPage = response.pageNo - 1;
			isLoading = false;
			currentRequest = null;
		},
		error: function(xhr, status, error) {
			showToast('Error: ' + (xhr.responseJSON?.message || error), "error");
			isLoading = false;
			currentRequest = null;
			showLoading(false);
		}
	});
}

function updateTable(cities) {
	const tbody = $('#cityTableBody');
	tbody.empty();

	if (cities && cities.length > 0) {
		cities.forEach((city, index) => {
			const statusBadge = city.status === 1 ? '<span class="badge bg-success">Active</span>'
				: city.status === 0 ? '<span class="badge bg-secondary">Inactive</span>' : '<span class="text-muted">-</span>';

			const stateBadge = city.state ? `<span class="badge bg-warning text-dark">${escapeHtml(city.state.name)}</span>` : '<span class="text-muted">-</span>';

			const nameHtml = `<div class="fw-bold">${escapeHtml(city.name || '-')}</div>${city.nameMm ? `<small class="text-muted">${escapeHtml(city.nameMm)}</small>` : ''}`;

			let actionButtons = '';
			if (canEdit) {
				actionButtons += `<a href="${CONTEXT_PATH}city?id=${city.id}" class="btn btn-outline-primary"><i class="fas fa-edit"></i></a>`;
			}
			if (canDelete) {
				actionButtons += `<button class="btn btn-outline-danger ms-1" onclick="deleteCity(${city.id}, '${escapeHtml(city.name)}')"><i class="fas fa-trash"></i></button>`;
			}
			if (!canEdit && !canDelete) {
				actionButtons = '<span class="text-muted">No actions</span>';
			}

			tbody.append(`
                <tr>
					<td>${index + 1}</td>
                    <td>${nameHtml}</td>
                    <td>${escapeHtml(city.code || '-')}</td>
                    <td>${stateBadge}</td>
                    <td>${statusBadge}</td>
                    <td>${escapeHtml(city.createdTime || '-')}</td>
                    <td>
                        <div class="btn-group btn-group-sm">
                            ${actionButtons}
                        </div>
                    </td>
                </tr>
            `);
		});
	} else {
		tbody.append(`<tr><td colspan="7" class="text-center text-muted py-4"><i class="fas fa-cubes fa-2x mb-2 d-block"></i>No cities found</td></tr>`);
	}

	showLoading(false);
}

function updatePagination(newPage, newTotal) {
    if (currentPage !== newPage || totalPages !== newTotal) {
        currentPage = newPage;
        totalPages = newTotal;
        $('#pagination').twbsPagination('destroy');
        if (totalPages > 0) initPagination(currentPage, totalPages);
    }
}

function initPagination(currentPage, totalPages) {
    $('#pagination').twbsPagination({
        totalPages: totalPages || 1,
        visiblePages: 5,
        startPage: currentPage + 1,
        first: 'First',
        prev: 'Previous',
        next: 'Next',
        last: 'Last',
        onPageClick: function(event, page) {
            if (!isLoading) searchCity(page - 1);
        }
    });
}

function updateResultCount(pageCount, totalRecords) {
    $('#resultCount').html(`Showing ${pageCount} of ${totalRecords} cities`);
    $('#pageInfo').html(`Page ${currentPage + 1} of ${totalPages}`);
}

function showLoading(show) {
    $('#loadingSpinner').toggleClass('d-none', !show);
    $('#tableContainer').toggleClass('d-none', show);
}

function deleteCity(id, name) {
	$("#deleteModalForm").attr("action", `${CONTEXT_PATH}city/delete?id=${id}`);
	$("#deleteCityId").val(id);        
	$("#deleteCityName").text(name);
	$('#deleteCityModal').modal('show');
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

window.deleteCity = deleteCity;