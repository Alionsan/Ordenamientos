package com.clase.ordenamiento;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

/**
 * Leer games.csv y devolver un arreglo de Videojuego.
 * No sabe nada de algoritmos ni de interfaz gráfica.
 */
public class LectorCSV {
    // Regex para dividir CSV respetando comas dentro de comillas
    private static final String CSV_REGEX = ",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)";

    /**
     * Lee el archivo y devuelve todos los videojuegos válidos.
     * Las filas malformadas se omiten silenciosamente.
     */
    public static Videojuego[] leer(String ruta) {
        List<Videojuego> lista = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(ruta))) {
            br.readLine();

            String linea;
            while ((linea = br.readLine()) != null) {
                Videojuego vj = parsearLinea(linea);
                if (vj != null) lista.add(vj);
            }
        } catch (Exception e) {
            System.err.println("LectorCSV – error al leer '" + ruta + "': " + e.getMessage());
        }

        return lista.toArray(new Videojuego[0]);
    }

    private static Videojuego parsearLinea(String linea) {
        try {
            String[] v = linea.split(CSV_REGEX, -1);

            int id = Integer.parseInt(v[0].trim());
            String titulo = limpiar(v[1]);
            String fecha = limpiar(v[2]);
            double rating = v[4].isBlank() ? 0.0 : Double.parseDouble(v[4].trim());
            int listed = parsearConteo(limpiar(v[5]));
            int reviews = parsearConteo(limpiar(v[6]));
            String genero = v[7].replace("\"", "").replaceAll("[\\[\\]']", "").trim();

            return new Videojuego(id, titulo, fecha, rating, listed, reviews, genero);
        } catch (Exception e) {
            return null;
        }
    }

    /** Elimina comillas y espacios extremos. */
    private static String limpiar(String s) {
        return s.replace("\"", "").trim();
    }

    /**
     * Convierte conteos con sufijos K/M a entero.
     * Ejemplos: "3.9K" → 3900,  "1.2M" → 1200000,  "450" → 450.
     */
    private static int parsearConteo(String valor) {
        if (valor == null || valor.isBlank()) return 0;
        valor = valor.replace(",", "").trim();
        try {
            char ultimo = Character.toUpperCase(valor.charAt(valor.length() - 1));
            if (ultimo == 'K')
                return (int)(Double.parseDouble(valor.substring(0, valor.length() - 1)) * 1_000);
            if (ultimo == 'M')
                return (int)(Double.parseDouble(valor.substring(0, valor.length() - 1)) * 1_000_000);
            return Integer.parseInt(valor);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }
}