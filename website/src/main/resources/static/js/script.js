$(() => {

    var $togglerIcon = $('.navbar-toggler i');
    var $collapse = $('#navbarMain');

    function updateIcon(isOpen) {
        if (isOpen) {
            $togglerIcon.removeClass('fa-bars').addClass('fa-times rotated');
        } else {
            $togglerIcon.removeClass('fa-times rotated').addClass('fa-bars');
        }
    }

    if ($collapse.hasClass('show')) {
        updateIcon(true);
    }

    $collapse.on('show.bs.collapse', function() {
        updateIcon(true);
    });

    $collapse.on('hide.bs.collapse', function() {
        updateIcon(false);
    });


    $("img").on("error", function() {
        $(this).attr("src", CONTEXT_PATH + "images/product-default-img.png");
        $(this).off("error");
    });
    $('img[src=""]').attr('src', CONTEXT_PATH + "images/product-default-img.png");


    const $searchInput = $('.searchInput');
    

    $searchInput.on('input', debounce(function() {
        const $input = $(this);
        const $resultsContainer = $input.siblings('.autocomplete-results');

        console.log('Input value:', $input.val());
        console.log('Container found:', $resultsContainer.length);

        const query = $input.val().trim();

        if (query.length < 2) {
            $resultsContainer.hide();
            return;
        }

        $.ajax({
            url: CONTEXT_PATH + 'product/search',
            type: 'POST',
            contentType: 'application/json',
            data: JSON.stringify({ name: query, pageNo: 1 }),
            success: function(res) {
                $resultsContainer.empty();

                if (res && res.success && res.data && res.data.length > 0) {
                    res.data.forEach(product => {
                        const productName = product.nameMm && LANGUAGE == 'mm' ? product.nameMm : product.name;

                        $('<a>', {
                            class: 'dropdown-item py-2 border-bottom px-3 d-flex align-items-center text-decoration-none transition-all',
                            href: CONTEXT_PATH + 'product/detail?id=' + product.id,
                            html: `<span class="fw-medium">${productName}</span>`
                        }).appendTo($resultsContainer);
                    });
                    $resultsContainer.show();
                } else {
                    $resultsContainer.hide();
                }
            },
            error: function() {
                $resultsContainer.hide();
            }
        });
    }, 300));

    $(document).on('click', function(e) {
        if (!$(e.target).closest('.searchInput, .autocomplete-results').length) {
            $resultsContainer.hide();
        }
    });


})

function debounce(func, wait) {
    let timeout;
    return function(...args) {
        clearTimeout(timeout);
        timeout = setTimeout(() => func.apply(this, args), wait);
    };
}

/**
 * Global Toast Message System
 * Usage: 
 *   showToast('Success message', 'success');
 *   showToast('Error message', 'error');
 *   showToast('Info message', 'info');
 *   showToast('Warning message', 'warning');
 */

// Toast configuration
const ToastConfig = {
    success: {
        icon: 'fas fa-check-circle',
        bgClass: 'bg-success',
        delay: 5000
    },
    error: {
        icon: 'fas fa-exclamation-circle',
        bgClass: 'bg-danger',
        delay: 7000
    },
    danger: {
        icon: 'fas fa-exclamation-circle',
        bgClass: 'bg-danger',
        delay: 7000
    },
    info: {
        icon: 'fas fa-info-circle',
        bgClass: 'bg-info',
        delay: 4000
    },
    warning: {
        icon: 'fas fa-exclamation-triangle',
        bgClass: 'bg-warning',
        delay: 6000
    }
};

// Global toast function
function showToast(message, type = 'info') {
    const config = ToastConfig[type] || ToastConfig.info;

    // Create toast element
    const toastId = 'toast-' + Date.now();
    const toastHtml = `
        <div id="${toastId}" class="toast align-items-center text-white ${config.bgClass} border-0" 
             role="alert" aria-live="assertive" aria-atomic="true">
            <div class="d-flex">
                <div class="toast-body">
                    <i class="${config.icon} me-2"></i>
                    ${message}
                </div>
                <button type="button" class="btn-close btn-close-white me-2 m-auto" 
                        data-bs-dismiss="toast" aria-label="Close"></button>
            </div>
        </div>
    `;

    // Get or create toast container
    let toastContainer = document.getElementById('dynamicToastContainer');
    if (!toastContainer) {
        toastContainer = document.createElement('div');
        toastContainer.id = 'dynamicToastContainer';
        toastContainer.className = 'toast-container position-fixed top-0 end-0 p-3';
        toastContainer.style.zIndex = '1100';
        document.body.appendChild(toastContainer);
    }

    // Add toast to container
    toastContainer.insertAdjacentHTML('beforeend', toastHtml);

    // Initialize and show toast
    const toastElement = document.getElementById(toastId);
    const toast = new bootstrap.Toast(toastElement, {
        delay: config.delay,
        autohide: true
    });

    // Remove element from DOM after hide
    toastElement.addEventListener('hidden.bs.toast', function() {
        this.remove();
    });

    toast.show();
}

// Alternative shorter functions for common types
function showSuccess(message) {
    showToast(message, 'success');
}

function showError(message) {
    showToast(message, 'error');
}

function showInfo(message) {
    showToast(message, 'info');
}

function showWarning(message) {
    showToast(message, 'warning');
}

// Make functions globally available
window.showToast = showToast;
window.showSuccess = showSuccess;
window.showError = showError;
window.showInfo = showInfo;
window.showWarning = showWarning;