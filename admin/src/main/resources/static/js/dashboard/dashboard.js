$(document).ready(function() {
    let salesChart = null;
    let productTypeChart = null;

    function showSkeletons() {
        $('.skeleton-container').show();
        $('.dash-content').hide();
        $('#recent-orders-table').empty();
        $('#low-stock-list').empty();
        if (salesChart) salesChart.destroy();
        if (productTypeChart) productTypeChart.destroy();
    }

    function hideSkeletons() {
        $('.skeleton-container').hide();
        $('.dash-content').show();
    }

    function formatDateTime(dateTimeString) {
        if (!dateTimeString) return '';
        const date = new Date(dateTimeString);
        return date.getFullYear() + '-' +
            String(date.getMonth() + 1).padStart(2, '0') + '-' +
            String(date.getDate()).padStart(2, '0') + ' ' +
            String(date.getHours()).padStart(2, '0') + ':' +
            String(date.getMinutes()).padStart(2, '0');
    }

	function getStatusBadge(status) {
	    switch (status) {
	        case 1: return '<span class="badge bg-success">Finished</span>';
	        case 2: return '<span class="badge bg-warning text-dark">Pending</span>';
	        case 3: return '<span class="badge bg-info text-white">Confirmed</span>';
	        case 4: return '<span class="badge bg-primary text-white">Delivery</span>';
	        case 5: return '<span class="badge bg-primary text-white">Shipped</span>';
	        case 6: return '<span class="badge bg-danger">Cancel</span>';
	        default: return '<span class="badge bg-secondary">Unknown</span>';
	    }
	}

    function loadDashboardData() {
        showSkeletons();

        $.ajax({
            url: CONTEXT_PATH + 'api/dashboard/summary',
            type: 'GET',
            dataType: 'json',
            success: function(data) {
                $('#revenue-card .h5').text(data.totalRevenue != null ? data.totalRevenue.toFixed(2) : '0.00');
                $('#orders-card .h5').text(data.totalOrders);
                $('#products-card .h5').text(data.totalProducts);
                $('#stock-card .h5').text(data.lowStockCount);

                if (data.recentOrders && data.recentOrders.length > 0) {
                    $.each(data.recentOrders, function(index, order) {
                        const row = `<tr>
                                        <td>${order.orderCodeNumber || ''}</td>
                                        <td>${order.orderCodeNumber || ''}</td>
                                        <td>${formatDateTime(order.orderDate)}</td>
                                        <td>${order.totalQuantity || 0}</td>
                                        <td>${order.netAmount != null ? order.netAmount.toFixed(2) : '0.00'}</td>
                                        <td>${getStatusBadge(order.orderStatus)}</td>
                                    </tr>`;
                        $('#recent-orders-table').append(row);
                    });
                } else {
                    $('#recent-orders-table').append('<tr><td colspan="6" class="text-center py-4 text-muted">No orders found</td></tr>');
                }

                if (data.lowStockItems && data.lowStockItems.length > 0) {
                    $.each(data.lowStockItems, function(index, item) {
                        const listItem = `<li class="list-group-item d-flex justify-content-between align-items-center py-3">
                                        <div>
                                            <h6 class="my-0 font-weight-bold">${item.name || ''}</h6>
                                            <small class="text-muted">${item.code || ''}</small>
                                        </div>
                                        <span class="badge bg-danger rounded-pill">${item.quantity || 0}</span>
                                    </li>`;
                        $('#low-stock-list').append(listItem);
                    });
                } else {
                    $('#low-stock-list').append('<li class="list-group-item text-center py-4 text-muted">All items are well stocked</li>');
                }

                hideSkeletons();

                const ctxLine = document.getElementById('salesLineChart').getContext('2d');
                salesChart = new Chart(ctxLine, {
                    type: 'line',
                    data: {
                        labels: data.salesLabels && data.salesLabels.length ? data.salesLabels : ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun'],
                        datasets: [{
                            label: 'Monthly Revenue',
                            data: data.salesData && data.salesData.length ? data.salesData : [0, 0, 0, 0, 0, 0],
                            borderColor: '#0d6efd',
                            backgroundColor: 'rgba(13, 110, 253, 0.05)',
                            fill: true,
                            tension: 0.3
                        }]
                    },
                    options: {
                        responsive: true,
                        maintainAspectRatio: false,
                        plugins: { legend: { display: false } },
                        scales: { y: { beginAtZero: true } }
                    }
                });

                const ctxPie = document.getElementById('productTypePieChart').getContext('2d');
                productTypeChart = new Chart(ctxPie, {
                    type: 'doughnut',
                    data: {
                        labels: data.pieLabels && data.pieLabels.length ? data.pieLabels : ['No Data'],
                        datasets: [{
                            data: data.pieData && data.pieData.length ? data.pieData : [100],
                            backgroundColor: ['#0d6efd', '#198754', '#dc3545', '#ffc107', '#0dcaf0', '#6c757d']
                        }]
                    },
                    options: {
                        responsive: true,
                        maintainAspectRatio: false,
                        plugins: { legend: { position: 'bottom' } }
                    }
                });
            },
            error: function(xhr, status, error) {
                console.error('Failed to update dashboard data metrics', error);
                hideSkeletons();
            }
        });
    }

    loadDashboardData();

    $('#refresh-btn').on('click', function() {
        loadDashboardData();
    });
});