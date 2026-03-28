/**
 * 
 */
let notificationCount = 0;
const maxNotifications = 20;

$(document).ready(function(){
	connectWebSocket(pushOrderNotification)
});

function pushOrderNotification(order) {
    const notificationList = document.getElementById('notificationList');
    const noNotificationsItem = document.getElementById('noNotificationsItem');
    const notificationBadge = document.getElementById('notificationBadge');

    let icon, colorClass, title;
    if (order.type == 1) { // new order
        icon = '<i class="fas fa-shopping-cart text-success me-2"></i>';
        colorClass = '';
        title = 'New Order';
		
    } else { // status update
        icon = '<i class="fas fa-exchange-alt text-info me-2"></i>';
        colorClass = '';
        title = 'Order Updated';
    }
	
	window.playNewOrderSound();

    const notificationHtml = `
        <li class="dropdown-item py-2 border-bottom ${colorClass}" data-order-id="${order.orderId}">
            <div class="d-flex align-items-start">
                <div class="mt-1 flex-shrink-0">
                    ${icon}
                </div>
                <div class="flex-grow-1 ms-2" style="min-width: 0;">
                    <div class="d-flex justify-content-between align-items-center">
                        <strong>${title}</strong>
                        <small class="text-muted flex-shrink-0 ms-2">${order.timestamp || 'Just now'}</small>
                    </div>
                    <div class="small text-break">
                        ${order.type == 1 ? 
                            'Order #<strong>' + order.code + '</strong> has been placed.' : 
                            'Order #<strong>' + order.code + '</strong> status changed to <strong>' + order.status + '</strong>'}
                    </div>
                </div>
            </div>
        </li>
    `;

    // Remove "No notifications" placeholder if present
    if (noNotificationsItem) {
        noNotificationsItem.remove();
    }

    // Insert new notification at the top
    const firstItem = notificationList.querySelector('li:first-child + li');
    if (firstItem) {
        firstItem.insertAdjacentHTML('beforebegin', notificationHtml);
    } else {
        notificationList.insertAdjacentHTML('afterbegin', notificationHtml);
    }

    // Limit the number of notifications
    const items = notificationList.querySelectorAll('li:not(.dropdown-header):not(.dropdown-footer)');
    if (items.length > maxNotifications) {
        items[items.length - 1].remove();
    }

    // Increment count and update badge
    notificationCount++;
    notificationBadge.textContent = notificationCount;
    notificationBadge.style.display = 'inline-block';

    // Make clickable
    const newItem = notificationList.querySelector(`li[data-order-id="${order.orderId}"]`);
    if (newItem) {
        newItem.style.cursor = 'pointer';
        newItem.addEventListener('click', function(e) {
            window.location.href = `${CONTEXT_PATH}orders/${order.orderId}/details`;
        });
    }
}