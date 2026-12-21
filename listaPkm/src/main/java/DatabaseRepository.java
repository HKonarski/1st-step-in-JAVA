import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DatabaseRepository
{
    private final DatabaseConfig config;

    public DatabaseRepository(DatabaseConfig config)
    {
        this.config = config;
    }

    private Connection abrirConexao() throws SQLException
    {
        return DriverManager.getConnection(
                config.getUrl(),
                config.getUser(),
                config.getPassword());
    }

    public void inicializarBanco() throws SQLException
    {
        String sqlJogadores =
                "CREATE TABLE IF NOT EXISTS players (" +
                "id BIGSERIAL PRIMARY KEY, " +
                "nickname VARCHAR(100) NOT NULL UNIQUE, " +
                "level INTEGER NOT NULL CHECK (level > 0), " +
                "team VARCHAR(20) NOT NULL CHECK (team IN ('VALOR', 'MYSTIC', 'INSTINCT')), " +
                "code_add CHAR(12) NOT NULL UNIQUE CHECK (code_add ~ '^[0-9]{12}$'))";

        String sqlPokemons =
                "CREATE TABLE IF NOT EXISTS pokemon_trades (" +
                "id BIGSERIAL PRIMARY KEY, " +
                "player_id BIGINT NOT NULL REFERENCES players(id) ON DELETE CASCADE, " +
                "name_pokemon VARCHAR(100) NOT NULL, " +
                "shiny BOOLEAN NOT NULL, " +
                "height VARCHAR(3) NOT NULL CHECK (height IN ('XXL', 'XXS', 'NA')), " +
                "dynamax BOOLEAN NOT NULL)";

        try (Connection conexao = abrirConexao();
             Statement statement = conexao.createStatement())
        {
            statement.execute(sqlJogadores);
            statement.execute(sqlPokemons);
            statement.execute("CREATE INDEX IF NOT EXISTS idx_pokemon_trades_player_id "
                    + "ON pokemon_trades(player_id)");
        }
    }

    public void salvarJogador(Player player) throws SQLException
    {
        String sql = "INSERT INTO players (nickname, level, team, code_add) "
                + "VALUES (?, ?, ?, ?) RETURNING id";

        try (Connection conexao = abrirConexao();
             PreparedStatement statement = conexao.prepareStatement(sql))
        {
            statement.setString(1, player.getNickName());
            statement.setInt(2, player.getLevel());
            statement.setString(3, player.getTeam().name());
            statement.setString(4, player.getCodeAdd());

            try (ResultSet resultado = statement.executeQuery())
            {
                if (resultado.next())
                {
                    player.setId(resultado.getLong("id"));
                }
            }

            for (ListaPokemon pokemon : player.getPokemonTradaveis())
            {
                salvarPokemon(conexao, player.getId(), pokemon);
            }
        }
    }

    public void salvarPokemon(long playerId, ListaPokemon pokemon) throws SQLException
    {
        try (Connection conexao = abrirConexao())
        {
            salvarPokemon(conexao, playerId, pokemon);
        }
    }

    public void atualizarJogador(long id, Player player) throws SQLException
    {
        String sql = "UPDATE players SET nickname = ?, level = ?, team = ?, code_add = ? "
                + "WHERE id = ?";

        try (Connection conexao = abrirConexao();
             PreparedStatement statement = conexao.prepareStatement(sql))
        {
            statement.setString(1, player.getNickName());
            statement.setInt(2, player.getLevel());
            statement.setString(3, player.getTeam().name());
            statement.setString(4, player.getCodeAdd());
            statement.setLong(5, id);

            if (statement.executeUpdate() == 0)
            {
                throw new SQLException("Jogador nao encontrado.");
            }
        }
    }

    public void excluirJogador(long id) throws SQLException
    {
        String sql = "DELETE FROM players WHERE id = ?";
        try (Connection conexao = abrirConexao();
             PreparedStatement statement = conexao.prepareStatement(sql))
        {
            statement.setLong(1, id);
            if (statement.executeUpdate() == 0)
            {
                throw new SQLException("Jogador nao encontrado.");
            }
        }
    }

    public void atualizarPokemon(long id, ListaPokemon pokemon) throws SQLException
    {
        String sql = "UPDATE pokemon_trades "
                + "SET name_pokemon = ?, shiny = ?, height = ?, dynamax = ? "
                + "WHERE id = ?";

        try (Connection conexao = abrirConexao();
             PreparedStatement statement = conexao.prepareStatement(sql))
        {
            statement.setString(1, pokemon.getNamePokemon());
            statement.setBoolean(2, pokemon.isShiny());
            statement.setString(3, pokemon.getHeight().name());
            statement.setBoolean(4, pokemon.isDynamax());
            statement.setLong(5, id);

            if (statement.executeUpdate() == 0)
            {
                throw new SQLException("Pokemon nao encontrado.");
            }
        }
    }

    public void excluirPokemon(long id) throws SQLException
    {
        String sql = "DELETE FROM pokemon_trades WHERE id = ?";
        try (Connection conexao = abrirConexao();
             PreparedStatement statement = conexao.prepareStatement(sql))
        {
            statement.setLong(1, id);
            if (statement.executeUpdate() == 0)
            {
                throw new SQLException("Pokemon nao encontrado.");
            }
        }
    }

    private void salvarPokemon(Connection conexao, long playerId, ListaPokemon pokemon)
            throws SQLException
    {
        String sql = "INSERT INTO pokemon_trades "
                + "(player_id, name_pokemon, shiny, height, dynamax) "
                + "VALUES (?, ?, ?, ?, ?) RETURNING id";

        try (PreparedStatement statement = conexao.prepareStatement(sql))
        {
            statement.setLong(1, playerId);
            statement.setString(2, pokemon.getNamePokemon());
            statement.setBoolean(3, pokemon.isShiny());
            statement.setString(4, pokemon.getHeight().name());
            statement.setBoolean(5, pokemon.isDynamax());

            try (ResultSet resultado = statement.executeQuery())
            {
                if (resultado.next())
                {
                    pokemon.setId(resultado.getLong("id"));
                }
            }
        }
    }

    public List<Player> listarTodos() throws SQLException
    {
        List<Player> jogadores = new ArrayList<>();
        String sqlJogadores =
                "SELECT id, nickname, level, team, code_add "
                + "FROM players ORDER BY nickname";

        try (Connection conexao = abrirConexao();
             PreparedStatement statement = conexao.prepareStatement(sqlJogadores);
             ResultSet resultado = statement.executeQuery())
        {
            while (resultado.next())
            {
                Player player = new Player(
                        resultado.getString("nickname"),
                        resultado.getInt("level"),
                        Team.valueOf(resultado.getString("team")),
                        resultado.getString("code_add").trim());
                player.setId(resultado.getLong("id"));
                carregarPokemons(conexao, player);
                jogadores.add(player);
            }
        }
        return jogadores;
    }

    private void carregarPokemons(Connection conexao, Player player) throws SQLException
    {
        String sql = "SELECT id, name_pokemon, shiny, height, dynamax "
                + "FROM pokemon_trades WHERE player_id = ? ORDER BY id";

        try (PreparedStatement statement = conexao.prepareStatement(sql))
        {
            statement.setLong(1, player.getId());
            try (ResultSet resultado = statement.executeQuery())
            {
                while (resultado.next())
                {
                    ListaPokemon pokemon = new ListaPokemon(
                            resultado.getString("name_pokemon"),
                            resultado.getBoolean("shiny"),
                            converterHeight(resultado.getString("height")),
                            resultado.getBoolean("dynamax"));
                    pokemon.setId(resultado.getLong("id"));
                    player.adicionarPokemon(pokemon);
                }
            }
        }
    }

    public Player buscarPorNickname(String nickname) throws SQLException
    {
        String sql = "SELECT id, nickname, level, team, code_add "
                + "FROM players WHERE lower(nickname) = lower(?)";

        try (Connection conexao = abrirConexao();
             PreparedStatement statement = conexao.prepareStatement(sql))
        {
            statement.setString(1, nickname);
            try (ResultSet resultado = statement.executeQuery())
            {
                if (!resultado.next())
                {
                    return null;
                }

                Player player = new Player(
                        resultado.getString("nickname"),
                        resultado.getInt("level"),
                        Team.valueOf(resultado.getString("team")),
                        resultado.getString("code_add").trim());
                player.setId(resultado.getLong("id"));
                carregarPokemons(conexao, player);
                return player;
            }
        }
    }

    private Height converterHeight(String height)
    {
        if ("N/A".equals(height))
        {
            return Height.NA;
        }
        return Height.valueOf(height);
    }
}
