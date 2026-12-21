const SPREADSHEET_ID =
    "1zJluuS5dws9_zwvyjNnT8APxMHrAzfDKk4mBpOndcbA";

function getDataSpreadsheet() {
  return SPREADSHEET_ID
      ? SpreadsheetApp.openById(SPREADSHEET_ID)
      : SpreadsheetApp.getActiveSpreadsheet();
}

function jsonResponse(value) {
  return ContentService
      .createTextOutput(JSON.stringify(value))
      .setMimeType(ContentService.MimeType.JSON);
}

function getSheet(name, headers) {
  const spreadsheet = getDataSpreadsheet();
  let sheet = spreadsheet.getSheetByName(name);

  if (!sheet) {
    sheet = spreadsheet.insertSheet(name);
  }

  if (sheet.getLastRow() === 0) {
    sheet.appendRow(headers);
  }

  return sheet;
}

function readPlayers() {
  const playerSheet = getSheet(
      "Players",
      ["id", "nickName", "level", "team", "codeAdd"]);
  const pokemonSheet = getSheet(
      "Pokemon",
      ["id", "playerId", "namePokemon", "shiny", "height", "dynamax"]);
  const playerRows = playerSheet.getDataRange().getValues();
  const pokemonRows = pokemonSheet.getDataRange().getValues();
  const players = [];

  for (let index = 1; index < playerRows.length; index += 1) {
    const row = playerRows[index];
    if (!row[0]) {
      continue;
    }

    players.push({
      id: String(row[0]),
      nickName: String(row[1]),
      level: Number(row[2]),
      team: String(row[3]),
      codeAdd: String(row[4]),
      pokemon: pokemonRows
          .slice(1)
          .filter(pokemonRow => String(pokemonRow[1]) === String(row[0]))
          .map(pokemonRow => ({
            id: String(pokemonRow[0]),
            namePokemon: String(pokemonRow[2]),
            shiny: String(pokemonRow[3]).toLowerCase() === "true",
            height: String(pokemonRow[4]),
            dynamax: String(pokemonRow[5]).toLowerCase() === "true"
          }))
    });
  }

  return players;
}

function createId(prefix) {
  return `${prefix}-${Utilities.getUuid()}`;
}

function findRowById(sheet, id) {
  const rows = sheet.getDataRange().getValues();
  for (let index = 1; index < rows.length; index += 1) {
    if (String(rows[index][0]) === String(id)) {
      return index + 1;
    }
  }
  return -1;
}

function savePlayer(player) {
  const sheet = getSheet(
      "Players",
      ["id", "nickName", "level", "team", "codeAdd"]);
  const id = player.id || createId("player");
  const row = findRowById(sheet, id);
  const values = [
    id,
    player.nickName,
    player.level,
    player.team,
    player.codeAdd
  ];

  if (row > 0) {
    sheet.getRange(row, 1, 1, values.length).setValues([values]);
  } else {
    sheet.appendRow(values);
  }

  return id;
}

function deletePlayer(playerId) {
  const playerSheet = getSheet(
      "Players",
      ["id", "nickName", "level", "team", "codeAdd"]);
  const pokemonSheet = getSheet(
      "Pokemon",
      ["id", "playerId", "namePokemon", "shiny", "height", "dynamax"]);

  const playerRow = findRowById(playerSheet, playerId);
  if (playerRow > 0) {
    playerSheet.deleteRow(playerRow);
  }

  const pokemonRows = pokemonSheet.getDataRange().getValues();
  for (let index = pokemonRows.length - 1; index >= 1; index -= 1) {
    if (String(pokemonRows[index][1]) === String(playerId)) {
      pokemonSheet.deleteRow(index + 1);
    }
  }
}

function savePokemon(pokemon) {
  const sheet = getSheet(
      "Pokemon",
      ["id", "playerId", "namePokemon", "shiny", "height", "dynamax"]);
  const id = pokemon.id || createId("pokemon");
  const row = findRowById(sheet, id);
  const values = [
    id,
    pokemon.playerId,
    pokemon.namePokemon,
    pokemon.shiny,
    pokemon.height,
    pokemon.dynamax
  ];

  if (row > 0) {
    sheet.getRange(row, 1, 1, values.length).setValues([values]);
  } else {
    sheet.appendRow(values);
  }

  return id;
}

function deletePokemon(pokemonId) {
  const sheet = getSheet(
      "Pokemon",
      ["id", "playerId", "namePokemon", "shiny", "height", "dynamax"]);
  const row = findRowById(sheet, pokemonId);
  if (row > 0) {
    sheet.deleteRow(row);
  }
}

function handleRequest(request) {
  const action = request.action;

  if (action === "list") {
    return {ok: true, players: readPlayers()};
  }
  if (action === "savePlayer") {
    return {ok: true, id: savePlayer(request.player)};
  }
  if (action === "deletePlayer") {
    deletePlayer(request.playerId);
    return {ok: true};
  }
  if (action === "savePokemon") {
    return {ok: true, id: savePokemon(request.pokemon)};
  }
  if (action === "deletePokemon") {
    deletePokemon(request.pokemonId);
    return {ok: true};
  }

  return {ok: false, error: "Acao invalida."};
}

function doGet(event) {
  const action = event.parameter.action || "list";
  return jsonResponse(handleRequest({
    action: action,
    playerId: event.parameter.playerId,
    pokemonId: event.parameter.pokemonId
  }));
}

function doPost(event) {
  try {
    const request = JSON.parse(event.postData.contents);
    return jsonResponse(handleRequest(request));
  } catch (error) {
    return jsonResponse({ok: false, error: error.message});
  }
}
