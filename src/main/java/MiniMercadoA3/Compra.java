package MiniMercadoA3;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

public class Compra {

    private static class ItemCompra {

        Produtos.Produto produto;
        int quantidade;

        ItemCompra(Produtos.Produto produto, int quantidade) {
            this.produto = produto;
            this.quantidade = quantidade;
        }

        double subtotal() {
            return produto.preco * quantidade;
        }
    }

    static void realizarCompra() {

        System.out.println("\n{==========} REALIZAR COMPRA {==========}");
        Cliente cliente = null;
        while (true) {

            System.out.print("Sou cadastrado? [S/N]: ");
            String resposta = Main.scanner.nextLine().trim();

            if (resposta.equalsIgnoreCase("S")) {

                System.out.print("Digite seu CPF: ");
                String cpf = Main.scanner.nextLine().replaceAll("\\D", "");
                cliente = Clientes.buscarPorCpf(cpf);

                if (cliente == null) {
                    System.out.println("Cliente não encontrado. A compra continuará como não cadastrado.");
                    if (Main.confirmar("Deseja tentar outro CPF?")) continue;
                }
                break;
            } else if (resposta.equalsIgnoreCase("N")) {
                break;
            } else {
                System.out.println("Responda com S ou N.");
            }
        }

        if (DadosMercado.PRODUTOS.isEmpty()) {

            System.out.println("Não há produtos disponíveis para venda.");
            Main.pausar();
            return;
        }

        LinkedHashMap<Integer, ItemCompra> carrinho = new LinkedHashMap<>();
        boolean adicionar = true;

        while (adicionar) {

            System.out.println("\nProdutos disponíveis:");

            for (Produtos.Produto produto : DadosMercado.PRODUTOS) {
                Produtos.exibirProduto(produto);
            }

            int codigo;

            while (true) {
                System.out.print("Código do produto (0 para finalizar): ");
                Scanner entrada = new Scanner(Main.scanner.nextLine());
                if (entrada.hasNextInt()) {
                    codigo = entrada.nextInt();
                    if (codigo >= 0) break;
                }
                System.out.println("Digite um código inteiro igual ou maior que zero.");
            }

            if (codigo == 0) break;
            Produtos.Produto produto = Produtos.buscarPorCodigo(codigo);

            if (produto == null) {
                System.out.println("Produto não encontrado.");
                continue;
            }

            int jaNoCarrinho = carrinho.containsKey(codigo) ? carrinho.get(codigo).quantidade : 0;
            int disponivel = produto.estoque - jaNoCarrinho;

            if (disponivel <= 0) {
                System.out.println("Não há estoque disponível desse produto.");
                continue;
            }

            int quantidade;

            while (true) {

                System.out.print("Quantidade (disponível: " + disponivel + "): ");
                Scanner entrada = new Scanner(Main.scanner.nextLine());

                if (entrada.hasNextInt()) {
                    quantidade = entrada.nextInt();
                    if (quantidade >= 1) break;
                }

                System.out.println("Digite uma quantidade inteira maior que zero.");
            }

            if (quantidade > disponivel) {
                System.out.println("Estoque insuficiente. Item não adicionado.");
                continue;
            }

            if (carrinho.containsKey(codigo)) carrinho.get(codigo).quantidade += quantidade;
            else carrinho.put(codigo, new ItemCompra(produto, quantidade));

            System.out.println("Item adicionado ao carrinho.");
            adicionar = Main.confirmar("Deseja adicionar outro produto?");
        }

        if (carrinho.isEmpty()) {

            System.out.println("Compra cancelada: nenhum item foi adicionado.");
            Main.pausar();
            return;
        }

        exibirResumo(carrinho, cliente);

        if (Main.confirmar("Confirmar compra?")) {

            for (ItemCompra item : carrinho.values()) {
                item.produto.estoque -= item.quantidade;
            }

            if (DadosMercado.salvarProdutos()) {
                System.out.println("Produtos salvos com sucesso!");
            } else {
                System.out.println("Não foi possível salvar os produtos.");
            }

            System.out.println("Compra realizada com sucesso!");

        } else {
            System.out.println("Compra cancelada. O estoque não foi alterado.");
        }
        Main.pausar();
    }

    private static void exibirResumo(LinkedHashMap<Integer, ItemCompra> carrinho, Cliente cliente) {

        System.out.println("\n{==========} RESUMO DA COMPRA {==========}");
        System.out.println("Cliente: " + (cliente == null ? "Não cadastrado" : cliente.nome));
        double total = 0;

        for (Map.Entry<Integer, ItemCompra> entrada : carrinho.entrySet()) {
            ItemCompra item = entrada.getValue();
            double subtotal = item.subtotal();
            total += subtotal;
            System.out.printf("%s | Qtd: %d | Unitário: R$ %.2f | Subtotal: R$ %.2f%n",
                    item.produto.nome, item.quantidade, item.produto.preco, subtotal);
        }

        System.out.printf("TOTAL: R$ %.2f%n", total);
    }
}
