
// Predefined color palettes
const colorPalettes = {
	primary: [
		'#3498db', '#2ecc71', '#e74c3c', '#f39c12', '#9b59b6',
		'#1abc9c', '#d35400', '#c0392b', '#16a085', '#2980b9',
		'#27ae60', '#e67e22', '#8e44ad', '#2c3e50', '#f1c40f'
	],
	warm: [
		'#ff6b6b', '#ff9ff3', '#feca57', '#ff9f43', '#ee5253',
		'#ff7979', '#ffbe76', '#ff7979', '#e15f41', '#cf6a87',
		'#f368e0', '#ff9f1a', '#ff3838', '#ffb8b8', '#ffcccc'
	],
	cool: [
		'#54a0ff', '#48dbfb', '#0abde3', '#00d2d3', '#10ac84',
		'#00cec9', '#81ecec', '#74b9ff', '#0984e3', '#6c5ce7',
		'#a29bfe', '#dfe6e9', '#b2bec3', '#636e72', '#2d3436'
	],
	neutral: [
		'#95a5a6', '#bdc3c7', '#ecf0f1', '#7f8c8d', '#34495e',
		'#dcdde1', '#f5f6fa', '#718093', '#487eb0', '#353b48',
		'#4cd137', '#44bd32', '#40739e', '#273c75', '#192a56'
	]
};

let selectedColor = '#3498db';
let contextMenuOpen = false;

$(document).ready(function() {
	// Initialize color palettes in context menu
	initializeContextColorPalettes();

	// Set initial color from form if editing
	const initialColor = $('#colorCode').val();
	if (initialColor) {
		selectedColor = initialColor;
		updateColorPreview(selectedColor);
	}

	// Set up event listeners
	$('#colorContextTrigger').on('click', function(e) {
		e.stopPropagation(); // Prevent event bubbling
		openContextMenu();
	});

	// Copy color code functionality
	$('.copy-color-btn').on('click', function() {
		const colorCode = $(this).data('color');
		navigator.clipboard.writeText(colorCode).then(function() {
			showToast('Color code copied to clipboard: ' + colorCode, 'success');
		}).catch(function() {
			// Fallback for older browsers
			const tempInput = $('<input>');
			$('body').append(tempInput);
			tempInput.val(colorCode).select();
			document.execCommand('copy');
			tempInput.remove();
			showToast('Color code copied to clipboard: ' + colorCode, 'success');
		});
	});

	// Close context menu when pressing Escape key
	$(document).on('keydown', function(e) {
		if (e.key === 'Escape' && contextMenuOpen) {
			closeContextMenu();
		}
	});

	// Close context menu when clicking on backdrop
	$('#contextBackdrop').on('click', function() {
		closeContextMenu();
	});

	// Form validation
	$('#colorForm').on('submit', function(e) {
		let isValid = true;
		['#name', '#status'].forEach(function(field) {
			const el = $(field);
			if (!el.val().trim()) {
				el.addClass('is-invalid');
				isValid = false;
			} else {
				el.removeClass('is-invalid');
			}
		});

		// Validate color code
		if (!selectedColor || selectedColor === '') {
			showToast('Please select a color', 'error');
			isValid = false;
		}

		if (!isValid) {
			e.preventDefault();
			showToast('Please fill all required fields', 'error');
		}
	});

	// Remove invalid on input
	$('input, select, textarea').on('input change', function() {
		$(this).removeClass('is-invalid');
	});
});

function initializeContextColorPalettes() {
	// Clear existing content
	$('#primaryColorsContext').empty();
	$('#warmColorsContext').empty();
	$('#coolColorsContext').empty();
	$('#neutralColorsContext').empty();

	// Primary colors
	colorPalettes.primary.forEach(color => {
		$('#primaryColorsContext').append(createContextColorOption(color));
	});

	// Warm colors
	colorPalettes.warm.forEach(color => {
		$('#warmColorsContext').append(createContextColorOption(color));
	});

	// Cool colors
	colorPalettes.cool.forEach(color => {
		$('#coolColorsContext').append(createContextColorOption(color));
	});

	// Neutral colors
	colorPalettes.neutral.forEach(color => {
		$('#neutralColorsContext').append(createContextColorOption(color));
	});
}

function createContextColorOption(color) {
	return `<div class="context-color-option" style="background-color: ${color};" 
                     onclick="selectContextColor('${color}')" data-color="${color}"></div>`;
}

function openContextMenu() {
    const trigger = $('#colorContextTrigger');
    const menu = $('#colorContextMenu');
    const backdrop = $('#contextBackdrop');

    // --- Step 1: Scroll trigger near top before opening ---
    const rect = trigger[0].getBoundingClientRect();
    const scrollY = window.pageYOffset || document.documentElement.scrollTop;
    const triggerTop = rect.top + scrollY;

    // Smoothly scroll so trigger appears about 100px from top
    window.scrollTo({
        top: triggerTop - 50,
        behavior: 'smooth'
    });

    // --- Step 2: Wait for scroll animation to finish, then open menu ---
    setTimeout(() => {
        const updatedRect = trigger[0].getBoundingClientRect();
        const scrollX = window.pageXOffset || document.documentElement.scrollLeft;
        const updatedScrollY = window.pageYOffset || document.documentElement.scrollTop;

        const menuWidth = trigger.outerWidth();
        const menuHeight = 400;

        let left = updatedRect.left + scrollX;
        let top = updatedRect.bottom + updatedScrollY + 5;

        menu.css('width', menuWidth + 'px');

        // Prevent horizontal overflow
        if (left + menuWidth > window.innerWidth) {
            left = window.innerWidth - menuWidth - 10;
        }

        // Always give full height since we scrolled to top
        menu.css('max-height', menuHeight + 'px');

        menu.css({
            position: 'absolute',
            top: top + 'px',
            left: left + 'px',
            display: 'block'
        });

        backdrop.css({ display: 'block' });

        contextMenuOpen = true;

        // Update color selection
        $('#customColorInputContext').val(selectedColor);
        $('.context-color-option').removeClass('active');
        $(`.context-color-option[data-color="${selectedColor}"]`).addClass('active');
    }, 200); // Wait a bit for smooth scroll to finish
}



function closeContextMenu() {
	$('#colorContextMenu').hide();
	$('#contextBackdrop').hide();
	contextMenuOpen = false;
}

function selectContextColor(color) {
	selectedColor = color;
	updateColorPreview(color);

	// Update active state in context menu
	$('.context-color-option').removeClass('active');
	$(`.context-color-option[data-color="${color}"]`).addClass('active');

	// Update custom color input
	$('#customColorInputContext').val(color);
}

function applyCustomColorContext() {
	const color = $('#customColorInputContext').val();

	if (/^#([0-9A-F]{3}){1,2}$/i.test(color)) {
		selectContextColor(color);
	} else {
		showToast('Please enter a valid hex color code', 'error');
	}
}

function confirmContextColor() {
	$('#colorCode').val(selectedColor);
	closeContextMenu();
	showToast('Color selected successfully', 'success');
}

function updateColorPreview(color) {
	$('#colorPreviewLarge').css('background-color', color);
	$('#colorCodeDisplay').text(color);
}

function clearForm() {
	$('#colorForm')[0].reset();
	$('input, select, textarea').removeClass('is-invalid');
	selectedColor = '#3498db';
	updateColorPreview(selectedColor);
	showToast('Form cleared', 'info');
}

// Add showToast function if it doesn't exist
if (typeof showToast === 'undefined') {
	function showToast(message, type) {
		// Create a simple toast notification
		const toast = $('<div class="alert alert-' + (type === 'error' ? 'danger' : type) + ' alert-dismissible fade show position-fixed" style="top: 20px; right: 20px; z-index: 9999;">' +
			'<i class="fas ' + (type === 'success' ? 'fa-check-circle' : type === 'error' ? 'fa-exclamation-circle' : 'fa-info-circle') + ' me-2"></i>' +
			message +
			'<button type="button" class="btn-close" data-bs-dismiss="alert"></button>' +
			'</div>');

		$('body').append(toast);

		// Auto remove after 3 seconds
		setTimeout(function() {
			toast.alert('close');
		}, 3000);
	}
}