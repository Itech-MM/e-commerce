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
        const $item = $(this);
        const notifId = $item.data('notificationid');
        const targetId = $item.data('targetid');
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
            const $item = $('.notification-item[data-notificationid="' + notificationId + '"]');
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
        /*badge.textContent = notificationCount;*/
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

    if (noItem) noItem.remove();

    let iconClass, title, description;
    if (order.type == 1) {
        iconClass = 'fas fa-shopping-cart text-success';
        title = 'New Order';
        description = `Order #<strong>${order.code}</strong> has been placed.`;
    } else {
        iconClass = 'fas fa-exchange-alt text-info';
        title = 'Order Updated';
        description = `Order #<strong>${order.code}</strong> status changed to <strong>${order.status}</strong>`;
    }

    window.playNewOrderSound();

    const notificationHtml = `
        <li class="dropdown-item-modern notification-item unread-notification"
            data-notificationid="${order.notificationId}"
            data-targetid="${order.orderId}"
            data-ordercode="${order.code}">
            <div class="d-flex gap-3">
                <div class="notification-icon-wrapper flex-shrink-0">
                    <i class="${iconClass}"></i>
                </div>
                <div class="flex-grow-1" style="min-width: 0;">
                    <div class="d-flex justify-content-between align-items-baseline mb-1">
                        <span class="notification-title">${title}</span>
                        <span class="notification-time">${order.timestamp || 'Just now'}</span>
                    </div>
                    <p class="notification-desc mb-0 text-break">${description}</p>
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

    const items = notificationList.querySelectorAll('.notification-item');
    if (items.length > maxNotifications) {
        items[items.length - 1].remove();
    }

    notificationCount++;
    updateNotificationBadge();
}