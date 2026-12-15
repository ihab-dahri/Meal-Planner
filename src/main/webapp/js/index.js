async function loadTags() {
    const response = await fetch(`${API}/tags`);
    const tags = await response.json();
    const select = document.getElementById("tag");
    for (const t of tags) {
        const option = document.createElement("option");
        option.value = t.tag;
        option.textContent = `${t.tag} (${t.count})`;
        select.appendChild(option);
    }
}

async function loadRecipes() {
    hideError();
    const params = new URLSearchParams();
    const q = document.getElementById("q").value.trim();
    const tag = document.getElementById("tag").value;
    const maxTime = document.getElementById("maxTime").value;
    if (q) params.set("q", q);
    if (tag) params.set("tag", tag);
    if (maxTime) params.set("maxTime", maxTime);

    const response = await fetch(`${API}/recipes?${params}`);
    if (!response.ok) {
        showError(await readError(response));
        return;
    }
    const recipes = await response.json();
    const list = document.getElementById("recipes");
    if (recipes.length === 0) {
        list.innerHTML = `<p class="empty">Aucune recette trouvée</p>`;
        return;
    }
    list.innerHTML = recipes.map(r => `
        <div class="card">
            <a class="title" href="recipe.html?id=${r.id}">${esc(r.title)}</a>
            <p>${r.prepTime} min · ${r.servings} pers.</p>
            <p>${r.tags.map(t => `<span class="tag">${esc(t)}</span>`).join("")}</p>
            <div class="actions">
                <span>${stars(r)}</span>
                <button class="heart" onclick="toggleFavorite(${r.id}, ${!r.favorite})">${r.favorite ? "♥" : "♡"}</button>
            </div>
        </div>
    `).join("");
}

function stars(recipe) {
    let html = "";
    for (let i = 1; i <= 5; i++) {
        html += `<span class="star" onclick="rate(${recipe.id}, ${i})">${i <= recipe.rating ? "★" : "☆"}</span>`;
    }
    return html;
}

async function patchRecipe(id, body) {
    const response = await fetch(`${API}/recipes/${id}`, {
        method: "PATCH",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body)
    });
    if (!response.ok) {
        showError(await readError(response));
        return;
    }
    loadRecipes();
}

function rate(id, rating) {
    patchRecipe(id, { rating: rating });
}

function toggleFavorite(id, favorite) {
    patchRecipe(id, { favorite: favorite });
}

document.getElementById("filters").addEventListener("submit", event => {
    event.preventDefault();
    loadRecipes();
});

loadTags();
loadRecipes();