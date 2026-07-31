let isLoading = false;
let currentRequest = null;

let canEdit = $('#canEdit').val() === 'true';
let canDelete = $('#canDelete').val() === 'true';

$(document).ready(function() {
    $('#searchBtn').off('click').on('click', () => searchPromotions(0));
    $('#resetBtn').off('click').on('click', () => {
        $('#searchForm')[0].reset();
        searchPromotions(0);
    });

    $('#searchForm input, #searchForm select').on('keypress change', function(e) {
        if (e.type === 'keypress' && e.which === 13) {
            e.preventDefault();
            searchPromotions(0);
        } else if (e.type === 'change' && $(this).attr('id') === 'limit') {
            searchPromotions(0);
        }
    });

    searchPromotions(0);
});

function searchPromotions(page) {
    if (isLoading) return;
    if (currentRequest) currentRequest.abort();

    isLoading = true;
    showLoading(true);

    const searchData = {
        name: $('#searchTerm').val(),
        promotionStatus: $('#status').val(),
        pageNo: page + 1,
        limit: $('#limit').val()
    };

    currentRequest = $.ajax({
        url: CONTEXT_PATH + 'promotions/search',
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
            if (status !== 'abort') {
                showToast('Error: ' + (xhr.responseJSON?.message || error), "error");
            }
            isLoading = false;
            currentRequest = null;
            showLoading(false);
        }
    });
}

function updateTable(promotions) {
    const tbody = $('#promotionsTableBody');
    tbody.empty();

    if (promotions && promotions.length > 0) {
        promotions.forEach((promo, index) => {
            let statusBadge = `<span class="badge bg-secondary">Unknown</span>`;
            if (promo.promotionStatus === 1) {
                statusBadge = `<span class="badge bg-success">Active</span>`;
            } else if (promo.promotionStatus === 0) {
                statusBadge = `<span class="badge bg-danger">Inactive</span>`;
            }

            const imageHtml = promo.promotionImage
                ? `<img src="${promo.promotionImage}" class="img-thumbnail" style="width:60px; height:45px; object-fit:cover;">`
                : '<span class="text-muted small">No Image</span>';

            const nameHtml = `
                <div class="fw-bold text-dark">${escapeHtml(promo.name || '-')}</div>
                ${promo.nameMm ? `<small class="text-muted d-block">${escapeHtml(promo.nameMm)}</small>` : ''}
            `;

            const textTeaserHtml = `
                <div class="small text-truncate" style="max-width: 240px;" title="${escapeHtml(promo.shortDescription || '')}">
                    ${escapeHtml(promo.shortDescription || '-')}
                </div>
                ${promo.shortDescriptionMm ? `<small class="text-muted d-block text-truncate" style="max-width: 240px;">${escapeHtml(promo.shortDescriptionMm)}</small>` : ''}
            `;

            const startTimeString = promo.startTimeDesc || promo.startTime || '-';
            const endTimeString = promo.endTimeDesc || promo.endTime || '-';

            let actionButtons = '';
            if (canEdit) {
                actionButtons += `<a href="${CONTEXT_PATH}promotion?id=${promo.id}" class="btn btn-white text-primary border"><i class="fas fa-edit"></i></a>`;
            }
            if (canDelete) {
                actionButtons += `<button class="btn btn-white text-danger border ms-1" onclick="deletePromotion(${promo.id}, '${escapeHtml(promo.name)}')"><i class="fas fa-trash"></i></button>`;
            }
            if (!canEdit && !canDelete) {
                actionButtons = '<span class="text-muted small">No actions</span>';
            }

            tbody.append(`
                <tr>
                    <td class="text-muted">${index + 1}</td>
                    <td>${imageHtml}</td>
                    <td>${nameHtml}</td>
                    <td>${textTeaserHtml}</td>
                    <td class="small fw-semibold text-dark">${escapeHtml(startTimeString)}</td>
                    <td class="small fw-semibold text-dark">${escapeHtml(endTimeString)}</td>
                    <td>${statusBadge}</td>
                    <td class="fw-bold text-muted">${promo.sequence || '0'}</td>
                    <td>
                        <div class="btn-group btn-group-sm rounded shadow-sm">
                            ${actionButtons}
                        </div>
                    </td>
                </tr>
            `);
        });
    } else {
        tbody.append(`
            <tr>
                <td colspan="9" class="text-center text-muted py-5">
                    <i class="fas fa-percentage fa-3x mb-3 text-black-50 d-block"></i>
                    <span>No promotions found matching the search criteria.</span>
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
        prev: 'Prev',
        next: 'Next',
        last: 'Last',
        onPageClick: function(event, page) {
            if (!isLoading) searchPromotions(page - 1);
        }
    });
}

function updateResultCount(pageCount, totalRecords) {
    $('#resultCount').html(`Showing ${pageCount} of ${totalRecords} campaigns`);
    $('#pageInfo').html(`Page ${currentPage + 1} of ${totalPages}`);
}

function showLoading(show) {
    $('#loadingSpinner').toggleClass('d-none', !show);
    $('#tableContainer').toggleClass('d-none', show);
}

function deletePromotion(id, name) {
    $("#deleteModalForm").attr("action", `${CONTEXT_PATH}promotion/delete?id=${id}`);
    $("#deletePromotionName").text(name);
    $('#deletePromotionModal').modal('show');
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

window.deletePromotion = deletePromotion;