package nextvest.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ExamSubmitRequest(
        @NotNull(message = "Respondé las 10 preguntas")
        @Size(min = 10, max = 10, message = "Respondé las 10 preguntas")
        List<String> answers
) {}
