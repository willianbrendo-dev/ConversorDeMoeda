package br.com.willian.convensor.principal;

import br.com.willian.convensor.http.ClienteHttp;
import br.com.willian.convensor.modelo.ConversaoMoeda;
import br.com.willian.convensor.util.HistoricoUtils;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Principal {
    private static final List<ConversaoMoeda> historico = new ArrayList<>();

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        ClienteHttp clienteHttp = new ClienteHttp();

        while (true) {
            System.out.println("\n=== Conversor de Moeda (Tempo Real) ===");
            System.out.println("Escolha a conversão:");
            System.out.println("[1] BRL -> USD");
            System.out.println("[2] USD -> BRL");
            System.out.println("[3] USD -> ARS (Peso Argentino)");
            System.out.println("[4] ARS -> USD");
            System.out.println("[5] EUR -> BRL");
            System.out.println("[6] BRL -> EUR");
            System.out.println("[7] Mostrar histórico (sessão + arquivo)");
            System.out.println("[8] Sair");
            System.out.print("Opção: ");

            String opt = sc.nextLine().trim();

            switch (opt) {
                case "1" -> realizarConversao(sc, clienteHttp, "BRL", "USD");
                case "2" -> realizarConversao(sc, clienteHttp, "USD", "BRL");
                case "3" -> realizarConversao(sc, clienteHttp, "USD", "ARS");
                case "4" -> realizarConversao(sc, clienteHttp, "ARS", "USD");
                case "5" -> realizarConversao(sc, clienteHttp, "EUR", "BRL");
                case "6" -> realizarConversao(sc, clienteHttp, "BRL", "EUR");
                case "7" -> mostrarHistorico(); // ainda vamos implementar
                case "8" -> {
                    System.out.println("Saindo... até a próxima!");
                    sc.close();
                    return;
                }
                default -> System.out.println("Opção inválida! Tente novamente.");
            }
        }
    }


    private static void realizarConversao(Scanner sc, ClienteHttp clienteHttp, String de, String para) {
        System.out.printf("Você escolheu converter de %s para %s%n", de, para);
        System.out.print("Digite o valor: ");
        String input = sc.nextLine().replace(",", ".");
        try {
            String url = String.format(
                    "https://v6.exchangerate-api.com/v6/SUA_CHAVE/pair/%s/%s/%s",
                    de, para, input
            );
            String resposta = clienteHttp.buscarDados(url);
            Gson gson = new Gson();
            ConversaoMoeda conversao = gson.fromJson(resposta, ConversaoMoeda.class);

            System.out.println("\n=== Resultado da Conversão ===");
            System.out.printf("De: %s\nPara: %s\nTaxa: %.4f\nValor convertido: %.2f\nÚltima atualização: %s\n",
                    conversao.base_code(),
                    conversao.target_code(),
                    conversao.conversion_rate(),
                    conversao.conversion_result(),
                    conversao.time_last_update_utc()
            );

            historico.add(conversao);
            HistoricoUtils.salvar(conversao);

        } catch (NumberFormatException e) {
            System.out.println("Valor inválido! Digite apenas números.");
        } catch (Exception e) {
            System.out.println("Erro ao buscar dados da API: " + e.getMessage());
        }
    }


    private static void mostrarHistorico() {
        System.out.println("\n=== Histórico de Conversões (sessão + arquivo) ===");

        if (historico.isEmpty() && HistoricoUtils.lerHistorico().isEmpty()) {
            System.out.println("Nenhuma conversão realizada ainda.");
            return;
        }

        // Mostrar histórico em memória
        for (ConversaoMoeda c : historico) {
            System.out.printf("%s -> %s | Valor convertido: %.2f | Taxa: %.4f | Atualização API: %s%n",
                    c.base_code(), c.target_code(), c.conversion_result(), c.conversion_rate(), c.time_last_update_utc());
        }

        // Mostrar histórico do arquivo
        List<String> historicoArquivo = HistoricoUtils.lerHistorico();
        for (String linha : historicoArquivo) {
            System.out.println(linha);
        }
    }
}
