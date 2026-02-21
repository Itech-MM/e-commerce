$(document).ready(function() {
	$('#productImagesCarousel').owlCarousel({
		items: 4,
		loop: false,
		margin: 8,
		nav: true,
		dots: false,
		autoplay: false,
		responsive: {
			0: { items: 2 },
			600: { items: 3 },
			1000: { items: 4 }
		}
	});

	$('#variantCarousel').owlCarousel({
		items: 4,
		loop: false,
		margin: 8,
		nav: true,
		dots: false,
		autoplay: false,
		responsive: {
			0: { items: 2 },
			600: { items: 3 },
			1000: { items: 4 }
		}
	});

	$('.product-thumb').on('click', function() {
		var newSrc = $(this).data('image');
		$('#mainProductImage').attr('src', newSrc);
		$('.product-thumb').removeClass('active');
		$(this).addClass('active');
	});

	$('.product-thumb').first().addClass('active');
});