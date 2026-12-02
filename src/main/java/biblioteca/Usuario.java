package biblioteca;

import java.util.Objects;

public record Usuario(int id, String nome, TipoUsuario tipo) {
    public Usuario {
        Validacao.texto(nome, "nome");
        Objects.requireNonNull(tipo, "tipo");
    }
}
