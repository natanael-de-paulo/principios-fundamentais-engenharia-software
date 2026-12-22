import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.NoSuchFileException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public final class KwicTestes {
    private static final AtomicInteger OK = new AtomicInteger();
    private static final List<String> ENTRADA = List.of("software design matters", "modules hide decisions");
    private static final List<String> ESPERADO = List.of(
        "decisions modules hide", "design matters software", "hide decisions modules",
        "matters software design", "modules hide decisions", "software design matters"
    );

    private static void verifica(String nome, boolean valido) {
        if (!valido) throw new AssertionError(nome);
        System.out.println("PASSOU: " + nome);
        OK.incrementAndGet();
    }

    private static void lanca(String nome, Class<? extends Throwable> tipo, Throwing tarefa) throws Exception {
        boolean lancou = false;
        try {
            tarefa.run();
        } catch (Throwable e) {
            if (!tipo.isInstance(e)) throw new AssertionError(nome + " lançou " + e);
            lancou = true;
        }
        verifica(nome, lancou);
    }

    interface Throwing { void run() throws Exception; }

    public static void main(String[] args) throws Exception {
        var etapas = new Kwic.PorEtapas();
        var decisoes = new Kwic.PorDecisoes(Comparator.naturalOrder());
        var a = etapas.indexar(ENTRADA);
        var b = decisoes.indexar(ENTRADA);

        verifica("etapas gera seis deslocamentos ordenados", a.equals(ESPERADO));
        verifica("decisões preserva o resultado funcional", b.equals(ESPERADO));
        verifica("implementações são equivalentes nesta entrada", a.equals(b));
        verifica("entrada não é alterada", ENTRADA.equals(List.of("software design matters", "modules hide decisions")));

        var invertida = new Kwic.PorDecisoes(Comparator.reverseOrder()).indexar(ENTRADA);
        var inversoEsperado = new ArrayList<>(ESPERADO);
        inversoEsperado.sort(Comparator.reverseOrder());
        verifica("nova política ordena inversamente sem editar indexador", invertida.equals(inversoEsperado));

        verifica("linhas vazias são ignoradas", decisoes.indexar(List.of("", "  ")).isEmpty());
        verifica("espaços repetidos são normalizados", decisoes.indexar(List.of("  a  b  ")).equals(List.of("a b", "b a")));
        verifica("entrada vazia retorna índice vazio", etapas.indexar(List.of()).isEmpty());
        lanca("título nulo é rejeitado", NullPointerException.class,
                () -> decisoes.indexar(java.util.Arrays.asList("ok", null)));
        lanca("política de ordenação nula é rejeitada", NullPointerException.class,
                () -> new Kwic.PorDecisoes(null));
        lanca("lista nula é rejeitada", NullPointerException.class, () -> etapas.indexar(null));

        var arquivo = Files.createTempFile("kwic-", ".txt");
        try {
            Files.write(arquivo, ENTRADA, StandardCharsets.UTF_8);
            verifica("leitura real de arquivo UTF-8", Kwic.lerTitulos(arquivo).equals(ENTRADA));
            verifica("arquivo integrado ao indexador",
                    decisoes.indexar(Kwic.lerTitulos(arquivo)).equals(ESPERADO));
        } finally {
            Files.deleteIfExists(arquivo);
        }
        lanca("arquivo ausente falha explicitamente", NoSuchFileException.class,
                () -> Kwic.lerTitulos(arquivo));
        verifica("resultado não pode ser modificado", !podeAlterar(b));
        verifica("resultado determinístico no conjunto testado", decisoes.indexar(ENTRADA).equals(b));
        System.out.println("TOTAL: " + OK.get() + "/" + OK.get() + " testes passaram");
    }

    private static boolean podeAlterar(List<String> lista) {
        try {
            lista.add("outro");
            return true;
        } catch (UnsupportedOperationException e) {
            return false;
        }
    }
}
