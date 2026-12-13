package nextvest.dto;

// Un punto del gráfico de evolución: el día (formato 2026-12-13) y el valor estimado de las inversiones ese día.
public record EvolutionPointResponse(String date, double value) {
}
