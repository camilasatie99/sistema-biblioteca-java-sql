package biblioteca;

final class Validacao {
    private Validacao() {}

    static void texto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("O campo " + campo + " é obrigatório.");
        }
    }
}
