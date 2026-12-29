package com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida;

// Da formato a las lineas del ensamblador.
public class EscritorAsm {

    private final StringBuilder salida = new StringBuilder();

    public void instruccion(String texto) { salida.append("  ").append(texto).append('\n'); }

    public void etiqueta(String nombre) { salida.append(nombre).append(":\n"); }

    public void directiva(String texto) { salida.append(texto).append('\n'); }

    public void comentario(String texto) {
        instruccion("# " + texto.replace("\n", "\\n").replace("\r", "\\r"));
    }

    public String texto() { return salida.toString(); }
}
