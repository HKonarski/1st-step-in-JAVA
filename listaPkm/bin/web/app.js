const playersGrid = document.getElementById("playersGrid");
const playersCount = document.getElementById("playersCount");
const playersTitle = document.getElementById("playersTitle");
const toast = document.getElementById("toast");

function openModal(id) {
    document.getElementById(id).classList.add("open");
    document.getElementById(id).setAttribute("aria-hidden", "false");
}

function closeModal(id) {
    document.getElementById(id).classList.remove("open");
    document.getElementById(id).setAttribute("aria-hidden", "true");
}

function showToast(message) {
    toast.textContent = message;
    toast.classList.add("show");
    window.setTimeout(() => toast.classList.remove("show"), 2600);
}

async function api(path, options) {
    const response = await fetch(path, options);
    const data = await response.json();
    if (!response.ok) {
        throw new Error(data.error || "Erro na requisicao.");
    }
    return data;
}

function escapeHtml(value) {
    return String(value)
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;");
}

function renderPlayers(players) {
    playersCount.textContent = players.length;

    if (!players.length) {
        playersGrid.innerHTML =
            '<div class="empty-state">Nenhum jogador encontrado.</div>';
        return;
    }

    playersGrid.innerHTML = players.map(player => {
        const pokemonItems = player.pokemon.length
            ? player.pokemon.map(pokemon => `
                <div class="pokemon-item">
                    <div>
                        <div class="pokemon-name">${escapeHtml(pokemon.namePokemon)}</div>
                        <div class="pokemon-tags">
                            Shiny: ${pokemon.shiny ? "yes" : "no"} |
                            Height: ${escapeHtml(pokemon.height)} |
                            Dynamax: ${pokemon.dynamax ? "yes" : "no"}
                        </div>
                    </div>
                </div>`).join("")
            : '<div class="pokemon-tags">Nenhum Pokemon disponivel.</div>';

        return `
            <article class="player-card">
                <div class="player-header">
                    <h3 class="player-name">${escapeHtml(player.nickName)}</h3>
                    <span class="team-badge team-${player.team}">
                        ${player.team}
                    </span>
                </div>
                <div class="player-details">
                    Level ${player.level} &nbsp;|&nbsp;
                    Codigo ${escapeHtml(player.codeAdd)}
                </div>
                <div class="pokemon-list">${pokemonItems}</div>
                <button class="button secondary card-action"
                        data-add-pokemon="${player.id}"
                        data-player-name="${escapeHtml(player.nickName)}">
                    + Adicionar Pokemon
                </button>
            </article>`;
    }).join("");
}

async function loadPlayers() {
    try {
        const players = await api("/api/players");
        playersTitle.textContent = "Jogadores cadastrados";
        renderPlayers(players);
    } catch (error) {
        showToast(error.message);
    }
}

document.getElementById("openPlayerModal").addEventListener("click", () => {
    openModal("playerModal");
});

document.querySelectorAll("[data-close]").forEach(button => {
    button.addEventListener("click", () => closeModal(button.dataset.close));
});

document.querySelectorAll(".modal").forEach(modal => {
    modal.addEventListener("click", event => {
        if (event.target === modal) {
            closeModal(modal.id);
        }
    });
});

document.getElementById("playerForm").addEventListener("submit", async event => {
    event.preventDefault();
    const form = event.currentTarget;
    const formData = new FormData(form);

    try {
        await api("/api/players", {
            method: "POST",
            headers: {"Content-Type": "application/json"},
            body: JSON.stringify({
                nickName: formData.get("nickName").trim(),
                level: Number(formData.get("level")),
                team: formData.get("team"),
                codeAdd: formData.get("codeAdd").trim()
            })
        });
        form.reset();
        closeModal("playerModal");
        showToast("Jogador cadastrado com sucesso.");
        await loadPlayers();
    } catch (error) {
        showToast(error.message);
    }
});

playersGrid.addEventListener("click", event => {
    const button = event.target.closest("[data-add-pokemon]");
    if (!button) {
        return;
    }

    document.querySelector("#pokemonForm [name='playerId']").value =
        button.dataset.addPokemon;
    document.getElementById("pokemonPlayerName").textContent =
        "Jogador: " + button.dataset.playerName;
    openModal("pokemonModal");
});

document.getElementById("pokemonForm").addEventListener("submit", async event => {
    event.preventDefault();
    const form = event.currentTarget;
    const formData = new FormData(form);
    const playerId = formData.get("playerId");

    try {
        await api(`/api/players/${playerId}/pokemon`, {
            method: "POST",
            headers: {"Content-Type": "application/json"},
            body: JSON.stringify({
                namePokemon: formData.get("namePokemon").trim(),
                shiny: formData.get("shiny") === "true",
                height: formData.get("height"),
                dynamax: formData.get("dynamax") === "true"
            })
        });
        form.reset();
        closeModal("pokemonModal");
        showToast("Pokemon adicionado com sucesso.");
        await loadPlayers();
    } catch (error) {
        showToast(error.message);
    }
});

document.getElementById("searchForm").addEventListener("submit", async event => {
    event.preventDefault();
    const nickname = document.getElementById("searchNickname").value.trim();
    if (!nickname) {
        return;
    }

    try {
        const player = await api(
            `/api/players?nickname=${encodeURIComponent(nickname)}`);
        playersTitle.textContent = "Resultado da busca";
        renderPlayers(player ? [player] : []);
    } catch (error) {
        showToast(error.message);
    }
});

document.getElementById("clearSearch").addEventListener("click", () => {
    document.getElementById("searchNickname").value = "";
    loadPlayers();
});

loadPlayers();
