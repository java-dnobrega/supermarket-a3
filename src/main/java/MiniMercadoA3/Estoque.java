package MiniMercadoA3;

import java.util.Scanner;

public class Estoque {

    static void opcaoEstoque() {

        boolean repetir = true;

        while (repetir) {
            System.out.println("""

                    {==========} CONTROLE DE ESTOQUE {==========}
                    1 - Consultar estoque
                    2 - Repor / ajustar estoque
                    3 - Listar produtos sem estoque
                    0 - Voltar
                    """);
            System.out.print("Escolha uma opção: ");
            switch (Main.scanner.nextLine().trim()) {
                case "1" -> consultarEstoque();
                case "2" -> ajustarEstoque();
                case "3" -> listarSemEstoque();
                case "0" -> repetir = false;
                default -> System.out.println("Opção inválida.");
            }
        }
    }

    static void consultarEstoque() {
        System.out.println("\n{==========} ESTOQUE ATUAL {==========}");
        if (DadosMercado.PRODUTOS.isEmpty()) System.out.println("Nenhum produto cadastrado.");
        else for (Produtos.Produto produto : DadosMercado.PRODUTOS) Produtos.exibirProduto(produto);
        Main.pausar();
    }

    static void ajustarEstoque() {
        Produtos.Produto produto = Produtos.localizarProdutoPorCodigo();

        if (produto == null) {
            Main.pausar();
            return;
        }

        System.out.println("Estoque atual de " + produto.nome + ": " + produto.estoque);
        System.out.println("1 - Repor quantidade");
        System.out.println("2 - Definir novo estoque");
        System.out.print("Escolha: ");
        String opcao = Main.scanner.nextLine().trim();

        if (opcao.equals("1")) {
            int quantidade;

            while (true) {
                System.out.print("Quantidade a adicionar: ");
                Scanner entrada = new Scanner(Main.scanner.nextLine());
                if (entrada.hasNextInt()) {
                    quantidade = entrada.nextInt();
                    if (quantidade >= 1) break;
                }
                System.out.println("Digite um número inteiro maior que zero.");
            }
            produto.estoque += quantidade;
        } else if (opcao.equals("2")) {

            int novoEstoque;

            while (true) {

                System.out.print("Novo estoque: ");
                Scanner entrada = new Scanner(Main.scanner.nextLine());
                if (entrada.hasNextInt()) {
                    novoEstoque = entrada.nextInt();
                    if (novoEstoque >= 0) break;
                }
                System.out.println("Digite um número inteiro igual ou maior que zero.");
            }
            produto.estoque = novoEstoque;
        } else {
            System.out.println("Opção inválida.");
            return;
        }

        if (DadosMercado.salvarProdutos()) {
            System.out.println("Produtos salvos com sucesso!");
            System.out.println("Estoque atualizado: " + produto.estoque);
        } else {
            System.out.println("Não foi possível salvar os produtos.");
        }
    }

    static void listarSemEstoque() {
        System.out.println("\n{==========} PRODUTOS SEM ESTOQUE {==========}");

        boolean encontrou = false;

        for (Produtos.Produto produto : DadosMercado.PRODUTOS) {
            if (produto.estoque == 0) {
                Produtos.exibirProduto(produto);
                encontrou = true;
            }
        }

        if (!encontrou) System.out.println("Todos os produtos possuem estoque.");
        Main.pausar();
    }
}
