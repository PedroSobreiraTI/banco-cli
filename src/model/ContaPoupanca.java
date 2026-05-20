package model;

import java.util.List;

public class ContaPoupanca extends Conta {
    private static final double TAXA_RENDIMENTO = 0.005; // 0.5% ao mês

    public ContaPoupanca(Cliente titular) {
        super(titular);
    }

    public ContaPoupanca(int numero, double saldo, Cliente titular, List<Transacao> historico) {
        super(numero, saldo, titular, historico);
    }

    public void aplicarRendimento() {
        double rendimento = getSaldo() * TAXA_RENDIMENTO;
        if (rendimento > 0) {
            setSaldo(getSaldo() + rendimento);
            getHistorico().add(new Transacao("RENDIMENTO", rendimento, getSaldo()));
            System.out.printf("  Rendimento de R$ %.2f aplicado.%n", rendimento);
        }
    }

    @Override
    public String getTipo() {
        return "POUPANÇA";
    }

    public static double getTaxaRendimento() { return TAXA_RENDIMENTO; }
}
