const id = new URLSearchParams(window.location.search).get("id");

async function loadRecipe(servings) {
    hideError();
    let url = `${API}/recipes/${id}`;
    if (servings) {
        url += `?servings=${servings}`;
    }
    const response = await fetch(url, { headers: { "Accept": "application/json" } });
    if (!response.ok) {
        showError(await readError(response));
        return;
    }
    const r = await response.json();
    document.getElementById("title").textContent = r.title;
    document.getElementById("description").textContent = r.description || "";
    document.getElementById("info").textContent = `${r.prepTime} min · note ${r.rating}/5 ${r.favorite ? "· ♥ favori" : ""}`;
    document.getElementById("tags").innerHTML = r.tags.map(t => `<span class="tag">${esc(t)}</span>`).join("");
    document.getElementById("servings").value = r.servings;
    document.getElementById("ingredients").innerHTML = r.ingredients
        .map(i => `<li>${i.quantity} ${esc(i.unit)} ${esc(i.name)}</li>`).join("");
    document.getElementById("steps").innerHTML = r.steps.map(s => `<li>${esc(s)}</li>`).join("");
    document.getElementById("edit").href = `form.html?id=${r.id}`;
    document.getElementById("recipe").hidden = false;
}

async function deleteRecipe() {
    if (!confirm("Supprimer cette recette ?")) {
        return;
    }
    const response = await fetch(`${API}/recipes/${id}`, { method: "DELETE" });
    if (response.status === 204) {
        window.location.href = "index.html";
    } else {
        showError(await readError(response));
    }
}

document.getElementById("servings").addEventListener("change", event => {
    loadRecipe(event.target.value);
});

loadRecipe();