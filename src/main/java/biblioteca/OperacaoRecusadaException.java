package biblioteca;

/** Regra de negócio não atendida. Carrega o motivo para quem chamou decidir o que mostrar. */
public class OperacaoRecusadaException extends RuntimeException {
    private final MotivoRecusa motivo;

    public OperacaoRecusadaException(MotivoRecusa motivo) {
        super(motivo.mensagem());
        this.motivo = motivo;
    }

    public MotivoRecusa motivo() { return motivo; }
}
