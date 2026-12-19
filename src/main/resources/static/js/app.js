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
