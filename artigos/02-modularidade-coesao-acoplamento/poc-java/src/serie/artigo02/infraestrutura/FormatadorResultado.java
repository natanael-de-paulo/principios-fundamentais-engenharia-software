package serie.artigo02.infraestrutura;

import java.util.Objects;
import serie.artigo02.dominio.ResultadoConsulta;

public final class FormatadorResultado {
    private FormatadorResultado() {}

    public static String legivel(ResultadoConsulta resultado) {
        Objects.requireNonNull(resultado, "resultado");
        return resultado.id() + " | " + resultado.estado() + " | expira: " + resultado.expiraEm();
    }

    public static String csv(ResultadoConsulta resultado) {
        Objects.requireNonNull(resultado, "resultado");
        String id = resultado.id();
        if (id.contains(",") || id.contains("\n") || id.contains("\r") || id.contains("\"")) {
            throw new IllegalArgumentException("identificador incompatível com o CSV simplificado");
        }
        return id + "," + resultado.estado() + "," + resultado.expiraEm();
    }
}
