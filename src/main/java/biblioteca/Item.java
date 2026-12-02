package biblioteca;

import java.math.BigDecimal;

/** Tudo o que pode ser emprestado. "sealed" garante que só Livro e Revista implementam esta interface. */
public sealed interface Item permits Livro, Revista {
    String codigo();
    String titulo();
    int prazoDias();
    BigDecimal multaDiaria();
}
