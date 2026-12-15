const API = "api";

function showError(message) {
    const box = document.getElementById("error");
    box.textContent = message;
    box.hidden = false;
}

function hideError() {
    document.getElementById("error").hidden = true;
}

async function readError(response) {
    try {
        const error = await response.json();
        return error.message;
    } catch (e) {
        return "Erreur " + response.status;
    }
}

function esc(text) {
    const div = document.createElement("div");
    div.textContent = text == null ? "" : text;
    return div.innerHTML;
}