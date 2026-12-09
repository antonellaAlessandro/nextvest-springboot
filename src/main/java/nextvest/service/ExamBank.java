package nextvest.service;

import nextvest.dto.ExamQuestionResponse;

import java.util.List;

// Banco de preguntas del examen final. Las respuestas correctas viven solo
// acá, en el servidor: el navegador recibe las preguntas sin la respuesta.
final class ExamBank {

    record Question(String text, List<ExamQuestionResponse.Option> options, String correct) {}

    private static ExamQuestionResponse.Option o(String id, String text) {
        return new ExamQuestionResponse.Option(id, text);
    }

    static final List<Question> QUESTIONS = List.of(
            new Question("¿Qué son los gastos hormiga?",
                    List.of(o("A", "Gastos grandes que se hacen una vez al año"),
                            o("B", "Gastos chicos y repetidos que, sumados, pesan"),
                            o("C", "Gastos obligatorios del hogar")),
                    "B"),
            new Question("Antes de comprar algo caro a cuotas, conviene:",
                    List.of(o("A", "Comprarlo ya"),
                            o("B", "Revisar si hay una opción más barata y cuánto se paga en total"),
                            o("C", "Elegir la cuota más baja sin mirar el total")),
                    "B"),
            new Question("¿Qué es la inflación?",
                    List.of(o("A", "Una baja de precios"),
                            o("B", "Un tipo de inversión"),
                            o("C", "Un aumento general de los precios")),
                    "C"),
            new Question("En el interés compuesto:",
                    List.of(o("A", "Los intereses ganados se suman al capital y generan nuevos intereses"),
                            o("B", "Los intereses se calculan siempre sobre el capital inicial"),
                            o("C", "No se ganan intereses")),
                    "A"),
            new Question("¿Qué relación hay entre riesgo y rendimiento?",
                    List.of(o("A", "Lo que promete ganar más suele tener más riesgo"),
                            o("B", "No tienen relación"),
                            o("C", "Mayor rendimiento siempre significa menor riesgo")),
                    "A"),
            new Question("¿Qué significa diversificar?",
                    List.of(o("A", "Comprar solo lo que más sube"),
                            o("B", "Vender todo cuando baja"),
                            o("C", "Repartir el dinero en distintos instrumentos")),
                    "C"),
            new Question("¿Qué describe el perfil de inversor?",
                    List.of(o("A", "Cuánto dinero tenés"),
                            o("B", "Cuánto riesgo estás dispuesto a aceptar y cuánto tiempo podés esperar"),
                            o("C", "Qué edad tenés")),
                    "B"),
            new Question("¿Qué es un bono?",
                    List.of(o("A", "Una parte de una empresa"),
                            o("B", "Un préstamo que hacés a un gobierno o a una empresa, que paga intereses"),
                            o("C", "Un fondo de muchas personas")),
                    "B"),
            new Question("Si compraste una acción a $100 y hoy vale $120, ¿qué tenés?",
                    List.of(o("A", "Una pérdida"),
                            o("B", "Una ganancia asegurada"),
                            o("C", "Una ganancia en papel, porque todavía no vendiste")),
                    "C"),
            new Question("En NextVest, ¿el saldo es dinero real?",
                    List.of(o("A", "Sí, se puede retirar"),
                            o("B", "No, es saldo virtual para practicar"),
                            o("C", "Sí, pero solo con permiso de tu familia")),
                    "B")
    );

    private ExamBank() {}
}
