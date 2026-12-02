package ec.edu.uta.aulalogica.model;

public record Ejercicio(
    int id,
    int parcial,
    String unidad,
    String titulo,
    String dificultad,
    String enunciado,
    String explicacionAprender,
    String codigoCpp,
    String codigoJava,
    String preguntaReto,
    String respuestaEsperada
) {}
