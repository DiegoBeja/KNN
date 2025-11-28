package uabc.inc.knn;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Lector {

    public static Objeto[] leerDatosEntrenamiento(String nombreArchivo) {
        return leerDatos(nombreArchivo);
    }

    public static Objeto[] leerDatosPrueba(String nombreArchivo) {
        return leerDatos(nombreArchivo);
    }

    private static Objeto[] leerDatos(String nombreArchivo) {
        List<Objeto> objetos = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(nombreArchivo))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] atributos = line.split(",");
                objetos.add(new Objeto(atributos));
            }
        } catch (IOException e) {
            System.out.println("Error al leer el archivo " + nombreArchivo + ": " + e.getMessage());
        }

        return objetos.toArray(new Objeto[0]);
    }

    public static void mostrarDatos(Objeto[] datos, String tipo) {
        System.out.println("Datos de " + tipo + ":");
        for (Objeto obj : datos) {
            obj.mostrarAtributos();
        }
    }
}
