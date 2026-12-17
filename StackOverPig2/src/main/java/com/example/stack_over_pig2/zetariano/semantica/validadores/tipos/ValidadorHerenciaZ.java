package com.example.stack_over_pig2.zetariano.semantica.validadores.tipos;

import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.comun.NodoExprComun;
import com.example.stack_over_pig2.zetariano.ast.nodos.*;
import com.example.stack_over_pig2.zetariano.ast.nodos.sentencias.LlamadaSuperConstructorZ;
import com.example.stack_over_pig2.zetariano.semantica.tabla_simbolos.Firma;
import com.example.stack_over_pig2.zetariano.semantica.tabla_simbolos.TablaSimbolosZ;

import java.util.List;
import java.util.Optional;

/**
 * Categoria: TIPOS (herencia).
 *   - Herencia propia, circular o superclase inexistente
 *   - @Override sin metodo que sobrescribir / sobrescribir sin @Override
 *   - Retorno distinto o visibilidad menor al sobrescribir
 *   - Constructores: super() implicito y explicito, ubicacion y visibilidad
 */
public class ValidadorHerenciaZ {

    /** El enunciado dice que @Override es obligatoria para el polimorfismo. */
    static final boolean OVERRIDE_OBLIGATORIO = true;

    private final TablaSimbolosZ tabla;
    private final List<ErrorSemantico> errores;
    private final ValidadorTiposZ tipos;

    public ValidadorHerenciaZ(TablaSimbolosZ tabla, List<ErrorSemantico> errores, ValidadorTiposZ tipos) {
        this.tabla = tabla;
        this.errores = errores;
        this.tipos = tipos;
    }

    public void validar(NodoClaseZ clase) {
        if (!validarSuperclase(clase)) return;
        for (NodoMetodo m : clase.metodos()) validarMetodo(clase, m);
    }

    private boolean validarSuperclase(NodoClaseZ clase) {
        String padre = clase.superClase();
        if (padre == null) return true;

        if (padre.equals(clase.nombre())) {
            errores.add(new ErrorSemantico(clase.linea(), clase.columna(), "Herencia invalida",
                    "La clase '" + clase.nombre() + "' no puede heredar de si misma"));
            return false;
        }
        if (tabla.tieneHerenciaCircular(clase.nombre())) {
            errores.add(new ErrorSemantico(clase.linea(), clase.columna(), "Herencia circular",
                    "La herencia de '" + clase.nombre() + "' es circular: una de sus superclases hereda de ella"));
            return false;
        }
        if (!tabla.esClaseConocida(padre)) {
            errores.add(new ErrorSemantico(clase.linea(), clase.columna(), "Superclase no declarada",
                    "'" + padre + "' no corresponde a ninguna clase conocida"));
            return false;
        }
        return true;
    }

    private void validarMetodo(NodoClaseZ clase, NodoMetodo m) {
        List<String> tiposParams = m.parametros().stream().map(NodoParametroZ::tipo).toList();
        Optional<Firma> sobrescrito = tabla.buscarMetodoSobrescrito(clase.nombre(), m.nombre(), tiposParams);

        if (sobrescrito.isEmpty()) {
            if (m.esOverride() && jerarquiaCompleta(clase)) {
                errores.add(new ErrorSemantico(m.linea(), m.columna(), "@Override invalido",
                        "El metodo '" + m.nombre() + "' lleva @Override pero ninguna superclase de '"
                                + clase.nombre() + "' declara un metodo con ese nombre y esos parametros"));
            }
            return;
        }

        Firma padre = sobrescrito.get();

        if (!m.esOverride() && OVERRIDE_OBLIGATORIO) {
            errores.add(new ErrorSemantico(m.linea(), m.columna(), "Falta @Override",
                    "El metodo '" + m.nombre() + "' sobrescribe al de la clase '" + padre.claseDeclarante()
                            + "' y debe llevar @Override"));
        }
        if (!retornoCompatible(m.tipoRetorno(), padre.tipoRetorno())) {
            errores.add(new ErrorSemantico(m.linea(), m.columna(), "Sobrescritura invalida",
                    "El metodo '" + m.nombre() + "' retorna '" + nombreTipo(m.tipoRetorno())
                            + "' pero el de '" + padre.claseDeclarante() + "' retorna '"
                            + nombreTipo(padre.tipoRetorno()) + "' y debe ser el mismo tipo o un subtipo"));
        }
        if (rango(m.visibilidad()) < rango(padre.visibilidad())) {
            errores.add(new ErrorSemantico(m.linea(), m.columna(), "Sobrescritura invalida",
                    "El metodo '" + m.nombre() + "' es " + descripcion(m.visibilidad())
                            + " y no puede reducir la visibilidad del de '" + padre.claseDeclarante()
                            + "', que es " + descripcion(padre.visibilidad())));
        }
    }

    private boolean jerarquiaCompleta(NodoClaseZ clase) {
        return tabla.cadenaDe(clase.nombre()).stream().allMatch(tabla::esClaseConocida);
    }

    public void validarConstructores(NodoClaseZ clase) {
        String padre = clase.superClase();
        if (padre == null || !tabla.esClaseConocida(padre)) return;

        boolean padreTieneConstructorSinParams = tabla.getConstructoresDe(padre).stream()
                .anyMatch(f -> f.parametros().isEmpty() && esVisibleDesdeLaSubclase(f.visibilidad(), padre));

        if (clase.constructores().isEmpty()) {
            if (!padreTieneConstructorSinParams) {
                errores.add(new ErrorSemantico(clase.linea(), clase.columna(), "Falta constructor",
                        "La clase '" + clase.nombre() + "' no declara constructores y '" + padre
                                + "' no tiene un constructor sin parametros visible"));
            }
            return;
        }

        for (NodoConstructor c : clase.constructores()) {
            LlamadaSuperConstructorZ llamada = null;
            for (var s : c.cuerpo()) {
                if (s instanceof LlamadaSuperConstructorZ lsc) { llamada = lsc; break; }
            }

            if (llamada == null) {
                if (!padreTieneConstructorSinParams) {
                    errores.add(new ErrorSemantico(c.linea(), c.columna(), "Falta llamada a super",
                            "El constructor de '" + clase.nombre() + "' debe llamar a un constructor de '" + padre
                                    + "' porque '" + padre + "' no tiene un constructor sin parametros visible"));
                }
                continue;
            }

            if (c.cuerpo().get(0) != llamada) {
                errores.add(new ErrorSemantico(llamada.linea(), llamada.columna(), "super mal ubicado",
                        "super(...) debe ser la primera instruccion del constructor"));
            }

            // Scope temporal para resolver los tipos de los argumentos (no aparece en la tabla de la UI)
            tabla.entrarScope("validar-super");
            List<String> tiposArgs;
            try {
                for (NodoParametroZ p : c.parametros()) tabla.declararVariableSinRegistro(p.nombre(), p.tipo());
                tiposArgs = llamada.argumentos().stream().map(this::tipoComoString).toList();
            } finally {
                tabla.salirScope();
            }

            List<Firma> candidatos = tabla.getConstructoresDe(padre).stream()
                    .filter(f -> f.tiposParametros().equals(tiposArgs)).toList();
            if (candidatos.isEmpty()) {
                errores.add(new ErrorSemantico(llamada.linea(), llamada.columna(), "Constructor del padre no encontrado",
                        "'" + padre + "' no tiene un constructor que acepte esos argumentos"));
                continue;
            }
            if (candidatos.stream().noneMatch(f -> esVisibleDesdeLaSubclase(f.visibilidad(), padre))) {
                errores.add(new ErrorSemantico(llamada.linea(), llamada.columna(), "Constructor del padre no visible",
                        "El constructor de '" + padre + "' no es visible desde '" + clase.nombre() + "'"));
            }
        }
    }

    /** Un constructor del padre es visible desde la subclase: public, protected, o sin modificador en el mismo paquete. */
    private boolean esVisibleDesdeLaSubclase(Visibilidad v, String padre) {
        return switch (v) {
            case PUBLICO, PROTEGIDO -> true;
            case PAQUETE -> tabla.paqueteDe(padre).equals(tabla.getPaquete());
            case PRIVADO -> false;
        };
    }

    private boolean retornoCompatible(String tipoHijo, String tipoPadre) {
        if (tipoHijo == null && tipoPadre == null) return true;
        if (tipoHijo == null || tipoPadre == null) return false;
        if (tipoHijo.equals(tipoPadre)) return true;
        if (!tabla.esClaseConocida(tipoHijo) || !tabla.esClaseConocida(tipoPadre)) return false;
        return tabla.esSubtipo(tipoHijo, tipoPadre);
    }

    private String tipoComoString(NodoExprComun expr) {
        var t = tipos.tipoDeExpresion(expr);
        return t == null ? "?" : t.base();
    }

    private String nombreTipo(String tipo) { return tipo == null ? "void" : tipo; }

    private int rango(Visibilidad v) {
        return switch (v) {
            case PUBLICO -> 3;
            case PROTEGIDO -> 2;
            case PAQUETE -> 1;
            case PRIVADO -> 0;
        };
    }

    private String descripcion(Visibilidad v) {
        return switch (v) {
            case PUBLICO -> "public";
            case PROTEGIDO -> "protected";
            case PAQUETE -> "sin modificador (solo su paquete)";
            case PRIVADO -> "private";
        };
    }
}