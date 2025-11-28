package uabc.inc.knn;

import java.io.File;
import java.io.PrintWriter;
import java.util.*;

public class KNN {

    private static boolean huboEmpate = false;

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.print("Ingrese el nombre del archivo de datos de entrenamiento: ");
        String archivoEntrenamiento = scanner.nextLine();

        System.out.print("Ingrese el nombre del archivo de datos de prueba: ");
        String archivoPrueba = scanner.nextLine();

        System.out.print("Ingrese el valor de k: ");
        int k = scanner.nextInt();

        Objeto[] datosEntrenamiento = Lector.leerDatosEntrenamiento(archivoEntrenamiento);
        Objeto[] datosPrueba = Lector.leerDatosPrueba(archivoPrueba);

        List<String[]> resultados = new ArrayList<>();

        boolean continuar = true;
        boolean procesarTodos = false;

        for (int i = 0; i < datosPrueba.length && continuar; i++) {
            Objeto datoPrueba = datosPrueba[i];
            String claseReal = datoPrueba.getAtributos()[datoPrueba.getAtributos().length - 1];

            Map.Entry<String, Map<String, Integer>> resultado = clasificarDato(datoPrueba, datosEntrenamiento, k);
            String clasePredicha = resultado.getKey();
            Map<String, Integer> votos = resultado.getValue();

            System.out.println("\nDato de prueba " + (i + 1) + ":");

            if (procesarTodos) {
                mostrarEvidenciaContinua(datoPrueba, datosEntrenamiento, k);
                System.out.println("\nPrediccion = " + clasePredicha + ", Realidad = " + claseReal);
                System.out.println("Votos: " + votos);

                if (huboEmpate) {
                    System.out.println("\nHubo un empate entre clases.");
                }


            } else {
                mostrarEvidencia(datoPrueba, datosEntrenamiento, k);
                System.out.println("\nPrediccion = " + clasePredicha + ", Realidad = " + claseReal);
                System.out.println("Votos: " + votos);
                if (huboEmpate) {
                    System.out.println("\nHubo un empate entre clases.");
                }

            }

            resultados.add(new String[] { claseReal, clasePredicha });

            if (!procesarTodos && i < datosPrueba.length - 1) {
                System.out.println("\nQue deseas hacer ahora?");
                System.out.println("1. Continuar con el siguiente dato de prueba.");
                System.out.println("2. Procesar automaticamente todos los datos restantes.");
                System.out.println("3. Salir del programa.");
                System.out.print("Seleccione una opcion: ");
                int opcion = scanner.nextInt();

                switch (opcion) {
                    case 1:
                        break;
                    case 2:
                        procesarTodos = true;
                        break;
                    case 3:
                        continuar = false;
                        break;
                    default:
                        System.out.println("Opcion invalida. Continuando con el siguiente dato.");
                        break;
                }
            }
        }

        try (PrintWriter writer = new PrintWriter(new File("resultados.csv"))) {
            for (int i = 0; i < resultados.size(); i++) {
                String[] fila = resultados.get(i);
                writer.println(i + "," + fila[0] + "," + fila[1]);
            }
        } catch (Exception e) {
            System.out.println("Error al crear el archivo de resultados: " + e.getMessage());
        }

        System.out.println("\nEl programa se ha completado. Gracias por probarlo, vuelve pronto :)");

        scanner.close();

        System.out.println("\nEl programa se ha completado gracias por probarlo, vuelve pronto :)");

        scanner.close();
    }

    private static double calcularDistanciaEuclidiana(Objeto a, Objeto b) {
        double suma = 0;
        String[] atributosA = a.getAtributos();
        String[] atributosB = b.getAtributos();

        //No se toma la clase, solo los atributos
        for (int i = 0; i < atributosA.length - 1; i++) {
            double valorA = Double.parseDouble(atributosA[i]);
            double valorB = Double.parseDouble(atributosB[i]);
            //Se tiene que acumular la sumatoria
            //El valorA y valorB se pueden intercambiar
            //La formula tenia al cubo pero es al cuadrado
            suma += Math.pow(valorA - valorB, 2);
        }
        //La raiz va despues de la sumatoria
        return Math.sqrt(suma);
    }

    private static void mostrarEvidencia(Objeto datoPrueba, Objeto[] datosEntrenamiento, int k) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("| Atributo1   | Atributo2   | Atributo3 | Atributo4 | Atributo5 | Clase |");
        System.out.println("------------------------------------------------------------------");

        String[] atributosPrueba = datoPrueba.getAtributos();
        System.out.printf("| %-7s | %-7s | %-12s |\n",
                atributosPrueba[0], 
                atributosPrueba[1],
                atributosPrueba[atributosPrueba.length - 1]
        );

        List<Distancia> distancias = new ArrayList<>();
        for (Objeto datoEntrenamiento : datosEntrenamiento) {
            double distancia = calcularDistanciaEuclidiana(datoPrueba, datoEntrenamiento);

            String[] atributosEntrenamiento = datoEntrenamiento.getAtributos();

            distancias.add(new Distancia(distancia, atributosEntrenamiento[atributosEntrenamiento.length - 1], atributosEntrenamiento));
        }

        distancias.sort(Comparator.comparingDouble(Distancia::getValor));

        String opcion = "";
        boolean opcionValida = false;

        while (!opcionValida) {
            System.out.print("\nDeseas ver solo los " + k + " vecinos mas cercanos? (si/no): ");
            opcion = scanner.nextLine().trim().toLowerCase();

            if (opcion.equals("si") || opcion.equals("no")) {
                opcionValida = true;
            } else {
                System.out.println("Opcion no valida. Por favor, ingresa 'si' o 'no'.");
            }
        }

        System.out.println("\nDatos de entrenamiento mas cercanos:");
        System.out.println("| Atri1   | Atri2   | Atri3 | Atri4 | Atri5 | Clase | Distancia  |");
        System.out.println("-------------------------------------------------------------------------------");

        if (opcion.equals("si")) {
            for (int i = 0; i < k; i++) {
                Distancia vecino = distancias.get(i);
                String[] atributosEntrenamiento = vecino.getAtributos();

                System.out.printf("| %-7s | %-7s | %-12s |\n",
                        atributosEntrenamiento[0], 
                        atributosEntrenamiento[1],
                        atributosEntrenamiento[atributosEntrenamiento.length - 1], 
                        vecino.getValor()); 
            }
        } else {
            for (Distancia vecino : distancias) {
                String[] atributosEntrenamiento = vecino.getAtributos();

                System.out.printf("| %-7s | %-7s | %-12s |\n",
                        atributosEntrenamiento[0], 
                        atributosEntrenamiento[1],
                        atributosEntrenamiento[atributosEntrenamiento.length - 1],
                        vecino.getValor());
            }
        }
    }

    // Este método clasificarDato() recibe un dato de prueba, un conjunto de datos de entrenamiento y un valor k,
    // y devuelve una entrada (Map.Entry) que contiene la clase predicha (String) junto con un mapa del conteo
    // de votos por clase (Map<String, Integer>).
    private static Map.Entry<String, Map<String, Integer>> clasificarDato(Objeto datoPrueba, Objeto[] datosEntrenamiento, int k) {
        List<Distancia> distancias = new ArrayList<>();

        for (Objeto datoEntrenamiento : datosEntrenamiento) {
            double distancia = calcularDistanciaEuclidiana(datoPrueba, datoEntrenamiento);
            String clase = datoEntrenamiento.getAtributos()[datoEntrenamiento.getAtributos().length - 1];
            distancias.add(new Distancia(distancia, clase, datoEntrenamiento.getAtributos()));
        }

        distancias.sort(Comparator.comparingDouble(Distancia::getValor));

        Map<String, Integer> conteoClases = new HashMap<>();
        for (int i = 0; i < k; i++) {
            String clase = distancias.get(i).getClase();
            // conteoClases.put(clase, conteoClases.getOrDefault(clase, 0) + 1)
            // incrementa el número de votos de cada clase: si la clase ya existe en el mapa, suma 1 a su conteo;
            // si no existe, parte de 0 y la agrega con un voto.
            conteoClases.put(clase, conteoClases.getOrDefault(clase, 0) + 1);
        }

        int maxVotos = conteoClases.values().stream().max(Integer::compareTo).orElse(0);

        List<String> clasesEmpatadas = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : conteoClases.entrySet()) {
            if (entry.getValue() == maxVotos) {
                clasesEmpatadas.add(entry.getKey());
            }
        }

        huboEmpate = clasesEmpatadas.size() > 1;

        String clasePredicha;
        if (huboEmpate) {
            Random random = new Random();
            clasePredicha = clasesEmpatadas.get(random.nextInt(clasesEmpatadas.size()));
        } else {
            clasePredicha = clasesEmpatadas.get(0);
        }

        return Map.entry(clasePredicha, conteoClases);
    }

    private static void mostrarEvidenciaContinua(Objeto datoPrueba, Objeto[] datosEntrenamiento, int k) {
        System.out.println("| Atributo1   | Atributo2   | Clase |");
        System.out.println("------------------------------------------------------------------");

        String[] atributosPrueba = datoPrueba.getAtributos();
        System.out.printf("| %-7s | %-7s | %-12s |\n",
                atributosPrueba[0], 
                atributosPrueba[1],
                atributosPrueba[atributosPrueba.length - 1]
        );

        List<Distancia> distancias = new ArrayList<>();
        for (Objeto datoEntrenamiento : datosEntrenamiento) {
            double distancia = calcularDistanciaEuclidiana(datoPrueba, datoEntrenamiento);

            String[] atributosEntrenamiento = datoEntrenamiento.getAtributos();

            distancias.add(new Distancia(distancia, atributosEntrenamiento[atributosEntrenamiento.length - 1], atributosEntrenamiento));
        }

        distancias.sort(Comparator.comparingDouble(Distancia::getValor));

        System.out.println("\nDatos de entrenamiento mas cercanos:");
        System.out.println("| Atri1   | Atri2   | Atri3 | Atri4 | Atri5 | Clase | Distancia  |");
        System.out.println("-------------------------------------------------------------------------------");

        for (int i = 0; i < k; i++) {
            Distancia vecino = distancias.get(i);
            String[] atributosEntrenamiento = vecino.getAtributos();

            System.out.printf("| %-7s | %-7s | %-12s |\n",
                    atributosEntrenamiento[0], 
                    atributosEntrenamiento[1],
                    atributosEntrenamiento[atributosEntrenamiento.length - 1],
                    vecino.getValor());
        }
    }
}