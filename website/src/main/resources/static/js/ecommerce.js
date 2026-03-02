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
		console.log(maxQty)
		if (val < 1) val = 1;
		if (val > maxQty) val = maxQty;
		$input.val(val);
	});

});