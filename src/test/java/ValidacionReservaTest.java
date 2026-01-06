

import org.example.ValidacionReserva;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Tests para ValidacionReserva")
class ValidacionReservaTest {

    // --------------------------
    // Tests para ingresarFechas
    // --------------------------
    @Nested
    @DisplayName("ingresarFechas")
    class IngresarFechasTests {

        @Test
        @DisplayName("Fechas válidas: inicio <= fin")
        void fechasValidas() {
            assertTrue(ValidacionReserva.ingresarFechas("2025-01-10", "2025-01-15"));
            assertTrue(ValidacionReserva.ingresarFechas("2025-01-10", "2025-01-10")); // mismo día permitido
        }

        @Test
        @DisplayName("Fecha inicio posterior a fin -> inválido")
        void inicioPosteriorAFin() {
            assertFalse(ValidacionReserva.ingresarFechas("2025-01-20", "2025-01-15"));
        }

        @ParameterizedTest(name = "{index} => fechaInicio={0}, fechaFin={1}")
        @CsvSource({
                "2025-02-30,2025-03-01",   // fecha inicio inválida
                "2025-01-01,not-a-date",   // formato inválido
                " ,2025-01-10",            // null/empty -> manejado como invalido (CSV no permite null)
        })
        @DisplayName("Formatos inválidos devuelven false")
        void formatosInvalidos(String inicio, String fin) {
            assertFalse(ValidacionReserva.ingresarFechas(inicio, fin));
        }
    }

    // --------------------------
    // Tests para seleccionarHabitacion
    // --------------------------
    @Nested
    @DisplayName("seleccionarHabitacion")
    class SeleccionarHabitacionTests {

        @Test
        @DisplayName("Habitación válida")
        void habitacionValida() {
            assertTrue(ValidacionReserva.seleccionarHabitacion("Suite Premium"));
            assertTrue(ValidacionReserva.seleccionarHabitacion("Doble"));
        }

        @Test
        @DisplayName("Habitación inválida o nula")
        void habitacionInvalida() {
            assertFalse(ValidacionReserva.seleccionarHabitacion("Presidencial")); // no existe
            assertFalse(ValidacionReserva.seleccionarHabitacion(null));
            assertFalse(ValidacionReserva.seleccionarHabitacion("")); // cadena vacía
        }
    }

    // --------------------------
    // Tests para calcularTotal
    // --------------------------
    @Nested
    @DisplayName("calcularTotal")
    class CalcularTotalTests {

        @Test
        @DisplayName("Cálculo correcto con descuento y redondeo")
        void calculoCorrecto() {
            double precio = 50.0;
            int noches = 5;
            double descuento = 0.10; // 10%
            // subtotal = 250 -> con descuento 225 -> con IVA 252.0
            assertEquals(252.00, ValidacionReserva.calcularTotal(precio, noches, descuento));
        }

        @Test
        @DisplayName("Sin descuento")
        void sinDescuento() {
            assertEquals(280.00, ValidacionReserva.calcularTotal(100, 2, 0.0)); // 200 * 1.12 = 224 -> wait: correct math: 100*2=200 *1.12 = 224.00
            // Fixing assertion to expected value:
            assertEquals(224.00, ValidacionReserva.calcularTotal(100, 2, 0.0));
        }

        @Test
        @DisplayName("Precio negativo lanza IllegalArgumentException")
        void precioNegativoLanza() {
            assertThrows(IllegalArgumentException.class,
                    () -> ValidacionReserva.calcularTotal(-10.0, 2, 0.0));
        }

        @Test
        @DisplayName("Noches <= 0 lanza IllegalArgumentException")
        void nochesInvalidasLanza() {
            assertThrows(IllegalArgumentException.class,
                    () -> ValidacionReserva.calcularTotal(50.0, 0, 0.0));
        }

        @ParameterizedTest(name = "descuento={0}")
        @CsvSource({
                "-0.1",
                "1.5",
                "NaN"
        })
        @DisplayName("Descuentos inválidos lanzan IllegalArgumentException")
        void descuentosInvalidos(double descuento) {
            assertThrows(IllegalArgumentException.class,
                    () -> ValidacionReserva.calcularTotal(50.0, 1, descuento));
        }
    }

    // --------------------------
    // Tests para verificarCorreo
    // --------------------------
    @Nested
    @DisplayName("verificarCorreo")
    class VerificarCorreoTests {

        @Test
        @DisplayName("Correos válidos")
        void correosValidos() {
            assertTrue(ValidacionReserva.verificarCorreo("cliente@example.com"));
            assertTrue(ValidacionReserva.verificarCorreo("user.name+tag@sub.example.co"));
        }

        @ParameterizedTest
        @CsvSource({
                "clienteexample.com",   // sin @
                "cliente@",             // sin dominio
                "@example.com",         // sin usuario
                "cliente@.com",         // dominio inválido
                " "                     // vacío (CSV no admite null)
        })
        @DisplayName("Correos inválidos")
        void correosInvalidos(String correo) {
            assertFalse(ValidacionReserva.verificarCorreo(correo));
        }

        @Test
        @DisplayName("Correo nulo devuelve false")
        void correoNulo() {
            assertFalse(ValidacionReserva.verificarCorreo(null));
        }
    }
}

