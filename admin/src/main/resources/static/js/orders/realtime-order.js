let notificationCount = 0;
const maxNotifications = 20;

$(document).ready(function(){
    notificationCount = unreadCount;
    updateNotificationBadge();
    if (notificationCount > 0) {
        removeNoNotificationsPlaceholder();
    }
    connectWebSocket(pushOrderNotification);
    $(document).on('click', '.notification-item', function(e) {
		console.log("click")
        const $item = $(this);
        const notifId = $item.data('notificationid');
		const targetId = $item.data('targetid');
		console.log(notifId, targetId)
        if (targetId) {
            markAsRead(notifId, targetId);
            
        }
    });
});

function markAsRead(notificationId, targetId) {
    if (!notificationId) return;
    $.ajax({
        url: CONTEXT_PATH + 'notifications/' + notificationId + '/read',
        method: 'POST',
        success: function() {
            const $item = $('.notification-item[data-notification-id="' + notificationId + '"]');
            if ($item.hasClass('unread-notification')) {
                $item.removeClass('unread-notification');
                notificationCount = Math.max(0, notificationCount - 1);
                updateNotificationBadge();
            }
			window.location.href = CONTEXT_PATH + 'orders/' + targetId + '/details';
        },
        error: function() {
            console.error('Failed to mark notification as read');
        }
    });
}

function updateNotificationBadge() {
    const badge = document.getElementById('notificationBadge');
    if (notificationCount > 0) {
        badge.textContent = notificationCount;
        badge.style.display = 'inline-block';
    } else {
        badge.style.display = 'none';
    }
}

function removeNoNotificationsPlaceholder() {
    const noItem = document.getElementById('noNotificationsItem');
    if (noItem) noItem.remove();
}

function pushOrderNotification(order) {
    const notificationList = document.getElementById('notificationList');
    const noItem = document.getElementById('noNotificationsItem');
    const badge = document.getElementById('notificationBadge');

    if (noItem) noItem.remove();

    let icon, title;
    if (order.type == 1) {
        icon = '<i class="fas fa-shopping-cart text-success me-2"></i>';
        title = 'New Order';
    } else {
        icon = '<i class="fas fa-exchange-alt text-info me-2"></i>';
        title = 'Order Updated';
    }

    window.playNewOrderSound();

    const notificationHtml = `
        <li class="dropdown-item py-2 border-bottom notification-item unread-notification"
            data-notificationid="${order.notificationId}"
			data-targetid="${order.orderId}"
            data-ordercode="${order.code}">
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

    const firstItem = notificationList.querySelector('li:first-child + li');
    if (firstItem) {
        firstItem.insertAdjacentHTML('beforebegin', notificationHtml);
    } else {
        notificationList.insertAdjacentHTML('afterbegin', notificationHtml);
    }

    const items = notificationList.querySelectorAll('li:not(.dropdown-header):not(.dropdown-footer)');
    if (items.length > maxNotifications) {
        items[items.length - 1].remove();
    }

    notificationCount++;
    updateNotificationBadge();
}