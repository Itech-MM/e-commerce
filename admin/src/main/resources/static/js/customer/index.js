let isLoading = false;
let currentRequest = null;

$(document).ready(function() {
    $('#searchBtn').off('click').on('click', () => searchCustomer(0));
    $('#resetBtn').off('click').on('click', () => {
        $('#searchForm')[0].reset();
        searchCustomer(0);
    });

    $('#searchForm input, #searchForm select').on('keypress change', function(e) {
        if (e.type === 'keypress' && e.which === 13) {
            e.preventDefault();
            searchCustomer(0);
        } else if (e.type === 'change' && $(this).attr('id') === 'limit') {
            searchCustomer(0);
        }
    });

    // Initial load
    searchCustomer(0);
});

function searchCustomer(page) {
    if (isLoading) return;
    if (currentRequest) currentRequest.abort();

    isLoading = true;
    showLoading(true);

    const searchData = {
        name: $('#searchTerm').val(),
        phoneNo: $('#phoneNo').val(),
		email: $('#email').val(),
		password: $('#password').val(),
		dob: $('#dob').val(),
        status: $('#status').val(),
        pageNo: page + 1,
        limit: $('#limit').val()
    };

    currentRequest = $.ajax({
        url: CONTEXT_PATH +'customers/search',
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

function updateTable(customers) {
    const tbody = $('#customerTableBody');
    tbody.empty();

    if (customers && customers.length > 0) {
        customers.forEach((customer, index) => {
            const statusBadge = customer.status === 1 ? '<span class="badge bg-success">Active</span>'
                : customer.status === 0 ? '<span class="badge bg-secondary">Inactive</span>' : '<span class="text-muted">-</span>';
           
            const nameHtml = `<div class="fw-bold">${escapeHtml(customer.name || '-')}</div>${customer.nameMm ? `<small class="text-muted">${escapeHtml(customer.nameMm)}</small>` : ''}`;
			const emailHtml = customer.email != null ? `<span class="fw-bold text-success">${escapeHtml(customer.email)}</span>` : '<span class="text-muted">-</span>';
			const imageHtml = customer.profileImage ? `<img src="${customer.profileImage}" class="img-thumbnail" style="width:50px;height:50px;object-fit:cover;">` : '<span class="text-muted">No Image</span>';
			const passwordHtml = customer.password != null ? `<span class="fw-bold text-success">${escapeHtml(customer.password)}</span>` : '<span class="text-muted">-</span>';
			const dobHtml = customer.dob != null ? `<span class="fw-bold text-success">${escapeHtml(customer.dob)}</span>` : '<span class="text-muted">-</span>';
            tbody.append(`
                <tr>
					<td>${index + 1}</td>
                  
                    <td>${nameHtml}</td>
                
                    <td>${emailHtml}</td>
					<td>${imageHtml}</td>
                    <td>${passwordHtml}</td>
                    <td>${dobHtml}</td>
					<td>${statusBadge}</td>
                    <td>${escapeHtml(customer.createdTime || '-')}</td>
                    <td>
                        <div class="btn-group btn-group-sm">
                            <a href="${CONTEXT_PATH}customer?id=${customer.id}" class="btn btn-outline-primary"><i class="fas fa-edit"></i></a>
                            <button class="btn btn-outline-danger" onclick="deleteCustomer(${customer.id}, '${escapeHtml(customer.name)}')"><i class="fas fa-trash"></i></button>
                        </div>
                    </td>
                </tr>
            `);
        });
    } else {
        tbody.append(`<tr><td colspan="14" class="text-center text-muted py-4"><i class="fas fa-cubes fa-2x mb-2 d-block"></i>No customer found</td></tr>`);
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
            if (!isLoading) searchCustomer(page - 1);
        }
    });
}

function updateResultCount(pageCount, totalRecords) {
    $('#resultCount').html(`Showing ${pageCount} of ${totalRecords} customers`);
    $('#pageInfo').html(`Page ${currentPage + 1} of ${totalPages}`);
}

function showLoading(show) {
    $('#loadingSpinner').toggleClass('d-none', !show);
    $('#tableContainer').toggleClass('d-none', show);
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