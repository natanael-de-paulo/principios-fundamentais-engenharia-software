package serie.artigo02.dominio;

import java.time.Instant;
import java.util.Objects;

public record Sessao(String id, Instant inicio) {
    public Sessao {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(inicio, "inicio");
        if (id.isBlank()) throw new IllegalArgumentException("id não pode ser vazio");
    }
}
