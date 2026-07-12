$(document).ready(function() {
    let selectedPaymentTypeId = null;
    let selectedPaymentTypeCode = null;
    let selectedPaymentInstruction = null;
    let selectedPaymentQR = null;
    let selectedPaymentPhone = null;
    let selectedPaymentAccount = null;
    let selectedShopId = null;
    let appliedCoupon = null;
    let discountAmount = 0;
    let deliveryFee = 0;
    let currentServiceChargePercent = 0;
    let currentTaxPercent = 0;

    var localizationLabel = {
        phone: $("#payment-phone-label").text() || "Phone Number",
        account: $("#payment-account-label").text() || "Account Number"
    }

    let subtotal = 0;
    $('.cart-item').each(function() {
        let total = parseFloat($(this).data('total'));
        if (!isNaN(total)) subtotal += total;
    });
    $('#subtotal').text(formatMoney(subtotal));

    function updatePercentages() {
        const $selectedMethod = $('input[name="deliveryMethod"]:checked');
        const isFreeDelivery = $selectedMethod.data('fee') === 'free';
        
        let servicePercent = 0;
        let taxPercent = 0;

        if (isFreeDelivery) {
            const selectedShopCard = $('.shop-card.active');
            if (selectedShopCard.length) {
                servicePercent = parseFloat(selectedShopCard.data('service-charge-percent')) || 0;
                taxPercent = parseFloat(selectedShopCard.data('tax-percent')) || 0;
            } else {
                servicePercent = parseFloat($('#defaultServiceChargePercent').val()) || 0;
                taxPercent = parseFloat($('#defaultTaxPercent').val()) || 0;
            }
        } else {
            servicePercent = parseFloat($('#defaultServiceChargePercent').val()) || 0;
            taxPercent = parseFloat($('#defaultTaxPercent').val()) || 0;
        }

        currentServiceChargePercent = servicePercent;
        currentTaxPercent = taxPercent;
    }

    function finalizeUI() {
        updatePercentages();

        if (appliedCoupon) {
            if (appliedCoupon.discountType === 2) {
                discountAmount = (subtotal * appliedCoupon.discountValue) / 100;
                discountAmount = Math.min(discountAmount, subtotal);
            } else {
                discountAmount = appliedCoupon.discountValue;
            }
        } else {
            discountAmount = 0;
        }
        $('#discountAmount').text(formatMoney(discountAmount));

        let netAmount = subtotal - discountAmount;
        let serviceCharge = netAmount * (currentServiceChargePercent / 100);
        let tax = netAmount * (currentTaxPercent / 100);
        
        let totalAmount = netAmount + serviceCharge + tax + deliveryFee;
        let roundedTotal = roundToNearest50(totalAmount);

        $('#deliveryFee').text(formatMoney(deliveryFee));
        
        if (serviceCharge > 0) {
            $('#serviceChargeRow').show();
            $('#serviceChargeAmount').text(formatMoney(serviceCharge));
        } else {
            $('#serviceChargeRow').hide();
        }
        
        if (tax > 0) {
            $('#taxRow').show();
            $('#taxAmount').text(formatMoney(tax));
        } else {
            $('#taxRow').hide();
        }
        
        $('#total').text(formatMoney(roundedTotal));
    }

    function updateTotal() {
        const selectedMethodId = $('input[name="deliveryMethod"]:checked').val();
        
        if (!selectedMethodId) {
            deliveryFee = 0;
            finalizeUI();
            return;
        }

        const $method = $('.delivery-method').filter(function() {
            return $(this).data('id') == selectedMethodId;
        });
        const feeType = $method.data('fee');

        if (feeType === 'paid') {
            const cityId = $("#selectedCityId").val();
            if (cityId) {
                if (window.currentDeliveryFeeRequest) window.currentDeliveryFeeRequest.abort();
                
                $('#deliveryFee').text('Loading...');
                
                window.currentDeliveryFeeRequest = $.get(CONTEXT_PATH + 'customer/orders/get-delivery-fee?cityId=' + cityId)
                    .done(function(response) {
                        deliveryFee = response.success ? parseFloat(response.data) : 0;
                        finalizeUI();
                    })
                    .fail(function() {
                        deliveryFee = 0;
                        finalizeUI();
                    });
                return;
            } else {
                deliveryFee = 0;
            }
        } else {
            deliveryFee = 0;
        }

        finalizeUI();
    }

    $('input[name="deliveryMethod"]').on('change', function() {
        $('#selectedDeliveryMethod').val($(this).val());
        updateTotal();
        $('.delivery-method').removeClass('active');
        $(this).closest('.delivery-method').addClass('active');

        if ($(this).data("fee") == 'free') {
            fetchActiveShop();
        } else {
            hideActiveShop();
        }
    });

    $('input[name="deliveryMethod"]:checked').trigger('change');

    function formatMoney(amount) {
        return parseFloat(amount).toLocaleString('en-US', {
            minimumFractionDigits: 0,
            maximumFractionDigits: 0
        });
    }

    $(document).on('click', '.delivery-method', function() {
        $(this).find('input[name="deliveryMethod"]').prop("checked", true).trigger('change');
    });

    $("#addressButton").on('click', function() {
        $('#customerAddressModal').modal("show");
    });

    var $modal = $('#customerAddressModal');
    var selectedAddressId = null;

    $modal.on('change', '.address-radio', function() {
        selectedAddressId = $(this).val();
    });

    window.customerAddressList = [];

    $(document).on('addressSelected', function(event, addressId) {
        if (!addressId) return;
        const address = window.customerAddressList.find(addr => addr.id == addressId);
        if (!address) return;

        $('input[name="addressId"]').val(address.id);
        $('#selectedAddressId').val(address.id);
        $('#selectedCityId').val(address.cityId);

        updateAddressDisplay(address);
        updateTotal();
    });

    $('#selectAddressBtn').on('click', function() {
        if (selectedAddressId) {
            $('#selectedAddressId').val(selectedAddressId);
            $modal.modal('hide');
            $(document).trigger('addressSelected', [selectedAddressId]);
        } else {
            showError('Please select an address.');
        }
    });

    $('#addNewAddressBtn').on('click', function() {
        openAddAddressModal();
    });

    $modal.on('show.bs.modal', function() {
        fetchCustomerAddress();
        selectedAddressId = null;
    });

    $('#addressForm').submit(function(e) {
        e.preventDefault();
        const formData = {};
        $(this).serializeArray().forEach(item => {
            if (item.name === 'isDefault') {
                formData[item.name] = item.value === '1' ? 1 : 0;
            } else {
                formData[item.name] = item.value || null;
            }
        });
        if (formData.id) formData.id = parseInt(formData.id);
        formData.type = parseInt(formData.type);
        formData.cityId = parseInt(formData.cityId);
        formData.stateId = parseInt(formData.stateId);

        $.ajax({
            url: CONTEXT_PATH + 'customer/address',
            type: 'POST',
            contentType: 'application/json',
            data: JSON.stringify(formData),
            success: function(response) {
                if (response.success) {
                    showSuccess(response.message);
                    $('#addAddressModal').modal('hide');
                    location.reload();
                } else {
                    showError(response.message);
                }
            },
            error: function() {
                showError('An error occurred.');
            }
        });
    });

    $('#stateId').change(function() {
        const stateId = $(this).val();
        if (stateId) {
            loadCities(stateId);
        } else {
            $('#cityId').empty().append('<option value="">Select city</option>');
        }
    });

    function loadCities(stateId, selectedCityId) {
        $.get(CONTEXT_PATH + 'customer/address/cities', { stateId: stateId }, function(cities) {
            let options = '<option value="">Select city</option>';
            cities.forEach(c => {
                options += `<option value="${c.id}" ${c.id == selectedCityId ? 'selected' : ''}>${c.name}</option>`;
            });
            $('#cityId').html(options);
        }).fail(function() {
            console.error('Failed to load cities');
            showError('Could not load cities.');
        });
    }

    function updateAddressDisplay(address) {
        const cityName = address.city?.name || '';
        const stateName = address.state?.name || '';
        const country = address.country || '';
        const postalCode = address.postalCode || '';
        const cityStateCountry = [cityName, stateName, country].filter(Boolean).join(', ');
        const formattedAddress = address.formattedAddress ||
            [address.addressLine1, address.addressLine2, cityName, stateName, postalCode, country].filter(Boolean).join(', ');

        const addressHtml = `
            <div class="address-card">
                <input type="hidden" id="selectedCityId" value="${address.cityId || ''}">
                <input type="hidden" id="selectedAddressId" value="${address.id}">
                <p class="fw-semibold mb-1">${escapeHtml(address.name || '')}</p>
                <p class="small mb-1">${escapeHtml(formattedAddress)}</p>
                <p class="small text-muted mb-0">${escapeHtml(cityStateCountry)}</p>
                ${postalCode ? `<p class="small text-muted mb-0">Postal Code: ${escapeHtml(postalCode)}</p>` : ''}
            </div>
        `;
        $('#addressDisplayContainer').html(addressHtml);
    }

    $(".emptyAddNewBtn").off('click').on('click', function() {
        openAddAddressModal();
    });

    $(document).on('click', '.address-item', function() {
        $(this).find('input[type="radio"]').prop('checked', true).trigger('change');
    })

    $('.payment-radio').on('change', function() {
        selectedPaymentTypeId = $(this).val();
        const $method = $(this).closest('.payment-method');
        selectedPaymentTypeCode = $method.data('code');
        selectedPaymentInstruction = $method.data('instruction');
        selectedPaymentQR = $method.data('qr');
        selectedPaymentPhone = $method.data('phone');
        selectedPaymentAccount = $method.data('account');
        $('#selectedPaymentTypeId').val(selectedPaymentTypeId);

        $('.payment-method').removeClass('active');
        $method.addClass('active');
    });

    $(document).on('click', '.payment-method', function() {
        $(this).find('.payment-radio').prop('checked', true).trigger('change');
    });

    $('#placeOrderBtn').on('click', function() {
        if (!selectedPaymentTypeId) {
            showError($("#payment-error").text() || 'Please select a payment method');
            return;
        }
        const selectedMethod = $('input[name="deliveryMethod"]:checked').val();
        const $method = $('.delivery-method').filter(function() {
            return $(this).data('code') == selectedMethod;
        });
        const feeType = $method.data('fee');

        if (feeType === 'free') {
            if (!selectedShopId) {
                showError($('#selectShopError').text() || 'Please select a pickup shop.');
                return;
            }
        }

        if (selectedPaymentTypeCode == 1) {
            submitOrder();
        } else {
            showPaymentModal();
        }
    });

    function showPaymentModal() {
        const totalAmount = $('#total').text();
        $('#modalTotalAmount').text(totalAmount);

        let content = '';

        if (selectedPaymentQR) {
            content += `
	            <div class="text-center mb-3">
	                <div class="bg-white p-3 d-inline-block rounded-3 shadow-sm">
	                    <img src="${selectedPaymentQR}" class="img-fluid" style="max-height: 180px;" alt="QR Code">
	                </div>
	            </div>
	        `;
        }

        if (selectedPaymentPhone && !selectedPaymentQR) {
            content += `
	            <div class="card border-0 bg-light mb-3">
	                <div class="card-body d-flex justify-content-between align-items-center">
	                    <div>
	                        <i class="fas fa-phone-alt me-2 text-primary"></i>
	                        <strong>${localizationLabel.phone}:</strong>
	                        <span class="ms-2">${escapeHtml(selectedPaymentPhone)}</span>
	                    </div>
	                    <button class="btn btn-sm btn-outline-secondary copy-btn" data-copy="${escapeHtml(selectedPaymentPhone)}">
	                        <i class="far fa-copy"></i> Copy
	                    </button>
	                </div>
	            </div>
	        `;
        }

        if (selectedPaymentAccount && !selectedPaymentQR && !selectedPaymentPhone) {
            content += `
	            <div class="card border-0 bg-light mb-3">
	                <div class="card-body d-flex justify-content-between align-items-center">
	                    <div>
	                        <i class="fas fa-credit-card me-2 text-primary"></i>
	                        <strong>${localizationLabel.account}:</strong>
	                        <span class="ms-2">${selectedPaymentAccount}</span>
	                    </div>
	                    <button class="btn btn-sm btn-outline-secondary copy-btn" data-copy="${selectedPaymentAccount}">
	                        <i class="far fa-copy"></i> Copy
	                    </button>
	                </div>
	            </div>
	        `;
        }

        if (selectedPaymentInstruction) {
            content += `
			            <div class="card border-0 bg-light mb-3">
			                <div class="card-body">
			                    <i class="fas fa-info-circle me-2 text-primary"></i>
			                    <span>${escapeHtml(selectedPaymentInstruction)}</span>
			                </div>
			            </div>
			        `;
        }

        $('#paymentInstructionContent').html(content);

        $('.copy-btn').off('click').on('click', function() {
            const textToCopy = $(this).data('copy');
            navigator.clipboard.writeText(textToCopy).then(() => {
                showInfo('Copied to clipboard!');
            }).catch(() => {
                showInfo('Could not copy text');
            });
        });

        $('#paymentScreenshot').val('');
        $('#paymentInstructionModal').modal('show');
    }

    $('#confirmPaymentBtn').on('click', function() {
        const file = $('#paymentScreenshot')[0].files[0];
        if (!file) {
            showError($("#payment-upload-error").text() || 'Please upload a payment screenshot');
            return;
        }
        const reader = new FileReader();
        reader.onload = function(e) {
            const screenshotBase64 = e.target.result;
            submitOrder(screenshotBase64);
        };
        reader.readAsDataURL(file);
    });

    function submitOrder(screenshotBase64) {
        const form = $('#checkoutForm');

        const couponCode = form.find('input[name="couponCode"]').val();
        const deliveryMethodId = form.find('input[name="deliveryMethodId"]').val();
        const addressId = form.find('input[name="addressId"]').val();
        const cartIdsStr = form.find('input[name="cartIds"]').val();
        const cartIds = cartIdsStr ? cartIdsStr.split(',').map(Number) : [];
        const shopId = form.find('input[name="shopId"]').val();
        const paymentTypeId = form.find('input[name="paymentTypeId"]').val();
        const remark = form.find('textarea[name="remark"], input[name="remark"]').val() || '';

        const requestData = {
            couponCode: couponCode,
            deliveryMethodId: deliveryMethodId,
            addressId: addressId,
            cartIds: cartIds,
            shopId: shopId,
            paymentTypeId: paymentTypeId,
            remark: remark,
            paymentScreenshot: screenshotBase64
        };

        $.ajax({
            url: form.attr('action'),
            type: 'POST',
            contentType: 'application/json',
            data: JSON.stringify(requestData),
            success: function(response) {
                if (response.success) {
                    window.location.href = CONTEXT_PATH + 'customer/orders/' + response.data.orderCodeNumber;
                } else {
                    showError(response.message || 'Order failed');
                }
            },
            error: function(xhr) {
                const errorMsg = xhr.responseJSON?.message || 'An error occurred while placing order';
                showError(errorMsg);
            }
        });
    }

    function fetchActiveShop() {
        $('#shopSelectionContainer').show();
        const hasShops = $('#shopListContainer .shop-card').length > 0;
        if (!hasShops) {
            $('#shopListContainer').html('<div class="col-12 text-muted">' +
                ($('#noShopMessage').text() || 'No shops available for pickup') +
                '</div>');
        }
    }

    function hideActiveShop() {
        $('#shopSelectionContainer').hide();
        selectedShopId = null;
        $('#selectedShopId').val('');
        $('.shop-card').removeClass('active');
        $('.shop-radio').prop('checked', false);
    }

    $(document).on('click', '.shop-card', function() {
        if ($('#shopSelectionContainer').is(':visible')) {
            $(this).find('.shop-radio').prop('checked', true).trigger('change');
        }
    });

    $(document).on('change', '.shop-radio', function() {
        selectedShopId = $(this).val();
        $('#selectedShopId').val(selectedShopId);
        $('.shop-card').removeClass('active');
        $(this).closest('.shop-card').addClass('active');
        /*updatePercentages();
        finalizeUI();*/
    });

    $('#applyCouponBtn').on('click', function() {
        const code = $('#couponCode').val().trim();
        if (!code) {
            showError($('#couponRequiredMsg').text());
            return;
        }

        const btn = $(this);
        btn.prop('disabled', true).html('<span class="spinner-border spinner-border-sm" role="status" aria-hidden="true"></span> ' + $('#applyText').text());

        $.get(CONTEXT_PATH + 'customer/orders/get-coupon-by-code', { code: code })
            .done(function(response) {
                if (response.success && response.data) {
                    const coupon = response.data;
                    const now = new Date();
                    const startDate = new Date(coupon.startDate);
                    const endDate = new Date(coupon.endDate);
                    if (now < startDate) {
                        showError($('#couponNotStartedMsg').text());
                        resetCoupon();
                        return;
                    }
                    if (now > endDate) {
                        showError($('#couponExpiredMsg').text());
                        resetCoupon();
                        return;
                    }

                    let discount = 0;
                    if (coupon.discountType === 1) { 
                        discount = coupon.discountValue;
                    } else if (coupon.discountType === 2) { 
                        discount = (subtotal * coupon.discountValue) / 100;
                    }
                    discount = Math.min(discount, subtotal);
                    discountAmount = discount;

                    $('#discountRow').show();
                    $('#discountAmount').text(formatMoney(discountAmount));
                    $('#appliedCouponCode').val(coupon.code);
                    appliedCoupon = coupon;
                    finalizeUI();
                    showSuccess($('#couponAppliedMsg').text());
                } else {
                    showError(response.message || $('#couponNotFoundMsg').text());
                    resetCoupon();
                }
            })
            .fail(function() {
                showError($('#couponCheckErrorMsg').text());
                resetCoupon();
            })
            .always(function() {
                btn.prop('disabled', false).text($('#applyText').text());
            });
    });

    function resetCoupon() {
        appliedCoupon = null;
        discountAmount = 0;
        $('#discountRow').hide();
        $('#discountAmount').text('$0');
        $('#appliedCouponCode').val('');
        finalizeUI();
    }
});

function fetchCustomerAddress() {
    var $container = $("#address-list-container");
    if (window.currentCustomerAddressRequest) {
        window.currentCustomerAddressRequest.abort();
    }

    $container.html(`
        <div class="text-center py-4">
            <div class="spinner-border text-primary" role="status">
                <span class="visually-hidden">Loading...</span>
            </div>
        </div>
    `);

    window.currentCustomerAddressRequest = $.get(CONTEXT_PATH + 'customer/address/list')
        .done(function(response) {
            if (response.success && response.data && response.data.length) {
                window.customerAddressList = response.data;
                renderAddressList(response.data);
            } else if (response.success) {
                window.customerAddressList = [];
                renderEmptyState();
            } else {
                $container.html(`<div class="alert alert-danger">Error loading addresses.</div>`);
            }
        })
        .fail(function(jqXHR, textStatus) {
            if (textStatus !== 'abort') {
                $container.html(`<div class="alert alert-danger">Failed to load addresses.</div>`);
            }
        })
        .always(function() {
            window.currentCustomerAddressRequest = null;
        });
}

function renderAddressList(addresses) {
    var $container = $("#address-list-container");
    var defaultLabel = $("#defaultLabel").text();
    var html = '';

    addresses.forEach(function(addr) {
        var formattedAddress = addr.formattedAddress ||
            [addr.addressLine1, addr.addressLine2, addr.city?.name, addr.state?.name, addr.postalCode, addr.country]
                .filter(Boolean).join(', ');

        var defaultBadge = addr.isDefault == 1
            ? `<span class="badge bg-success ms-2">${defaultLabel}</span>`
            : '';

        html += `
            <div class="card address-item" data-address-id="${addr.id}">
                <div class="card-body p-3">
                    <div class="form-check">
                        <input class="form-check-input address-radio" type="radio" name="selectedAddress" value="${addr.id}" ${addr.isDefault == 1 ? 'checked' : ''}>
                        <label class="form-check-label w-100">
                            <div class="d-flex justify-content-between align-items-start">
                                <div>
                                    <strong>${escapeHtml(addr.name || '')}</strong> ${defaultBadge}
                                    <div class="text-muted small mt-1">${escapeHtml(addr.typeDesc || '')}</div>
                                </div>
                            </div>
                            <div class="mt-2">${escapeHtml(formattedAddress)}</div>
                        </label>
                    </div>
                </div>
            </div>
        `;
    });

    $container.html(html);
}

function renderEmptyState() {
    var $container = $("#address-list-container");
    var noAddressMsg = $("#noAddressMessage").text();
    var addNewPromptMsg = $("#addNewPromptMessage").text();

    $container.html(`
        <div class="text-center py-4">
            <i class="fas fa-map-marked-alt fa-3x text-muted mb-3"></i>
            <p class="mb-2">${escapeHtml(noAddressMsg)}</p>
            <p class="text-muted small">${escapeHtml(addNewPromptMsg)}</p>
        </div>
    `);
}

function escapeHtml(str) {
    if (!str) return '';
    return str.replace(/[&<>]/g, function(m) {
        if (m === '&') return '&amp;';
        if (m === '<') return '&lt;';
        if (m === '>') return '&gt;';
        return m;
    });
}

function openAddAddressModal() {
    $('#customerAddressModal').modal('hide');
    $('#addAddressModal').modal('show');
}