import java.util.Scanner;

public class Main
{
    public static void main(String[] args)
    {

        Personagem heroi = criarPersonagem();

        GameManager gameManager = new GameManager();
        gameManager.adicionarFase(new Fase1()); //O conto do goblin
        //gameManager.adicionarFase(new Fase2()); //Uma floresta OrcRosa
        //GameManager.adicionarFase(new Fase3()); //o que são Kobolds
        gameManager.iniciarJogo(heroi);
    }

    private static Personagem criarPersonagem()
    {
        Scanner dados = new Scanner(System.in);
        Personagem heroi = null;
        boolean valido = false;

        while (!valido)
        {
            try 
            {
                System.out.println("\n*********** Bem-vindo ao Adventure Game HK ***********");
                System.out.print("Digite o nome do seu personagem: ");
                String nome = dados.nextLine();

                System.out.print("Digite a raça (Humano | Elfo | Tiefling): ");
                String raca = dados.nextLine();

                System.out.print("Digite a classe (Guerreiro | Mago | Ranger): ");
                String classe = dados.nextLine();

                heroi = new Personagem(nome, raca, classe);
                valido = true;
            } catch (IllegalArgumentException e)
            {
                System.out.println(e.getMessage());
                System.out.println("Tente novamente.\n");
            }
        }

        System.out.println("\n🎉 Personagem criado com sucesso!");
        System.out.println("Nome: " + heroi.getNome());
        System.out.println("Raça: " + heroi.getRaca());
        System.out.println("Classe: " + heroi.getClasse());
        System.out.println("Nível: " + heroi.getNivel());
        System.out.println("Vida: " + heroi.getVida());
        System.out.println("Força: " + heroi.getForca());
        System.out.println("Destreza: " + heroi.getDestreza());
        System.out.println("Magia: " + heroi.getMagia());
        System.out.println("Ouro: " + heroi.getOuro());

        return heroi;
    }
}
