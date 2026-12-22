package serie.artigo02.infraestrutura;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import serie.artigo02.aplicacao.RepositorioSessoes;
import serie.artigo02.dominio.Sessao;

public final class RepositorioEmMemoria implements RepositorioSessoes {
    private final Map<String, Sessao> sessoes;

    public RepositorioEmMemoria(Collection<Sessao> sessoes) {
        Objects.requireNonNull(sessoes, "sessoes");
        Map<String, Sessao> indice = new HashMap<>();
        for (Sessao sessao : sessoes) {
            Objects.requireNonNull(sessao, "sessao");
            if (indice.putIfAbsent(sessao.id(), sessao) != null) {
                throw new IllegalArgumentException("id duplicado: " + sessao.id());
            }
        }
        this.sessoes = Map.copyOf(indice);
    }

    @Override
    public Optional<Sessao> buscar(String id) {
        return Optional.ofNullable(sessoes.get(Objects.requireNonNull(id, "id")));
    }
}
