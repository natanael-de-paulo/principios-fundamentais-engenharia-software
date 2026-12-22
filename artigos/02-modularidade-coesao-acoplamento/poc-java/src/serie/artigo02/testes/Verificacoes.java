package serie.artigo02.testes;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import serie.artigo02.aplicacao.ConsultarSessao;
import serie.artigo02.aplicacao.RepositorioSessoes;
import serie.artigo02.dominio.EstadoSessao;
import serie.artigo02.dominio.PoliticaValidade;
import serie.artigo02.dominio.ResultadoConsulta;
import serie.artigo02.dominio.Sessao;
import serie.artigo02.infraestrutura.FormatadorResultado;
import serie.artigo02.infraestrutura.RepositorioArquivoCsv;
import serie.artigo02.infraestrutura.RepositorioEmMemoria;
import serie.artigo02.referencia.ConsultaConcentrada;

public final class Verificacoes {
    private static int aprovadas;
    private static final Instant INICIO = Instant.parse("2026-01-01T10:00:00Z");
    private static final Sessao SESSAO = new Sessao("sessao-01", INICIO);
    private static final PoliticaValidade POLITICA = new PoliticaValidade(Duration.ofMinutes(30));

    @FunctionalInterface private interface Acao { void executar() throws Exception; }

    private static void verifica(String descricao, boolean condicao) {
        if (!condicao) throw new AssertionError("FALHOU: " + descricao);
        aprovadas++;
        System.out.println("PASSOU: " + descricao);
    }

    private static void excecao(String descricao, Class<? extends Throwable> classe, Acao acao) {
        boolean capturada = false;
        try { acao.executar(); }
        catch (Exception e) {
            if (!classe.isInstance(e)) throw new AssertionError(descricao + ": " + e);
            capturada = true;
        }
        verifica(descricao, capturada);
    }

    private static Clock em(Instant instante) {
        return Clock.fixed(instante, ZoneOffset.UTC);
    }

    public static void main(String[] args) throws Exception {
        verifica("antes do início a sessão está agendada",
                POLITICA.avaliar(SESSAO, INICIO.minusSeconds(1)).estado() == EstadoSessao.AGENDADA);
        verifica("no início a sessão está ativa",
                POLITICA.avaliar(SESSAO, INICIO).estado() == EstadoSessao.ATIVA);
        verifica("um segundo antes do prazo permanece ativa",
                POLITICA.avaliar(SESSAO, INICIO.plusSeconds(1799)).estado() == EstadoSessao.ATIVA);
        verifica("no instante exato do prazo expira",
                POLITICA.avaliar(SESSAO, INICIO.plusSeconds(1800)).estado() == EstadoSessao.EXPIRADA);
        verifica("após o prazo permanece expirada",
                POLITICA.avaliar(SESSAO, INICIO.plusSeconds(1801)).estado() == EstadoSessao.EXPIRADA);
        verifica("resultado informa o vencimento calculado",
                POLITICA.avaliar(SESSAO, INICIO).expiraEm().equals(INICIO.plusSeconds(1800)));
        verifica("outro prazo altera a expiração sem mudar a aplicação",
                new PoliticaValidade(Duration.ofMinutes(15))
                    .avaliar(SESSAO, INICIO.plusSeconds(900)).estado() == EstadoSessao.EXPIRADA);
        excecao("prazo zero é rejeitado", IllegalArgumentException.class,
                () -> new PoliticaValidade(Duration.ZERO));
        excecao("prazo negativo é rejeitado", IllegalArgumentException.class,
                () -> new PoliticaValidade(Duration.ofSeconds(-1)));
        excecao("sessão nula é rejeitada", NullPointerException.class,
                () -> POLITICA.avaliar(null, INICIO));
        excecao("tempo nulo é rejeitado", NullPointerException.class,
                () -> POLITICA.avaliar(SESSAO, null));
        excecao("identificador vazio é rejeitado", IllegalArgumentException.class,
                () -> new Sessao("  ", INICIO));
        excecao("instante inicial nulo é rejeitado", NullPointerException.class,
                () -> new Sessao("x", null));

        var memoria = new RepositorioEmMemoria(List.of(SESSAO));
        verifica("repositório em memória encontra registro", memoria.buscar(SESSAO.id()).isPresent());
        verifica("repositório em memória retorna vazio para desconhecido", memoria.buscar("outro").isEmpty());
        excecao("repositório rejeita IDs repetidos", IllegalArgumentException.class,
                () -> new RepositorioEmMemoria(List.of(SESSAO, SESSAO)));
        excecao("repositório rejeita sessão nula", NullPointerException.class,
                () -> new RepositorioEmMemoria(Arrays.asList(SESSAO, null)));

        var consultaAtiva = new ConsultarSessao(memoria, POLITICA, em(INICIO.plusSeconds(1799)));
        var consultaExpirada = new ConsultarSessao(memoria, POLITICA, em(INICIO.plusSeconds(1800)));
        verifica("relógio fixo permite consultar sessão ativa",
                consultaAtiva.consultar(SESSAO.id()).orElseThrow().estado() == EstadoSessao.ATIVA);
        verifica("trocar relógio altera estado sem editar serviço",
                consultaExpirada.consultar(SESSAO.id()).orElseThrow().estado() == EstadoSessao.EXPIRADA);
        verifica("consultar duas vezes com relógio fixo é determinístico",
                consultaAtiva.consultar(SESSAO.id()).equals(consultaAtiva.consultar(SESSAO.id())));
        verifica("aplicação não encontrada retorna Optional vazio",
                consultaAtiva.consultar("desconhecida").isEmpty());
        excecao("aplicação rejeita id nulo", NullPointerException.class,
                () -> consultaAtiva.consultar(null));

        Path arquivo = Files.createTempFile("artigo-02-validade-", ".csv");
        try {
            Files.writeString(arquivo, "sessao-01,2026-01-01T10:00:00Z\n", StandardCharsets.UTF_8);
            RepositorioSessoes repositorioArquivo = new RepositorioArquivoCsv(arquivo);
            var consultaArquivo = new ConsultarSessao(repositorioArquivo, POLITICA,
                    em(INICIO.plusSeconds(1800)));
            verifica("fonte CSV retorna o mesmo resultado que a memória",
                    consultaArquivo.consultar(SESSAO.id()).equals(consultaExpirada.consultar(SESSAO.id())));
            verifica("fonte CSV retorna vazio para desconhecido", repositorioArquivo.buscar("ausente").isEmpty());
            verifica("implementação concentrada encontra sessão antiga",
                    new ConsultaConcentrada().consultar(arquivo, SESSAO.id()).orElseThrow()
                        .contains("EXPIRADA"));
            verifica("implementação concentrada também retorna vazio",
                    new ConsultaConcentrada().consultar(arquivo, "ausente").isEmpty());

            Files.writeString(arquivo, "linha sem vírgula\n", StandardCharsets.UTF_8);
            excecao("arquivo CSV com colunas inválidas é rejeitado", IllegalArgumentException.class,
                    () -> new RepositorioArquivoCsv(arquivo));
            Files.writeString(arquivo, "\"id com virgula, interna\",2026-01-01T10:00:00Z\n", StandardCharsets.UTF_8);
            excecao("CSV com campos entre aspas é rejeitado nesta PoC", IllegalArgumentException.class,
                    () -> new RepositorioArquivoCsv(arquivo));
            Files.writeString(arquivo, "x,nao-e-data\n", StandardCharsets.UTF_8);
            excecao("instante inválido é rejeitado", DateTimeParseException.class,
                    () -> new RepositorioArquivoCsv(arquivo));
            Files.writeString(arquivo, "x,2026-01-01T10:00:00Z\n"
                    + "x,2026-01-01T10:00:00Z\n", StandardCharsets.UTF_8);
            excecao("IDs duplicados em CSV são rejeitados", IllegalArgumentException.class,
                    () -> new RepositorioArquivoCsv(arquivo));
            Files.writeString(arquivo, "sessão-ç,2026-01-01T10:00:00Z\n", StandardCharsets.UTF_8);
            verifica("leitura em UTF-8 preserva ID com acentos",
                    new RepositorioArquivoCsv(arquivo).buscar("sessão-ç").isPresent());
        } finally {
            Files.deleteIfExists(arquivo);
        }

        ResultadoConsulta resultado = consultaExpirada.consultar(SESSAO.id()).orElseThrow();
        verifica("formatação legível é separada do serviço",
                FormatadorResultado.legivel(resultado).equals(
                        "sessao-01 | EXPIRADA | expira: 2026-01-01T10:30:00Z"));
        verifica("formatação CSV é alternativa sem modificar serviço",
                FormatadorResultado.csv(resultado).equals(
                        "sessao-01,EXPIRADA,2026-01-01T10:30:00Z"));
        excecao("CSV simplificado rejeita identificador com vírgula", IllegalArgumentException.class,
                () -> FormatadorResultado.csv(new ResultadoConsulta(
                        "sessao,com,virgula", EstadoSessao.EXPIRADA, INICIO.plusSeconds(1800))));
        excecao("formatador rejeita resultado nulo", NullPointerException.class,
                () -> FormatadorResultado.legivel(null));
        System.out.println("TOTAL: " + aprovadas + "/" + aprovadas + " verificações aprovadas");
    }
}
