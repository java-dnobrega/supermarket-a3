package MiniMercadoA3;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class DadosMercado {
    static final ArrayList<Produtos.Produto> PRODUTOS = new ArrayList<>();
    static final ArrayList<Cliente> CLIENTES = new ArrayList<>();
    static int proximoCodigoProduto = 1;

    static final Path ARQUIVO_PRODUTOS = Path.of("src/main/java/MiniMercadoA3/dados", "produtos.csv");
    static final Path ARQUIVO_CLIENTES = Path.of("src/main/java/MiniMercadoA3/dados", "clientes.csv");

    static void carregarDados() {

        try {
            carregarProdutos();
            carregarClientes();
            System.out.println("Dados carregados. Produtos: " + PRODUTOS.size()
                    + " | Clientes: " + CLIENTES.size());
        } catch (IOException e) {
            System.out.println("Não foi possível carregar os arquivos de dados: " + e.getMessage());
        }
    }

    static void carregarProdutos() throws IOException {

        try (BufferedReader leitor = Files.newBufferedReader(ARQUIVO_PRODUTOS, StandardCharsets.UTF_8)) {

            String linha;
            boolean primeiraLinha = true;
            int maiorCodigo = 0;

            while ((linha = leitor.readLine()) != null) {

                if (primeiraLinha) {
                    primeiraLinha = false;
                    if (linha.toLowerCase().startsWith("codigo;")) continue;
                }

                if (linha.isBlank()) continue;

                List<String> campos = dividirCsv(linha);
                if (campos.size() != 4) {
                    System.out.println("Linha de produto ignorada por estar inválida: " + linha);
                    continue;
                }

                Scanner leitorCodigo = new Scanner(campos.get(0));
                Scanner leitorPreco = new Scanner(campos.get(2));
                Scanner leitorEstoque = new Scanner(campos.get(3));
                leitorPreco.useLocale(Locale.US);

                if (leitorCodigo.hasNextInt() && leitorPreco.hasNextDouble() && leitorEstoque.hasNextInt()) {

                    int codigo = leitorCodigo.nextInt();
                    double preco = leitorPreco.nextDouble();
                    int estoque = leitorEstoque.nextInt();

                    if (codigo > 0 && Double.isFinite(preco) && preco >= 0 && estoque >= 0) {
                        String nome = campos.get(1);
                        PRODUTOS.add(new Produtos.Produto(codigo, nome, preco, estoque));
                        maiorCodigo = Math.max(maiorCodigo, codigo);
                    } else {
                        System.out.println("Linha de produto ignorada por estar inválida: " + linha);
                    }
                } else {
                    System.out.println("Linha de produto ignorada por estar inválida: " + linha);
                }
            }

            proximoCodigoProduto = maiorCodigo + 1;
        }
    }

    static void carregarClientes() throws IOException {

        try (BufferedReader leitor = Files.newBufferedReader(ARQUIVO_CLIENTES, StandardCharsets.UTF_8)) {
            String linha;
            boolean primeiraLinha = true;

            while ((linha = leitor.readLine()) != null) {

                if (primeiraLinha) {
                    primeiraLinha = false;
                    if (linha.toLowerCase().startsWith("cpf;")) continue;
                }

                if (linha.isBlank()) continue;

                List<String> campos = dividirCsv(linha);
                if (campos.size() != 4) {
                    System.out.println("Linha de cliente ignorada por estar inválida: " + linha);
                    continue;
                }

                String cpf = campos.get(0);
                if (cpf.length() == 11 && Clientes.buscarPorCpf(cpf) == null) {
                    CLIENTES.add(new Cliente(cpf, campos.get(1), campos.get(2), campos.get(3)));
                } else {
                    System.out.println("Linha de cliente ignorada por estar inválida: " + linha);
                }
            }
        }
    }

    static void salvarDados() {

        if (DadosMercado.salvarProdutos()) {
            System.out.println("Produtos salvos com sucesso!");
        } else {
            System.out.println("Não foi possível salvar os produtos.");
        }

        salvarClientes();
    }

    static boolean salvarProdutos() {

        try (BufferedWriter escritor = Files.newBufferedWriter(ARQUIVO_PRODUTOS, StandardCharsets.UTF_8,
                StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING)) {

            escritor.write("codigo;nome;preco;estoque");
            escritor.newLine();

            for (Produtos.Produto produto : PRODUTOS) {
                escritor.write(produto.codigo + ";" + escapar(produto.nome) + ";"
                        + produto.preco + ";" + produto.estoque);
                escritor.newLine();
            }

            return true;

        } catch (IOException e) {
            System.out.println("Erro ao salvar produtos: " + e.getMessage());
            return false;
        }
    }

    static void salvarClientes() {
        try (BufferedWriter escritor = Files.newBufferedWriter(ARQUIVO_CLIENTES, StandardCharsets.UTF_8,
                StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING)) {

            escritor.write("cpf;nome;telefone;email");
            escritor.newLine();

            for (Cliente cliente : CLIENTES) {
                escritor.write(cliente.cpf + ";" + escapar(cliente.nome) + ";"
                        + escapar(cliente.telefone) + ";" + escapar(cliente.email));
                escritor.newLine();
            }
        } catch (IOException e) {
            System.out.println("Erro ao salvar clientes: " + e.getMessage());
        }
    }

    static String escapar(String valor) {
        if (valor == null) return "";
        return "\"" + valor.replace("\"", "\"\"") + "\"";
    }

    static List<String> dividirCsv(String linha) {

        ArrayList<String> campos = new ArrayList<>();
        StringBuilder campo = new StringBuilder();
        boolean entreAspas = false;

        for (int i = 0; i < linha.length(); i++) {

            char caractere = linha.charAt(i);

            if (caractere == '"') {
                if (entreAspas && i + 1 < linha.length() && linha.charAt(i + 1) == '"') {
                    campo.append('"');
                    i++;
                } else {
                    entreAspas = !entreAspas;
                }
            } else if (caractere == ';' && !entreAspas) {
                campos.add(campo.toString());
                campo.setLength(0);
            } else {
                campo.append(caractere);
            }
        }

        campos.add(campo.toString());
        return campos;
    }
}
