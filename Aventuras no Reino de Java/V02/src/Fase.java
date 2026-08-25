public abstract class Fase
{
    protected String nome;

    public Fase(String nome) {
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }
    public abstract void iniciar (Personagem heroi);
}