package serie.artigo02.dominio;

import java.time.Instant;

public record ResultadoConsulta(String id, EstadoSessao estado, Instant expiraEm) {}
