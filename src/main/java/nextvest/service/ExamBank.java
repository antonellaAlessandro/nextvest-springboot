package nextvest.service;

import nextvest.dto.ExamQuestionResponse;

import java.util.List;

// Banco de preguntas del examen final. Las respuestas correctas viven solo
// acá, en el servidor: el navegador recibe las preguntas sin la respuesta.
//
// Son dos preguntas por etapa, planteadas como situaciones. Las opciones de cada pregunta
// tienen largos parecidos (la correcta no es la más larga) y LearningService las mezcla
// cada vez que se pide el examen, así que la posición de la correcta no sirve para adivinar.
final class ExamBank {

    record Question(String text, List<ExamQuestionResponse.Option> options, String correct) {}

    private static ExamQuestionResponse.Option o(String id, String text) {
        return new ExamQuestionResponse.Option(id, text);
    }

    static final List<Question> QUESTIONS = List.of(
            // Etapa 1: ahorrar
            new Question("Todas las semanas, Valen gasta unos $ 5.000 en delivery, kiosco y viajes en app sin darse cuenta. "
                    + "¿Cómo se llaman esos gastos?",
                    List.of(o("A", "Gastos fijos del hogar"),
                            o("B", "Gastos de emergencia"),
                            o("C", "Gastos hormiga")),
                    "C"),
            new Question("Valen duda entre unos auriculares de contado y los mismos en cuotas con interés. "
                    + "¿Qué le conviene mirar?",
                    List.of(o("A", "Cuánto termina pagando en total, con todas las cuotas"),
                            o("B", "La cuota más baja, sin mirar el total"),
                            o("C", "Comprarlos ya, antes de que suban")),
                    "A"),

            // Etapa 2: el dinero y el tiempo
            new Question("Si los precios suben un 10 % en un año, ¿qué pasa con $ 30.000 guardados sin hacer nada?",
                    List.of(o("A", "Siguen comprando exactamente lo mismo que hoy"),
                            o("B", "Alcanzan para comprar menos que hoy"),
                            o("C", "Compran más cosas que hoy")),
                    "B"),
            new Question("En el interés compuesto, ¿cómo se calcula el interés del segundo año?",
                    List.of(o("A", "Sobre el capital inicial, igual que el primer año"),
                            o("B", "No se calcula: solo se cobra el primer año"),
                            o("C", "Sobre el capital más los intereses ya ganados")),
                    "C"),

            // Etapa 3: de ahorrar a invertir
            new Question("Alguien te promete ganar mucho en poco tiempo y sin ningún riesgo. ¿Qué conviene hacer?",
                    List.of(o("A", "Desconfiar, porque algo así no existe"),
                            o("B", "Invertir una parte, por las dudas"),
                            o("C", "Aprovechar rápido antes de que se termine")),
                    "A"),
            new Question("Valen puso todos sus ahorros en una sola inversión y le fue mal. ¿Qué lo habría protegido más?",
                    List.of(o("A", "Haber comprado más de esa misma inversión cuando bajó"),
                            o("B", "Haber repartido el dinero en distintos instrumentos"),
                            o("C", "Haber vendido todo en cuanto bajó un poquito")),
                    "B"),

            // Etapa 4: los instrumentos
            new Question("¿Qué es un CEDEAR?",
                    List.of(o("A", "Una parte de una empresa argentina que cotiza en pesos"),
                            o("B", "Un fondo donde muchas personas juntan su dinero"),
                            o("C", "Un certificado de acciones de empresas del exterior")),
                    "C"),
            new Question("¿Qué es cierto sobre un bono?",
                    List.of(o("A", "Es un préstamo que paga intereses, y su precio puede variar"),
                            o("B", "Garantiza una ganancia, sin importar quién lo haya emitido"),
                            o("C", "Es una pequeña parte de una empresa que reparte ganancias")),
                    "A"),

            // Etapa 5: tu portafolio
            new Question("Compraste una acción a $ 100 y hoy vale $ 120. ¿Qué tenés?",
                    List.of(o("A", "Una ganancia asegurada, aunque el precio baje mañana"),
                            o("B", "Una ganancia en papel, porque todavía no vendiste"),
                            o("C", "Una pérdida, porque ya pagaste el precio entero")),
                    "B"),
            new Question("Querés comprar un instrumento que no corresponde a tu perfil de inversor. ¿Qué hace NextVest?",
                    List.of(o("A", "Te deja comprar, pero con un aviso"),
                            o("B", "Te cambia el perfil automáticamente"),
                            o("C", "Te avisa que no corresponde y no te deja comprarlo")),
                    "C")
    );

    private ExamBank() {}
}
