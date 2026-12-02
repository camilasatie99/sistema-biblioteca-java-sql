package biblioteca;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

public final class Emprestimo {
    private final Item item;
    private final Usuario usuario;
    private final LocalDate retirada;
    private final LocalDate devolucaoPrevista;
    private LocalDate devolvidoEm;

    Emprestimo(Item item, Usuario usuario, LocalDate retirada) {
        this.item = item;
        this.usuario = usuario;
        this.retirada = retirada;
        this.devolucaoPrevista = retirada.plusDays(item.prazoDias());
    }

    public Item item() { return item; }
    public Usuario usuario() { return usuario; }
    public LocalDate retirada() { return retirada; }
    public LocalDate devolucaoPrevista() { return devolucaoPrevista; }
    public Optional<LocalDate> devolvidoEm() { return Optional.ofNullable(devolvidoEm); }
    public boolean emAberto() { return devolvidoEm == null; }

    /** Dias de atraso na data informada (ou na devolução, se já devolvido). Nunca negativo. */
    public long diasDeAtraso(LocalDate referencia) {
        LocalDate fim = devolvidoEm != null ? devolvidoEm : referencia;
        return Math.max(0, ChronoUnit.DAYS.between(devolucaoPrevista, fim));
    }

    public BigDecimal multa(LocalDate referencia) {
        return item.multaDiaria().multiply(BigDecimal.valueOf(diasDeAtraso(referencia)));
    }

    void registrarDevolucao(LocalDate data) {
        if (data.isBefore(retirada)) {
            throw new OperacaoRecusadaException(MotivoRecusa.DATA_INVALIDA);
        }
        this.devolvidoEm = data;
    }
}
