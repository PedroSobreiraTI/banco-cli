package model;

import java.util.List;

public class ContaCorrente extends Conta {
    private double limite;

    public ContaCorrente(Cliente titular) {
        super(titular);
        this.limite = 500.0;
    }

    public ContaCorrente(int numero, double saldo, Cliente titular, List<Transacao> historico, double limite) {
        super(numero, saldo, titular, historico);
        this.limite = limite;
    }

    @Override
    public double getSaldoDisponivel() {
        return getSaldo() + limite;
    }

    @Override
    public String getTipo() {
        return "CORRENTE";
    }

    public double getLimite() { return limite; }
    public void setLimite(double limite) { this.limite = limite; }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Limite: R$ %.2f", limite);
    }
}
