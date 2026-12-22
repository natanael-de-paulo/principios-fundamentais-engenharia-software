package serie.artigo02.aplicacao;

import java.util.Optional;
import serie.artigo02.dominio.Sessao;

/** Contrato definido pela necessidade da aplicação, sem importar infraestrutura. */
public interface RepositorioSessoes {
    Optional<Sessao> buscar(String id);
}
