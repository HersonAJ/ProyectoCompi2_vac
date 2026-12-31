package com.example.stack_over_pig2.comun.c3d.emisor.riscv.emisores;

import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.CargaCampo;
import com.example.stack_over_pig2.comun.c3d.cuartetas.memoria.GuardaCampo;
import com.example.stack_over_pig2.comun.c3d.cuartetas.objetos.NuevoObjeto;
import com.example.stack_over_pig2.comun.c3d.cuartetas.objetos.ReservaEstructura;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.ContextoRiscV;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.memoria.DisposicionRiscV;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.memoria.Tamanos;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.operandos.AccesoMemoria;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.operandos.AccesoOperandos;
import com.example.stack_over_pig2.comun.c3d.emisor.riscv.salida.EscritorAsm;

// Reserva de estructuras y acceso a sus campos.
public class EmisorEstructuras {

    private final ContextoRiscV ctx;
    private final EscritorAsm asm;
    private final AccesoOperandos acceso;
    private final AccesoMemoria memoria;

    public EmisorEstructuras(ContextoRiscV ctx, AccesoOperandos acceso, AccesoMemoria memoria) {
        this.ctx = ctx;
        this.asm = ctx.asm();
        this.acceso = acceso;
        this.memoria = memoria;
    }

    public void emitirReserva(ReservaEstructura r) {
        DisposicionRiscV disposicion = ctx.disposicion();
        asm.instruccion("li a0, " + disposicion.tamano(r.estructura()));
        ctx.llamarRutina("rt_reservar");
        acceso.guardar("a0", r.destino());

        // Cada campo arreglo recibe su propio bloque: largo y elementos.
        for (DisposicionRiscV.Campo c : disposicion.arreglosFijos(r.estructura())) {
            int bytes = Tamanos.de(c.tipo().substring(0, c.tipo().length() - 2));
            asm.instruccion("li a0, " + (8 + c.elementos() * bytes));
            ctx.llamarRutina("rt_reservar");
            asm.instruccion("li t0, " + c.elementos());
            asm.instruccion("sw t0, 0(a0)");
            acceso.cargar("t3", r.destino());
            asm.instruccion("sw a0, " + c.offset() + "(t3)");
        }
    }

    public void emitirCarga(CargaCampo c) {
        DisposicionRiscV.Campo campo = ctx.disposicion().campo(c.objeto().tipo(), c.campo());
        acceso.cargar("t3", c.objeto());
        ctx.exigir("bnez t3", "rt_err_nulo");
        memoria.leer(campo.tipo(), "t3", campo.offset(), c.destino());
    }

    public void emitirGuarda(GuardaCampo g) {
        DisposicionRiscV.Campo campo = ctx.disposicion().campo(g.objeto().tipo(), g.campo());
        acceso.cargar("t3", g.objeto());
        ctx.exigir("bnez t3", "rt_err_nulo");
        memoria.escribir(campo.tipo(), "t3", campo.offset(), g.valor());
    }

    // El bloque nace en ceros; solo falta anotar la tabla de su clase.
    public void emitirNuevoObjeto(NuevoObjeto n) {
        asm.instruccion("li a0, " + ctx.disposicion().tamano(n.clase()));
        ctx.llamarRutina("rt_reservar");
        asm.instruccion("la t0, vt_" + n.clase());
        asm.instruccion("sw t0, 0(a0)");
        acceso.guardar("a0", n.destino());
    }
}