/**
 * 
 */
$(document).ready(function() {

	$(document).on('click', '.qty-btn', function(e) {
		e.preventDefault();
		var $btn = $(this);
		var $input = $btn.closest('.quantity-input').find('.qty-text');
		if (!$input.length) return;

		var currentVal = parseInt($input.val()) || 1;
		var maxQty = $input.attr('data-max-quantity') || 9999;

		if ($btn.hasClass('plus')) {
			if (currentVal < maxQty) {
				$input.val(currentVal + 1);
			}
		} else if ($btn.hasClass('minus')) {
			if (currentVal > 1) {
				$input.val(currentVal - 1);
			}
		}

		$input.trigger('change');
	});

	$(document).on('change keyup', '.qty-text', function() {
		var $input = $(this);
		var val = parseInt($input.val()) || 1;
		var maxQty = parseInt($input.attr('data-max-quantity')) || 9999;

		if (val < 1) val = 1;
		if (val > maxQty) val = maxQty;
		$input.val(val);

		var $buyNow = $(this).closest('.product-actions')
			.next().next('.action-buttons')
			.find('.btn-add-to-cart');
		if ($buyNow.length) {
			$buyNow.attr('data-quantity', val);
		}
		
		var $buyNow = $(this).closest('.product-actions')
					.next().next('.action-buttons')
					.find('.btn-buy-now');
				if ($buyNow.length) {
					$buyNow.attr('data-quantity', val);
				}
	});

	$(document).on('click', '.fav-btn', function() {
		var $btn = $(this);
		var productId = $btn.data('productid');
		var wasActive = $btn.hasClass('active');

		$btn.toggleClass('active').prop('disabled', true);

		$.ajax({
			url: CONTEXT_PATH + 'fav/add-or-remove',
			method: 'POST',
			contentType: "application/json; charset=utf-8",
			data: JSON.stringify({ id: productId }),
			success: function(response) {
				showSuccess(response);
				$.get(CONTEXT_PATH + 'fav/count', function(count) {
					$('.total-wishlist').text(count);
				}).fail(function() {
					console.error('Failed to update total-wishlist');
				});
			},
			error: function(xhr) {
				$btn.toggleClass('active', wasActive);
				showError(xhr.responseText || 'An error occurred');
			},
			complete: function() {
				$btn.prop('disabled', false);
			}
		});
	});


	$(document).on('click', '.btn-add-to-cart', function(e) {
		e.preventDefault();
		var $btn = $(this);
		var itemId = $btn.attr('data-itemid');

		var quantity = $btn.attr('data-quantity');
		
		var shopId = $("#currentShopId").val();

		$btn.prop('disabled', true);

		$.ajax({
			url: CONTEXT_PATH + 'cart/add',
			method: 'POST',
			contentType: 'application/json; charset=utf-8',
			data: JSON.stringify({
				itemId: parseInt(itemId),
				quantity: parseInt(quantity),
				shopId: shopId
			}),
			success: function(response) {
				showSuccess(response.message || response);

				$.get(CONTEXT_PATH + 'cart/count', function(count) {
					$('.total-cart').text(count);

					$('#floatingCart .cart-button').addClass('cart-bump');
					
					updateSuggestionVisibility(count);
					
					setTimeout(function() {
						$('#floatingCart .cart-button').removeClass('cart-bump');
					}, 500);

				}).fail(function() {
					console.error('Failed to update cart count');
				});
			},
			error: function(xhr) {
				var errorMsg = xhr.responseText || 'An error occurred';
				try {
					var err = JSON.parse(xhr.responseText);
					errorMsg = err.message || errorMsg;
				} catch (e) { }
				showError(errorMsg);
			},
			complete: function() {
				$btn.prop('disabled', false);
			}
		});
	});
	
	$(document).on('click', '.btn-buy-now', function(e) {
			e.preventDefault();
			var $btn = $(this);
			var itemId = $btn.attr('data-itemid');

			var quantity = $btn.attr('data-quantity');
			
			var shopId = $("#currentShopId").val();

			$btn.prop('disabled', true);

			$.ajax({
				url: CONTEXT_PATH + 'cart/buy-now',
				method: 'POST',
				contentType: 'application/json; charset=utf-8',
				data: JSON.stringify({
					itemId: parseInt(itemId),
					quantity: parseInt(quantity),
					shopId: shopId
				}),
				success: function(response) {
					if(response.data)
						window.location.href = CONTEXT_PATH + 'customer/orders/checkout?cartIds=' + response.data.id;
					else
						showError(response.message || response);
				},
				error: function(xhr) {
					var errorMsg = xhr.responseText || 'An error occurred';
					try {
						var err = JSON.parse(xhr.responseText);
						errorMsg = err.message || errorMsg;
					} catch (e) { }
					showError(errorMsg);
				},
				complete: function() {
					$btn.prop('disabled', false);
				}
			});
		});
	
	$(document).on('click', "#closeSuggestion", function(){
		sessionStorage.setItem(SUGGESTION_CLOSED_KEY, true);
		updateSuggestionVisibility(0)
	})
	updateSuggestionVisibility(0);
});

const SUGGESTION_CLOSED_KEY = 'cartSuggestionClosed';

function shouldShowSuggestion() {
    return !sessionStorage.getItem(SUGGESTION_CLOSED_KEY);
}

function updateSuggestionVisibility(count) {
    var $suggestion = $('#cartSuggestion');
    if (!$suggestion.length) return;

    if (shouldShowSuggestion(count) && count <= 0) {
        $suggestion.removeClass('d-none');
    } else {
        $suggestion.addClass('d-none');
    }
}

function roundToNearest50(amount) {
    // Round to nearest 50
    return Math.round(amount / 50) * 50;
}