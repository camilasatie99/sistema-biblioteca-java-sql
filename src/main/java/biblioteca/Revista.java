package biblioteca;

import java.math.BigDecimal;

public record Revista(String codigo, String titulo, String edicao) implements Item {
    private static final BigDecimal MULTA = new BigDecimal("1.00");

    public Revista {
        Validacao.texto(codigo, "código");
        Validacao.texto(titulo, "título");
    }

    @Override public int prazoDias() { return 7; }
    @Override public BigDecimal multaDiaria() { return MULTA; }
}
