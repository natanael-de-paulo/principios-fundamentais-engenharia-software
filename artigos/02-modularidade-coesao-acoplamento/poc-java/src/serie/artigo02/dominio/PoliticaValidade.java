package serie.artigo02.dominio;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/** A política conhece a regra, mas não conhece o relógio nem a persistência. */
public final class PoliticaValidade {
    private final Duration duracao;

    public PoliticaValidade(Duration duracao) {
        this.duracao = Objects.requireNonNull(duracao, "duracao");
        if (duracao.isZero() || duracao.isNegative()) {
            throw new IllegalArgumentException("duração deve ser positiva");
        }
    }

    public ResultadoConsulta avaliar(Sessao sessao, Instant agora) {
        Objects.requireNonNull(sessao, "sessao");
        Objects.requireNonNull(agora, "agora");
        Instant fim = sessao.inicio().plus(duracao);
        EstadoSessao estado = agora.isBefore(sessao.inicio())
                ? EstadoSessao.AGENDADA
                : agora.isBefore(fim) ? EstadoSessao.ATIVA : EstadoSessao.EXPIRADA;
        return new ResultadoConsulta(sessao.id(), estado, fim);
    }
}
