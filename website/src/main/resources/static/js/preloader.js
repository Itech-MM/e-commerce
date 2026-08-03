(function () {
    var MIN_DISPLAY_TIME = 300;
    var FADE_DURATION = 500;

    var statusMessages = [
        "Initializing secure connection...",
        "Loading assets...",
        "Almost ready..."
    ];

    function cycleStatusMessages() {
        var statusEl = document.getElementById('preloaderStatus');
        if (!statusEl) return null;

        var index = 0;
        statusEl.textContent = statusMessages[index];

        return setInterval(function () {
            index = (index + 1) % statusMessages.length;
            statusEl.textContent = statusMessages[index];
        }, 1200);
    }

    function hidePreloader() {
        var preloader = document.getElementById('preloader');
        if (!preloader) return;

        preloader.classList.add('preloader-hidden');
        setTimeout(function () {
            preloader.remove();
        }, FADE_DURATION);
    }

    document.addEventListener('DOMContentLoaded', function () {
        window.__preloaderStatusInterval = cycleStatusMessages();
    });

    window.addEventListener('load', function () {
        setTimeout(function () {
            if (window.__preloaderStatusInterval) {
                clearInterval(window.__preloaderStatusInterval);
            }
            hidePreloader();
        }, MIN_DISPLAY_TIME);
    });
})();