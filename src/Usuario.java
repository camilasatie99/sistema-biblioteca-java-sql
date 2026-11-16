public abstract class Usuario {
    private String nome;
    private int quantidadeEmprestada;

    public Usuario(String nome) {
        this.nome = nome;
        this.quantidadeEmprestada = 0;
    }

    public String getNome() { return nome; }
    public int getQuantidadeEmprestada() { return quantidadeEmprestada; }

    public void adicionarEmprestimo() { this.quantidadeEmprestada++; }
    public void removerEmprestimo() { this.quantidadeEmprestada--; }

    public abstract int getLimiteItens();
}