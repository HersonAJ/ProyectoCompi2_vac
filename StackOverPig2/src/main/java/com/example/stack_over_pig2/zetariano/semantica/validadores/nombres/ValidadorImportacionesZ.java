package com.example.stack_over_pig2.zetariano.semantica.validadores.nombres;

import com.example.stack_over_pig2.Y.semantica.error.ErrorSemantico;
import com.example.stack_over_pig2.zetariano.ast.nodos.NodoClaseZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.NodoImportacionZ;
import com.example.stack_over_pig2.zetariano.ast.nodos.NodoProgramaZ;
import com.example.stack_over_pig2.zetariano.semantica.UbicacionArchivoZ;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Categoria: NOMBRES (paquetes e importaciones).
 *   - 'package' no coincide con la carpeta del archivo
 *   - El nombre de la clase no coincide con el del archivo
 *   - Clase importada que no existe / paquete importado que no existe
 *   - 'import' con extension (.z) o de un archivo .y (un .z solo importa clases .z)
 */
public class ValidadorImportacionesZ {

    private final List<ErrorSemantico> errores;

    public ValidadorImportacionesZ(List<ErrorSemantico> errores) {
        this.errores = errores;
    }

    public void validarPaquete(NodoProgramaZ programa, UbicacionArchivoZ ub) {
        if (programa.paquete() == null) return;   // sin 'package': paquete por defecto
        String esperado = ub.paquetePorCarpeta();
        if (esperado == null) return;             // archivo fuera de la raiz: no se puede comparar
        if (!programa.paquete().equals(esperado)) {
            errores.add(new ErrorSemantico(programa.linea(), programa.columna(), "Paquete invalido",
                    "El paquete '" + programa.paquete() + "' no coincide con la ruta de carpetas del archivo ('"
                            + (esperado.isEmpty() ? "raiz del proyecto" : esperado) + "')"));
        }
    }

    public void validarNombreClase(NodoClaseZ clase, UbicacionArchivoZ ub) {
        String archivo = ub.nombreArchivoSinExtension();
        if (!clase.nombre().equals(archivo)) {
            errores.add(new ErrorSemantico(clase.linea(), clase.columna(), "Nombre de clase invalido",
                    "La clase '" + clase.nombre() + "' debe llamarse igual que el archivo ('" + archivo + ".z')"));
        }
    }

    public void validarImportaciones(List<NodoImportacionZ> importaciones, UbicacionArchivoZ ub) {
        Path raiz = ub.carpetaRaiz().toAbsolutePath().normalize();
        for (NodoImportacionZ imp : importaciones) {
            String ruta = imp.nombre().replace('.', '/');
            if (imp.comodin()) {
                if (!Files.isDirectory(raiz.resolve(ruta))) {
                    errores.add(new ErrorSemantico(imp.linea(), imp.columna(), "Paquete importado no existe",
                            "No existe el paquete '" + imp.nombre() + "' en el proyecto"));
                }
                continue;
            }
            String ultimo = imp.nombre().substring(imp.nombre().lastIndexOf('.') + 1);
            if (ultimo.equals("z") && imp.nombre().contains(".")) {
                errores.add(new ErrorSemantico(imp.linea(), imp.columna(), "Importacion invalida",
                        "En Zetariano el 'import' no lleva la extension '.z': '" + imp.nombre() + "'"));
            } else if (ultimo.equals("y") && imp.nombre().contains(".")
                    && Files.exists(raiz.resolve(ruta.substring(0, ruta.length() - 2) + ".y"))) {
                errores.add(new ErrorSemantico(imp.linea(), imp.columna(), "Importacion invalida",
                        "Un archivo .z no puede importar archivos .y: '" + imp.nombre() + "'"));
            } else if (!Files.isRegularFile(raiz.resolve(ruta + ".z"))) {
                errores.add(new ErrorSemantico(imp.linea(), imp.columna(), "Clase importada no existe",
                        "No existe la clase '" + imp.nombre() + "' (se busco '" + ruta + ".z')"));
            }
        }
    }
}