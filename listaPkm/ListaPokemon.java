import java.util.Objects;

public class ListaPokemon
{
    private long id;
    private final String namePokemon;
    private final boolean shiny;
    private final Height height;
    private final boolean dynamax;

    public ListaPokemon(String namePokemon, boolean shiny, Height height, boolean dynamax)
    {
        if (namePokemon == null || namePokemon.trim().isEmpty())
        {
            throw new IllegalArgumentException("O nome do Pokemon nao pode estar vazio.");
        }
        this.namePokemon = namePokemon.trim();
        this.shiny = shiny;
        this.height = Objects.requireNonNull(height, "A altura nao pode ser nula.");
        this.dynamax = dynamax;
    }

    public String getNamePokemon()
    {
        return namePokemon;
    }

    public boolean isShiny()
    {
        return shiny;
    }

    public Height getHeight()
    {
        return height;
    }

    public boolean isDynamax()
    {
        return dynamax;
    }

    public long getId()
    {
        return id;
    }

    public void setId(long id)
    {
        this.id = id;
    }

    public String getHeightText()
    {
        return height == Height.NA ? "N/A" : height.name();
    }

    @Override
    public String toString()
    {
        return namePokemon + " | Shiny: " + (shiny ? "yes" : "no")
                + " | Height: " + getHeightText()
                + " | Dynamax: " + (dynamax ? "yes" : "no");
    }
}
