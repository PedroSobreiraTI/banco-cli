package repository;

import model.*;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class ContaRepository {
    private static final String ARQUIVO = "dados.json";

    public void salvar(List<Conta> contas) {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");

        for (int i = 0; i < contas.size(); i++) {
            Conta c = contas.get(i);
            sb.append("  {\n");
            sb.append("    \"tipo\": \"").append(c.getTipo()).append("\",\n");
            sb.append("    \"numero\": ").append(c.getNumero()).append(",\n");
            sb.append("    \"saldo\": ").append(c.getSaldo()).append(",\n");

            if (c instanceof ContaCorrente cc) {
                sb.append("    \"limite\": ").append(cc.getLimite()).append(",\n");
            }

            sb.append("    \"titular\": {\n");
            sb.append("      \"nome\": \"").append(escapar(c.getTitular().getNome())).append("\",\n");
            sb.append("      \"cpf\": \"").append(c.getTitular().getCpf()).append("\"\n");
            sb.append("    },\n");

            sb.append("    \"historico\": [\n");
            List<Transacao> hist = c.getHistorico();
            for (int j = 0; j < hist.size(); j++) {
                Transacao t = hist.get(j);
                sb.append("      {\n");
                sb.append("        \"tipo\": \"").append(escapar(t.getTipo())).append("\",\n");
                sb.append("        \"valor\": ").append(t.getValor()).append(",\n");
                sb.append("        \"saldoApos\": ").append(t.getSaldoApos()).append(",\n");
                sb.append("        \"dataHora\": \"").append(t.getDataHora()).append("\"\n");
                sb.append("      }");
                if (j < hist.size() - 1) sb.append(",");
                sb.append("\n");
            }
            sb.append("    ]\n");
            sb.append("  }");
            if (i < contas.size() - 1) sb.append(",");
            sb.append("\n");
        }

        sb.append("]");

        try {
            Files.writeString(Path.of(ARQUIVO), sb.toString());
        } catch (IOException e) {
            System.out.println("⚠ Erro ao salvar dados: " + e.getMessage());
        }
    }

    public List<Conta> carregar() {
        List<Conta> contas = new ArrayList<>();
        File arquivo = new File(ARQUIVO);

        if (!arquivo.exists()) return contas;

        try {
            String json = Files.readString(arquivo.toPath());
            List<Map<String, String>> blocos = parsearBlocos(json);

            for (Map<String, String> bloco : blocos) {
                String tipo = bloco.get("tipo");
                int numero = Integer.parseInt(bloco.get("numero"));
                double saldo = Double.parseDouble(bloco.get("saldo"));
                String nomeCliente = bloco.get("titular_nome");
                String cpfCliente = bloco.get("titular_cpf");
                Cliente cliente = new Cliente(nomeCliente, cpfCliente);
                List<Transacao> historico = parsearHistorico(bloco.get("historico_raw"));

                Conta conta;
                if ("CORRENTE".equals(tipo)) {
                    double limite = bloco.containsKey("limite") ? Double.parseDouble(bloco.get("limite")) : 500.0;
                    conta = new ContaCorrente(numero, saldo, cliente, historico, limite);
                } else {
                    conta = new ContaPoupanca(numero, saldo, cliente, historico);
                }

                contas.add(conta);
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("⚠ Erro ao carregar dados: " + e.getMessage());
        }

        return contas;
    }

    private List<Map<String, String>> parsearBlocos(String json) {
        List<Map<String, String>> resultado = new ArrayList<>();
        // Extrai cada objeto {} de nível raiz
        int profundidade = 0;
        int inicio = -1;
        List<String> blocos = new ArrayList<>();

        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '{') {
                if (profundidade == 0) inicio = i;
                profundidade++;
            } else if (c == '}') {
                profundidade--;
                if (profundidade == 0 && inicio != -1) {
                    blocos.add(json.substring(inicio, i + 1));
                    inicio = -1;
                }
            }
        }

        for (String bloco : blocos) {
            Map<String, String> mapa = new HashMap<>();
            mapa.put("tipo", extrairString(bloco, "tipo"));
            mapa.put("numero", extrairValor(bloco, "numero"));
            mapa.put("saldo", extrairValor(bloco, "saldo"));

            String limiteStr = extrairValor(bloco, "limite");
            if (!limiteStr.isEmpty()) mapa.put("limite", limiteStr);

            // Titular
            int titularIdx = bloco.indexOf("\"titular\"");
            if (titularIdx != -1) {
                int abrir = bloco.indexOf("{", titularIdx);
                int fechar = bloco.indexOf("}", abrir);
                String titularBloco = bloco.substring(abrir, fechar + 1);
                mapa.put("titular_nome", extrairString(titularBloco, "nome"));
                mapa.put("titular_cpf", extrairString(titularBloco, "cpf"));
            }

            // Histórico raw
            int histIdx = bloco.indexOf("\"historico\"");
            if (histIdx != -1) {
                int abrirArr = bloco.indexOf("[", histIdx);
                int fecharArr = encontrarFimArray(bloco, abrirArr);
                mapa.put("historico_raw", bloco.substring(abrirArr, fecharArr + 1));
            } else {
                mapa.put("historico_raw", "[]");
            }

            resultado.add(mapa);
        }

        return resultado;
    }

    private List<Transacao> parsearHistorico(String raw) {
        List<Transacao> lista = new ArrayList<>();
        if (raw == null || raw.equals("[]")) return lista;

        int profundidade = 0;
        int inicio = -1;

        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == '{') {
                if (profundidade == 0) inicio = i;
                profundidade++;
            } else if (c == '}') {
                profundidade--;
                if (profundidade == 0 && inicio != -1) {
                    String bloco = raw.substring(inicio, i + 1);
                    String tipo = extrairString(bloco, "tipo");
                    double valor = Double.parseDouble(extrairValor(bloco, "valor"));
                    double saldoApos = Double.parseDouble(extrairValor(bloco, "saldoApos"));
                    String dataHora = extrairString(bloco, "dataHora");
                    lista.add(new Transacao(tipo, valor, saldoApos, dataHora));
                    inicio = -1;
                }
            }
        }

        return lista;
    }

    private String extrairString(String json, String chave) {
        String busca = "\"" + chave + "\"";
        int idx = json.indexOf(busca);
        if (idx == -1) return "";
        int abrirAspas = json.indexOf("\"", idx + busca.length() + 1);
        int fecharAspas = json.indexOf("\"", abrirAspas + 1);
        return json.substring(abrirAspas + 1, fecharAspas);
    }

    private String extrairValor(String json, String chave) {
        String busca = "\"" + chave + "\": ";
        int idx = json.indexOf(busca);
        if (idx == -1) {
            busca = "\"" + chave + "\":";
            idx = json.indexOf(busca);
            if (idx == -1) return "";
        }
        int inicio = idx + busca.length();
        int fim = inicio;
        while (fim < json.length() && json.charAt(fim) != ',' && json.charAt(fim) != '\n' && json.charAt(fim) != '}') {
            fim++;
        }
        return json.substring(inicio, fim).trim();
    }

    private int encontrarFimArray(String json, int inicio) {
        int prof = 0;
        for (int i = inicio; i < json.length(); i++) {
            if (json.charAt(i) == '[') prof++;
            else if (json.charAt(i) == ']') {
                prof--;
                if (prof == 0) return i;
            }
        }
        return json.length() - 1;
    }

    private String escapar(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
