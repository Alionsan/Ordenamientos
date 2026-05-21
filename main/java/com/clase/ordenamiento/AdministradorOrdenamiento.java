package com.clase.ordenamiento;

import java.util.Arrays;
import java.util.Comparator;

/**
 * Responsabilidades:
 *   Proveer Comparators para cada Criterio.
 *   Ejecutar cada algoritmo de ordenamiento y medir su tiempo.
 *
 */
public class AdministradorOrdenamiento {

    public Comparator<Videojuego> comparadorPara(Criterio criterio) {
        switch (criterio) {
            case FECHA_LANZAMIENTO:
                return Comparator.comparing(Videojuego::getFechaReal);
            case RATING:
                return Comparator.comparingDouble(Videojuego::getRating);
            case TIMES_LISTED:
                return Comparator.comparingInt(Videojuego::getTimesListed);
            case NUMBER_OF_REVIEWS:
                return Comparator.comparingInt(Videojuego::getNumberOfReviews);
            case TITULO:
                return Comparator.comparing(v -> v.getTitulo().toLowerCase());
            default:
                return Comparator.comparing(Videojuego::getFechaReal);
        }
    }

    public long medirTiempo(Videojuego[] arreglo, String algoritmo, Criterio criterio) {
        Videojuego[] copia = Arrays.copyOf(arreglo, arreglo.length);
        Comparator<Videojuego> cmp = comparadorPara(criterio);

        long inicio = System.nanoTime();

        switch (algoritmo) {
            case "Selección Directa":
                seleccionDirecta(copia, cmp);
                break;
            case "Shell Sort":
                shellSort(copia, cmp);
                break;
            case "QuickSort":
                quickSort(copia, cmp, 0, copia.length - 1);
                break;
            case "MergeSort":
                mergeSort(copia, cmp, 0, copia.length - 1);
                break;
            case "Radix Sort":
                radixSort(copia, criterio);
                break;
            case "Arrays.sort()":
                Arrays.sort(copia, cmp);
                break;
            case "Arrays.parallelSort()":
                Arrays.parallelSort(copia, cmp);
                break;
        }

        return System.nanoTime() - inicio;
    }

    private void seleccionDirecta(Videojuego[] arr, Comparator<Videojuego> cmp) {
        int n = arr.length;
        for (int i = 0; i < n - 1; i++) {
            int minIdx = i;
            for (int j = i + 1; j < n; j++)
                if (cmp.compare(arr[j], arr[minIdx]) < 0) minIdx = j;
            swap(arr, i, minIdx);
        }
    }

    private void shellSort(Videojuego[] arr, Comparator<Videojuego> cmp) {
        int n = arr.length;
        for (int gap = n / 2; gap > 0; gap /= 2) {
            for (int i = gap; i < n; i++) {
                Videojuego temp = arr[i];
                int j = i;
                for (; j >= gap && cmp.compare(arr[j - gap], temp) > 0; j -= gap)
                    arr[j] = arr[j - gap];
                arr[j] = temp;
            }
        }
    }

    private void quickSort(Videojuego[] arr, Comparator<Videojuego> cmp, int low, int high) {
        if (low < high) {
            int pi = particion(arr, cmp, low, high);
            quickSort(arr, cmp, low, pi - 1);
            quickSort(arr, cmp, pi + 1, high);
        }
    }

    private int particion(Videojuego[] arr, Comparator<Videojuego> cmp, int low, int high) {
        Videojuego pivot = arr[high];
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (cmp.compare(arr[j], pivot) < 0) swap(arr, ++i, j);
        }
        swap(arr, i + 1, high);
        return i + 1;
    }

    private void mergeSort(Videojuego[] arr, Comparator<Videojuego> cmp, int l, int r) {
        if (l < r) {
            int m = l + (r - l) / 2;
            mergeSort(arr, cmp, l, m);
            mergeSort(arr, cmp, m + 1, r);
            merge(arr, cmp, l, m, r);
        }
    }

    private void merge(Videojuego[] arr, Comparator<Videojuego> cmp, int l, int m, int r) {
        Videojuego[] L = Arrays.copyOfRange(arr, l, m + 1);
        Videojuego[] R = Arrays.copyOfRange(arr, m + 1, r + 1);
        int i = 0, j = 0, k = l;
        while (i < L.length && j < R.length)
            arr[k++] = (cmp.compare(L[i], R[j]) <= 0) ? L[i++] : R[j++];
        while (i < L.length) arr[k++] = L[i++];
        while (j < R.length) arr[k++] = R[j++];
    }

    private void radixSort(Videojuego[] arr, Criterio criterio) {
        switch (criterio) {
            case FECHA_LANZAMIENTO:
                radixSortPorEntero(arr, criterio);
                break;
            case RATING:
                radixSortPorEntero(arr, criterio);
                break;
            case TIMES_LISTED:
                radixSortPorEntero(arr, criterio);
                break;
            case NUMBER_OF_REVIEWS:
                radixSortPorEntero(arr, criterio);
                break;
            case TITULO:
                shellSort(arr, comparadorPara(criterio));
                break;
        }
    }

    private int obtenerValor(Videojuego v, Criterio criterio) {
        if (criterio == Criterio.FECHA_LANZAMIENTO) {
            return v.getFechaReal().getYear();
        }
        if (criterio == Criterio.RATING) {
            int valorRating = (int)(v.getRating() * 100);
            return valorRating;
        }
        if (criterio == Criterio.TIMES_LISTED) {
            return v.getTimesListed();
        }
        if (criterio == Criterio.NUMBER_OF_REVIEWS) {
            return v.getNumberOfReviews();
        }
        return 0;
    }

    private void radixSortPorEntero(Videojuego[] arr, Criterio criterio) {
        int max = 0;
        for (int i = 0; i < arr.length; i++) {
            int val = obtenerValor(arr[i], criterio);
            if (val > max) {
                max = val;
            }
        }
        for (int exp = 1; max / exp > 0; exp *= 10)
            countingSort(arr, exp, criterio);
    }

    private void countingSort(Videojuego[] arr, int exp, Criterio criterio) {
        int n = arr.length;
        Videojuego[] output = new Videojuego[n];
        int[] count = new int[10];

        for (int i = 0; i < n; i++) {
            int val = obtenerValor(arr[i], criterio);
            count[(val / exp) % 10]++;
        }
        for (int i = 1; i < 10; i++) {
            count[i] += count[i - 1];
        }
        for (int i = n - 1; i >= 0; i--) {
            int val = obtenerValor(arr[i], criterio);
            int d = (val / exp) % 10;
            output[count[d] - 1] = arr[i];
            count[d]--;
        }
        for (int i = 0; i < n; i++) {
            arr[i] = output[i];
        }
    }

    private void swap(Videojuego[] arr, int i, int j) {
        Videojuego tmp = arr[i]; arr[i] = arr[j]; arr[j] = tmp;
    }
}