package serie.artigo02.referencia;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

/** Referência didática: arquivo, regra, relógio e apresentação no mesmo componente. */
public final class ConsultaConcentrada {
    public Optional<String> consultar(Path arquivo, String id) throws IOException {
        for (String linha : Files.readAllLines(arquivo, StandardCharsets.UTF_8)) {
            if (linha.isBlank()) continue;
            if (linha.indexOf('"') >= 0) {
                throw new IllegalArgumentException("CSV com campos entre aspas não é suportado");
            }
            String[] dados = linha.split(",", -1);
            if (dados.length != 2) {
                throw new IllegalArgumentException("arquivo CSV inválido");
            }
            if (!dados[0].equals(id)) continue;
            Instant inicio = Instant.parse(dados[1]);
            Instant agora = Instant.now();
            Instant fim = inicio.plus(Duration.ofMinutes(30));
            String estado = agora.isBefore(inicio) ? "AGENDADA"
                    : agora.isBefore(fim) ? "ATIVA" : "EXPIRADA";
            return Optional.of(id + " | " + estado + " | expira: " + fim);
        }
        return Optional.empty();
    }
}
