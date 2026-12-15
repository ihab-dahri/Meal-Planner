const DAYS = ["monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday"];
const DAY_LABELS = {
    monday: "Lundi", tuesday: "Mardi", wednesday: "Mercredi", thursday: "Jeudi",
    friday: "Vendredi", saturday: "Samedi", sunday: "Dimanche"
};
const MEALS = ["lunch", "dinner"];

let recipes = [];

async function loadMenu() {
    hideError();
    const recipesResponse = await fetch(`${API}/recipes`);
    const menuResponse = await fetch(`${API}/menu`);
    recipes = await recipesResponse.json();
    const menu = await menuResponse.json();

    document.getElementById("week").textContent = `Menu de la semaine ${menu.week}`;

    const options = `<option value="">—</option>`
        + recipes.map(r => `<option value="${r.id}">${esc(r.title)}</option>`).join("");

    let html = "";
    for (const day of DAYS) {
        html += `<tr><th>${DAY_LABELS[day]}</th>`;
        for (const meal of MEALS) {
            html += `
                <td>
                    <select id="${day}-${meal}-recipe" onchange="saveSlot('${day}', '${meal}')">${options}</select>
                    <input type="number" min="1" id="${day}-${meal}-servings" placeholder="pers."
                           onchange="saveSlot('${day}', '${meal}')">
                </td>`;
        }
        html += `</tr>`;
    }
    document.getElementById("menu-body").innerHTML = html;

    for (const slot of menu.slots) {
        document.getElementById(`${slot.day}-${slot.meal}-recipe`).value = slot.recipeId;
        document.getElementById(`${slot.day}-${slot.meal}-servings`).value = slot.servings;
    }
}

async function saveSlot(day, meal) {
    hideError();
    const recipeId = document.getElementById(`${day}-${meal}-recipe`).value;
    const servingsInput = document.getElementById(`${day}-${meal}-servings`);
    let response;

    if (recipeId === "") {
        servingsInput.value = "";
        response = await fetch(`${API}/menu/${day}/${meal}`, { method: "DELETE" });
        if (response.status === 404) {
            return;
        }
    } else {
        if (!servingsInput.value) {
            const recipe = recipes.find(r => r.id === Number(recipeId));
            servingsInput.value = recipe.servings;
        }
        response = await fetch(`${API}/menu/${day}/${meal}`, {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ recipeId: Number(recipeId), servings: Number(servingsInput.value) })
        });
    }

    if (!response.ok) {
        showError(await readError(response));
    }
}

async function clearMenu() {
    if (!confirm("Vider tout le menu de la semaine ?")) {
        return;
    }
    const response = await fetch(`${API}/menu`, { method: "DELETE" });
    if (response.status === 204) {
        loadMenu();
    } else {
        showError(await readError(response));
    }
}

loadMenu();