import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ListaPokemonTest
{
    @Test
    void converteHeightNA()
    {
        ListaPokemon pokemon =
                new ListaPokemon("Eevee", true, Height.NA, false);

        assertEquals("N/A", pokemon.getHeightText());
    }

    @Test
    void rejeitaNomeVazio()
    {
        assertThrows(IllegalArgumentException.class,
                () -> new ListaPokemon("  ", false, Height.XXL, false));
    }
}
