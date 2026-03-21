$(document).ready(function() {
    const addressModal = new bootstrap.Modal(document.getElementById('addressModal'));
    const deleteModal = new bootstrap.Modal(document.getElementById('deleteConfirmModal'));
    let deleteId = null;

    // Add new address button
    $('#addAddressBtn').click(function() {
        resetForm();
        $('#modalTitle').text($('#modalTitle').data('addTitle') || $('#modalTitle').text());
        addressModal.show();
    });

    // Edit address
    $(document).on('click', '.edit-address', function() {
        const id = $(this).data('id');
        $.get(CONTEXT_PATH + 'customer/address/' + id, function(response) {
            if (response.success) {
                populateForm(response.data);
                $('#modalTitle').text($('#modalTitle').data('editTitle') || 'Edit Address');
                addressModal.show();
            } else {
                showError(response.message);
            }
        }).fail(function() {
            showError('An error occurred.');
        });
    });

    // Delete address
    $(document).on('click', '.delete-address', function() {
        deleteId = $(this).data('id');
        deleteModal.show();
    });

    $('#confirmDeleteBtn').click(function() {
        if (!deleteId) return;
        $.ajax({
            url: CONTEXT_PATH + 'customer/address/' + deleteId,
            type: 'DELETE',
            success: function(response) {
                deleteModal.hide();
                if (response.success) {
                    showSuccess(response.message);
                    $(`.address-card[data-id="${deleteId}"]`).remove();
                    if ($('.address-card').length === 0) {
                        location.reload();
                    }
                } else {
                    showError(response.message);
                }
            },
            error: function() {
                deleteModal.hide();
                showError('An error occurred.');
            }
        });
    });

    // Set default address
    $(document).on('click', '.set-default', function() {
        const id = $(this).data('id');
        const btn = $(this);
        $.ajax({
            url: CONTEXT_PATH + 'customer/address/' + id + '/default',
            type: 'PUT',
            success: function(response) {
                if (response.success) {
                    showSuccess(response.message);
                    $('.address-card .badge.bg-success').remove();
                    $('.set-default').show();
                    btn.hide();
                    btn.closest('.card-body').find('.d-flex > div:first-child').append('<span class="badge bg-success me-2">Default</span>');
                } else {
                    showError(response.message);
                }
            },
            error: function() {
                showError('An error occurred.');
            }
        });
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
                    addressModal.hide();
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

        // Set the state select value
        $('#stateId').val(data.stateId);
        // Load cities for that state and then select the city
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
});