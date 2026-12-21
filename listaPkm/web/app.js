const STORAGE_KEY = "tradeHubPlayers";
const playersGrid = document.getElementById("playersGrid");
const playersCount = document.getElementById("playersCount");
const playersTitle = document.getElementById("playersTitle");
const toast = document.getElementById("toast");
const apiUrl = window.TRADE_HUB_API_URL;

async function api(action, payload = {}) {
    if (!apiUrl || apiUrl.includes("COLE_AQUI")) {
        throw new Error(
            "Configure a URL da Web App do Google Apps Script em config.js.");
    }

    const response = await fetch(apiUrl, {
        method: "POST",
        headers: {"Content-Type": "text/plain;charset=utf-8"},
        body: JSON.stringify({action, ...payload})
    });

    if (!response.ok) {
        throw new Error("Nao foi possivel conectar ao Google Sheets.");
    }

    const data = await response.json();
    if (!data.ok) {
        throw new Error(data.error || "Erro no Google Sheets.");
    }
    return data;
}

function createId() {
    if (window.crypto && window.crypto.randomUUID) {
        return window.crypto.randomUUID();
    }
    return `${Date.now()}-${Math.random().toString(36).slice(2)}`;
}

async function loadPlayers() {
    try {
        const data = await api("list");
        savePlayers(data.players);
        return data.players;
    } catch (error) {
        showToast(error.message);
        return [];
    }
}

function savePlayers(players) {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(players));
}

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
                    <div class="pokemon-actions">
                        <button type="button" class="text-button"
                                data-edit-pokemon="${pokemon.id}"
                                data-name="${escapeHtml(pokemon.namePokemon)}"
                                data-shiny="${pokemon.shiny}"
                                data-height="${pokemon.height}"
                                data-dynamax="${pokemon.dynamax}">
                            Editar
                        </button>
                        <button type="button" class="text-button danger-text"
                                data-delete-pokemon="${pokemon.id}"
                                data-player-id="${player.id}">
                            Excluir
                        </button>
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
                <div class="card-actions">
                    <button class="button secondary card-action"
                            data-add-pokemon="${player.id}"
                            data-player-name="${escapeHtml(player.nickName)}">
                        + Adicionar Pokemon
                    </button>
                    <button class="button secondary card-action"
                            data-edit-player="${player.id}"
                            data-nickname="${escapeHtml(player.nickName)}"
                            data-level="${player.level}"
                            data-team="${player.team}"
                            data-code="${escapeHtml(player.codeAdd)}">
                        Editar
                    </button>
                    <button class="button danger card-action"
                            data-delete-player="${player.id}">
                        Excluir
                    </button>
                </div>
            </article>`;
    }).join("");
}

async function renderStoredPlayers() {
    playersTitle.textContent = "Jogadores cadastrados";
    renderPlayers(await loadPlayers());
}

document.getElementById("openPlayerModal").addEventListener("click", () => {
    document.getElementById("playerForm").reset();
    document.querySelector("#playerForm [name='playerId']").value = "";
    document.querySelector("#playerModal h2").textContent = "Novo jogador";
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
    const playerId = formData.get("playerId");
    const playerData = {
        nickName: formData.get("nickName").trim(),
        level: Number(formData.get("level")),
        team: formData.get("team"),
        codeAdd: formData.get("codeAdd").trim()
    };

    if (!playerData.nickName) {
        showToast("Informe um nickname.");
        return;
    }
    if (!/^[0-9]{12}$/.test(playerData.codeAdd)) {
        showToast("O codigo deve conter 12 numeros.");
        return;
    }

    try {
        await api("savePlayer", {
            player: playerId ? {id: playerId, ...playerData} : playerData
        });
        form.reset();
        closeModal("playerModal");
        showToast(
            playerId
                ? "Jogador atualizado com sucesso."
                : "Jogador cadastrado com sucesso.");
        await renderStoredPlayers();
    } catch (error) {
        showToast(error.message);
    }
});

playersGrid.addEventListener("click", async event => {
    const editPlayer = event.target.closest("[data-edit-player]");
    if (editPlayer) {
        document.querySelector("#playerForm [name='playerId']").value = editPlayer.dataset.editPlayer;
        document.querySelector("#playerForm [name='nickName']").value = editPlayer.dataset.nickname;
        document.querySelector("#playerForm [name='level']").value = editPlayer.dataset.level;
        document.querySelector("#playerForm [name='team']").value = editPlayer.dataset.team;
        document.querySelector("#playerForm [name='codeAdd']").value = editPlayer.dataset.code;
        document.querySelector("#playerModal h2").textContent = "Editar jogador";
        openModal("playerModal");
        return;
    }

    const deletePlayer = event.target.closest("[data-delete-player]");
    if (deletePlayer) {
        if (!window.confirm("Excluir este jogador e todos os seus Pokemon?")) {
            return;
        }
        try {
            await api("deletePlayer", {playerId: deletePlayer.dataset.deletePlayer});
            showToast("Jogador excluido com sucesso.");
            await renderStoredPlayers();
        } catch (error) {
            showToast(error.message);
        }
        return;
    }

    const editPokemon = event.target.closest("[data-edit-pokemon]");
    if (editPokemon) {
        document.querySelector("#pokemonForm [name='pokemonId']").value = editPokemon.dataset.editPokemon;
        document.querySelector("#pokemonForm [name='playerId']").value =
            editPokemon.closest(".player-card")
                ?.querySelector("[data-add-pokemon]")
                ?.dataset.addPokemon || "";
        document.querySelector("#pokemonForm [name='namePokemon']").value = editPokemon.dataset.name;
        document.querySelector("#pokemonForm [name='shiny']").value = editPokemon.dataset.shiny;
        document.querySelector("#pokemonForm [name='height']").value =
            editPokemon.dataset.height === "N/A" ? "NA" : editPokemon.dataset.height;
        document.querySelector("#pokemonForm [name='dynamax']").value = editPokemon.dataset.dynamax;
        document.getElementById("pokemonPlayerName").textContent = "Editar Pokemon";
        openModal("pokemonModal");
        return;
    }

    const deletePokemon = event.target.closest("[data-delete-pokemon]");
    if (deletePokemon) {
        if (!window.confirm("Excluir este Pokemon?")) {
            return;
        }
        try {
            await api("deletePokemon", {
                pokemonId: deletePokemon.dataset.deletePokemon
            });
            showToast("Pokemon excluido com sucesso.");
            await renderStoredPlayers();
        } catch (error) {
            showToast(error.message);
        }
        return;
    }

    const button = event.target.closest("[data-add-pokemon]");
    if (!button) {
        return;
    }

    document.querySelector("#pokemonForm [name='playerId']").value =
        button.dataset.addPokemon;
    document.querySelector("#pokemonForm [name='pokemonId']").value = "";
    document.getElementById("pokemonPlayerName").textContent =
        "Jogador: " + button.dataset.playerName;
    openModal("pokemonModal");
});

document.getElementById("pokemonForm").addEventListener("submit", async event => {
    event.preventDefault();
    const form = event.currentTarget;
    const formData = new FormData(form);
    const playerId = formData.get("playerId");
    const pokemonId = formData.get("pokemonId");
    const pokemonData = {
        namePokemon: formData.get("namePokemon").trim(),
        shiny: formData.get("shiny") === "true",
        height: formData.get("height") === "NA" ? "N/A" : formData.get("height"),
        dynamax: formData.get("dynamax") === "true"
    };

    if (!pokemonData.namePokemon) {
        showToast("Informe o nome do Pokemon.");
        return;
    }

    try {
        await api("savePokemon", {
            pokemon: pokemonId
                ? {id: pokemonId, playerId, ...pokemonData}
                : {playerId, ...pokemonData}
        });
        form.reset();
        closeModal("pokemonModal");
        showToast(
            pokemonId
                ? "Pokemon atualizado com sucesso."
                : "Pokemon adicionado com sucesso.");
        await renderStoredPlayers();
    } catch (error) {
        showToast(error.message);
    }
});

document.getElementById("searchForm").addEventListener("submit", async event => {
    event.preventDefault();
    const nickname = document.getElementById("searchNickname").value.trim()
        .toLowerCase();
    if (!nickname) {
        return;
    }

    try {
        const players = await loadPlayers();
        const matches = players.filter(item =>
            item.nickName.toLowerCase().includes(nickname));
        playersTitle.textContent = "Resultado da busca";
        renderPlayers(matches);
    } catch (error) {
        showToast(error.message);
    }
});

document.getElementById("clearSearch").addEventListener("click", () => {
    document.getElementById("searchNickname").value = "";
    renderStoredPlayers();
});

renderStoredPlayers();
