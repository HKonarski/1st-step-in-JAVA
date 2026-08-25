import java.util.ArrayList;
import java.util.List;

public class GameManager
{
    private List<Fase> fases = new ArrayList<>();
    private int faseAtual = 0;

    public void adicionarFase(Fase fase)
    {
        fases.add(fase);
    }
    public void iniciarJogo (Personagem heroi)
    {
        System.out.println("\n\uD83C\uDFAE Iniciando o Adventure Game HK!");
        while (faseAtual < fases.size())
        {
            Fase fase = fases.get(faseAtual);
            System.out.println("\n ➡ Entrando na " + fase.getNome());
            fase.iniciar(heroi);
            faseAtual++;
        }
        System.out.println("\n🏆 Parabéns, " + heroi.getNome() + "! Você concluiu todas as fases disponíveis!");
    }
}
