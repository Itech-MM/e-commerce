$(document).ready(function() {
	let selectedPaymentTypeId = null;
	let selectedPaymentTypeCode = null;
	let selectedPaymentInstruction = null;
	let selectedPaymentQR = null;
	let selectedPaymentPhone = null;
	let selectedPaymentAccount = null;
	/*let selectedPaymentName = null;*/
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

	// Cart subtotal calculation
	let subtotal = 0;
	$('.cart-item').each(function() {
		let total = parseFloat($(this).data('total'));
		if (!isNaN(total)) subtotal += total;
	});
	$('#subtotal').text(formatMoney(subtotal));

	function updateTotal() {
		let selectedMethod = $('input[name="deliveryMethod"]:checked').val();

		let total = subtotal;

		if (selectedMethod) {
			let $method = $('.delivery-method').filter(function() {
				return $(this).data('id') == selectedMethod;
			});
			let feeType = $method.data('fee');

			if (feeType === 'paid') {
				let cityId = $("#selectedCityId").val();
				if (cityId) {
					if (window.currentDeliveryFeeRequest) {
						window.currentDeliveryFeeRequest.abort();
					}
					$('#deliveryFee').text('Loading...');
					$('#total').text('Loading...');

					window.currentDeliveryFeeRequest = $.get(CONTEXT_PATH + 'customer/orders/get-delivery-fee?cityId=' + cityId)
						.done(function(response) {
							if (response.success) {
								deliveryFee = parseFloat(response.data);
							} else {
								console.error('Failed to get delivery fee:', response.message);
							}
							finalizeUI(deliveryFee);
						})
						.fail(function(jqXHR, textStatus) {
							if (textStatus !== 'abort') {
								console.error('Error fetching delivery fee:', textStatus);
								finalizeUI(0);
							}
						})
						.always(function() {
							window.currentDeliveryFeeRequest = null;
						});
					return;
				} else {
					deliveryFee = 0;
				}
			} else {
				deliveryFee = 0;
			}
		}

		finalizeUI(deliveryFee);

		function finalizeUI(fee) {
			deliveryFee = fee;
			if (appliedCoupon) {
				if (appliedCoupon.discountType === 2) {
					discountAmount = (subtotal * appliedCoupon.discountValue) / 100;
					discountAmount = Math.min(discountAmount, subtotal);
					$('#discountAmount').text(formatMoney(discountAmount));
				} else {
					discountAmount = appliedCoupon.discountValue;
				}
			} else {
				discountAmount = 0;
			}
			let netAmount = subtotal - discountAmount;

			let serviceCharge = netAmount * (currentServiceChargePercent / 100);
			let tax = netAmount * (currentTaxPercent / 100);
			let totalAmount = netAmount + serviceCharge + tax + deliveryFee;
			let roundedTotal = roundToNearest50(totalAmount);
			let roundingAdjustment = roundedTotal - totalAmount;
			
			console.log(roundingAdjustment)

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
		return amount.toFixed(2);
	}

	$(document).on('click', '.delivery-method', function() {
		$(this).find('input[name="deliveryMethod"]').prop("checked", true).trigger('change');
	});

	$("#addressButton").on('click', function() {
		$('#customerAddressModal').modal("show");
	});

	// Address modal handling
	var $modal = $('#customerAddressModal');
	var selectedAddressId = null;

	$modal.on('change', '.address-radio', function() {
		selectedAddressId = $(this).val();
	});

	// Store addresses globally for later lookup
	window.customerAddressList = [];

	// Listen for address selection from modal
	$(document).on('addressSelected', function(event, addressId) {
		if (!addressId) return;
		// Find the selected address from the stored list
		const address = window.customerAddressList.find(addr => addr.id == addressId);
		if (!address) return;

		// Update hidden fields
		$('input[name="addressId"]').val(address.id);
		$('#selectedAddressId').val(address.id);
		$('#selectedCityId').val(address.cityId);

		// Update the address display section
		updateAddressDisplay(address);

		// Recalculate delivery fee (city may have changed)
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

	function resetForm() {
		$('#addressForm')[0].reset();
		$('#addressId').val('');
		$('#cityId').empty().append('<option value="">Select city</option>');
		$('#stateId').val('');
	}

	function populateForm(data) {
		$('#addressId').val(data.id);
		$('#name').val(data.name);
		$('#type').val(data.type);
		$('#addressLine1').val(data.addressLine1);
		$('#addressLine2').val(data.addressLine2);
		$('#postalCode').val(data.postalCode);
		$('#country').val(data.country || 'Myanmar');
		$('#isDefault').prop('checked', data.isDefault === 1);
		$('#placeId').val(data.placeId);
		$('#formattedAddress').val(data.formattedAddress);
		$('#latitude').val(data.latitude);
		$('#longitude').val(data.longitude);
		$('#mapUrl').val(data.mapUrl);
		$('#stateId').val(data.stateId);
		if (data.stateId) {
			loadCities(data.stateId, data.cityId);
		} else {
			$('#cityId').empty().append('<option value="">Select city</option>');
		}
	}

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
		console.log(selectedPaymentAccount)
		selectedPaymentName = $method.data('name');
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

		// Check if payment method is CASH (code = 1)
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
		updatePercentages();
		updateTotal();
	});

	function updateTotalWithDiscount() {
		console.log(subtotal, deliveryFee)
		let total = subtotal + deliveryFee - discountAmount;
		$('#total').text(formatMoney(total));
	}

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
					if (coupon.discountType === 1) { // fixed
						discount = coupon.discountValue;
					} else if (coupon.discountType === 2) { // percentage
						discount = (subtotal * coupon.discountValue) / 100;
					}
					discount = Math.min(discount, subtotal);
					discountAmount = discount;

					$('#discountRow').show();
					$('#discountAmount').text(formatMoney(discountAmount));
					$('#appliedCouponCode').val(coupon.code);
					appliedCoupon = coupon;
					updateTotalWithDiscount();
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
		$('#discountAmount').text('$0.00');
		$('#appliedCouponCode').val('');
		updateTotalWithDiscount();
	}

	function updatePercentages() {
	    const isFreeDelivery = $('input[name="deliveryMethod"]:checked').data('fee') === 'free';
	    let servicePercent, taxPercent;

	    if (isFreeDelivery) {
	        const selectedShopCard = $('.shop-card.active');
	        if (selectedShopCard.length) {
	            servicePercent = parseFloat(selectedShopCard.data('service-charge-percent'));
	            taxPercent = parseFloat(selectedShopCard.data('tax-percent'));
	        } else {
	            servicePercent = parseFloat($('#defaultServiceChargePercent').val());
	            taxPercent = parseFloat($('#defaultTaxPercent').val());
	        }
	    } else {
	        servicePercent = parseFloat($('#defaultServiceChargePercent').val());
	        taxPercent = parseFloat($('#defaultTaxPercent').val());
	    }

	    currentServiceChargePercent = isNaN(servicePercent) ? 0 : servicePercent;
	    currentTaxPercent = isNaN(taxPercent) ? 0 : taxPercent;
	}
	
	updatePercentages();
	updateTotal();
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
				// Store addresses globally for later use
				window.customerAddressList = response.data;
				renderAddressList(response.data);
			} else if (response.success) {
				window.customerAddressList = [];
				renderEmptyState();
			} else {
				$container.html(`
                    <div class="alert alert-danger" role="alert">
                        <i class="fas fa-exclamation-circle me-2"></i>
                        <span th:text="#{customer.address.error}">Error loading addresses.</span>
                    </div>
                `);
			}
		})
		.fail(function(jqXHR, textStatus) {
			if (textStatus !== 'abort') {
				console.error('Error fetching addresses:', textStatus);
				$container.html(`
                    <div class="alert alert-danger" role="alert">
                        <i class="fas fa-exclamation-circle me-2"></i>
                        <span th:text="#{customer.address.error}">Failed to load addresses.</span>
                    </div>
                `);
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
		// Use formattedAddress if available, otherwise build from parts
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
	var addNewBtnText = $("#addNewAddressBtn").text();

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