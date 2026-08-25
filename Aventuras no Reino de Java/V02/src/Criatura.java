public class Criatura
{
    protected String nome;
    protected int vida;
    protected int forca;
    protected int recompensaXP;

    public Criatura(String nome, int vida, int forca, int recompensaXP)
    {
        this.nome = nome;
        this.vida = vida;
        this.forca = forca;
        this.recompensaXP = recompensaXP;
    }

    public void atacar(Personagem p)
    {
        int dano = (int)(Math.random() * forca);
        p.receberDano(dano);
        System.out.println(nome + " atacou " + p.getNome() + " causando " + dano + " de dano!");
    }

    public void receberDano(int dano)
    {
        vida -= dano;
        System.out.println(nome + " recebeu " + dano + " de dano. Vida restante: " + vida);
    }

    public boolean estaVivo()
    {
        return vida > 0;
    }

    public int getRecompensaXP()
    {
        return recompensaXP;
    }

    public String getNome()
    {
        return nome;
    }

}
