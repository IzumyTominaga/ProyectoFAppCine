package com.mycompany.cinemex;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Datos compartidos entre todas las ventanas: cartelera, asientos ocupados y ventas.
 * Los asientos se numeran del 1 al 16 (4 filas x 4 columnas, de izquierda a derecha).
 */
public class Datos {

    /** Cartelera de la sala VIP (mismo orden que los horarios). */
    public static final String[] PELICULAS = {
        "El Teléfono Negro 2",
        "Chainsaw Man La Película: Arco de Reze",
        "A pesar de ti"
    };
    public static final String[] HORARIOS = {"2:00 PM", "5:00 PM", "8:00 PM"};

    public static final int TOTAL_ASIENTOS = 16;
    public static final int MAX_POR_CLIENTE = 5;

    /** Precio de cada boleto (cámbialo aquí si necesitas otro). */
    public static final double PRECIO_BOLETO = 150.0;

    /** true = el nombre es obligatorio; false = es opcional como dice el PDF (se usa "Cliente general"). */
    public static final boolean NOMBRE_OBLIGATORIO = true;

    /** Contraseña para entrar a la ventana de administrador. */
    public static final String CLAVE_ADMIN = "admin123";

    /** Boleto vendido. */
    public static class Boleto {
        public final String cliente;
        public final int funcion;
        public final int asiento;
        public final double precio;

        public Boleto(String cliente, int funcion, int asiento, double precio) {
            this.cliente = cliente;
            this.funcion = funcion;
            this.asiento = asiento;
            this.precio = precio;
        }
    }

    // ocupados[funcion][asiento - 1]
    private static final boolean[][] ocupados = new boolean[PELICULAS.length][TOTAL_ASIENTOS];
    private static final List<Boleto> ventas = new ArrayList<>();

    private Datos() {
    }

    public static String nombreFuncion(int funcion) {
        return PELICULAS[funcion] + " - " + HORARIOS[funcion];
    }

    /** @param indiceAsiento posición 0 a 15 (el asiento número 1 es el índice 0) */
    public static boolean estaOcupado(int funcion, int indiceAsiento) {
        return ocupados[funcion][indiceAsiento];
    }

    /**
     * Registra la venta de los asientos indicados (números del 1 al 16).
     * @return false si alguno ya estaba ocupado (no se vende nada)
     */
    public static synchronized boolean vender(String cliente, int funcion, List<Integer> asientos) {
        for (int a : asientos) {
            if (ocupados[funcion][a - 1]) {
                return false;
            }
        }
        for (int a : asientos) {
            ocupados[funcion][a - 1] = true;
            ventas.add(new Boleto(cliente, funcion, a, PRECIO_BOLETO));
        }
        return true;
    }

    public static synchronized List<Boleto> getVentas() {
        return new ArrayList<>(ventas);
    }

    public static synchronized int boletosVendidos(int funcion) {
        int n = 0;
        for (Boleto b : ventas) {
            if (b.funcion == funcion) {
                n++;
            }
        }
        return n;
    }

    public static synchronized double gananciaFuncion(int funcion) {
        double total = 0;
        for (Boleto b : ventas) {
            if (b.funcion == funcion) {
                total += b.precio;
            }
        }
        return total;
    }

    public static synchronized int boletosTotales() {
        return ventas.size();
    }

    public static synchronized double gananciaTotal() {
        double total = 0;
        for (Boleto b : ventas) {
            total += b.precio;
        }
        return total;
    }

    public static String dinero(double cantidad) {
        return String.format(Locale.US, "$%,.2f", cantidad);
    }
}
