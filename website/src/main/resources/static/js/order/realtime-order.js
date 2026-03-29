let notificationCountDesktop = 0;
let notificationCountMobile = 0;
const maxNotifications = 20;

$(document).ready(function() {
	// Initialize counts from server
	notificationCountDesktop = customerUnreadCount;
	notificationCountMobile = customerUnreadCount;
	updateNotificationBadge('desktop');
	updateNotificationBadge('mobile');
	removeNoNotificationsPlaceholder('desktop');
	removeNoNotificationsPlaceholder('mobile');

	// WebSocket connection
	connectWebSocket(pushOrderNotification);

	// Global click handler for desktop notifications
	$(document).on('click', '.notification-item', function(e) {
		const $item = $(this);
		const notifId = $item.data('notificationid');
		const orderCode = $item.data('ordercode');
		if (orderCode) {
			if (notifId && notifId !== 0) {
				markAsRead(notifId, 'desktop', orderCode);
			} else {
				markAsReadByOrderCode(orderCode, 'desktop');
			}

		}
	});

	// Global click handler for mobile notifications
	$(document).on('click', '.notification-item-mobile', function(e) {
		const $item = $(this);
		const notifId = $item.data('notificationid');
		const orderCode = $item.data('ordercode');
		if (orderCode) {
			if (notifId && notifId !== 0) {
				markAsRead(notifId, 'mobile', orderCode);
			} else {
				markAsReadByOrderCode(orderCode, 'mobile');
			}
			window.location.href = CONTEXT_PATH + 'customer/orders/' + orderCode;
		}
	});
});

function markAsRead(notificationId, device, orderCode) {
	if (!notificationId) return;
	$.ajax({
		url: CONTEXT_PATH + 'customer/notifications/' + notificationId + '/read',
		method: 'POST',
		success: function() {
			const selector = device === 'desktop' ? '.notification-item' : '.notification-item-mobile';
			const $item = $(selector + '[data-notification-id="' + notificationId + '"]');
			if ($item.hasClass('unread-notification')) {
				$item.removeClass('unread-notification');
				if (device === 'desktop') {
					notificationCountDesktop = Math.max(0, notificationCountDesktop - 1);
					updateNotificationBadge('desktop');
				} else {
					notificationCountMobile = Math.max(0, notificationCountMobile - 1);
					updateNotificationBadge('mobile');
				}
			}
			window.location.href = CONTEXT_PATH + 'customer/orders/' + orderCode;
		},
		error: function() {
			console.error('Failed to mark notification as read');
		}
	});
}

function markAsReadByOrderCode(orderCode, device) {
	$.ajax({
		url: CONTEXT_PATH + 'customer/notifications/read-by-order',
		method: 'POST',
		data: { orderCode: orderCode },
		success: function() {
			const selector = device === 'desktop' ? '.notification-item' : '.notification-item-mobile';
			const $items = $(selector + '[data-order-code="' + orderCode + '"]');
			$items.each(function() {
				if ($(this).hasClass('unread-notification')) {
					$(this).removeClass('unread-notification');
				}
			});
			fetchUnreadCount();
			window.location.href = CONTEXT_PATH + 'customer/orders/' + orderCode;
		},
		error: function() {
			console.error('Failed to mark notifications as read by order');
		}
	});
}

function fetchUnreadCount() {
	$.ajax({
		url: CONTEXT_PATH + 'customer/notifications/unread-count',
		method: 'GET',
		success: function(data) {
			notificationCountDesktop = data.count;
			updateNotificationBadge('desktop');
			notificationCountMobile = data.count;
			updateNotificationBadge('mobile');
		},
		error: function() {
			console.error('Failed to fetch unread count');
		}
	});
}

function updateNotificationBadge(device) {
	const badge = device === 'desktop' ? document.getElementById('notificationBadge') : document.getElementById('notificationBadgeMobile');
	const count = device === 'desktop' ? notificationCountDesktop : notificationCountMobile;
	if (count > 0) {
		badge.textContent = count;
		badge.style.display = 'inline-block';
	} else {
		badge.style.display = 'none';
	}
}

function removeNoNotificationsPlaceholder(device) {
	const noItem = device === 'desktop' ? document.getElementById('noNotificationsItem') : document.getElementById('noNotificationsItemMobile');
	if (noItem && (device === 'desktop' ? notificationCountDesktop : notificationCountMobile) > 0) {
		noItem.remove();
	}
}

function pushOrderNotification(order) {
	const desktopList = document.getElementById('notificationList');
	const mobileList = document.getElementById('notificationListMobile');
	const desktopNoItem = document.getElementById('noNotificationsItem');
	const mobileNoItem = document.getElementById('noNotificationsItemMobile');
	const notiId = order.notificationId;

	let icon, title;
	if (order.type == 1) {
		icon = '<i class="fas fa-shopping-cart text-success me-2"></i>';
		title = 'New Order';
	} else {
		icon = '<i class="fas fa-bell text-danger me-2"></i>';
		title = 'Order Updated';
	}

	window.playNewOrderSound();

	$("#notificationListMobile").find(`li[data-notificationid="${notiId}"`).remove();
	$("#notificationList").find(`li[data-notificationid="${notiId}"`).remove();

	const notificationHtml = `
        <li class="dropdown-item py-2 border-bottom notification-item unread-notification"
            data-notificationid="${notiId}"
			data-targetid="${order.targetId}"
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

	const mobileHtml = notificationHtml.replace('notification-item', 'notification-item-mobile');

	// Add to desktop list
	if (desktopNoItem) desktopNoItem.remove();
	const firstDesktopItem = desktopList.querySelector('li:first-child + li');
	if (firstDesktopItem) {
		firstDesktopItem.insertAdjacentHTML('beforebegin', notificationHtml);
	} else {
		desktopList.insertAdjacentHTML('afterbegin', notificationHtml);
	}
	// Add to mobile list
	if (mobileNoItem) mobileNoItem.remove();
	const firstMobileItem = mobileList.querySelector('li:first-child + li');
	if (firstMobileItem) {
		firstMobileItem.insertAdjacentHTML('beforebegin', mobileHtml);
	} else {
		mobileList.insertAdjacentHTML('afterbegin', mobileHtml);
	}

	// Trim lists
	const desktopItems = desktopList.querySelectorAll('li:not(.dropdown-header):not(.dropdown-footer)');
	if (desktopItems.length > maxNotifications) {
		desktopItems[desktopItems.length - 1].remove();
	}
	const mobileItems = mobileList.querySelectorAll('li:not(.dropdown-header):not(.dropdown-footer)');
	if (mobileItems.length > maxNotifications) {
		mobileItems[mobileItems.length - 1].remove();
	}

	// Update counts
	fetchUnreadCount()
}