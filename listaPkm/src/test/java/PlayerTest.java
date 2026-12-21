import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class PlayerTest
{
    @Test
    void aceitaDadosValidos()
    {
        Player player = new Player(
                "Ash", 80, Team.MYSTIC, "123456789012");

        assertEquals("Ash", player.getNickName());
        assertEquals(80, player.getLevel());
        assertEquals(Team.MYSTIC, player.getTeam());
    }

    @Test
    void rejeitaLevelInvalido()
    {
        assertThrows(IllegalArgumentException.class,
                () -> new Player("Ash", 0, Team.VALOR, "123456789012"));
    }

    @Test
    void rejeitaCodigoInvalido()
    {
        assertThrows(IllegalArgumentException.class,
                () -> new Player("Ash", 20, Team.INSTINCT, "123"));
    }
}
