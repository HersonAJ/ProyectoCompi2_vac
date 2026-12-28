package com.example.stack_over_pig2.comun.c3d.emisor.c.emisores;

import com.example.stack_over_pig2.comun.c3d.cuartetas.Cuarteta;
import com.example.stack_over_pig2.comun.c3d.emisor.c.ContextoEmision;
import com.example.stack_over_pig2.comun.c3d.emisor.c.DespachadorCuartetas;
import com.example.stack_over_pig2.comun.c3d.emisor.c.analisis.RecolectorDeclaraciones;
import com.example.stack_over_pig2.comun.c3d.programa.FuncionC3D;
import com.example.stack_over_pig2.comun.c3d.programa.ProgramaC3D;

import java.util.Map;

import static com.example.stack_over_pig2.comun.c3d.emisor.c.Nombres.*;

// Estructura del archivo C: cabecera, declaraciones, main y funciones como etiquetas.
public class EmisorPrograma {

    private final ContextoEmision ctx;
    private final RecolectorDeclaraciones declaraciones;
    private final DespachadorCuartetas despachador;
    private final EmisorTexto texto;
    private final EmisorLlamadas llamadas;

    public EmisorPrograma(ContextoEmision ctx, RecolectorDeclaraciones declaraciones,
                          DespachadorCuartetas despachador, EmisorTexto texto, EmisorLlamadas llamadas) {
        this.ctx = ctx;
        this.declaraciones = declaraciones;
        this.despachador = despachador;
        this.texto = texto;
        this.llamadas = llamadas;
    }

    // Archivo C completo. Ej: #include; float stack[100000]; float heap[100000]; float P,H; decl temporales/extras/d_vars/literales; int main(){P=0;H=0;literales;main;goto FIN; funciones como etiquetas; FIN:return 0;}
    public void emitir(ProgramaC3D programa, Map<String, FuncionC3D> funciones) {
        StringBuilder out = ctx.salida();
        emitirCabecera();

        // Un solo main: inicializa P y H, reserva literales y ejecuta el main de Pig.
        out.append("int main() {\n");
        out.append("    ").append(P).append(" = 0;\n");
        out.append("    ").append(H).append(" = 0;\n");

        texto.emitirReservaLiteralesTexto();

        FuncionC3D main = funciones.get("main");
        if (main != null) emitirCuerpo(main);

        out.append("    goto FIN;\n\n");

        for (FuncionC3D f : programa.funciones()) {
            if ("main".equals(f.nombre())) continue;
            emitirFuncionComoEtiqueta(f);
        }

        out.append("  FIN:\n");
        out.append("    return 0;\n");
        out.append("}\n");
    }

    private void emitirCabecera() {
        StringBuilder out = ctx.salida();
        out.append("#include <stdio.h>\n\n");
        out.append("float ").append(STACK).append("[100000];\n");
        out.append("float ").append(HEAP).append("[100000];\n");
        out.append("float ").append(P).append(";\n");
        out.append("float ").append(H).append(";\n");
        out.append("char t_lee;\n");       // caracter recien leido
        out.append("float t_lee_num;\n");  // numero recien leido

        if (!declaraciones.temporales().isEmpty()) {
            out.append("float ").append(String.join(", ", declaraciones.temporales())).append(";\n");
        }
        out.append("float ").append(String.join(", ", declaraciones.extras())).append(";\n");
        if (!declaraciones.dVariables().isEmpty()) {
            out.append("float ").append(String.join(", ", declaraciones.dVariables())).append(";\n");
        }
        if (!ctx.literalesTexto().isEmpty()) {
            out.append("float ").append(String.join(", ", ctx.literalesTexto().values())).append(";\n");
        }
        out.append("\n");
    }

    private void emitirCuerpo(FuncionC3D f) {
        for (Cuarteta c : f.cuartetas()) despachador.emitir(c, f);
    }

    // Etiqueta de inicio, cuerpo, etiqueta de fin y regreso al llamador.
    private void emitirFuncionComoEtiqueta(FuncionC3D f) {
        StringBuilder out = ctx.salida();
        out.append("  ").append(f.nombre()).append(":\n");
        emitirCuerpo(f);
        out.append("  ").append(f.nombre()).append("_fin").append(":\n");
        llamadas.emitirDispatchRetorno(f);
        out.append("\n");
    }
}