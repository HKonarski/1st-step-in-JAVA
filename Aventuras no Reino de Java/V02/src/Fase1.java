public class Fase1 extends Fase
{
    public Fase1()
    {
        super("Fase 01 - A taverna e o Conto do Goblin");
    }
        @Override
                public void iniciar(Personagem heroi)
        {
            System.out.println(heroi.getNome().toUpperCase()+" você é um "+ heroi.getRaca().toUpperCase()+ " "+ heroi.getClasse().toUpperCase()+". Você um bravo aventureiro que ao chegar na cidade\nouviu dizer que o taverneiro sabia de uma aventura.\n" +
                    "Sem pensar duas vezes, você vai até a taverna e encosta no balcão.");
            System.out.println("\n⚠️ TESTE BATALHA");
            Criatura goblin = new Goblin();
            Combate combate = new Combate();
            combate.lutar(heroi, goblin);
        }

}
