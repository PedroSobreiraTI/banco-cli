package model;

import java.util.ArrayList;
import java.util.List;

public abstract class Conta {
    private static int sequencial = 1;

    private int numero;
    private double saldo;
    private Cliente titular;
    private List<Transacao> historico;

    public Conta(Cliente titular) {
        this.numero = sequencial++;
        this.titular = titular;
        this.saldo = 0.0;
        this.historico = new ArrayList<>();
    }

    // Construtor para reconstrução via JSON
    public Conta(int numero, double saldo, Cliente titular, List<Transacao> historico) {
        this.numero = numero;
        this.saldo = saldo;
        this.titular = titular;
        this.historico = historico != null ? historico : new ArrayList<>();
        if (numero >= sequencial) sequencial = numero + 1;
    }

    public void depositar(double valor) {
        if (valor <= 0) throw new IllegalArgumentException("Valor de depósito deve ser positivo.");
        this.saldo += valor;
        historico.add(new Transacao("DEPÓSITO", valor, this.saldo));
    }

    public void sacar(double valor) {
        if (valor <= 0) throw new IllegalArgumentException("Valor de saque deve ser positivo.");
        if (valor > getSaldoDisponivel())
            throw new exception.SaldoInsuficienteException("Saldo insuficiente para saque de R$ " + String.format("%.2f", valor));
        this.saldo -= valor;
        historico.add(new Transacao("SAQUE", valor, this.saldo));
    }

    public void transferir(Conta destino, double valor) {
        this.sacar(valor);
        destino.depositar(valor);
        // Substitui a última transação pelo registro correto de transferência
        historico.remove(historico.size() - 1);
        historico.add(new Transacao("TRANSFERÊNCIA → Conta " + destino.getNumero(), valor, this.saldo));
        destino.getHistorico().remove(destino.getHistorico().size() - 1);
        destino.getHistorico().add(new Transacao("TRANSFERÊNCIA ← Conta " + this.numero, valor, destino.getSaldo()));
    }

    public double getSaldoDisponivel() {
        return this.saldo;
    }

    public abstract String getTipo();

    public int getNumero() { return numero; }
    public double getSaldo() { return saldo; }
    public Cliente getTitular() { return titular; }
    public List<Transacao> getHistorico() { return historico; }

    public void setSaldo(double saldo) { this.saldo = saldo; }

    @Override
    public String toString() {
        return String.format("[%s] Conta %04d | Titular: %s | Saldo: R$ %.2f",
                getTipo(), numero, titular.getNome(), getSaldoDisponivel());
    }
}
