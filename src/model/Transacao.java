package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transacao {
    private String tipo;
    private double valor;
    private double saldoApos;
    private String dataHora;

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public Transacao(String tipo, double valor, double saldoApos) {
        this.tipo = tipo;
        this.valor = valor;
        this.saldoApos = saldoApos;
        this.dataHora = LocalDateTime.now().format(FORMATTER);
    }

    // Construtor para reconstrução via JSON
    public Transacao(String tipo, double valor, double saldoApos, String dataHora) {
        this.tipo = tipo;
        this.valor = valor;
        this.saldoApos = saldoApos;
        this.dataHora = dataHora;
    }

    public String getTipo() { return tipo; }
    public double getValor() { return valor; }
    public double getSaldoApos() { return saldoApos; }
    public String getDataHora() { return dataHora; }

    @Override
    public String toString() {
        return String.format("  [%s] %-35s R$ %10.2f  | Saldo: R$ %.2f",
                dataHora, tipo, valor, saldoApos);
    }
}
