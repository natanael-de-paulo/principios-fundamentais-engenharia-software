package serie.artigo02.aplicacao;

import java.time.Clock;
import java.util.Objects;
import java.util.Optional;
import serie.artigo02.dominio.PoliticaValidade;
import serie.artigo02.dominio.ResultadoConsulta;

/** Coordena dependências: não lê arquivos, não formata e não decide regras de validade. */
public final class ConsultarSessao {
    private final RepositorioSessoes repositorio;
    private final PoliticaValidade politica;
    private final Clock relogio;

    public ConsultarSessao(RepositorioSessoes repositorio,
                          PoliticaValidade politica, Clock relogio) {
        this.repositorio = Objects.requireNonNull(repositorio, "repositorio");
        this.politica = Objects.requireNonNull(politica, "politica");
        this.relogio = Objects.requireNonNull(relogio, "relogio");
    }

    public Optional<ResultadoConsulta> consultar(String id) {
        Objects.requireNonNull(id, "id");
        return repositorio.buscar(id)
                .map(sessao -> politica.avaliar(sessao, relogio.instant()));
    }
}
