$(document).ready(function() {
    var CONTEXT_PATH = $("#context-path").val();
    let currentStep = 1;
    const totalSteps = 3;

    const $firstError = $('.is-invalid').first();
    if ($firstError.length > 0) {
        const stepId = $firstError.closest('.step-content').attr('id');
        if (stepId) currentStep = parseInt(stepId.split('-')[1]);
    }

    function updateSteps() {
        $('.step-content').removeClass('active');
        $('#step-' + currentStep).addClass('active');
        $('.step-circle').removeClass('active completed');
        $('.step-circle').each(function() {
            const stepNum = parseInt($(this).data('step'));
            if (stepNum < currentStep) $(this).addClass('completed');
            else if (stepNum === currentStep) $(this).addClass('active');
        });
        $('.prev-btn').toggle(currentStep > 1);
        if (currentStep === totalSteps) {
            $('.next-btn').hide();
            $('.submit-btn').show();
        } else {
            $('.next-btn').show();
            $('.submit-btn').hide();
        }
    }

    updateSteps();

    function validateCurrentStep() {
        $('#step-' + currentStep + ' .is-invalid').removeClass('is-invalid');
        $('#step-' + currentStep + ' .invalid-feedback').text('');
        let isValid = true;
        let firstError = null;

        function markInvalid($el, message = '') {
            $el.addClass('is-invalid');

            if ($el.closest('.dob-selects').length > 0) {
                $('.dob-selects').siblings('.invalid-feedback').text(message);
            } else if (message) {
                $el.siblings('.invalid-feedback').text(message);
            }

            if (!firstError) firstError = $el;
            isValid = false;
        }

        const day = $('#dobDay').val();
        const month = $('#dobMonth').val();
        const year = $('#dobYear').val();
        let dobValue = '';

        if (day && month && year) {
            dobValue = year + '-' + month.padStart(2, '0') + '-' + day.padStart(2, '0');
        }

        if (currentStep == 1) {
            let isEmailReadonly = $('#email').prop('readonly');
            let emailVal = $('#email').val();

            if (!isEmailReadonly && (!emailVal || emailVal.trim() === "")) {
                markInvalid($('#email'));
            }

            if (!$('#phoneNo').val() || $('#phoneNo').val().trim() === "") {
                markInvalid($('#phoneNo'));
            }

            if (!isValid) {
                if (firstError) firstError.focus();
                return false;
            }
        }

        if (currentStep == 2) {
			
			var name = $("#name").val()
			
            if (!name || name.trim() === "") {
                markInvalid($('#name'));
            }
            if ((!day || !month || !year)) {
                if (!day) markInvalid($('#dobDay'));
                if (!month) markInvalid($('#dobMonth'));
                if (!year) markInvalid($('#dobYear'));

                if (firstError) firstError.focus();
                return false;
            }

        }

        let formData = {
            email: $('#email').val(),
            phoneNo: $('#phoneNo').val(),
            name: $('#name').val(),
            dob: dobValue
        };

        $.ajax({
            url: CONTEXT_PATH + 'complete-registration/validate',
            type: 'POST',
            contentType: 'application/json',
            data: JSON.stringify(formData),
            async: false,
            success: function(res) {
                const errors = res.data || res;

                if (currentStep === 1) {
                    if (errors.email) {
                        markInvalid($('#email'), errors.email);
                    }
                    if (errors.phoneNo) {
                        markInvalid($('#phoneNo'), errors.phoneNo);
                    }
                }

                if (currentStep === 2) {
                    if (errors.name) {
                        markInvalid($('#name'), errors.name);
                    }
                    if (errors.dob) {
                        $('#dobDay, #dobMonth, #dobYear').addClass('is-invalid');
                        $('.dob-selects').siblings('.invalid-feedback').text(errors.dob);
                        isValid = false;
                        if (!firstError) firstError = $('#dobDay');
                    } else {
                        $('#dobHidden').val(dobValue);
                    }
                }
            }
        });

        if (!isValid && firstError) firstError.focus();
        return isValid;
    }

    $('.next-btn').on('click', function() {
        if (validateCurrentStep()) {
            currentStep++;
            updateSteps();
        }
    });

    $('.prev-btn').on('click', function() {
        currentStep--;
        updateSteps();
    });

    $('#completeForm').on('submit', function(e) {
        if (!validateCurrentStep()) {
            e.preventDefault();
            return false;
        }
        $(this).find('button[type="submit"]').prop('disabled', true).html('<i class="fas fa-spinner fa-spin ms-2"></i>');
        return true;
    });

    $('#profileImage').on('change', function(e) {
        const file = e.target.files[0];
        if (file) {
            const reader = new FileReader();
            reader.onload = function(ev) {
                $('.image-preview').html('<img src="' + ev.target.result + '" alt="Profile preview" class="rounded-circle border border-4 border-white shadow-lg" style="width:120px; height:120px; object-fit:cover;">');
            };
            reader.readAsDataURL(file);
        }
    });
});