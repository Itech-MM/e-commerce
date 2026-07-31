let isLoading = false;
let currentRequest = null;

let canEdit = $('#canEdit').val() === 'true';
let canDelete = $('#canDelete').val() === 'true';

$(document).ready(function() {
    $('#searchBtn').off('click').on('click', () => searchProducts(0));
    $('#resetBtn').off('click').on('click', () => {
        $('#searchForm')[0].reset();
        searchProducts(0);
    });

    $('#searchForm input, #searchForm select').on('keypress change', function(e) {
        if (e.type === 'keypress' && e.which === 13) {
            e.preventDefault();
            searchProducts(0);
        } else if (e.type === 'change' && $(this).attr('id') === 'limit') {
            searchProducts(0);
        }
    });

    searchProducts(0);
});

function searchProducts(page) {
    if (isLoading) return;
    if (currentRequest) currentRequest.abort();

    isLoading = true;
    showLoading(true);

    const searchData = {
        name: $('#searchTerm').val(),
        code: $('#code').val(),
        status: $('#status').val(),
        brandId: $('#brandId').val(),
        productCategoryId: $('#productCategoryId').val(),
        productTypeId: $('#productTypeId').val(),
        colorTemplateId: $('#colorTemplateId').val(),
        sizeTemplateId: $('#sizeTemplateId').val(),
        pageNo: page + 1,
        limit: $('#limit').val()
    };

    currentRequest = $.ajax({
        url: CONTEXT_PATH +'products/search',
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

function updateTable(products) {
    const tbody = $('#productsTableBody');
    tbody.empty();

    if (products && products.length > 0) {
        products.forEach((product, index) => {
            const statusBadge = product.status === 1 ? '<span class="badge bg-success">Active</span>'
                : product.status === 0 ? '<span class="badge bg-secondary">Inactive</span>' : '<span class="text-muted">-</span>';
            const brandBadge = product.brand ? `<span class="badge bg-info">${escapeHtml(product.brand.name)}</span>` : '<span class="text-muted">-</span>';
            const categoryBadge = product.productCategory ? `<span class="badge bg-secondary">${escapeHtml(product.productCategory.name)}</span>` : '<span class="text-muted">-</span>';
            const typeBadge = product.productType ? `<span class="badge bg-warning text-dark">${escapeHtml(product.productType.name)}</span>` : '<span class="text-muted">-</span>';
            const imageHtml = product.productImage ? `<img src="${product.productImage}" class="img-thumbnail" style="width:50px;height:50px;object-fit:cover;">` : '<span class="text-muted">No Image</span>';
            const priceHtml = product.price != null ? `<span class="fw-bold text-success">${escapeHtml(product.priceDesc || product.price)}</span>` : '<span class="text-muted">-</span>';
            const nameHtml = `<div class="fw-bold">${escapeHtml(product.name || '-')}</div>${product.nameMm ? `<small class="text-muted">${escapeHtml(product.nameMm)}</small>` : ''}`;

            let actionButtons = '';
            if (canEdit) {
                actionButtons += `<a href="${CONTEXT_PATH}product?id=${product.id}" class="btn btn-outline-primary"><i class="fas fa-edit"></i></a>`;
                actionButtons += `<a href="${CONTEXT_PATH}product?id=${product.id}&type=copy" class="btn btn-outline-info ms-1"><i class="fas fa-copy"></i></a>`;
            }
            if (canDelete) {
                actionButtons += `<button class="btn btn-outline-danger ms-1" onclick="deleteProduct(${product.id}, '${escapeHtml(product.name)}')"><i class="fas fa-trash"></i></button>`;
            }
            if (!canEdit && !canDelete) {
                actionButtons = '<span class="text-muted">No actions</span>';
            }

            tbody.append(`
                <tr>
					<td>${index + 1}</td>
                    <td>${imageHtml}</td>
                    <td>${nameHtml}</td>
                    <td>${escapeHtml(product.code || '-')}</td>
                    <td>${priceHtml}</td>
                    <td>${brandBadge}</td>
                    <td>${categoryBadge}</td>
                    <td>${typeBadge}</td>
                    <td>${statusBadge}</td>
                    <td>${product.sequence || '-'}</td>
                    <td>${escapeHtml(product.createdTime || '-')}</td>
                    <td>
                        <div class="btn-group btn-group-sm">
                            ${actionButtons}
                        </div>
                    </td>
                </tr>
            `);
        });
    } else {
        tbody.append(`<tr><td colspan="12" class="text-center text-muted py-4"><i class="fas fa-cubes fa-2x mb-2 d-block"></i>No products found</td></tr>`);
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
            if (!isLoading) searchProducts(page - 1);
        }
    });
}

function updateResultCount(pageCount, totalRecords) {
    $('#resultCount').html(`Showing ${pageCount} of ${totalRecords} products`);
    $('#pageInfo').html(`Page ${currentPage + 1} of ${totalPages}`);
}

function showLoading(show) {
    $('#loadingSpinner').toggleClass('d-none', !show);
    $('#tableContainer').toggleClass('d-none', show);
}

function deleteProduct(id, name) {
	$("#deleteModalForm").attr("action", `${CONTEXT_PATH}product/delete?id=${id}`);
	$("#deleteProductName").text(name);
	$('#deleteProductModal').modal('show');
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

window.deleteProduct = deleteProduct;