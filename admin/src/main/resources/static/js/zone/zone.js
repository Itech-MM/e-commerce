let isLoading = false;
let currentRequest = null;
$(document).ready(function() {
	$('#searchBtn').off('click').on('click', () => searchZone(0));
	$('#resetBtn').off('click').on('click', () => {
		$('#searchForm')[0].reset();
		searchZone(0);
	});

	$('#searchForm input, #searchForm select').on('keypress change', function(e) {
		if (e.type === 'keypress' && e.which === 13) {
			e.preventDefault();
			searchZone(0);
		} else if (e.type === 'change' && $(this).attr('id') === 'limit') {
			searchZone(0);
		}
	});

	// Initial load
	searchZone(0);
});

function searchZone(page) {
	if (isLoading) return;
	if (currentRequest) currentRequest.abort();

	isLoading = true;
	showLoading(true);

	const searchData = {
		name: $('#searchTerm').val(),
		code: $('#code').val(),
		status: $('#status').val(),
		stateId: $('#stateId').val(),
		cityId: $('#cityId').val(),
		pageNo: page + 1,
		limit: $('#limit').val()
	};

	currentRequest = $.ajax({
		url: CONTEXT_PATH + 'zones/search',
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

function updateTable(zones) {
    const tbody = $('#zoneTableBody');
    if (tbody.length === 0) {
        console.error('zoneTableBody not found in DOM');
        return;
    }

    tbody.empty();

    if (zones && zones.length > 0) {
        zones.forEach((zone, index) => {

            const statusBadge =
                zone.status === 1 ? '<span class="badge bg-success">Active</span>' :
                zone.status === 2 ? '<span class="badge bg-secondary">Inactive</span>' :
                '<span class="text-muted">-</span>';

            const stateBadge = zone.state
                ? `<span class="badge bg-info">${escapeHtml(zone.state.name)}</span>`
                : '<span class="text-muted">-</span>';

            const cityBadge = zone.city
                ? `<span class="badge bg-info">${escapeHtml(zone.city.name)}</span>`
                : '<span class="text-muted">-</span>';

            tbody.append(`
                <tr>
                    <td>${index + 1}</td>
                    <td>${escapeHtml(zone.name || '-')}</td>
                    <td>${escapeHtml(zone.code || '-')}</td>
                    <td>${stateBadge}</td>
                    <td>${cityBadge}</td>
                    <td>${statusBadge}</td>
                    <td>${escapeHtml(zone.createdTime || '-')}</td>
                    <td>
                        <div class="btn-group btn-group-sm">
                            <a href="${CONTEXT_PATH}zone?id=${zone.id}" class="btn btn-outline-primary">
                                <i class="fas fa-edit"></i>
                            </a>
                            <button class="btn btn-outline-danger"
                                onclick="deleteZone(${zone.id}, '${escapeHtml(zone.name)}')">
                                <i class="fas fa-trash"></i>
                            </button>
                        </div>
                    </td>
                </tr>
            `);
        });
    } else {
        tbody.append(`
            <tr>
                <td colspan="8" class="text-center text-muted py-4">
                    No zones found
                </td>
            </tr>
        `);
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
            if (!isLoading) searchZone(page - 1);
        }
    });
}

function updateResultCount(pageCount, totalRecords) {
    $('#resultCount').html(`Showing ${pageCount} of ${totalRecords} zones`);
    $('#pageInfo').html(`Page ${currentPage + 1} of ${totalPages}`);
}

function showLoading(show) {
    $('#loadingSpinner').toggleClass('d-none', !show);
    $('#tableContainer').toggleClass('d-none', show);
}

function deleteZone(id, name) {
	$("#deleteModalForm").attr("action", `${CONTEXT_PATH}zone/delete?id=${id}`);
	$("#deleteZoneName").text(name);
	$('#deleteZoneModal').modal('show');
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

window.deleteZone = deleteZone;
