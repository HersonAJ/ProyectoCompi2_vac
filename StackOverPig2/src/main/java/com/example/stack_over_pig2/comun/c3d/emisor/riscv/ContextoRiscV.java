package com.example.stack_over_pig2.comun.c3d.emisor.riscv;

import com.example.stack_over_pig2.comun.c3d.emisor.riscv.memoria.DisposicionRiscV;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.operandos.SeccionDatos;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.EscritorAsm;

import java.util.LinkedHashSet;
import java.util.Set;

// Datos que comparten todos los emisores.
public class ContextoRiscV {

    private final EscritorAsm asm = new EscritorAsm();
    private final SeccionDatos datos = new SeccionDatos();
    private final Set<String> rutinas = new LinkedHashSet<>();
    private int siguienteEtiqueta = 1;
    private DisposicionRiscV disposicion;

    public EscritorAsm asm() { return asm; }

    public SeccionDatos datos() { return datos; }

    public String nuevaEtiqueta(String prefijo) { return prefijo + "_" + siguienteEtiqueta++; }

    // Llama a una rutina y la anota para emitirla al final.
    public void llamarRutina(String nombre) {
        rutinas.add(nombre);
        asm.instruccion("jal ra, " + nombre);
    }

    public Set<String> rutinas() { return rutinas; }

    public DisposicionRiscV disposicion() { return disposicion; }

    public void definirDisposicion(DisposicionRiscV d) { disposicion = d; }
}