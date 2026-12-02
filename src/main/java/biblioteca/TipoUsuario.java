package biblioteca;

/** Cada tipo de usuário tem o próprio limite de itens emprestados ao mesmo tempo. */
public enum TipoUsuario {
    ALUNO(3),
    PROFESSOR(5);

    private final int limiteItens;

    TipoUsuario(int limiteItens) { this.limiteItens = limiteItens; }

    public int limiteItens() { return limiteItens; }
}
