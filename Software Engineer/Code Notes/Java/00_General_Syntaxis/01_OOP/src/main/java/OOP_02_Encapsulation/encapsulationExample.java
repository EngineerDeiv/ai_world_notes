package OOP_02_Encapsulation;

import java.math.BigDecimal;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class encapsulationExample {
    public static void main(String[] args) {
        try (Scanner input = new Scanner(System.in)) {
            bankAccount cuenta = null;
            while (true) {
                System.out.println("1. Crear cuenta\n2. Ver movimientos\n3. Retirar\n4. Salir\n5. Depositar");
                try {
                    int opcion = Integer.parseInt(leerLinea(input));
                    if (opcion == 4) {
                        System.out.println("Saliendo del programa...");
                        return;
                    }
                    if (cuenta == null && (opcion == 2 || opcion == 3 || opcion == 5)) {
                        System.out.println("Cree una cuenta primero.");
                        continue;
                    }
                    switch (opcion) {
                        case 1 -> {
                            if (cuenta != null) {
                                System.out.println("La cuenta ya está creada.");
                                continue;
                            }
                            System.out.println("Ingrese el nombre del titular:");
                            String titular = leerLinea(input);
                            bankAccount nuevaCuenta = new bankAccount(titular, BigDecimal.ZERO);
                            nuevaCuenta.makeDeposit(leerImporte(input, "Depósito inicial"));
                            cuenta = nuevaCuenta;
                            System.out.println("Cuenta creada para " + cuenta.getTitular() + ".");
                        }
                        case 2 -> cuenta.reviewHistory();
                        case 3 -> {
                            cuenta.make_withDraw(leerImporte(input, "Retiro"));
                            System.out.println("Saldo: $" + cuenta.getSaldo().toPlainString());
                        }
                        case 5 -> {
                            cuenta.makeDeposit(leerImporte(input, "Depósito"));
                            System.out.println("Saldo: $" + cuenta.getSaldo().toPlainString());
                        }
                        default -> System.out.println("Opción inválida.");
                    }
                } catch (NumberFormatException | ArithmeticException e) {
                    System.out.println("Ingrese un número válido. Use punto y hasta dos decimales para los importes.");
                } catch (IllegalArgumentException e) {
                    System.out.println(e.getMessage());
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("Fin de la entrada.");
        }
    }

    private static BigDecimal leerImporte(Scanner input, String operacion) {
        System.out.println(operacion + " (use punto decimal):");
        return new BigDecimal(leerLinea(input));
    }

    private static String leerLinea(Scanner input) {
        return input.nextLine().strip();
    }
}
