package MiniMercadoA3;

import java.util.Scanner;

public class Produtos {

    static Scanner scanner = new Scanner(System.in);

    static class Produto {

        int codigo;
        String nome;
        double preco;
        int estoque;

        Produto(int codigo, String nome, double preco, int estoque) {
            this.codigo = codigo;
            this.nome = nome;
            this.preco = preco;
            this.estoque = estoque;
        }
    }

    static void opcaoProdutos() {

        boolean repetir = true;

        while (repetir) {

            System.out.println("""

                    {==========} PRODUTOS {==========}
                    1 - Cadastrar produto
                    2 - Listar produtos
                    3 - Buscar produto
                    4 - Alterar produto
                    5 - Remover produto
                    0 - Voltar
                    """);

            System.out.print("Escolha uma opção: ");

            switch (Main.scanner.nextLine().trim()) {

                case "1" -> cadastrarProduto();
                case "2" -> listarProdutos();
                case "3" -> buscarProduto();
                case "4" -> alterarProduto();
                case "5" -> removerProduto();
                case "0" -> repetir = false;
                default -> System.out.println("Opção inválida.");
            }
        }
    }

    static void cadastrarProduto() {

        System.out.println("\n{==========} CADASTRAR PRODUTO {==========}");
        System.out.print("Nome do produto: ");
        String nome = Main.scanner.nextLine().trim();

        while (nome.isBlank()) {
            System.out.print("O nome não pode ficar vazio. Digite novamente: ");
            nome = Main.scanner.nextLine().trim();
        }

        double preco;

        while (true) {

            System.out.print("Preço (ex.: 5,50): ");

            Scanner entrada = new Scanner(scanner.nextLine().replace(',', '.'));

            if (entrada.hasNextDouble()) {
                preco = scanner.nextDouble();
                if (Double.isFinite(preco) && preco >= 0.01) break;
            }

            System.out.println("Digite um preço válido maior que zero.");
        }

        int estoque;

        while (true) {

            System.out.print("Estoque inicial: ");
            Scanner entrada = new Scanner(Main.scanner.nextLine());
            if (entrada.hasNextInt()) {
                estoque = entrada.nextInt();
                if (estoque >= 0) break;
            }
            System.out.println("Digite um número inteiro igual ou maior que zero.");
        }

        int codigo = DadosMercado.proximoCodigoProduto++;
        Produto produto = new Produto(codigo, nome, preco, estoque);
        DadosMercado.PRODUTOS.add(produto);

        if (DadosMercado.salvarProdutos()) {
            System.out.println("Produto cadastrado com sucesso! Código: " + codigo);
        } else {
            System.out.println("Não foi possível cadastrar os produtos.");
        }
    }

    static void listarProdutos() {

        System.out.println("\n{==========} LISTA DE PRODUTOS {==========}");

        if (DadosMercado.PRODUTOS.isEmpty()) {
            System.out.println("Ainda não existem produtos cadastrados.");
        } else {
            for (Produto produto : DadosMercado.PRODUTOS) exibirProduto(produto);
        }

        Main.pausar();
    }

    static void buscarProduto() {
        Produto produto = localizarProdutoPorCodigo();
        if (produto != null) exibirProduto(produto);
        Main.pausar();
    }

    static void alterarProduto() {

        Produto produto = localizarProdutoPorCodigo();
        if (produto == null) {
            Main.pausar();
            return;
        }

        boolean repetir = true;

        while (repetir) {
            System.out.println("""
                    O que deseja alterar?
                    1 - Nome
                    2 - Preço
                    3 - Estoque
                    0 - Concluir
                    """);

            System.out.print("Escolha: ");

            switch (Main.scanner.nextLine().trim()) {

                case "1" -> {
                    System.out.print("Novo nome: ");
                    String nome = Main.scanner.nextLine().trim();

                    if (!nome.isBlank()) {
                        produto.nome = nome;
                    } else {
                        System.out.println("O nome não pode ficar vazio.");
                    }
                }

                case "2" -> {
                    double preco;

                    while (true) {
                        System.out.print("Novo preço: ");

                        String entrada = Main.scanner.nextLine().replace(',', '.');

                        if (entrada.matches("\\d+(\\.\\d+)?")) {
                            preco = Double.parseDouble(entrada);

                            if (Double.isFinite(preco) && preco >= 0.01) break;
                        }

                        System.out.println("Digite um preço válido maior que zero.");
                    }

                    produto.preco = preco;
                }

                case "3" -> {
                    int estoque;

                    while (true) {
                        System.out.print("Novo estoque: ");
                        Scanner entrada = new Scanner(Main.scanner.nextLine());

                        if (entrada.hasNextInt()) {
                            estoque = entrada.nextInt();
                            if (estoque >= 0) break;
                        }
                        System.out.println("Digite um número inteiro igual ou maior que zero.");
                    }

                    produto.estoque = estoque;
                }

                case "0" -> repetir = false;
                default -> System.out.println("Opção inválida.");
            }
        }

        if (DadosMercado.salvarProdutos()) {
            System.out.println("Produtos salvos com sucesso!");
        } else {
            System.out.println("Não foi possível salvar os produtos.");
        }
    }

    static void removerProduto() {

        Produto produto = localizarProdutoPorCodigo();

        if (produto != null && Main.confirmar("Deseja remover " + produto.nome + "?")) {
            DadosMercado.PRODUTOS.remove(produto);

            if (DadosMercado.salvarProdutos()) {
                System.out.println("Produtos salvos com sucesso!");
            } else {
                System.out.println("Não foi possível salvar os produtos.");
            }
            System.out.println("Produto removido com sucesso.");
        }

        Main.pausar();
    }

    static Produto localizarProdutoPorCodigo() {

        if (DadosMercado.PRODUTOS.isEmpty()) {
            System.out.println("Não há produtos cadastrados.");
            return null;
        }

        int codigo;

        while (true) {
            System.out.print("Digite o código do produto: ");
            Scanner entrada = new Scanner(Main.scanner.nextLine());
            if (entrada.hasNextInt()) {
                codigo = entrada.nextInt();
                if (codigo >= 1) break;
            }
            System.out.println("Digite um código inteiro maior que zero.");
        }

        for (Produto produto : DadosMercado.PRODUTOS) {
            if (produto.codigo == codigo) return produto;
        }

        System.out.println("Nenhum produto encontrado com esse código.");
        return null;
    }

    static Produto buscarPorCodigo(int codigo) {

        for (Produto produto : DadosMercado.PRODUTOS) {
            if (produto.codigo == codigo) return produto;
        }

        return null;
    }

    static void exibirProduto(Produto produto) {
        System.out.printf("Código: %d | Nome: %s | Preço: R$ %.2f | Estoque: %d%n",
                produto.codigo, produto.nome, produto.preco, produto.estoque);
    }
}
