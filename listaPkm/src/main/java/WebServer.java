import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

public class WebServer
{
    private static DatabaseRepository repository;
    private static boolean databaseDisponivel;

    public static void main(String[] args) throws Exception
    {
        repository = new DatabaseRepository(DatabaseConfig.fromEnvironment());
        try
        {
            repository.inicializarBanco();
            databaseDisponivel = true;
            System.out.println("Banco PostgreSQL conectado.");
        }
        catch (SQLException excecao)
        {
            databaseDisponivel = false;
            System.err.println("Aviso: PostgreSQL indisponivel.");
            System.err.println(excecao.getMessage());
        }

        int port = obterPorta(args);

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", WebServer::servirAplicacao);
        server.createContext("/api/players", WebServer::servirJogadores);
        server.createContext("/api/status", WebServer::servirStatus);
        server.setExecutor(null);
        server.start();

        System.out.println("Aplicacao web iniciada em http://localhost:" + port);
    }

    private static int obterPorta(String[] args)
    {
        if (args.length > 0)
        {
            return validarPorta(args[0]);
        }

        String porta = System.getenv("PORT");
        if (porta == null || porta.trim().isEmpty())
        {
            porta = System.getenv("WEBSITES_PORT");
        }
        if (porta == null || porta.trim().isEmpty())
        {
            porta = "8080";
        }

        return validarPorta(porta);
    }

    private static int validarPorta(String porta)
    {
        try
        {
            int valor = Integer.parseInt(porta.trim());
            if (valor < 1 || valor > 65535)
            {
                throw new IllegalArgumentException(
                        "A porta deve estar entre 1 e 65535.");
            }
            return valor;
        }
        catch (NumberFormatException excecao)
        {
            throw new IllegalArgumentException(
                    "A porta informada nao e um numero valido: " + porta);
        }
    }

    private static void servirStatus(HttpExchange exchange) throws IOException
    {
        if (!"GET".equals(exchange.getRequestMethod()))
        {
            enviar(exchange, 405, "Metodo nao permitido", "text/plain");
            return;
        }

        enviarJson(exchange, databaseDisponivel ? 200 : 503,
                databaseDisponivel
                        ? "{\"database\":\"connected\"}"
                        : "{\"database\":\"unavailable\",\"error\":\"PostgreSQL nao esta acessivel na porta 5432.\"}");
    }

    private static void servirAplicacao(HttpExchange exchange) throws IOException
    {
        if (!"GET".equals(exchange.getRequestMethod()))
        {
            enviar(exchange, 405, "Metodo nao permitido", "text/plain");
            return;
        }

        String caminho = exchange.getRequestURI().getPath();
        if (caminho.equals("/"))
        {
            caminho = "/index.html";
        }

        String tipo;
        if (caminho.endsWith(".css"))
        {
            tipo = "text/css";
        }
        else if (caminho.endsWith(".js"))
        {
            tipo = "application/javascript";
        }
        else
        {
            tipo = "text/html";
        }

        Path arquivo = Paths.get("web", caminho.substring(1));
        if (!Files.exists(arquivo) || Files.isDirectory(arquivo))
        {
            enviar(exchange, 404, "Pagina nao encontrada", "text/plain");
            return;
        }

        byte[] conteudo = Files.readAllBytes(arquivo);
        exchange.getResponseHeaders().set("Content-Type", tipo + "; charset=UTF-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-cache");
        exchange.sendResponseHeaders(200, conteudo.length);
        try (OutputStream resposta = exchange.getResponseBody())
        {
            resposta.write(conteudo);
        }
    }

    private static void servirJogadores(HttpExchange exchange) throws IOException
    {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Authorization, Content-Type");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET,POST,PUT,DELETE,OPTIONS");

        if ("OPTIONS".equals(exchange.getRequestMethod()))
        {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        String caminho = exchange.getRequestURI().getPath();
        try
        {
            if ("GET".equals(exchange.getRequestMethod())
                    && caminho.equals("/api/status"))
            {
                enviarJson(exchange, databaseDisponivel ? 200 : 503,
                        databaseDisponivel
                                ? "{\"database\":\"connected\"}"
                                : "{\"database\":\"unavailable\",\"error\":\"PostgreSQL nao esta acessivel na porta 5432.\"}");
                return;
            }

            if ("GET".equals(exchange.getRequestMethod()) && caminho.equals("/api/players"))
            {
                String query = exchange.getRequestURI().getRawQuery();
                if (query != null && query.startsWith("nickname="))
                {
                    String nickname = java.net.URLDecoder.decode(
                            query.substring("nickname=".length()),
                            StandardCharsets.UTF_8.name());
                    Player player = repository.buscarPorNickname(nickname);
                    enviarJson(exchange, 200,
                            player == null ? "null" : playerParaJson(player));
                    return;
                }

                List<Player> jogadores = repository.listarTodos();
                StringBuilder json = new StringBuilder("[");
                for (int i = 0; i < jogadores.size(); i++)
                {
                    if (i > 0)
                    {
                        json.append(",");
                    }
                    json.append(playerParaJson(jogadores.get(i)));
                }
                json.append("]");
                enviarJson(exchange, 200, json.toString());
                return;
            }

            if ("PUT".equals(exchange.getRequestMethod())
                    && caminho.matches("/api/players/[0-9]+"))
            {
                if (!estaAutorizado(exchange))
                {
                    enviarNaoAutorizado(exchange);
                    return;
                }

                long playerId = Long.parseLong(caminho.substring(caminho.lastIndexOf('/') + 1));
                String body = lerCorpo(exchange);
                String nickName = obterTexto(body, "nickName");
                int level = obterInteiro(body, "level");
                String teamTexto = obterTexto(body, "team");
                String codeAdd = obterTexto(body, "codeAdd");

                if (nickName == null || nickName.trim().isEmpty()
                        || level <= 0
                        || codeAdd == null
                        || !codeAdd.matches("^[0-9]{12}$"))
                {
                    enviarJson(exchange, 400,
                            "{\"error\":\"Nickname, level maior que zero e codigo de 12 digitos sao obrigatorios.\"}");
                    return;
                }

                Team team = Team.valueOf(teamTexto.trim().toUpperCase(Locale.ROOT));
                repository.atualizarJogador(playerId, new Player(nickName, level, team, codeAdd));
                enviarJson(exchange, 200, "{\"updated\":true}");
                return;
            }

            if ("DELETE".equals(exchange.getRequestMethod())
                    && caminho.matches("/api/players/[0-9]+"))
            {
                if (!estaAutorizado(exchange))
                {
                    enviarNaoAutorizado(exchange);
                    return;
                }

                long playerId = Long.parseLong(caminho.substring(caminho.lastIndexOf('/') + 1));
                repository.excluirJogador(playerId);
                enviarJson(exchange, 200, "{\"deleted\":true}");
                return;
            }

            if ("POST".equals(exchange.getRequestMethod()) && caminho.equals("/api/players"))
            {
                if (!estaAutorizado(exchange))
                {
                    enviarNaoAutorizado(exchange);
                    return;
                }

                String body = lerCorpo(exchange);
                String nickName = obterTexto(body, "nickName");
                int level = obterInteiro(body, "level");
                String teamTexto = obterTexto(body, "team");
                String codeAdd = obterTexto(body, "codeAdd");

                if (nickName == null || nickName.trim().isEmpty()
                        || level <= 0
                        || codeAdd == null
                        || !codeAdd.matches("^[0-9]{12}$"))
                {
                    enviarJson(exchange, 400,
                            "{\"error\":\"Nickname, level maior que zero e codigo de 12 digitos sao obrigatorios.\"}");
                    return;
                }

                Team team;
                try
                {
                    team = Team.valueOf(teamTexto.trim().toUpperCase(Locale.ROOT));
                }
                catch (Exception excecao)
                {
                    enviarJson(exchange, 400,
                            "{\"error\":\"Team deve ser VALOR, MYSTIC ou INSTINCT.\"}");
                    return;
                }

                Player player = new Player(nickName, level, team, codeAdd);
                repository.salvarJogador(player);
                enviarJson(exchange, 201, playerParaJson(player));
                return;
            }

            if ("POST".equals(exchange.getRequestMethod())
                    && caminho.startsWith("/api/players/")
                    && caminho.endsWith("/pokemon"))
            {
                if (!estaAutorizado(exchange))
                {
                    enviarNaoAutorizado(exchange);
                    return;
                }

                String[] partes = caminho.split("/");
                long playerId = Long.parseLong(partes[3]);
                String body = lerCorpo(exchange);
                String namePokemon = obterTexto(body, "namePokemon");
                boolean shiny = obterBoolean(body, "shiny");
                String heightTexto = obterTexto(body, "height");
                boolean dynamax = obterBoolean(body, "dynamax");

                if (namePokemon == null || namePokemon.trim().isEmpty())
                {
                    enviarJson(exchange, 400,
                            "{\"error\":\"Nome do Pokemon obrigatorio.\"}");
                    return;
                }

                Height height;
                try
                {
                    String normalized = heightTexto.trim().toUpperCase(Locale.ROOT);
                    height = normalized.equals("N/A") || normalized.equals("NA")
                            ? Height.NA
                            : Height.valueOf(normalized);
                }
                catch (Exception excecao)
                {
                    enviarJson(exchange, 400,
                            "{\"error\":\"Height deve ser XXL, XXS ou N/A.\"}");
                    return;
                }

                ListaPokemon pokemon =
                        new ListaPokemon(namePokemon, shiny, height, dynamax);
                repository.salvarPokemon(playerId, pokemon);
                enviarJson(exchange, 201, pokemonParaJson(pokemon));
                return;
            }

            if ("PUT".equals(exchange.getRequestMethod())
                    && caminho.matches("/api/pokemon/[0-9]+"))
            {
                if (!estaAutorizado(exchange))
                {
                    enviarNaoAutorizado(exchange);
                    return;
                }

                long pokemonId = Long.parseLong(caminho.substring(caminho.lastIndexOf('/') + 1));
                String body = lerCorpo(exchange);
                String namePokemon = obterTexto(body, "namePokemon");
                boolean shiny = obterBoolean(body, "shiny");
                String heightTexto = obterTexto(body, "height");
                boolean dynamax = obterBoolean(body, "dynamax");
                if (namePokemon == null || namePokemon.trim().isEmpty())
                {
                    enviarJson(exchange, 400,
                            "{\"error\":\"Nome do Pokemon obrigatorio.\"}");
                    return;
                }

                String normalized = heightTexto == null
                        ? ""
                        : heightTexto.trim().toUpperCase(Locale.ROOT);
                Height height = normalized.equals("N/A") || normalized.equals("NA")
                        ? Height.NA
                        : Height.valueOf(normalized);
                repository.atualizarPokemon(pokemonId,
                        new ListaPokemon(namePokemon, shiny, height, dynamax));
                enviarJson(exchange, 200, "{\"updated\":true}");
                return;
            }

            if ("DELETE".equals(exchange.getRequestMethod())
                    && caminho.matches("/api/pokemon/[0-9]+"))
            {
                if (!estaAutorizado(exchange))
                {
                    enviarNaoAutorizado(exchange);
                    return;
                }

                long pokemonId = Long.parseLong(caminho.substring(caminho.lastIndexOf('/') + 1));
                repository.excluirPokemon(pokemonId);
                enviarJson(exchange, 200, "{\"deleted\":true}");
                return;
            }

            enviarJson(exchange, 404, "{\"error\":\"Rota nao encontrada.\"}");
        }
        catch (NumberFormatException excecao)
        {
            enviarJson(exchange, 400, "{\"error\":\"Dados numericos invalidos.\"}");
        }
        catch (SQLException excecao)
        {
            String mensagem = excecao.getMessage();
            if (mensagem != null
                    && (mensagem.contains("duplicate") || mensagem.contains("já existe")))
            {
                enviarJson(exchange, 409,
                        "{\"error\":\"Nickname ou codigo ja esta cadastrado.\"}");
                return;
            }
            enviarJson(exchange, 500,
                    "{\"error\":\"Erro no banco de dados.\"}");
        }
        catch (IllegalArgumentException excecao)
        {
            enviarJson(exchange, 400,
                    "{\"error\":\"" + escaparJson(excecao.getMessage()) + "\"}");
        }
    }

    private static String lerCorpo(HttpExchange exchange) throws IOException
    {
        try (InputStream entrada = exchange.getRequestBody())
        {
            byte[] dados = entrada.readAllBytes();
            return new String(dados, StandardCharsets.UTF_8);
        }
    }

    private static String obterTexto(String json, String chave)
    {
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(
                "\"" + chave + "\"\\s*:\\s*\"([^\"]*)\"");
        java.util.regex.Matcher matcher = pattern.matcher(json);
        return matcher.find() ? desescaparJson(matcher.group(1)) : null;
    }

    private static int obterInteiro(String json, String chave)
    {
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(
                "\"" + chave + "\"\\s*:\\s*(-?[0-9]+)");
        java.util.regex.Matcher matcher = pattern.matcher(json);
        return matcher.find() ? Integer.parseInt(matcher.group(1)) : 0;
    }

    private static boolean obterBoolean(String json, String chave)
    {
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(
                "\"" + chave + "\"\\s*:\\s*(true|false)");
        java.util.regex.Matcher matcher = pattern.matcher(json);
        return matcher.find() && Boolean.parseBoolean(matcher.group(1));
    }

    private static String desescaparJson(String texto)
    {
        return texto.replace("\\\"", "\"")
                .replace("\\\\", "\\")
                .replace("\\n", "\n");
    }

    private static String playerParaJson(Player player)
    {
        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"id\":").append(player.getId()).append(",");
        json.append("\"nickName\":\"").append(escaparJson(player.getNickName())).append("\",");
        json.append("\"level\":").append(player.getLevel()).append(",");
        json.append("\"team\":\"").append(player.getTeam().name()).append("\",");
        json.append("\"codeAdd\":\"").append(escaparJson(player.getCodeAdd())).append("\",");
        json.append("\"pokemon\":[");

        List<ListaPokemon> pokemons = player.getPokemonTradaveis();
        for (int i = 0; i < pokemons.size(); i++)
        {
            if (i > 0)
            {
                json.append(",");
            }
            json.append(pokemonParaJson(pokemons.get(i)));
        }
        json.append("]}");
        return json.toString();
    }

    private static String pokemonParaJson(ListaPokemon pokemon)
    {
        return "{\"id\":" + pokemon.getId()
                + ",\"namePokemon\":\"" + escaparJson(pokemon.getNamePokemon()) + "\""
                + ",\"shiny\":" + pokemon.isShiny()
                + ",\"height\":\"" + pokemon.getHeightText() + "\""
                + ",\"dynamax\":" + pokemon.isDynamax() + "}";
    }

    private static String escaparJson(String texto)
    {
        if (texto == null)
        {
            return "";
        }
        return texto.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private static void enviarJson(HttpExchange exchange, int status, String json)
            throws IOException
    {
        enviar(exchange, status, json, "application/json");
    }

    private static boolean estaAutorizado(HttpExchange exchange)
    {
        String authorization = exchange.getRequestHeaders().getFirst("Authorization");
        if (authorization == null || !authorization.startsWith("Basic "))
        {
            return false;
        }

        String usuario = System.getenv("ADMIN_USER");
        String senha = System.getenv("ADMIN_PASSWORD");
        usuario = usuario == null || usuario.trim().isEmpty() ? "admin" : usuario.trim();
        senha = senha == null || senha.isEmpty() ? "change-me" : senha;

        try
        {
            String credenciais = new String(
                    Base64.getDecoder().decode(authorization.substring(6)),
                    StandardCharsets.UTF_8);
            int separator = credenciais.indexOf(':');
            if (separator < 0)
            {
                return false;
            }
            return usuario.equals(credenciais.substring(0, separator))
                    && senha.equals(credenciais.substring(separator + 1));
        }
        catch (IllegalArgumentException excecao)
        {
            return false;
        }
    }

    private static void enviarNaoAutorizado(HttpExchange exchange) throws IOException
    {
        exchange.getResponseHeaders().set("WWW-Authenticate", "Basic realm=\"Trade Hub\"");
        enviarJson(exchange, 401, "{\"error\":\"Autenticacao obrigatoria.\"}");
    }

    private static void enviar(HttpExchange exchange, int status,
                               String conteudo, String tipo) throws IOException
    {
        byte[] dados = conteudo.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", tipo + "; charset=UTF-8");
        exchange.sendResponseHeaders(status, dados.length);
        try (OutputStream resposta = exchange.getResponseBody())
        {
            resposta.write(dados);
        }
    }
}
