import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Prova de conceito KWIC, inspirada no estudo de David Parnas (1972).
 * Duas formas de organizar o mesmo processamento para discutir modularização.
 */
public final class Kwic {
    private Kwic() {}

    /** Decomposição orientada pelas etapas do processamento. */
    public static final class PorEtapas {
        public List<String> indexar(List<String> titulos) {
            Objects.requireNonNull(titulos, "titulos");
            List<String> resultado = new ArrayList<>();
            for (String titulo : titulos) {
                Objects.requireNonNull(titulo, "titulo");
                String texto = titulo.strip();
                if (texto.isEmpty()) continue;
                String[] palavras = texto.split("\\s+");
                for (int i = 0; i < palavras.length; i++) {
                    List<String> deslocamento = new ArrayList<>();
                    for (int j = 0; j < palavras.length; j++) {
                        deslocamento.add(palavras[(i + j) % palavras.length]);
                    }
                    resultado.add(String.join(" ", deslocamento));
                }
            }
            resultado.sort(Comparator.naturalOrder());
            return List.copyOf(resultado);
        }
    }

    /** Decomposição orientada por decisões: política de ordenação substituível. */
    public static final class PorDecisoes {
        private final Comparator<String> ordenacao;

        public PorDecisoes(Comparator<String> ordenacao) {
            this.ordenacao = Objects.requireNonNull(ordenacao, "ordenacao");
        }

        public List<String> indexar(List<String> titulos) {
            Objects.requireNonNull(titulos, "titulos");
            List<String> resultado = new ArrayList<>();
            for (String titulo : titulos) {
                resultado.addAll(Deslocamentos.gerar(titulo));
            }
            resultado.sort(ordenacao);
            return List.copyOf(resultado);
        }
    }

    /** Responsabilidade isolada: gerar deslocamentos circulares de um título. */
    static final class Deslocamentos {
        private Deslocamentos() {}

        static List<String> gerar(String titulo) {
            Objects.requireNonNull(titulo, "titulo");
            String texto = titulo.strip();
            if (texto.isEmpty()) return List.of();

            String[] palavras = texto.split("\\s+");
            List<String> gerados = new ArrayList<>();
            for (int i = 0; i < palavras.length; i++) {
                List<String> deslocamento = new ArrayList<>();
                for (int j = 0; j < palavras.length; j++) {
                    deslocamento.add(palavras[(i + j) % palavras.length]);
                }
                gerados.add(String.join(" ", deslocamento));
            }
            return gerados;
        }
    }

    /** Isola a aquisição e o encerramento de recursos de I/O. */
    public static List<String> lerTitulos(Path arquivo) throws IOException {
        try (Stream<String> linhas = Files.lines(arquivo, StandardCharsets.UTF_8)) {
            return linhas.toList();
        }
    }
}
