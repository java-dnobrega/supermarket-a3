package MiniMercadoA3;

import java.util.Scanner;

public class Main {

    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {


        DadosMercado.carregarDados();

        boolean menuRepetir = true;

        while (menuRepetir) {

            System.out.println("""

                    {==========} MINI MERCADO {==========}

                    Seja bem-vindo ao Mini Mercado! O que deseja fazer agora?

                    1. Produtos
                    2. Clientes
                    3. Realizar compra
                    4. Controle de estoque
                    0. Sair
                    """);

            System.out.print("Escolha uma opção: ");
            String opcao = scanner.nextLine().trim();

            switch (opcao) {
                case "1" -> Produtos.opcaoProdutos();
                case "2" -> Clientes.opcaoClientes();
                case "3" -> Compra.realizarCompra();
                case "4" -> Estoque.opcaoEstoque();
                case "0" -> menuRepetir = false;
                default -> System.out.println("Opção inválida. Tente novamente.");
            }
        }

        DadosMercado.salvarDados();
        System.out.println("Dados salvos. Obrigado por utilizar o Mini Mercado!");
    }

    static boolean confirmar(String mensagem) {
        while (true) {
            System.out.print(mensagem + " [S/N]: ");
            String resposta = scanner.nextLine().trim();
            if (resposta.equalsIgnoreCase("S")) return true;
            if (resposta.equalsIgnoreCase("N")) return false;
            System.out.println("Responda com S ou N.");
        }
    }

    static void pausar() {
        System.out.print("\nPressione ENTER para continuar...");
        scanner.nextLine();
    }
}
