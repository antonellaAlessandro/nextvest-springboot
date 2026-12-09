package nextvest.dto;

import java.util.List;

// Pregunta del examen tal como la ve el navegador: sin la respuesta correcta.
public record ExamQuestionResponse(
        int number,
        String text,
        List<Option> options
) {
    public record Option(String id, String text) {}
}
