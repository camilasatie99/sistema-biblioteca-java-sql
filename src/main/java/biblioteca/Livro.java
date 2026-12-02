package biblioteca;

import java.math.BigDecimal;

public record Livro(String codigo, String titulo, String autor, String genero) implements Item {
    private static final BigDecimal MULTA = new BigDecimal("0.50");

    public Livro {
        Validacao.texto(codigo, "código");
        Validacao.texto(titulo, "título");
    }

    @Override public int prazoDias() { return 14; }
    @Override public BigDecimal multaDiaria() { return MULTA; }
}
