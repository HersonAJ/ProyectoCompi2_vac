package com.example.stack_over_pig2.comun.c3d.emisor.riscv.emisores;

import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.RetornoFuncion;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.ContextoRiscV;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.analisis.Invocacion;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.memoria.MarcoRiscV;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.operandos.AccesoOperandos;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.EscritorAsm;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;

import java.util.List;
import java.util.Map;

import static com.example.stack_over_pig2.comun.c3d.emisor.riscv.memoria.MarcoRiscV.AUX;

// Paso de argumentos, llamada directa o por tabla, y retorno.
public class EmisorLlamadas {

    private final ContextoRiscV ctx;
    private final EscritorAsm asm;
    private final AccesoOperandos acceso;
    private final FuncionC3D funcion;
    private final Map<String, FuncionC3D> funciones;
    private int palabra;

    public EmisorLlamadas(ContextoRiscV ctx, AccesoOperandos acceso, FuncionC3D funcion,
                          Map<String, FuncionC3D> funciones) {
        this.ctx = ctx;
        this.asm = ctx.asm();
        this.acceso = acceso;
        this.funcion = funcion;
        this.funciones = funciones;
    }

    public void emitirLlamada(Invocacion inv) {
        FuncionC3D destino = funciones.get(inv.funcion());
        List<Operando> args = inv.argumentos();
        if (destino == null || destino.parametros().size() != args.size()) {
            throw new IllegalStateException("RISC-V: llamada invalida a " + inv.funcion());
        }

        palabra = 0;
        for (int i = 0; i < args.size(); i++) {
            // Manda el tipo del parametro: un entero se promueve si la funcion espera decimal.
            if (esDecimal(destino.parametros().get(i).tipo())) {
                partir(args.get(i));
                enviarMitad(0);
                enviarMitad(4);
            } else {
                String registro = registroDeSalida();
                acceso.cargar(registro, args.get(i));
                enviar(registro);
            }
        }
        saltar(inv);

        if (inv.destino() == null) return;
        if (esDecimal(destino.tipoRetorno())) {
            acceso.guardarPalabra("a0", AUX, 0);
            acceso.guardarPalabra("a1", AUX, 4);
            acceso.asignar(inv.destino(), AUX);
        } else {
            acceso.guardar("a0", inv.destino());
        }
    }

    // Virtual: la direccion sale de la tabla del objeto, que esta en a0.
    private void saltar(Invocacion inv) {
        int posicion = inv.virtual() ? ctx.disposicion().tablas().posicion(inv.funcion()) : -1;
        if (posicion < 0) {
            asm.instruccion("jal ra, " + Etiquetas.funcion(inv.funcion()));
            return;
        }
        ctx.exigir("bnez a0", "rt_err_nulo");
        asm.instruccion("lw t5, 0(a0)");
        asm.instruccion("lw t5, " + posicion * 4 + "(t5)");
        asm.instruccion("jalr ra, t5, 0");
    }

    // El valor vuelve en a0 (y a1 si es decimal) y se salta al epilogo.
    public void emitirRetorno(RetornoFuncion r) {
        if (r.valor() != null) {
            if (esDecimal(funcion.tipoRetorno())) {
                partir(r.valor());
                acceso.cargarPalabra("a0", AUX, 0);
                acceso.cargarPalabra("a1", AUX, 4);
            } else {
                acceso.cargar("a0", r.valor());
            }
        }
        asm.instruccion("j " + Etiquetas.fin(funcion.nombre()));
    }

    private boolean esDecimal(String tipo) { return TiposCanonicos.DECIMAL.equals(tipo); }

    // Deja el valor como decimal en AUX para leerlo por mitades.
    private void partir(Operando op) {
        acceso.cargarDecimal("ft0", op);
        acceso.guardarDecimal("ft0", AUX);
    }

    private void enviarMitad(int mitad) {
        String registro = registroDeSalida();
        acceso.cargarPalabra(registro, AUX, mitad);
        enviar(registro);
    }

    private String registroDeSalida() {
        return palabra < MarcoRiscV.PALABRAS_EN_REGISTRO ? "a" + palabra : "t0";
    }

    // Las palabras 9+ se dejan en la pila.
    private void enviar(String registro) {
        if (palabra >= MarcoRiscV.PALABRAS_EN_REGISTRO) {
            asm.instruccion("sw " + registro + ", " + (palabra - MarcoRiscV.PALABRAS_EN_REGISTRO) * 4 + "(sp)");
        }
        palabra++;
    }
}