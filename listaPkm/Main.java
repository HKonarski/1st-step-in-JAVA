import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.sql.SQLException;

public class Main
{
    private static final Scanner SCANNER = new Scanner(System.in);

    public static void main(String[] args)
    {
        DatabaseRepository repository = new DatabaseRepository(DatabaseConfig.fromEnvironment());
        List<Player> jogadores = new ArrayList<>();

        try
        {
            repository.inicializarBanco();
            jogadores = repository.listarTodos();
            System.out.println("Banco PostgreSQL conectado.");
        }
        catch (SQLException excecao)
        {
            System.err.println("Nao foi possivel conectar ao PostgreSQL.");
            System.err.println("Configure PG_URL, PG_USER e PG_PASSWORD.");
            System.err.println(excecao.getMessage());
            return;
        }

        while (true)
        {
            exibirMenu();
            int opcao = lerInteiro("Escolha uma opcao: ", 1, 5);

            switch (opcao)
            {
                case 1:
                    cadastrarJogador(repository, jogadores);
                    break;
                case 2:
                    visualizarJogadores(jogadores);
                    break;
                case 3:
                    adicionarPokemon(repository, jogadores);
                    break;
                case 4:
                    consultarPokemon(repository);
                    break;
                case 5:
                    System.out.println("Encerrando o programa.");
                    SCANNER.close();
                    return;
                default:
                    System.out.println("Opcao invalida.");
            }
        }
    }

    private static void exibirMenu()
    {
        System.out.println("\n=== Cadastro Pokemon GO ===");
        System.out.println("1 - Cadastrar jogador");
        System.out.println("2 - Visualizar lista completa");
        System.out.println("3 - Adicionar Pokemon a um jogador");
        System.out.println("4 - Consultar Pokemon por nickname");
        System.out.println("5 - Sair");
    }

    private static void cadastrarJogador(DatabaseRepository repository, List<Player> jogadores)
    {
        String nickName = lerTextoNaoVazio("Nickname: ");
        int level = lerInteiro("Level (maior que zero): ", 1, Integer.MAX_VALUE);
        Team team = lerTeam();
        String codeAdd = lerCodigoAmizade();

        Player player = new Player(nickName, level, team, codeAdd);
        try
        {
            repository.salvarJogador(player);
            jogadores.add(player);
            System.out.println("Jogador cadastrado no banco!");
        }
        catch (SQLException excecao)
        {
            System.err.println("Nao foi possivel salvar o jogador.");
            System.err.println(excecao.getMessage());
            return;
        }

        while (true)
        {
            System.out.print("Deseja cadastrar um Pokemon para troca agora? (yes/no): ");
            boolean cadastrarPokemon = lerYesNo();
            if (cadastrarPokemon)
            {
                ListaPokemon pokemon = cadastrarPokemon();
                try
                {
                    repository.salvarPokemon(player.getId(), pokemon);
                    player.adicionarPokemon(pokemon);
                }
                catch (SQLException excecao)
                {
                    System.err.println("Nao foi possivel salvar o Pokemon.");
                    System.err.println(excecao.getMessage());
                }
            }
            else
            {
                break;
            }
        }
    }

    private static ListaPokemon cadastrarPokemon()
    {
        String nome = lerTextoNaoVazio("Nome do Pokemon: ");
        boolean shiny = lerShiny();
        Height height = lerHeight();
        boolean dynamax = lerDynamax();
        ListaPokemon pokemon = new ListaPokemon(nome, shiny, height, dynamax);
        System.out.println("Pokemon para troca cadastrado!");
        return pokemon;
    }

    private static void adicionarPokemon(DatabaseRepository repository, List<Player> jogadores)
    {
        if (jogadores.isEmpty())
        {
            System.out.println("Nenhum jogador cadastrado.");
            return;
        }

        System.out.println("\nJogadores:");
        for (int i = 0; i < jogadores.size(); i++)
        {
            System.out.println((i + 1) + " - " + jogadores.get(i).getNickName());
        }

        int indice = lerInteiro("Escolha o jogador pelo numero: ", 1, jogadores.size()) - 1;
        Player jogador = jogadores.get(indice);
        ListaPokemon pokemon = cadastrarPokemon();
        try
        {
            repository.salvarPokemon(jogador.getId(), pokemon);
            jogador.adicionarPokemon(pokemon);
            System.out.println("Pokemon salvo no banco!");
        }
        catch (SQLException excecao)
        {
            System.err.println("Nao foi possivel salvar o Pokemon.");
            System.err.println(excecao.getMessage());
        }
    }

    private static void visualizarJogadores(List<Player> jogadores)
    {
        if (jogadores.isEmpty())
        {
            System.out.println("Nenhum jogador cadastrado.");
            return;
        }

        System.out.println("\n=== Lista completa ===");
        for (int i = 0; i < jogadores.size(); i++)
        {
            System.out.println((i + 1) + ". " + jogadores.get(i));
        }
    }

    private static void consultarPokemon(DatabaseRepository repository)
    {
        String nickName = lerTextoNaoVazio("Digite o nickname do jogador: ");
        Player jogadorEncontrado;

        try
        {
            jogadorEncontrado = repository.buscarPorNickname(nickName);
        }
        catch (SQLException excecao)
        {
            System.err.println("Nao foi possivel consultar o banco.");
            System.err.println(excecao.getMessage());
            return;
        }

        if (jogadorEncontrado == null)
        {
            System.out.println("Nenhum jogador encontrado com esse nickname.");
            return;
        }

        if (jogadorEncontrado.getPokemonTradaveis().isEmpty())
        {
            System.out.println("Esse jogador nao possui Pokemon para troca.");
            return;
        }

        System.out.println("\nPokemon de " + jogadorEncontrado.getNickName() + ":");
        for (int i = 0; i < jogadorEncontrado.getPokemonTradaveis().size(); i++)
        {
            System.out.println((i + 1) + " - "
                    + jogadorEncontrado.getPokemonTradaveis().get(i).getNamePokemon());
        }

        int indice = lerInteiro(
                "Escolha o Pokemon pelo numero: ",
                1,
                jogadorEncontrado.getPokemonTradaveis().size()) - 1;
        ListaPokemon pokemon = jogadorEncontrado.getPokemonTradaveis().get(indice);

        System.out.println("\n=== Caracteristicas do Pokemon ===");
        System.out.println("namePokemon: " + pokemon.getNamePokemon());
        System.out.println("shiny: " + (pokemon.isShiny() ? "yes" : "no"));
        System.out.println("height: " + pokemon.getHeightText());
        System.out.println("dynamax: " + (pokemon.isDynamax() ? "yes" : "no"));
    }

    private static String lerTextoNaoVazio(String mensagem)
    {
        while (true)
        {
            System.out.print(mensagem);
            String texto = SCANNER.nextLine().trim();
            if (!texto.isEmpty())
            {
                return texto;
            }
            System.out.println("Entrada invalida. Nao pode estar vazia.");
        }
    }

    private static int lerInteiro(String mensagem, int minimo, int maximo)
    {
        while (true)
        {
            System.out.print(mensagem);
            String entrada = SCANNER.nextLine().trim();
            try
            {
                int valor = Integer.parseInt(entrada);
                if (valor >= minimo && valor <= maximo)
                {
                    return valor;
                }
                System.out.println("Valor invalido. Use um numero entre " + minimo + " e " + maximo + ".");
            }
            catch (NumberFormatException excecao)
            {
                System.out.println("Entrada invalida. Digite somente numeros.");
            }
        }
    }

    private static Team lerTeam()
    {
        while (true)
        {
            System.out.print("Team (VALOR, MYSTIC, INSTINCT): ");
            String entrada = SCANNER.nextLine().trim().toUpperCase(Locale.ROOT);
            try
            {
                return Team.valueOf(entrada);
            }
            catch (IllegalArgumentException excecao)
            {
                System.out.println("Team invalido. Use VALOR, MYSTIC ou INSTINCT.");
            }
        }
    }

    private static String lerCodigoAmizade()
    {
        while (true)
        {
            System.out.print("Codigo de amizade (12 digitos): ");
            String codigo = SCANNER.nextLine().trim();
            if (codigo.matches("[0-9]{12}"))
            {
                return codigo;
            }
            System.out.println("Codigo invalido. Digite exatamente 12 numeros.");
        }
    }

    private static boolean lerShiny()
    {
        System.out.print("Shiny (yes/no): ");
        return lerYesNo();
    }

    private static boolean lerDynamax()
    {
        System.out.print("Dynamax (yes/no): ");
        return lerYesNo();
    }

    private static boolean lerYesNo()
    {
        while (true)
        {
            String entrada = SCANNER.nextLine().trim().toLowerCase(Locale.ROOT);
            if (entrada.equals("yes"))
            {
                return true;
            }
            if (entrada.equals("no"))
            {
                return false;
            }
            System.out.print("Entrada invalida. Digite yes ou no: ");
        }
    }

    private static Height lerHeight()
    {
        while (true)
        {
            System.out.print("Height (XXL, XXS, N/A): ");
            String entrada = SCANNER.nextLine().trim().toUpperCase(Locale.ROOT);
            if (entrada.equals("N/A") || entrada.equals("NA"))
            {
                return Height.NA;
            }
            try
            {
                return Height.valueOf(entrada);
            }
            catch (IllegalArgumentException excecao)
            {
                System.out.println("Height invalida. Use XXL, XXS ou N/A.");
            }
        }
    }
}
