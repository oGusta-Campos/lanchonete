import java.text.NumberFormat;
import java.util.InputMismatchException;
import java.util.Locale;
import java.util.Scanner;

enum TipoPedido {
    URGENTE,
    PRIORITARIO,
    NORMAL
}

class Pedido {
    int id_pedido;
    String nome_cliente;
    String item;
    int quantidade;
    double valor;
    TipoPedido tipo;
    Pedido proximo;

    public Pedido(int id_pedido, String nome_cliente, String item, int quantidade, double valor, TipoPedido tipo) {
        this.id_pedido = id_pedido;
        this.nome_cliente = nome_cliente;
        this.item = item;
        this.quantidade = quantidade;
        this.valor = valor;
        this.tipo = tipo;
    }

    private String formatarValor(double val) {
        return NumberFormat.getCurrencyInstance(new Locale("pt", "BR")).format(val);
    }

    @Override
    public String toString() {
        return String.format(
            "[ID: %d | Cliente: %s | Item: %s (x%d) | Valor: %s | Tipo: %s]",
            id_pedido, nome_cliente, item, quantidade, formatarValor(this.valor), tipo
        );
    }
}

class ListaPedidos {
    private Pedido cabeca;
    private Pedido cauda;
    private int tamanho;

    public int getTamanho() {
        return this.tamanho;
    }

    public boolean estaVazia() {
        return this.tamanho == 0;
    }

    public Pedido getCabeca() {
        return this.cabeca;
    }

    public Pedido getCauda() {
        return this.cauda;
    }

    public Pedido buscarPorId(int id) {
        Pedido atual = this.cabeca;
        while (atual != null) {
            if (atual.id_pedido == id) {
                return atual;
            }
            atual = atual.proximo;
        }
        return null;
    }

    public Pedido buscarPorPosicao(int pos) {
        if (pos < 0 || pos >= this.tamanho) {
            return null;
        }

        Pedido atual = this.cabeca;
        for (int i = 0; i < pos; i++) {
            atual = atual.proximo;
        }
        return atual;
    }
    
    public boolean adicionarPedido(Pedido novoPedido) {
        if (buscarPorId(novoPedido.id_pedido) != null) {
            System.out.println("\nERRO: Pedido com ID " + novoPedido.id_pedido + " já existe. Pedido rejeitado.");
            return false;
        }

        switch (novoPedido.tipo) {
            case URGENTE:
                novoPedido.valor *= 1.20;
                inserirNoInicio(novoPedido);
                break;
            case PRIORITARIO:
                novoPedido.valor *= 1.10;
                inserirNoMeio(novoPedido);
                break;
            case NORMAL:
                inserirNoFim(novoPedido);
                break;
        }
        System.out.println("\nSUCESSO: Pedido " + novoPedido.id_pedido + " (" + novoPedido.tipo + ") adicionado.");
        return true;
    }

    private void inserirNoInicio(Pedido novoPedido) {
        if (estaVazia()) {
            this.cabeca = novoPedido;
            this.cauda = novoPedido;
        } else {
            novoPedido.proximo = this.cabeca;
            this.cabeca = novoPedido;
        }
        this.tamanho++;
    }

    private void inserirNoFim(Pedido novoPedido) {
        if (estaVazia()) {
            inserirNoInicio(novoPedido);
        } else {
            this.cauda.proximo = novoPedido;
            this.cauda = novoPedido;
            this.tamanho++;
        }
    }

    private void inserirNoMeio(Pedido novoPedido) {
        int posMeio = this.tamanho / 2;
        
        if (posMeio == 0) {
            inserirNoInicio(novoPedido);
        } else {
            Pedido anterior = buscarPorPosicao(posMeio - 1);
            novoPedido.proximo = anterior.proximo;
            anterior.proximo = novoPedido;
            this.tamanho++;
        }
    }

    public Pedido removerDoInicio() {
        if (estaVazia()) {
            System.out.println("\nERRO: Não há pedidos para remover do início.");
            return null;
        }

        Pedido pedidoRemovido = this.cabeca;
        this.cabeca = this.cabeca.proximo;
        this.tamanho--;

        if (this.tamanho == 0) {
            this.cauda = null;
        }

        pedidoRemovido.proximo = null;
        return pedidoRemovido;
    }

    public Pedido removerDoFim() {
        if (estaVazia()) {
            System.out.println("\nERRO: Não há pedidos para remover do fim.");
            return null;
        }

        if (this.tamanho == 1) {
            return removerDoInicio();
        }

        Pedido penultimo = buscarPorPosicao(this.tamanho - 2);
        Pedido pedidoRemovido = this.cauda;
        this.cauda = penultimo;
        this.cauda.proximo = null;
        this.tamanho--;
        
        return pedidoRemovido;
    }

    public Pedido removerPorPosicao(int k) {
        if (k < 0 || k >= this.tamanho) {
            System.out.println("\nERRO: Posição " + k + " é inválida para remoção.");
            return null;
        }

        if (k == 0) {
            return removerDoInicio();
        }

        if (k == this.tamanho - 1) {
            return removerDoFim();
        }

        Pedido anterior = buscarPorPosicao(k - 1);
        Pedido pedidoRemovido = anterior.proximo;
        anterior.proximo = pedidoRemovido.proximo;
        pedidoRemovido.proximo = null;
        this.tamanho--;
        
        return pedidoRemovido;
    }

    public void imprimirLista() {
        if (estaVazia()) {
            System.out.println("\n--- A fila de pedidos está VAZIA ---");
            return;
        }

        System.out.println("\n--- Fila de Pedidos Atual (Total: " + this.tamanho + ") ---");
        Pedido atual = this.cabeca;
        int i = 0;
        while (atual != null) {
            System.out.println(i + ". " + atual.toString());
            atual = atual.proximo;
            i++;
        }
        System.out.println("----------------------------------------------");
    }
}

public class Main {

    private static Scanner scanner = new Scanner(System.in);
    private static ListaPedidos lanchonete = new ListaPedidos();

    public static void main(String[] args) {
        int opcao = 0;

        while (opcao != 9) {
            exibirMenu();
            try {
                opcao = scanner.nextInt();
                scanner.nextLine();

                switch (opcao) {
                    case 1:
                        adicionarPedidoInterativo(TipoPedido.NORMAL);
                        break;
                    case 2:
                        adicionarPedidoInterativo(TipoPedido.URGENTE);
                        break;
                    case 3:
                        adicionarPedidoInterativo(TipoPedido.PRIORITARIO);
                        break;
                    case 4:
                        atenderPedido();
                        break;
                    case 5:
                        cancelarUltimoPedido();
                        break;
                    case 6:
                        cancelarPedidoEspecifico();
                        break;
                    case 7:
                        lanchonete.imprimirLista();
                        break;
                    case 8:
                        buscarPedidoPorId();
                        break;
                    case 9:
                        System.out.println("\nEncerrando o sistema. Até logo!");
                        break;
                    default:
                        System.out.println("\nOpção inválida. Tente novamente.");
                }
            } catch (InputMismatchException e) {
                System.out.println("\nERRO: Entrada inválida. Por favor, digite um número.");
                scanner.nextLine();
                opcao = 0;
            }
        }
        
        scanner.close();
    }

    private static void exibirMenu() {
        System.out.println("\n--- Gestão de Pedidos Lanchonete ---");
        System.out.println("1. Adicionar Pedido (Normal)");
        System.out.println("2. Adicionar Pedido (URGENTE - +20%)");
        System.out.println("3. Adicionar Pedido (Prioritário - +10%)");
        System.out.println("4. Atender Próximo Pedido");
        System.out.println("5. Cancelar Último Pedido da Fila");
        System.out.println("6. Cancelar Pedido por Posição");
        System.out.println("7. Ver Fila de Pedidos");
        System.out.println("8. Buscar Pedido por ID");
        System.out.println("9. Sair");
        System.out.print("Escolha uma opção: ");
    }

    private static void adicionarPedidoInterativo(TipoPedido tipo) {
        try {
            System.out.println("\n--- Adicionando Pedido " + tipo + " ---");
            System.out.print("Digite o ID do pedido: ");
            int id = scanner.nextInt();
            scanner.nextLine(); 

            System.out.print("Digite o Nome do Cliente: ");
            String nome = scanner.nextLine();

            System.out.print("Digite o Item: ");
            String item = scanner.nextLine();

            System.out.print("Digite a Quantidade: ");
            int qtd = scanner.nextInt();

            System.out.print("Digite o Valor Base (ex: 20,50): ");
            double valor = scanner.nextDouble();
            scanner.nextLine(); 

            Pedido novoPedido = new Pedido(id, nome, item, qtd, valor, tipo);
            lanchonete.adicionarPedido(novoPedido);

        } catch (InputMismatchException e) {
            System.out.println("\nERRO: Entrada inválida para números (ID, Qtd ou Valor). O pedido foi cancelado.");
            System.out.println("Lembre-se de usar VÍRGULA para o valor (ex: 20,50).");
            if(scanner.hasNextLine()) {
                scanner.nextLine(); 
            }
        }
    }

    private static void atenderPedido() {
        Pedido atendido = lanchonete.removerDoInicio();
        if (atendido != null) {
            System.out.println("\nPedido atendido e removido da fila:");
            System.out.println(atendido);
        }
    }

    private static void cancelarUltimoPedido() {
        Pedido cancelado = lanchonete.removerDoFim();
        if (cancelado != null) {
            System.out.println("\nÚltimo pedido da fila foi cancelado:");
            System.out.println(cancelado);
        }
    }

    private static void cancelarPedidoEspecifico() {
        try {
            System.out.print("\nDigite a POSIÇÃO do pedido a cancelar (0 é o primeiro): ");
            int pos = scanner.nextInt();
            scanner.nextLine(); 

            Pedido cancelado = lanchonete.removerPorPosicao(pos);
            if (cancelado != null) {
                System.out.println("\nPedido da posição " + pos + " foi cancelado:");
                System.out.println(cancelado);
            }
        } catch (InputMismatchException e) {
            System.out.println("\nERRO: Posição deve ser um número.");
            scanner.nextLine();
        }
    }

    private static void buscarPedidoPorId() {
        try {
            System.out.print("\nDigite o ID do pedido a buscar: ");
            int id = scanner.nextInt();
            scanner.nextLine();

            Pedido encontrado = lanchonete.buscarPorId(id);
            if (encontrado != null) {
                System.out.println("\nPedido encontrado:");
                System.out.println(encontrado);
            } else {
                System.out.println("\nPedido com ID " + id + " não encontrado na fila.");
            }
        } catch (InputMismatchException e) {
            System.out.println("\nERRO: ID deve ser um número.");
            scanner.nextLine();
        }
    }
}