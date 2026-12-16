package nextvest.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Guarda una lista de fechas en una sola columna de texto ("2026-12-16,2027-01-10").
// Se usa para registrar las repeticiones del test sin sumar una tabla nueva.
@Converter
public class LocalDateListConverter implements AttributeConverter<List<LocalDate>, String> {

    @Override
    public String convertToDatabaseColumn(List<LocalDate> dates) {
        if (dates == null || dates.isEmpty()) return null;
        StringBuilder sb = new StringBuilder();
        for (LocalDate d : dates) {
            if (sb.length() > 0) sb.append(',');
            sb.append(d);
        }
        return sb.toString();
    }

    @Override
    public List<LocalDate> convertToEntityAttribute(String text) {
        List<LocalDate> dates = new ArrayList<>();
        if (text == null || text.isBlank()) return dates;
        for (String part : text.split(",")) {
            if (!part.isBlank()) dates.add(LocalDate.parse(part.trim()));
        }
        return dates;
    }
}
