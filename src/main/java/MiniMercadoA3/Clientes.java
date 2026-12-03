package MiniMercadoA3;

public class Clientes {
    static void opcaoClientes() {
        boolean repetir = true;
        while (repetir) {
            System.out.println("""

                    {==========} CLIENTES {==========}
                    1 - Cadastrar cliente
                    2 - Listar clientes
                    3 - Buscar cliente
                    4 - Alterar cliente
                    5 - Remover cliente
                    0 - Voltar
                    """);
            System.out.print("Escolha uma opção: ");
            switch (Main.scanner.nextLine().trim()) {
                case "1" -> cadastrarCliente();
                case "2" -> listarClientes();
                case "3" -> buscarCliente();
                case "4" -> alterarCliente();
                case "5" -> removerCliente();
                case "0" -> repetir = false;
                default -> System.out.println("Opção inválida.");
            }
        }
    }

    static void cadastrarCliente() {
        System.out.println("\n{==========} CADASTRAR CLIENTE {==========}");
        String cpf = lerCpfNovo();
        String nome = lerNome("Nome: ");
        String telefone = lerTelefoneNovo();
        String email = lerEmailNovo();

        DadosMercado.CLIENTES.add(new Cliente(cpf, nome, telefone, email));
        DadosMercado.salvarClientes();
        System.out.println("Cliente cadastrado com sucesso!");
        Main.pausar();
    }

    static String lerCpfNovo() {
        while (true) {
            System.out.print("CPF (somente números): ");
            String cpf = Main.scanner.nextLine().replaceAll("\\D", "");

            if (cpf.length() != 11) {
                System.out.println("O CPF deve conter 11 dígitos.");
            } else if (buscarPorCpf(cpf) != null) {
                System.out.println("Já existe um cliente cadastrado com esse CPF.");
            } else {
                return cpf;
            }
        }
    }

    static String lerTelefoneNovo() {
        while (true) {
            System.out.print("Telefone (somente números, com DDD): ");
            String telefone = Main.scanner.nextLine().replaceAll("\\D", "");

            if (telefone.length() != 11) {
                System.out.println("O número deve conter 11 dígitos.");
            } else if (buscarPorTelefone(telefone) != null) {
                System.out.println("Já existe um cliente cadastrado com esse número.");
            } else {
                return telefone;
            }
        }
    }

    static String lerEmailNovo() {
        while (true) {
            System.out.print("Email: ");
            String email = Main.scanner.nextLine();

            if (email.contains("@") && (email.contains(".com") || email.contains(".org") || email.contains(".net"))) {
                return email;
            } else if (buscarPorEmail(email) != null) {
                System.out.println("Já existe um cliente cadastrado com esse email.");
            } else {
                System.out.println("O email deve conter \"@\" e um final válido.");
            }
        }
    }

    static String lerNome(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String nome = Main.scanner.nextLine().trim();
            if (!nome.isBlank()) return nome;
            System.out.println("Este campo não pode ficar vazio.");
        }
    }

    static void listarClientes() {
        System.out.println("\n{==========} LISTA DE CLIENTES {==========}");
        if (DadosMercado.CLIENTES.isEmpty()) {
            System.out.println("Ainda não existem clientes cadastrados.");
        } else {
            for (Cliente cliente : DadosMercado.CLIENTES) exibirCliente(cliente);
        }
        Main.pausar();
    }

    static void buscarCliente() {
        Cliente cliente = localizarCliente();
        if (cliente != null) exibirCliente(cliente);
        Main.pausar();
    }

    static void alterarCliente() {
        Cliente cliente = localizarCliente();
        if (cliente == null) {
            Main.pausar();
            return;
        }

        boolean repetir = true;
        while (repetir) {

            System.out.println("""
                    1 - Nome
                    2 - Telefone
                    3 - Email
                    0 - Concluir
                    """);
            System.out.print("O que deseja alterar? ");

            switch (Main.scanner.nextLine().trim()) {

                case "1" -> cliente.nome = lerNome("Novo nome: ");
                case "2" -> {
                    System.out.print("Novo telefone: ");
                    cliente.telefone = Main.scanner.nextLine().trim();
                }
                case "3" -> {
                    System.out.print("Novo email: ");
                    cliente.email = Main.scanner.nextLine().trim();
                }
                case "0" -> repetir = false;
                default -> System.out.println("Opção inválida.");
            }
        }
        DadosMercado.salvarClientes();
        System.out.println("Cliente atualizado com sucesso.");
    }

    static void removerCliente() {
        Cliente cliente = localizarCliente();
        if (cliente != null && Main.confirmar("Deseja remover o cliente " + cliente.nome + "?")) {
            DadosMercado.CLIENTES.remove(cliente);
            DadosMercado.salvarClientes();
            System.out.println("Cliente removido com sucesso.");
        }
        Main.pausar();
    }

    static Cliente localizarCliente() {
        if (DadosMercado.CLIENTES.isEmpty()) {
            System.out.println("Não há clientes cadastrados.");
            return null;
        }
        System.out.print("Digite o CPF do cliente: ");
        String cpf = Main.scanner.nextLine().replaceAll("\\D", "");
        Cliente cliente = buscarPorCpf(cpf);
        if (cliente == null) System.out.println("Cliente não encontrado.");
        return cliente;
    }

    static Cliente buscarPorCpf(String cpf) {
        for (Cliente cliente : DadosMercado.CLIENTES) {
            if (cliente.cpf.equals(cpf)) return cliente;
        }
        return null;
    }

    static Cliente buscarPorTelefone(String telefone) {
        for (Cliente cliente : DadosMercado.CLIENTES) {
            if (cliente.telefone.equals(telefone)) return cliente;
        }
        return null;
    }

    static Cliente buscarPorEmail(String email) {
        for (Cliente cliente : DadosMercado.CLIENTES) {
            if (cliente.email.equals(email)) return cliente;
        }
        return null;
    }

    static void exibirCliente(Cliente cliente) {
        System.out.printf("CPF: %s | Nome: %s | Telefone: %s | Email: %s%n",
                cliente.cpf, cliente.nome, cliente.telefone, cliente.email);
    }
}
