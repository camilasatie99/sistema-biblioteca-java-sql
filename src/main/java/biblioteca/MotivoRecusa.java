package biblioteca;

public enum MotivoRecusa {
    ITEM_INEXISTENTE("Esse item não existe no acervo."),
    ITEM_EMPRESTADO("Esse item já está emprestado."),
    ITEM_NAO_EMPRESTADO("Esse item não está emprestado."),
    LIMITE_ATINGIDO("O usuário já atingiu o limite de itens."),
    MULTA_PENDENTE("O usuário tem multa pendente e precisa pagar antes de um novo empréstimo."),
    DATA_INVALIDA("A data de devolução não pode ser anterior à retirada.");

    private final String mensagem;

    MotivoRecusa(String mensagem) { this.mensagem = mensagem; }

    public String mensagem() { return mensagem; }
}
