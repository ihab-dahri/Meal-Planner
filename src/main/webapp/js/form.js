const id = new URLSearchParams(window.location.search).get("id");

function lines(text) {
    return text.split("\n").map(l => l.trim()).filter(l => l !== "");
}

async function loadForEdit() {
    if (!id) {
        return;
    }
    document.getElementById("form-title").textContent = "Modifier la recette";
    document.getElementById("quick").hidden = true;
    const response = await fetch(`${API}/recipes/${id}`, { headers: { "Accept": "application/json" } });
    if (!response.ok) {
        showError(await readError(response));
        return;
    }
    const r = await response.json();
    document.getElementById("title").value = r.title;
    document.getElementById("description").value = r.description || "";
    document.getElementById("prepTime").value = r.prepTime;
    document.getElementById("servings").value = r.servings;
    document.getElementById("tags").value = r.tags.join(", ");
    document.getElementById("rating").value = r.rating;
    document.getElementById("favorite").checked = r.favorite;
    document.getElementById("ingredients").value = r.ingredients
        .map(i => [i.name, i.quantity, i.unit, i.category].join(";")).join("\n");
    document.getElementById("steps").value = r.steps.join("\n");
}

function readForm() {
    return {
        title: document.getElementById("title").value.trim(),
        description: document.getElementById("description").value.trim(),
        prepTime: Number(document.getElementById("prepTime").value),
        servings: Number(document.getElementById("servings").value),
        tags: document.getElementById("tags").value.split(",").map(t => t.trim()).filter(t => t !== ""),
        rating: Number(document.getElementById("rating").value),
        favorite: document.getElementById("favorite").checked,
        ingredients: lines(document.getElementById("ingredients").value).map(line => {
            const parts = line.split(";");
            return {
                name: (parts[0] || "").trim(),
                quantity: Number(parts[1] || 0),
                unit: (parts[2] || "").trim(),
                category: (parts[3] || "").trim()
            };
        }),
        steps: lines(document.getElementById("steps").value)
    };
}

document.getElementById("recipe-form").addEventListener("submit", async event => {
    event.preventDefault();
    hideError();
    const response = await fetch(id ? `${API}/recipes/${id}` : `${API}/recipes`, {
        method: id ? "PUT" : "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(readForm())
    });
    if (response.ok) {
        const saved = await response.json();
        window.location.href = `recipe.html?id=${saved.id}`;
    } else {
        showError(await readError(response));
    }
});

loadForEdit();