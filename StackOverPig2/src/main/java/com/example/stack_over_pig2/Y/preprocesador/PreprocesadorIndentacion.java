package com.example.stack_over_pig2.Y.preprocesador;

import java.util.ArrayList;
import java.util.List;

public class PreprocesadorIndentacion {

    //un tab equivale a 4 espacios
    private static final int ESPACIOS_POR_TAB = 4;

    private final List<Integer> pilaIndentacion = new ArrayList<>();

    public String preprocesar(String codigoFuente) {
        pilaIndentacion.clear();
        pilaIndentacion.add(0);

        StringBuilder salida = new StringBuilder();

        //separar por saltos de linea
        String[] lineas = codigoFuente.split("\\r?\\n", -1);

        for (String linea : lineas) {
            if (linea.trim().isEmpty()) {
                salida.append("\n");
                continue;
            }

            //lineas que tienen solo comentarios
            if (esSoloComentario(linea)) {
                salida.append("\n");
                continue;
            }

            //calcular el nivel semantico de indentacion
            int[] indentacion = calcularIndentacion(linea);

            int nivelActual = indentacion[0];
            int caracteresAQuitar = indentacion[1];

            //nivel actualmente abierto
            int nivelTope = pilaIndentacion.get(
                    pilaIndentacion.size() -1
            );

            //aumento de indentacion
            if (nivelActual > nivelTope) {
                salida.append("<INDENT>");

                pilaIndentacion.add(nivelActual);
            }

            //disminucion de indentacion
            else if (nivelActual < nivelTope) {
                //cerrar todos los niveles necesarios
                while (
                        pilaIndentacion.size() > 1
                        && pilaIndentacion.get(
                                pilaIndentacion.size() -1
                        ) > nivelActual
                ) {
                    salida.append("<DEDENT>");

                    pilaIndentacion.remove(
                            pilaIndentacion.size() -1
                    );
                }

                //si despues de cerrar niveles no se encuentra exactamente el nivel actual lanza error
                if ( pilaIndentacion.get(pilaIndentacion.size() -1) != nivelActual) {
                    throw new RuntimeException(
                            "Indenetacion invalida: el nivel "
                            + nivelActual
                            + " no coincide con ningun nivel abierto"
                    );
                }
            }

            String contenido = linea
                    .substring(caracteresAQuitar)
                    .stripTrailing();

            salida.append(contenido)
                    .append("<NEWLINE>");

            salida.append("\n");
        }

        while (pilaIndentacion.size() > 1) {
            salida.append("<DEDENT>");
            pilaIndentacion.remove(
                    pilaIndentacion.size() -1
            );
        }
        return salida.toString();
    }

    private int[] calcularIndentacion(String linea) {

        int nivel = 0;
        int caracteres = 0;

        while (caracteres < linea.length()) {
            char caracter = linea.charAt(caracteres);

            if (caracter == ' ') {
                //cada espacio vacio representa una unidad
                nivel++;
                caracteres++;
            } else if (caracter == '\t') {
                //cada tab equivale a 4 espacios
                nivel += ESPACIOS_POR_TAB;
                caracteres++;
            } else {
                break;
            }
        }
        return new int[] {nivel, caracteres};
    }

    //determina si la linea tiene unicamente un comentario
    private boolean esSoloComentario(String linea) {
        String sinIndentacion = linea.stripLeading();

        return sinIndentacion.startsWith("//") || sinIndentacion.startsWith("/*");
    }
}
