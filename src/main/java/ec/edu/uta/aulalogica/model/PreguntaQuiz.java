package ec.edu.uta.aulalogica.model;

import java.util.List;

public record PreguntaQuiz(
    int id,
    int parcial,
    String tipo,
    String tema,
    String contenidoLeccion,
    String pregunta,
    List<String> opciones,
    int indiceCorrecto,
    String retroalimentacion
) {}
