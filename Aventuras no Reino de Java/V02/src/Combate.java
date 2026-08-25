import java.util.Random;

public class Combate
{
    private Random random = new Random();

    public void lutar(Personagem personagem, Criatura criatura)
    {
        System.out.println("⚔️ A batalha começou entre " + personagem.getNome().toUpperCase() + " e " + criatura.getNome() + "!");

        // Loop até alguém morrer
        while (personagem.getVida() > 0 && criatura.estaVivo())
        {
            // Turno do personagem
            int danoHeroi = calcularDano(personagem.getForca());
            criatura.receberDano(danoHeroi);
            System.out.println(personagem.getNome() + " causou " + danoHeroi + " de dano em " + criatura.getNome());

            if (!criatura.estaVivo()) break;

            // Turno da criatura
            int danoCriatura = calcularDano(criatura.forca);
            personagem.receberDano(danoCriatura);
            System.out.println(criatura.getNome() + " causou " + danoCriatura + " de dano em " + personagem.getNome());

            System.out.println("Vida do herói: " + personagem.getVida() + " | Vida do inimigo: " + criatura.vida);
            System.out.println("------------------------------------------------");
        }

        // Resultado da batalha
        if (personagem.getVida() > 0)
        {
            System.out.println("🎉 " + personagem.getNome() + " derrotou " + criatura.getNome() + "!");
            personagem.ganharXP(criatura.getRecompensaXP());
        } else
        {
            System.out.println("💀 " + personagem.getNome() + " foi derrotado por " + criatura.getNome() + "...");
        }
    }

    private int calcularDano(int forcaBase)
    {
        return random.nextInt(forcaBase) + 1; // dano aleatório até a força
    }
}

