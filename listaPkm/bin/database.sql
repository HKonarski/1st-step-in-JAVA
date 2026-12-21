CREATE TABLE IF NOT EXISTS players (
    id BIGSERIAL PRIMARY KEY,
    nickname VARCHAR(100) NOT NULL UNIQUE,
    level INTEGER NOT NULL CHECK (level > 0),
    team VARCHAR(20) NOT NULL CHECK (team IN ('VALOR', 'MYSTIC', 'INSTINCT')),
    code_add CHAR(12) NOT NULL UNIQUE CHECK (code_add ~ '^[0-9]{12}$')
);

CREATE TABLE IF NOT EXISTS pokemon_trades (
    id BIGSERIAL PRIMARY KEY,
    player_id BIGINT NOT NULL REFERENCES players(id) ON DELETE CASCADE,
    name_pokemon VARCHAR(100) NOT NULL,
    shiny BOOLEAN NOT NULL,
    height VARCHAR(3) NOT NULL CHECK (height IN ('XXL', 'XXS', 'NA')),
    dynamax BOOLEAN NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_pokemon_trades_player_id
    ON pokemon_trades(player_id);
