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

    $(document).on('click', '.product-thumb', function() {
        var newSrc = $(this).data('image');
        $('#mainProductImage').attr('src', newSrc);
        $('.product-thumb').removeClass('active');
        $(this).addClass('active');
    });

    $(document).on('click', '.variant-chip', function() {

        if ($(this).hasClass("shop")) {
            var shopId = $(this).data('shopid');
            $('#currentShopId').val(shopId);
            $('.variant-chip.shop').removeClass('active')
            updateQuantityForSelectedShop(shopId);
            $(this).addClass('active');

            var targetOffset = $('.product-detail-card').offset().top - 100;

            $('html, body').animate({
                scrollTop: targetOffset
            }, 300);
            return;
        }

        var itemId = $(this).data('itemid');
        var selectedColorId = $(this).data('colorid');
        var selectedProductId = $(this).data('productid');
        var shopId = $("#currentShopId").val();

        var url = shopId && shopId != '' ? `${CONTEXT_PATH}product/get-item-detail?itemId=${itemId}&shopId=${shopId}`
            : `${CONTEXT_PATH}product/get-item-detail?itemId=${itemId}`;

        $.ajax({
            url: url,
            type: 'GET',
            dataType: 'json',
            success: function(item) {
                $('#currentItemId').val(item.id);

                $('#itemName').text(LANGUAGE == 'mm' ? item.nameMm : item.name);

                $('.product-code span').text(item.code);

                updateStockAndQuantity(item);

                var $badgesContainer = $('#status-container');
                $badgesContainer.empty();
                if (item.newArrivalStatus === 1) {
                    var newStatus = $('#newLabel').val() || item.newArrivalStatusDesc;
                    $badgesContainer.append('<span class="status-badge new-arrival"><i class="fas fa-star me-1"></i><span>' + (newStatus || 'New Arrival') + '</span></span>');
                }
                if (item.popularStatus === 1) {
                    var popularStatus = $('#popularLabel').val() || item.popularStatusDesc;
                    $badgesContainer.append('<span class="status-badge popular"><i class="fas fa-fire me-1"></i><span>' + (popularStatus || 'Popular') + '</span></span>');
                }
                if (item.promotionStatus === 1) {
                    var promotionStatus = $('#promotionLabel').val() || item.promotionStatusDesc;
                    var iconClass = (item.rewardType === 2) ? 'fa-gift' : 'fa-percentage';
                    $badgesContainer.append('<span class="status-badge promotion"><i class="fas ' + iconClass + ' me-1"></i><span>' + (promotionStatus || 'Promotion') + '</span></span>');
                }

                if (item.originalPriceDesc && item.originalPriceDesc !== item.sellPriceDesc) {
                    $('.old-price').text(item.originalPriceDesc).show();
                } else {
                    $('.old-price').text('').hide();
                }
                $('.current-price').text(item.sellPriceDesc || '');

                $('#mainProductImage').attr('src', item.defaultImage || '/images/product-default-img.png');

                var images = [item.defaultImage, item.image1, item.image2, item.image3, item.image4].filter(function(img) { return img; });
                var $carousel = $('#productImagesCarousel');
                if ($carousel.data('owl.carousel')) {
                    $carousel.trigger('destroy.owl.carousel').removeClass('owl-carousel owl-loaded');
                }
                $carousel.empty();
                images.forEach(function(imgSrc) {
                    $carousel.append('<div class="product-thumb" data-image="' + imgSrc + '"><img src="' + imgSrc + '" alt="Product image"></div>');
                });
                $carousel.addClass('owl-carousel owl-theme').owlCarousel({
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
                $('.product-thumb').first().addClass('active');

                $('.variant-chip.color, .variant-chip.size').removeClass('active');
                if (item.colorTemplateDTO && item.colorTemplateDTO.id) {
                    $('.variant-chip.color[data-colorid="' + item.colorTemplateDTO.id + '"]').addClass('active');
                }

                if (item.sizeTemplateItemDTO && item.sizeTemplateItemDTO.id) {
                    $('.variant-chip.size[data-sizeid="' + item.sizeTemplateItemDTO.id + '"]').addClass('active');
                }

                var url = new URL(window.location.href);
                url.searchParams.set('itemId', item.id);
                window.history.replaceState({}, '', url);

                $('.btn-add-to-cart').attr("data-itemid", item.id);
                $('.btn-buy-now').attr("data-itemid", item.id);

                if (selectedColorId) {
                    getAvailableSize(selectedColorId, selectedProductId);
                }
				
				var $promoBox = $('.promo-detail-box');
				
				if (item.hasPromotion) {
				    var iconClass = 'fa-percentage'; // Default
				    if (item.rewardType === 2) iconClass = 'fa-hand-holding-usd';
				    else if (item.rewardType === 3) iconClass = 'fa-gift';
				    else if (item.rewardType === 4) iconClass = 'fa-layer-group';
				    
				    var promotionLabel = item.promotionLabel || 'Promotion';
				    
				    $badgesContainer.append(`
				        <span class="status-badge promotion">
				            <i class="fas ${iconClass} me-1"></i>
				            <span>${promotionLabel}</span>
				        </span>
				    `);
				}

				if (item.hasPromotion) {
				    let type = item.rewardType || 1;
				    let css = 'promo-discount';
				    let icon = 'fa-percentage';
				    
				    let labelOff = $('#labelOff').val();
				    let labelSave = $('#labelSave').val();
				    let labelGetCashback = $('#labelGetCashback').val();
				    let labelIncludes = $('#labelIncludes').val();
				    let labelTiered = $('#labelTiered').val();
				    let desc = '';

				    if (type === 1) {
				        css = 'promo-discount';
				        icon = 'fa-percentage';
				        let parts = [];
				        if (item.discountPercent) parts.push(item.discountPercent + '% ' + labelOff);
				        if (item.discountAmountDesc) parts.push(labelSave + ' ' + item.discountAmountDesc);
				        desc = parts.join(' ');
				    } else if (type === 2) {
				        css = 'promo-cashback';
				        icon = 'fa-hand-holding-usd';
				        desc = `${labelGetCashback} ${item.discountAmountDesc}`;
				    } else if (type === 3) {
				        css = 'promo-gift';
				        icon = 'fa-gift';
				        desc = `${labelIncludes}: ${item.freeGiftSku}`;
				    } else if (type === 4) {
				        css = 'promo-tired';
				        icon = 'fa-layer-group';
				        desc = labelTiered;
				    }

				    $promoBox.html(`
				        <div class="promo-card ${css}">
				            <div class="promo-icon-wrapper">
				                <i class="fas ${icon}"></i>
				            </div>
				            <div class="promo-content">
				                <span class="promo-label">${item.promotionLabel || ''}</span>
				                <p class="promo-desc">${desc}</p>
				            </div>
				        </div>
				    `).show();
				} else {
				    $promoBox.hide();
				}
				
            },
            error: function(xhr, status, error) {
                console.error('Failed to fetch item details', error);
                $('.btn-add-to-cart, .btn-buy-now').prop('disabled', true);
            }
        });
    });

    $('.stock-badge span:first').data('in-stock-text', $('.stock-badge span:first').text());
    $('.stock-badge span:first').data('out-stock-text', $('.stock-badge span:first').text() === 'In Stock' ? 'Out of Stock' : $('.stock-badge span:first').text());

    getAvailableSize($('#selectedColorId').val(), $('#productId').val());

    function getAvailableSize(colorId, productId) {
        $.ajax({
            url: `${CONTEXT_PATH}product/get-available-size?colorId=${colorId}&productId=${productId}`,
            type: 'GET',
            dataType: 'json',
            success: function(response) {
                $('.variant-chip.size').each(function() {
                    var itemId = $(this).data('itemid');
                    var exists = response.some(item => item.id === itemId);

                    if (!exists) {
                        $(this).addClass('hide');
                    } else {
                        $(this).removeClass('hide');
                    }
                });
            },
            error: function(xhr, status, error) {
                console.error('Failed to fetch item details', error);
            }
        });
    }
    if ($('#currentShopId').val())
        updateQuantityForSelectedShop($('#currentShopId').val());
});

function updateQuantityForSelectedShop(shopId) {
    var itemId = $('#currentItemId').val();
    if (!itemId) {
        console.warn('No current item selected');
        return;
    }

    $.ajax({
        url: `${CONTEXT_PATH}product/get-item-quantity?itemId=${itemId}&shopId=${shopId}`,
        type: 'GET',
        dataType: 'json',
        success: function(response) {
            if (response && response.success) {
                var quantity = response.data || 0;
                var tempItem = { quantity: quantity };
                updateStockAndQuantity(tempItem);
            } else {
                console.error('Failed to get quantity', response);
                $('.btn-add-to-cart, .btn-buy-now').prop('disabled', true);
            }
        },
        error: function(xhr, status, error) {
            console.error('Failed to fetch item quantity', error);
            $('.btn-add-to-cart, .btn-buy-now').prop('disabled', true);
        }
    });
}

function updateStockAndQuantity(item) {
    var inStock = item.quantity > 0;

    $('#itemQuantity').val(item.quantity);
    $('#quantity').attr('data-max-quantity', item.quantity);
    $('.qty-text').val(1);
    var $stockBadge = $('.stock-badge');
    if (inStock) {
        $stockBadge.removeClass('out-of-stock').addClass('in-stock');
        $stockBadge.find('i').removeClass('fa-exclamation-circle').addClass('fa-check-circle');
        $stockBadge.find('span:first').text($stockBadge.data('instock') || 'In Stock');
        if ($stockBadge.find('.stock-count').length) {
            $stockBadge.find('.stock-count').text('(' + item.quantity + ')').show();
        } else {
            $stockBadge.append('<span class="stock-count">(' + item.quantity + ')</span>');
        }
        $('.btn-add-to-cart, .btn-buy-now').prop('disabled', false);
    } else {
        $stockBadge.removeClass('in-stock').addClass('out-of-stock');
        $stockBadge.find('i').removeClass('fa-check-circle').addClass('fa-exclamation-circle');
        $stockBadge.find('span:first').text($stockBadge.data('outstock') || 'Out of Stock');
        $stockBadge.find('.stock-count').hide();
        $('.btn-add-to-cart, .btn-buy-now').prop('disabled', true);
    }
}