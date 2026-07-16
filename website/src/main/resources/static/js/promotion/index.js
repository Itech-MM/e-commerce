$(function () {
	var $filterBar = $('#promoFilterBar');
	if ($filterBar.length === 0) return;
 
	var promotionId = $filterBar.data('promotion-id');
	var $grid = $('#promoItemsGrid');
	var $emptyState = $('#promoEmptyState');
	var $loadMoreBtn = $('#loadMoreBtn');
	var $categoryFilter = $('#categoryFilter');
	var $rewardTypeFilter = $('#rewardTypeFilter');
	var $searchInput = $('#itemSearchInput');
	var $applyBtn = $('#applyFilterBtn');
 
	var PAGE_SIZE = 12;
	var currentPage = 0;
	var isLoading = false;
	var suffix = $('.currency-suffix').first().text() || '';
	var $loader = $('<div id="promoLoader" class="col-12 text-center py-5"><div class="spinner-border text-dark" role="status"></div></div>');
 
	function buildItemCard(item) {
		var lang = $('html').attr('lang') === 'mm' ? 'mm' : 'en';
		var displayName = (lang === 'mm' && item.nameMm) ? item.nameMm : item.name;
 
		var badgeHtml = '';
		if (item.newArrivalStatus === 1) {
			badgeHtml += '<div class="badge-new">New</div>';
		}
		if (item.hasPromotion) {
			badgeHtml += '<div class="badge-promo"><i>';
			if (item.rewardType === 1) {
				badgeHtml += '<i class="fas fa-tags" title="Discount"></i>';
			} else if (item.rewardType === 2) {
				badgeHtml += '<i class="fas fa-gift" title="Free Gift"></i>';
			} else {
				badgeHtml += '<i class="fas fa-bolt"></i>';
			}
			badgeHtml += '</i></div>';
		}
 
		var favActive = (item.productDTO && item.productDTO.fav) ? 'active' : '';
		badgeHtml += '<button class="fav-btn shadow ' + favActive + '" data-productid="' + item.productId + '"><i class="far fa-heart"></i></button>';
 
		var colorDotHtml = '';
		if (item.colorTemplateDTO && item.colorTemplateDTO.code) {
			colorDotHtml = '<div class="color-dot" style="background-color:' + item.colorTemplateDTO.code + ';"></div>';
		}
 
		var brandHtml = item.brandLogo ? '<div class="color-dot image-fluid"><img src="' + item.brandLogo + '"></div>' : '';
 
		return '<div class="col-6 col-md-3 col-lg-2 mb-4" data-itemid="' + item.id + '">' +
			'<div class="item-card glass h-100">' +
				'<div class="badge-container">' + badgeHtml + '</div>' +
				'<div class="card-img-top">' +
					'<a href="'+CONTEXT_PATH+'product/detail?id=' + item.productId + '&itemId=' + item.id + '">' +
						'<img src="' + item.defaultImage + '" alt="' + displayName + '">' +
					'</a>' +
				'</div>' +
				'<div class="card-body">' +
					'<h5 class="card-title">' + displayName + '</h5>' +
					'<div class="d-flex justify-content-between align-items-center">' +
						'<div class="d-flex flex-column">' +
							'<span><span class="price">' + item.sellPriceDesc + '</span><strong class="currency-suffix">' + suffix + '</strong></span>' +
						'</div>' +
					'</div>' +
					'<div class="d-flex mt-1 align-items-center justify-content-between gap-2 product-listing">' +
						'<div class="d-flex align-items-center gap-2">' + colorDotHtml + brandHtml + '</div>' +
						'<button data-itemid="' + item.id + '" data-quantity="1" class="btn-add-to-cart btn btn-dark border-0 text-right fs-6 px-2" style="border-radius: 10px !important;">' +
							'<i class="fas fa-cart-plus"></i>' +
						'</button>' +
					'</div>' +
				'</div>' +
			'</div>' +
		'</div>';
	}
 
	function fetchItems(reset) {
		if (isLoading) return;
		isLoading = true;
 
		if (reset) {
			currentPage = 0;
			$grid.empty();
			$emptyState.addClass('d-none');
		}
 
		$grid.append($loader);
		$loadMoreBtn.addClass('d-none');
 
		$.ajax({
			url: CONTEXT_PATH + 'promotion/' + promotionId + '/items',
			type: 'GET',
			data: {
				categoryId: $categoryFilter.val() || '',
				rewardType: $rewardTypeFilter.val() || '',
				name: $searchInput.val() || '',
				page: currentPage,
				size: PAGE_SIZE
			},
			headers: { 'X-Requested-With': 'XMLHttpRequest' },
			dataType: 'json'
		}).done(function (data) {
			$loader.remove();
			var content = data.content || [];
 
			$.each(content, function (index, item) {
				$grid.append(buildItemCard(item));
			});
 
			if (currentPage === 0 && content.length === 0) {
				$emptyState.removeClass('d-none');
			} else {
				$emptyState.addClass('d-none');
			}
 
			if (data.last === false) {
				$loadMoreBtn.removeClass('d-none');
			} else {
				$loadMoreBtn.addClass('d-none');
			}
		}).fail(function () {
			$loader.remove();
		}).always(function () {
			isLoading = false;
		});
	}
 
	fetchItems(true);
 
	$applyBtn.on('click', function () { fetchItems(true); });
	$categoryFilter.on('change', function () { fetchItems(true); });
	$rewardTypeFilter.on('change', function () { fetchItems(true); });
	$searchInput.on('keyup', function (e) {
		if (e.key === 'Enter') fetchItems(true);
	});
 
	$loadMoreBtn.on('click', function () {
		currentPage += 1;
		fetchItems(false);
	});
});