package service;

import exception.ContaNaoEncontradaException;
import model.*;
import repository.ContaRepository;

import java.util.List;

public class BancoService {
    private final List<Conta> contas;
    private final ContaRepository repository;

    public BancoService() {
        this.repository = new ContaRepository();
        this.contas = repository.carregar();
    }

    public ContaCorrente abrirContaCorrente(String nome, String cpf) {
        Cliente cliente = new Cliente(nome, cpf);
        ContaCorrente conta = new ContaCorrente(cliente);
        contas.add(conta);
        salvar();
        return conta;
    }

    public ContaPoupanca abrirContaPoupanca(String nome, String cpf) {
        Cliente cliente = new Cliente(nome, cpf);
        ContaPoupanca conta = new ContaPoupanca(cliente);
        contas.add(conta);
        salvar();
        return conta;
    }

    public void depositar(int numeroConta, double valor) {
        Conta conta = buscar(numeroConta);
        conta.depositar(valor);
        salvar();
    }

    public void sacar(int numeroConta, double valor) {
        Conta conta = buscar(numeroConta);
        conta.sacar(valor);
        salvar();
    }

    public void transferir(int numeroOrigem, int numeroDestino, double valor) {
        Conta origem = buscar(numeroOrigem);
        Conta destino = buscar(numeroDestino);
        origem.transferir(destino, valor);
        salvar();
    }

    public void aplicarRendimentoPoupanca() {
        contas.stream()
                .filter(c -> c instanceof ContaPoupanca)
                .map(c -> (ContaPoupanca) c)
                .forEach(ContaPoupanca::aplicarRendimento);
        salvar();
    }

    public Conta buscar(int numero) {
        return contas.stream()
                .filter(c -> c.getNumero() == numero)
                .findFirst()
                .orElseThrow(() -> new ContaNaoEncontradaException(numero));
    }

    public List<Conta> listarTodas() {
        return contas;
    }

    private void salvar() {
        repository.salvar(contas);
    }
}
