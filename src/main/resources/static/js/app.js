// JobTracker: small client-side helpers.

// htmx does not swap 4xx/5xx responses (except 422): show a short generic message instead of nothing.
document.addEventListener("htmx:responseError", function (event) {
    var flash = document.getElementById("flash");
    if (!flash) {
        return;
    }
    var status = event.detail.xhr ? event.detail.xhr.status : 0;
    flash.innerHTML = "";
    var message = document.createElement("p");
    message.className = "alert alert-error";
    message.setAttribute("role", "alert");
    message.textContent = status === 404
        ? "L'élément demandé est introuvable. Rechargez la page."
        : "Une erreur est survenue. Veuillez réessayer.";
    flash.appendChild(message);
});

document.addEventListener("htmx:sendError", function () {
    var flash = document.getElementById("flash");
    if (flash) {
        flash.innerHTML = '<p class="alert alert-error" role="alert">Le serveur est injoignable. Vérifiez qu\'il est bien lancé.</p>';
    }
});

// Company select in the application form: build the contacts URL from the selected company.
document.addEventListener("htmx:configRequest", function (event) {
    var source = event.detail.elt;
    if (!source || !source.hasAttribute("data-contacts-url")) {
        return;
    }
    var target = document.getElementById("contactId");
    if (!source.value) {
        event.preventDefault();
        if (target) {
            target.innerHTML = '<option value="">— Aucun —</option>';
        }
        return;
    }
    event.detail.path = source.getAttribute("data-contacts-url").replace("{id}", encodeURIComponent(source.value));
});

// Draft "Copy" buttons: delegated because the draft fragment is loaded by htmx.
document.addEventListener("click", function (event) {
    var button = event.target.closest ? event.target.closest("[data-copy-target]") : null;
    if (!button) {
        return;
    }
    var draft = button.closest(".draft");
    if (!draft) {
        return;
    }
    var source = button.getAttribute("data-copy-target") === "subject"
        ? draft.querySelector(".draft-subject")
        : draft.querySelector(".draft-body");
    var text = source ? (source.tagName === "TEXTAREA" ? source.value : source.textContent) : "";
    var feedback = draft.querySelector(".copy-feedback");
    var original = button.textContent;

    function done(message) {
        if (feedback) {
            feedback.textContent = message;
        }
        button.textContent = message;
        setTimeout(function () {
            button.textContent = original;
            if (feedback) {
                feedback.textContent = "";
            }
        }, 1500);
    }

    // Clipboard API unavailable or refused: select the text so the user can press Ctrl+C.
    function selectForManualCopy() {
        if (source) {
            selectElementText(source);
        }
        done("Sélectionné : Ctrl+C");
    }

    if (!navigator.clipboard) {
        selectForManualCopy();
        return;
    }
    navigator.clipboard.writeText(text).then(
        function () { done("Copié !"); },
        selectForManualCopy
    );
});

function selectElementText(element) {
    if (element.tagName === "TEXTAREA") {
        element.focus();
        element.select();
        return;
    }
    var range = document.createRange();
    range.selectNodeContents(element);
    var selection = window.getSelection();
    selection.removeAllRanges();
    selection.addRange(range);
}

// Follow-up list: once the last row is removed by "Marquer comme relancée", show the empty message.
// Watched on the tbody itself because htmx events fired from a removed row may not reach document.
document.addEventListener("DOMContentLoaded", function () {
    var table = document.getElementById("follow-ups-table");
    var empty = document.getElementById("follow-ups-empty");
    if (!table || !empty) {
        return;
    }
    var tbody = table.querySelector("tbody");

    function refreshEmptyState() {
        var hasRows = tbody.querySelector('tr[id^="follow-up-"]') !== null;
        table.hidden = !hasRows;
        empty.hidden = hasRows;
    }

    new MutationObserver(refreshEmptyState).observe(tbody, { childList: true });
});
