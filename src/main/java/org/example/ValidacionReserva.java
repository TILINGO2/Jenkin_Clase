package org.example;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

public class ValidacionReserva {

    // Lista de habitaciones disponibles (simulación)
    private static final List<String> HABITACIONES_VALIDAS = Arrays.asList(
            "Suite Premium", "Suite Básica", "Doble", "Individual"
    );

    // Validación de formato de fecha y que fechaFin >= fechaInicio
    public static boolean ingresarFechas(String fechaInicio, String fechaFin) {
        if (fechaInicio == null || fechaFin == null) return false;
        try {
            LocalDate inicio = LocalDate.parse(fechaInicio);
            LocalDate fin = LocalDate.parse(fechaFin);
            return !inicio.isAfter(fin); // inicio <= fin
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    // Verifica si la habitación existe en la lista de disponibles
    public static boolean seleccionarHabitacion(String habitacion) {
        if (habitacion == null) return false;
        return HABITACIONES_VALIDAS.contains(habitacion);
    }

    // Calcular total con IVA y descuento, con validación robusta
    public static double calcularTotal(double precioNoche, int noches, double descuento) {

        if (precioNoche <= 0) {
            throw new IllegalArgumentException("El precio por noche debe ser mayor a cero.");
        }
        if (noches <= 0) {
            throw new IllegalArgumentException("La cantidad de noches debe ser mayor a cero.");
        }
        if (Double.isNaN(descuento) || descuento < 0 || descuento > 1) {
            throw new IllegalArgumentException("El descuento debe ser un valor entre 0 y 1.");
        }

        double subtotal = precioNoche * noches;
        double totalConDescuento = subtotal - (subtotal * descuento);
        double totalFinal = totalConDescuento * 1.12;  // IVA 12%

        // redondeo a 2 decimales (ej: 123.456 -> 123.46)
        return Math.round(totalFinal * 100.0) / 100.0;
    }

    // Validación de correo usando expresión regular sencilla y práctica
    public static boolean verificarCorreo(String correo) {
        if (correo == null) return false;
        String regex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return Pattern.matches(regex, correo);
    }
}







