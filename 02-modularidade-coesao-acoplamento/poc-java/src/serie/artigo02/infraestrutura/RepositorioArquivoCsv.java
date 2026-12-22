package serie.artigo02.infraestrutura;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import serie.artigo02.aplicacao.RepositorioSessoes;
import serie.artigo02.dominio.Sessao;

/**
 * CSV didático com duas colunas por linha: id,inicio (ISO-8601).
 * Sem cabeçalho e sem suporte a campos entre aspas, vírgulas internas ou quebras de linha.
 * Não é um parser CSV completo.
 */
public final class RepositorioArquivoCsv implements RepositorioSessoes {
    private final RepositorioEmMemoria indice;

    public RepositorioArquivoCsv(Path arquivo) throws IOException {
        List<Sessao> sessoes = new ArrayList<>();
        int numero = 0;
        for (String linha : Files.readAllLines(arquivo, StandardCharsets.UTF_8)) {
            numero++;
            if (linha.isBlank()) continue;
            if (linha.indexOf('"') >= 0) {
                throw new IllegalArgumentException("linha " + numero + ": campos entre aspas não são suportados");
            }
            String[] campos = linha.split(",", -1);
            if (campos.length != 2) {
                throw new IllegalArgumentException("linha " + numero + " deve ter 2 colunas CSV");
            }
            sessoes.add(new Sessao(campos[0], Instant.parse(campos[1])));
        }
        this.indice = new RepositorioEmMemoria(sessoes);
    }

    @Override
    public Optional<Sessao> buscar(String id) {
        return indice.buscar(id);
    }
}
