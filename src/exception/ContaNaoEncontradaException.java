package exception;

public class ContaNaoEncontradaException extends RuntimeException {
    public ContaNaoEncontradaException(int numeroConta) {
        super("Conta " + String.format("%04d", numeroConta) + " não encontrada.");
    }
}
