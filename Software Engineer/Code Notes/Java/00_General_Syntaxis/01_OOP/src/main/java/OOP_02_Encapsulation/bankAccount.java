package OOP_02_Encapsulation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class bankAccount {
    private final String titular;
    private BigDecimal saldo;
    private final List<BigDecimal> depositos = new ArrayList<>();
    private final List<BigDecimal> retiros = new ArrayList<>();

    public bankAccount(String titular, BigDecimal saldoInicial) {
        if (titular.isBlank() || saldoInicial.signum() < 0) {
            throw new IllegalArgumentException("Indique un titular y un saldo inicial no negativo.");
        }
        this.titular = titular;
        this.saldo = saldoInicial.setScale(2, RoundingMode.UNNECESSARY);
    }

    public String getTitular() {
        return titular;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public void makeDeposit(BigDecimal importe) {
        BigDecimal deposito = validarImporte(importe);
        saldo = saldo.add(deposito);
        depositos.add(deposito);
    }

    public void make_withDraw(BigDecimal importe) {
        BigDecimal retiro = validarImporte(importe);
        if (retiro.compareTo(saldo) > 0) {
            throw new IllegalArgumentException("Saldo insuficiente.");
        }
        saldo = saldo.subtract(retiro);
        retiros.add(retiro);
    }

    public void reviewHistory() {
        System.out.println("Depósitos:");
        depositos.forEach(importe -> System.out.println("$" + importe.toPlainString()));
        System.out.println("Retiros:");
        retiros.forEach(importe -> System.out.println("$" + importe.toPlainString()));
    }

    private static BigDecimal validarImporte(BigDecimal importe) {
        if (importe.signum() <= 0) {
            throw new IllegalArgumentException("El importe debe ser positivo.");
        }
        return importe.setScale(2, RoundingMode.UNNECESSARY);
    }
}
