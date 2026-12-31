package com.example.stack_over_pig2.comun.c3d.emisor;

import com.example.stack_over_pig2.comun.c3d.emisor.c.ContextoEmision;
import com.example.stack_over_pig2.comun.c3d.emisor.c.DespachadorCuartetas;
import com.example.stack_over_pig2.comun.c3d.emisor.c.analisis.AnalizadorOperandos;
import com.example.stack_over_pig2.comun.c3d.emisor.c.analisis.RecolectorDeclaraciones;
import com.example.stack_over_pig2.comun.c3d.emisor.c.analisis.RegistroRetornos;
import com.example.stack_over_pig2.comun.c3d.emisor.c.emisores.*;
import com.example.stack_over_pig2.comun.c3d.emisor.c.memoria.DisposicionObjetos;
import com.example.stack_over_pig2.comun.c3d.emisor.c.memoria.MarcoPila;
import com.example.stack_over_pig2.comun.c3d.emisor.c.memoria.TraductorOperandos;
import com.example.stack_over_pig2.comun.c3d.programa.ClaseC3D;
import com.example.stack_over_pig2.comun.c3d.programa.EstructuraC3D;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;
import com.example.stack_over_pig2.comun.c3d.programa.ProgramaC3D;

import java.util.LinkedHashMap;
import java.util.Map;

// Coordina la traduccion del ProgramaC3D a C. Usar una instancia por traduccion.
public class EmisorC2 {

    private final Map<String, FuncionC3D> funciones = new LinkedHashMap<>();
    private final Map<String, EstructuraC3D> estructuras = new LinkedHashMap<>();
    private final Map<String, ClaseC3D> clases = new LinkedHashMap<>();

    private final AnalizadorOperandos analizador = new AnalizadorOperandos();
    private final RecolectorDeclaraciones declaraciones = new RecolectorDeclaraciones(analizador);
    private final RegistroRetornos retornos = new RegistroRetornos(clases);

    private final MarcoPila marco = new MarcoPila(analizador);
    private final DisposicionObjetos disposicion = new DisposicionObjetos(estructuras, clases);
    private final ContextoEmision ctx = new ContextoEmision(marco);
    private final TraductorOperandos traductor = new TraductorOperandos(ctx);

    private final EmisorTexto texto = new EmisorTexto(ctx, traductor, analizador);
    private final EmisorLlamadas llamadas = new EmisorLlamadas(ctx, traductor, retornos, funciones, clases);
    private final DespachadorCuartetas despachador = new DespachadorCuartetas(
            new EmisorOperaciones(traductor, new EmisorConversionCadena(ctx, traductor)),
            texto,
            new EmisorControlFlujo(ctx, traductor),
            new EmisorArreglos(ctx, traductor),
            new EmisorObjetos(ctx, traductor, disposicion, clases),
            llamadas,
            new EmisorEntradaSalida(ctx, traductor));
    private final EmisorPrograma emisorPrograma =
            new EmisorPrograma(ctx, declaraciones, despachador, texto, llamadas);


    // ProgramaC3D → archivo C completo  main con P=0,H=0; reserva literales; goto FIN; funciones como etiquetas.
    public String emitir(ProgramaC3D programa) {
        for (FuncionC3D f : programa.funciones()) funciones.put(f.nombre(), f);
        for (EstructuraC3D e : programa.estructuras()) estructuras.put(e.nombre(), e);
        for (ClaseC3D c : programa.clases()) clases.put(c.nombre(), c);

        // Pasadas previas: ids de retorno, offsets, declaraciones y literales.
        retornos.registrar(programa);
        for (FuncionC3D f : programa.funciones()) marco.calcularOffsetsLocales(f);
        declaraciones.recolectar(programa);
        texto.reservarLiteralesTexto(programa);

        // Escritura del archivo C.
        emisorPrograma.emitir(programa, funciones);
        return ctx.salida().toString();
    }
}