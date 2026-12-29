package com.example.stack_over_pig2.comun.c3d.emisor.riscv.emisores;

import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.Llamada;
import com.example.stack_over_pig2.comun.c3d.cuartetas.llamadas.RetornoFuncion;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.ContextoRiscV;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.memoria.MarcoRiscV;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.operandos.AccesoOperandos;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.EscritorAsm;
import com.example.stack_over_pig2.comun.c3d.operandos.Operando;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;
import com.example.stack_over_pig2.comun.c3d.tipos.TiposCanonicos;

import java.util.List;
import java.util.Map;

import static com.example.stack_over_pig2.comun.c3d.emisor.riscv.memoria.MarcoRiscV.AUX;

// Paso de argumentos, jal y retorno. Un decimal viaja partido en dos palabras.
public class EmisorLlamadas {

    private final EscritorAsm asm;
    private final AccesoOperandos acceso;
    private final FuncionC3D funcion;
    private final Map<String, FuncionC3D> funciones;
    private int palabra;

    public EmisorLlamadas(ContextoRiscV ctx, AccesoOperandos acceso, FuncionC3D funcion,
                          Map<String, FuncionC3D> funciones) {
        this.asm = ctx.asm();
        this.acceso = acceso;
        this.funcion = funcion;
        this.funciones = funciones;
    }

    public void emitirLlamada(Llamada l) {
        FuncionC3D destino = funciones.get(l.funcion());
        List<Operando> args = l.argumentos();
        if (destino == null || destino.parametros().size() != args.size()) {
            throw new IllegalStateException("RISC-V: llamada invalida: " + l.texto());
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
        asm.instruccion("jal ra, " + Etiquetas.funcion(l.funcion()));

        if (l.destino() == null) return;
        if (esDecimal(destino.tipoRetorno())) {
            acceso.guardarPalabra("a0", AUX, 0);
            acceso.guardarPalabra("a1", AUX, 4);
            acceso.asignar(l.destino(), AUX);
        } else {
            acceso.guardar("a0", l.destino());
        }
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