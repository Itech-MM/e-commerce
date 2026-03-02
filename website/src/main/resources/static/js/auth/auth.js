$(document).ready(function() {

	const $passwordInput = $('#password');
	    const $strengthBar = $('#passwordStrength');
	    const $confirmInput = $('#confirmPassword');
	    const $confirmError = $('#confirmError');
	    const $form = $('#registerForm');

	    function updateStrength() {
	        const val = $passwordInput.val();
	        let strength = 0;
	        if (val.match(/[a-z]+/)) strength += 1;
	        if (val.match(/[A-Z]+/)) strength += 1;
	        if (val.match(/[0-9]+/)) strength += 1;
	        if (val.match(/[$@#&!]+/)) strength += 2;
	        if (val.length > 7) strength += 1;

	        let width = 0;
	        let color = '#dc2626';
	        if (strength < 2) {
	            width = 25;
	            color = '#dc2626';
	        } else if (strength < 4) {
	            width = 50;
	            color = '#eab308';
	        } else if (strength < 6) {
	            width = 75;
	            color = '#16a34a';
	        } else {
	            width = 100;
	            color = '#16a34a';
	        }
	        $strengthBar.css({
	            'width': width + '%',
	            'background': color
	        });
	    }

	    $passwordInput.on('input', updateStrength);

	    function checkMatch() {
	        if ($passwordInput.val() !== $confirmInput.val()) {
	            $confirmError.show();
	            $confirmInput.addClass('is-invalid').removeClass('is-valid');
	            return false;
	        } else {
	            $confirmError.hide();
	            return true;
	        }
	    }
	
	
		$('#registerForm').on('submit', function(e) {
		    $('.input-group-custom').removeClass('is-invalid');
		    $('.dob-selects').closest('.mb-3').removeClass('is-invalid');
		    $('.terms-check').removeClass('is-invalid');
		    $('#confirmError').hide();

		    let hasError = false;
		    let firstErrorElement = null;

		    function markInvalid(element) {
		        $(element).addClass('is-invalid');
		        if (!hasError) {
		            hasError = true;
		            firstErrorElement = element;
		        }
		    }

		    const fields = [
		        { selector: '#name', container: '.input-group-custom' },
		        { selector: '#email', container: '.input-group-custom' },
		        { selector: '#phoneNo', container: '.input-group-custom' },
		        { selector: '#password', container: '.input-group-custom' }
		    ];

		    fields.forEach(field => {
		        const $input = $(field.selector);
		        if (!$input.val() || $input.val().trim() === '') {
		            markInvalid($input.closest(field.container));
		        }
		    });

		    const password = $('#password').val();
		    const confirm = $('#confirmPassword').val();
		    if (password !== confirm) {
		        markInvalid($('#password').closest('.input-group-custom'));
		        $('#confirmPassword').closest('.input-group-custom').addClass('is-invalid');
		        if (!hasError) {
		            hasError = true;
		            firstErrorElement = $('#password').closest('.input-group-custom')[0];
		        }
		    }

		    const day = $('#dobDay').val();
		    const month = $('#dobMonth').val();
		    const year = $('#dobYear').val();
		    if (!day || !month || !year) {
		        markInvalid($('.dob-selects').closest('.mb-3'));
		    } else {
		        const dob = year + '-' + month.padStart(2, '0') + '-' + day.padStart(2, '0');
		        $('#dobHidden').val(dob);
		    }

		    if (!$('#terms').is(':checked')) {
		        markInvalid($('.terms-check'));
		    }

		    if (hasError) {
		        e.preventDefault();
		        if (firstErrorElement) {
		            $('html, body').animate({
		                scrollTop: $(firstErrorElement).offset().top - 100
		            }, 500);
		        }
		        return false;
		    }

		    $(this).find('button[type="submit"]').prop('disabled', true);

		    return true;
		});
});