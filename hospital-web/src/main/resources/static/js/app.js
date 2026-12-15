document.addEventListener("submit", (event) => {
    const confirmation = event.target.dataset.confirm;
    if (confirmation && !window.confirm(confirmation)) {
        event.preventDefault();
    }
});

const registration = document.querySelector("[data-registration]");
if (registration) {
    const fields = registration.querySelectorAll("input[data-required]");

    function validate(field) {
        const error = document.getElementById(field.getAttribute("aria-describedby"));
        let message = "";
        if (!field.value.trim()) {
            message = field.dataset.required;
        } else if (field.dataset.length &&
                   (field.value.length < field.minLength || field.value.length > field.maxLength)) {
            message = field.dataset.length;
        }
        error.textContent = message;
        error.hidden = !message;
        field.setAttribute("aria-invalid", Boolean(message));
        return !message;
    }

    for (const field of fields) {
        field.addEventListener("input", () => validate(field));
    }

    registration.addEventListener("submit", (event) => {
        let firstInvalid;
        for (const field of fields) {
            if (!validate(field) && !firstInvalid) {
                firstInvalid = field;
            }
        }
        if (firstInvalid) {
            event.preventDefault();
            firstInvalid.focus();
        }
    });
}

const filter = document.getElementById("reservation-filter");
if (filter) {
    const input = document.getElementById("login-filter");
    const results = document.getElementById("reservation-results");
    const error = document.getElementById("filter-error");
    let timer;
    let pending;

    function refreshResults() {
        const url = new URL(filter.dataset.resultsUrl, window.location.href);
        url.searchParams.set("login", input.value);
        const request = new XMLHttpRequest();
        pending = request;
        results.setAttribute("aria-busy", "true");
        request.open("GET", url);
        request.addEventListener("loadend", () => {
            if (pending !== request) {
                return;
            }
            pending = null;
            results.removeAttribute("aria-busy");
            const success = request.status === 200;
            error.hidden = success;
            if (success) {
                results.innerHTML = request.responseText;
            }
        });
        request.send();
    }

    function cancelRefresh() {
        clearTimeout(timer);
        const previous = pending;
        pending = null;
        previous?.abort();
    }

    input.addEventListener("input", () => {
        cancelRefresh();
        timer = setTimeout(refreshResults, 250);
    });
    filter.addEventListener("submit", (event) => {
        event.preventDefault();
        cancelRefresh();
        refreshResults();
    });
}
