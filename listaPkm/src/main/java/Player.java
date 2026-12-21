import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Player
{
    private long id;
    private final String nickName;
    private final int level;
    private final Team team;
    private final String codeAdd;
    private final List<ListaPokemon> pokemonTradaveis;

    public Player(String nickName, int level, Team team, String codeAdd)
    {
        if (nickName == null || nickName.trim().isEmpty())
        {
            throw new IllegalArgumentException("O nickname nao pode estar vazio.");
        }
        if (level < 1)
        {
            throw new IllegalArgumentException("O level deve ser maior que zero.");
        }
        if (codeAdd == null || !codeAdd.matches("[0-9]{12}"))
        {
            throw new IllegalArgumentException("O codigo de amizade deve ter exatamente 12 digitos.");
        }

        this.nickName = nickName.trim();
        this.level = level;
        this.team = Objects.requireNonNull(team, "O time nao pode ser nulo.");
        this.codeAdd = codeAdd;
        this.pokemonTradaveis = new ArrayList<>();
    }

    public String getNickName()
    {
        return nickName;
    }

    public long getId()
    {
        return id;
    }

    public void setId(long id)
    {
        this.id = id;
    }

    public int getLevel()
    {
        return level;
    }

    public Team getTeam()
    {
        return team;
    }

    public String getCodeAdd()
    {
        return codeAdd;
    }

    public void adicionarPokemon(ListaPokemon pokemon)
    {
        pokemonTradaveis.add(Objects.requireNonNull(pokemon, "O Pokemon nao pode ser nulo."));
    }

    public List<ListaPokemon> getPokemonTradaveis()
    {
        return Collections.unmodifiableList(pokemonTradaveis);
    }

    @Override
    public String toString()
    {
        StringBuilder texto = new StringBuilder();
        texto.append("Jogador: ").append(nickName)
                .append(" | Level: ").append(level)
                .append(" | Team: ").append(team)
                .append(" | Codigo de amizade: ").append(codeAdd);

        if (pokemonTradaveis.isEmpty())
        {
            texto.append("\n  Pokemon para troca: nenhum");
        }
        else
        {
            texto.append("\n  Pokemon para troca:");
            for (ListaPokemon pokemon : pokemonTradaveis)
            {
                texto.append("\n    - ").append(pokemon);
            }
        }
        return texto.toString();
    }
}
