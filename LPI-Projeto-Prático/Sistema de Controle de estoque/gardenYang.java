import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;
import java.util.Locale;

public class gardenYang 
{
    //Métodos auxiliares
    public static int buscarMudaPorCodigo(
        String[] codigos,
        int totalCadastrado,
        String codigoBusca
    ) {   
        for(int atual = 0; atual < totalCadastrado; atual++) {
            if(codigos[atual].equals(codigoBusca)) {
                return atual;
            }
        }
        return -1;
    }

    public static String definirCategoria(int codigoCategoria) {
        switch(codigoCategoria) {
            case 1:
                return "Frutíferas";
            case 2:
                return "Ornamentais";
            case 3:
                return "Florestais e Nativas";
            case 4:
                return "Silviculturais";
            default:
                return "Categoria desconhecida !";
        }
    }

    public static boolean validarCodigoMuda(String codigo)
    {
        try {
            if(codigo == null) {
                return false;
            }

            String[] divisaoAnalitica = codigo.split("-");

            if(divisaoAnalitica.length != 2) {
                return false;
            }
                
            String sigla = divisaoAnalitica[0];

            if(divisaoAnalitica[1].length() != 3) {
                return false;
            }

            int numero = Integer.parseInt(divisaoAnalitica[1]);

            //Validação do código
            if(sigla.equals("MUD") && numero >= 1 && numero<= 999) {
                return true;
            } else {
                return false;
            }

        } catch(NumberFormatException e) {
            return false;
        }
    }

    public static void executarCadastroMuda(
        Scanner input,
        String[] codigos,
        String[] nomes,
        String[] categorias,
        int[] quantidades,
        String[] descricoes,
        double[] precosUnitarios,
        boolean[] ativos,
        String[] motivosInativacao,
        int[] totalCadastrado
    ) {
        System.out.println("\n--- CADASTRO DE MUDA DE ÁRVORE ---");
        //Entrada de dados
        System.out.print("Digite o código neste formato (ex: MUD-001): ");
        String codigoDigitado = input.nextLine();
        System.out.print("Digite o nome da muda: ");
        String nomeMuda = input.nextLine();
        
        System.out.println("1 - Frutíferas | 2-Ornamentais | 3 - Florestais e Nativas | 4 - Silviculturais");
        System.out.print("Digite a categoria acima: ");
        int categoriaSelecionada = input.nextInt();
        input.nextLine(); //Limpar buffer;

        System.out.print("Descreve a muda: ");
        String descricaoDigitado = input.nextLine();
        System.out.print("Digite o preço unitário: ");
        double precoUnitario = input.nextDouble();
        input.nextLine();

        if(cadastrarMuda(
            codigos,
            nomes, 
            categorias, 
            quantidades, 
            descricoes, 
            precosUnitarios,
            ativos,
            motivosInativacao, 
            totalCadastrado[0],
            codigoDigitado,
            categoriaSelecionada,
            nomeMuda,
            descricaoDigitado,
            precoUnitario
        )) {
            totalCadastrado[0]++;
            System.out.println("Muda cadastrada com sucesso!");
            if(salvarMudas(
                "mudas.txt",
                codigos, 
                nomes, 
                categorias, 
                quantidades,
                descricoes,
                precosUnitarios,
                ativos,
                motivosInativacao,
                totalCadastrado[0]
            )) {
                System.out.println("Dados salvos com sucesso !");
            } else {
                System.out.println("Erro ao salvar os dados !");
            }
        } else {
            System.out.println("Não foi possível realizar o cadastro.");
        }

        if(salvarMudas(
            "mudas.txt",
            codigos, 
            nomes, 
            categorias, 
            quantidades,
            descricoes,
            precosUnitarios,
            ativos,
            motivosInativacao,
            totalCadastrado[0]
        )) {
            System.out.println("Dados salvos com sucesso !");
        } else {
            System.out.println("Erro ao salvar os dados !");
        }
    }

    //Métodos da funcionalidade
    public static void consultarMuda(
        String[] codigos,
        String[] nomes,
        String[] categorias,
        int[] quantidades,
        String[] descricoes,
        double[] precosUnitarios,
        boolean[] ativos,
        String[] motivosInativacao,
        int totalCadastrado,
        String codigoBusca
    ) {
        if(validarCodigoMuda(codigoBusca) == false) {
            return;
        }

        int indice = buscarMudaPorCodigo(codigos, totalCadastrado, codigoBusca);

        if(indice == -1) {
            System.out.println("Não existe o cadstro mencionado !");
            return;
        }
        
        System.out.println("\n=====================================");
        System.out.println("       INFORMAÇÕES ENCONTRADAS       ");
        System.out.println("=====================================");
        //exibição de dados
        System.out.println("Código: " + codigos[indice]);
        System.out.println("Nome popular: " + nomes[indice]);
        System.out.println("Categoria: " + categorias[indice]);
        System.out.println("Quantidade atual: " + quantidades[indice]);
        System.out.println("Descrição: " + descricoes[indice]);
        System.out.printf("Preço unitário: R$ %.2f%n", precosUnitarios[indice]);
        
        if(ativos[indice]) {
            System.out.println("Status: Ativo");
        } else {
            System.out.println("Status: Inativo");
            System.out.println("Motivo: " + motivosInativacao[indice]);
        }
    }

    public static boolean cadastrarMuda(
        String[] codigos,
        String[] nomes,
        String[] categorias,
        int[] quantidades,
        String[] descricoes,
        double[] precosUnitarios,
        boolean[] ativos,
        String[] motivosInativacao,
        int totalCadastrado,
        String codigo,
        int codigoCategoria,
        String nome,
        String descricao,
        double precoUnitario 
    ) {
        //Verificar o espaço da memória principal do sistema com limite de 999
        if(totalCadastrado >= codigos.length) {
            return false;
        }
        
        boolean codigoValido = validarCodigoMuda(codigo);

        int indice = buscarMudaPorCodigo(codigos, totalCadastrado, codigo);

        //Rejeitar cadastro que não cumpriu com as duas últimas variáveis
        if(codigoValido == false || indice != -1) {
            return false;
        }

        String categoriaDefinida = definirCategoria(codigoCategoria);

        if(categoriaDefinida.equals("Categoria desconhecida !")) {
            return false;
        }

        if(nome == null || nome.trim().isEmpty()) {
            return false;
        }

        if(descricao == null || descricao.trim().isEmpty()) {
            return false;
        }

        if(precoUnitario <= 0.00) {
            return false;
        }

        //Armazenar os dados
        int posicao = totalCadastrado;

        codigos[posicao] = codigo;
        nomes[posicao] = nome.trim();
        categorias[posicao] = categoriaDefinida;
        quantidades[posicao] = 0;
        descricoes[posicao] = descricao.trim();
        precosUnitarios[posicao] = precoUnitario;
        ativos[posicao] = true;
        motivosInativacao[posicao] = "";

        return true;
    }

    public static void inativarMuda(
        Scanner input,
        String[] codigos,
        boolean[] ativos,
        String[] motivosInativacao,
        String[] nomes,
        String[] categorias,
        int[] quantidades,
        String[] descricoes,
        double[] precosUnitarios,
        int totalCadastrado,
        String codigoBusca
    ) {
        int buscaDoCodigo = buscarMudaPorCodigo(
            codigos, 
            totalCadastrado, 
            codigoBusca
        );

        if(buscaDoCodigo == -1) {
            System.out.println("Muda não encontrada !");
            return;
        }

        if(ativos[buscaDoCodigo] == false) {
            System.out.println("Esta muda já está inativa !");
            return;
        }

        System.out.println("1 - Infecção | 2 - Desmatamento");
        System.out.print("Selecione o motivo da inativação: ");
        int seleciona = input.nextInt();
        input.nextLine();

        switch(seleciona) {
            case 1:
                motivosInativacao[buscaDoCodigo] = "Infecção";
                ativos[buscaDoCodigo] = false;
                break;
            case 2:
                motivosInativacao[buscaDoCodigo] = "Desmatamento";
                ativos[buscaDoCodigo] = false;
                break;
            default:
                System.out.println("Opção inválida !");
                return;
        }
        
        if(salvarMudas(
            "mudas.txt", 
            codigos, 
            nomes, 
            categorias, 
            quantidades, 
            descricoes, 
            precosUnitarios, 
            ativos, 
            motivosInativacao, 
            totalCadastrado
        )) {
            System.out.println("Dados salvos com sucesso !");
        } else {
            System.out.println("Erro ao salvar os dados !");
        }
    }

    public static void alterarMuda(
        Scanner input,
        String[] codigos,
        String[] nomes,
        String[] categorias,
        int[] quantidades,
        String[] descricoes,
        double[] precosUnitarios,
        boolean[] ativos,
        String[] motivosInativacao,
        int totalCadastrado,
        String codigoBusca
    ) {
        int buscaDoCodigo = buscarMudaPorCodigo(
            codigos, 
            totalCadastrado, 
            codigoBusca
        );

        boolean alteracaoRealizada = false;
        if(buscaDoCodigo == -1) {
            System.out.println("Muda não encontrada !");
            return;
        } else {
            if(!ativos[buscaDoCodigo]) {
                System.out.println("\nA muda está inativa !");
                System.out.println("1 - Reativar muda | 0 - Cancelar");
                System.out.print("Digite uma opção: ");
                int opcao = input.nextInt();
                input.nextLine();

                switch(opcao) {
                    case 1:
                        if(anexarMovimentacao(
                            "movimentacoes.txt", 
                            codigos[buscaDoCodigo], 
                            nomes[buscaDoCodigo], 
                            "REATIVACAO", 
                            0, 
                            0
                        )) {
                            ativos[buscaDoCodigo] = true;
                            quantidades[buscaDoCodigo] = 0;
                            motivosInativacao[buscaDoCodigo] = "";
                            alteracaoRealizada = true;
                            System.out.println("MUda reativada com sucesso !");
                        } else {
                            System.out.println("Erro ao registrar a reativação !");
                        }
                        break;
                    case 0:
                        break;
                    default:
                        System.out.println("Opção inválida !");
                        break;
                }
            } else{
                int opcao;
                do { 
                    System.out.println("\n--- ALTERAR INFORMAÇÕES DA MUDA ---");
                    System.out.println("1 - Alterar nome popular");
                    System.out.println("2 - Alterar categoria");
                    System.out.println("3 - Alterar descrição");
                    System.out.println("4 - Alterar preço unitário");
                    System.out.println("0 - Voltar");
                    
                    System.out.print("Digite uma opção: ");
                    opcao = input.nextInt();
                    input.nextLine();

                    switch(opcao) {
                        case 1:
                            System.out.print("Digite o nome: ");
                            String nome = input.nextLine().trim();

                            if(nome.isEmpty()) {
                                System.out.println("O nome não pode estar vázio");
                            } else {
                                nomes[buscaDoCodigo] = nome;
                                alteracaoRealizada = true;
                                System.out.println("Nome alterado com sucesso !");
                            }
                            break;
                        case 2:
                            System.out.println("1 - Frutíferas | 2-Ornamentais | 3 - Florestais e Nativas | 4 - Silviculturais");
                            System.out.print("Digite a categoria: ");
                            int codigoCategoria = input.nextInt();
                            input.nextLine();

                            String novaCategoria = definirCategoria(codigoCategoria);
                            if(novaCategoria.equals("Categoria desconhecida !")) {
                                System.out.println("Categoria inválida !");
                            } else {
                                categorias[buscaDoCodigo] = novaCategoria;
                                alteracaoRealizada = true;
                                System.out.println("Categoria alterada com sucesso !");
                            }
                            break;
                        case 3:
                            System.out.print("Digite a descrição: ");
                            String descricao = input.nextLine().trim();

                            if(descricao.isEmpty()) {
                                System.out.println("A descrição não pode estar vazia");
                            } else {
                                descricoes[buscaDoCodigo] = descricao;
                                alteracaoRealizada = true;
                                System.out.println("Descrição alterada com sucesso !");
                            }
                            break;
                        case 4:
                            System.out.print("Digite o preço: ");
                            double preco = input.nextDouble();
                            input.nextLine();

                            if(preco > 0.00) {
                                precosUnitarios[buscaDoCodigo] = preco;
                                alteracaoRealizada = true;
                                System.out.println("Preço alterado com sucesso !");
                            } else {
                                System.out.println("O preço não pode estar igual ou abaixo de zero !");
                            }
                            break;
                        case 0:
                            System.out.println("Voltando ao menu principal...");
                            break;
                        default:
                            System.out.println("Opção inválida !");
                            break;
                    }
                } while(opcao != 0);
            }
        }
        if(alteracaoRealizada) {
            if(salvarMudas(
                "mudas.txt", 
                codigos, 
                nomes, 
                categorias, 
                quantidades, 
                descricoes, 
                precosUnitarios, 
                ativos, 
                motivosInativacao, 
                totalCadastrado
            )) {
                System.out.println("Dados salvos com sucesso !");
            } else {
                System.out.println("Erro ao salvar os dados !");
            }
        }
    }

    public static boolean registrarMovimentacao(
        Scanner input,
        String[] codigos,
        String[] nomes,
        int[] quantidades,
        boolean[] ativos,
        int totalCadastrado,
        String codigoBusca,
        int[][] matrizEntradas,
        int[][] matrizVendas,
        int[][] matrizPrejuizos
    ) {
        int indice = buscarMudaPorCodigo(
            codigos, 
            totalCadastrado, 
            codigoBusca
        );

        if(indice == -1) {
            System.out.println("Muda não encontrada !");
            return false;
        }

        if(!ativos[indice]) {
            System.out.println("Muda inativada !");
            return false;
        }

        int opcao;
        int tipoMovimentacao = 0;
        int quantidadeMovimentada = 0;

        System.out.println("\n======= Registrar Movimentação =======");
        
        System.out.println("1 - Entrada | 2 - Venda | 3 - Prejuizo");
        System.out.print("Escolha uma opção: ");
        opcao = input.nextInt();
        input.nextLine();

        switch(opcao) {
            case 1:
                System.out.print("Digite a quantidade: ");
                int qtdEntrada = input.nextInt();

                if(qtdEntrada > 0) {
                    tipoMovimentacao = 1;
                    quantidadeMovimentada = qtdEntrada;
                } else {
                    System.out.println("Quantidade inválida !");
                    return false;
                }
                break;
            case 2:
                System.out.print("Digite a quantidade: ");
                int qtdVenda = input.nextInt();

                if(qtdVenda > 0 && qtdVenda <= quantidades[indice]) {
                    tipoMovimentacao = 2;
                    quantidadeMovimentada = qtdVenda;
                } else {
                    System.out.println("Quantidade inválida !");
                    return false;
                }
                break;
            case 3:
                System.out.print("Digite a quantidade: ");
                int qtdPrejuizo = input.nextInt();

                if(qtdPrejuizo > 0 && qtdPrejuizo <= quantidades[indice]) {
                    tipoMovimentacao = 3;
                    quantidadeMovimentada = qtdPrejuizo;
                } else {
                    System.out.println("Quantidade inválida !");
                    return false;
                }
                break;
            default:
                System.out.println("Opção inválida !");
                return false;
        }
        int mes;
        System.out.print("Digite o mês (1 a 12): ");
        mes = input.nextInt();
        input.nextLine();

        if(mes < 1 || mes > 12) {
            System.out.println("Mês inválido !");
            return false;
        }
        String tipoTexto = "";
        switch(tipoMovimentacao) {
            case 1:
                tipoTexto = "ENTRADA";
                break;
            case 2:
                tipoTexto = "VENDA";
                break;
            case 3:
                tipoTexto = "PREJUIZO";
                break;
            default:
                System.out.println("Tipo de movimentação inválida !");
                return false;
        }

        if(!anexarMovimentacao(
            "movimentacoes.txt",
            codigoBusca,
            nomes[indice], 
            tipoTexto, 
            quantidadeMovimentada, 
            mes
        )) {
            System.out.println("Erro ao salvar movimentação");
            return false;
        }

        //Para definir a quantidade de acordo com a situação de movimentação
        switch(tipoMovimentacao) {
            case 1:
                matrizEntradas[indice][mes - 1] += quantidadeMovimentada;
                quantidades[indice] += quantidadeMovimentada;
                System.out.println("Entrada registrada com sucesso !");
                break;
            case 2:
                matrizVendas[indice][mes - 1] += quantidadeMovimentada;
                quantidades[indice] -= quantidadeMovimentada;
                System.out.println("Venda registrada com sucesso !");
                break;
            case 3:
                matrizPrejuizos[indice][mes - 1] += quantidadeMovimentada;
                quantidades[indice] -= quantidadeMovimentada;
                System.out.println("Prejuizo registrado com sucesso !");
                break;
            default:
                System.out.println("Tipo de movimentação inválida !");
                return false;
        }
        System.out.println("Estoque atual: " + quantidades[indice]);
        return true;
    }

    public static void exibirMatrizMovimentacao(
        String[] codigos,
        String[] nomes,
        int totalCadastrado,
        int[][] matriz,
        String titulo
    ) {
        String[] meses = {
            "JAN", "FEV", "MAR", "ABR",
            "MAI", "JUN", "JUL", "AGO",
            "SET", "OUT", "NOV", "DEZ"
        };

        int[] totalMensal = new int[12];

        System.out.printf("\nGARDENYANG - MATRIZ DE %s MENSAIS%n", titulo);
        System.out.print("CÓDIGO | ESPÉCIE | ");
        for(int atual = 0; atual < meses.length; atual++) {
            System.out.printf("%s | ", meses[atual]);
        }
        System.out.print("TOTAL");
        System.out.println();

        for(int i = 0; i < totalCadastrado; i++) {
            System.out.printf("%-10s | %-18s | ", codigos[i], nomes[i]);
            int totalMuda = 0;
            for(int j = 0; j < meses.length; j++) {
                System.out.printf("%5d | ", matriz[i][j]);
                totalMuda += matriz[i][j];
            }
            System.out.printf("%s%n", totalMuda);
        }

        for(int j = 0; j < meses.length; j++) {
            for(int i = 0; i < totalCadastrado; i++) {
                totalMensal[j] += matriz[i][j];
            }
        }

        int totalGeral = 0;
        System.out.print("TOTAL MENSAL | ");
        for(int j = 0; j < meses.length; j++) {
            System.out.printf("%d | ", totalMensal[j]);
            totalGeral += totalMensal[j];
        }
        System.out.printf("TOTAL GERAL: %d%n", totalGeral);
    }
    public static void listarTodasMudas(String[] nomes, int totalCadastrado) {
        System.out.println("\n--- Lista de Todas as Mudas de Árvores ---");
        
        if(totalCadastrado == 0) {
            System.out.println("Nenhuma muda cadastrada.");
            return;
        }
        
        for(int atual = 0; atual < totalCadastrado; atual++) {
            System.out.println((atual + 1) + " - " + nomes[atual]);
        }
    }

    //Método Main
    public static void main(String[] args) 
    {
        Scanner input = new Scanner(System.in);
        input.useLocale(Locale.US);
        //Armazenadores
        String[] nomes = new String[999];
        String[] codigos = new String[999];
        String[] categorias = new String[999];
        int[] quantidades = new int[999];
        String[] descricoes = new String[999];
        double[] precosUnitarios = new double[999];
        boolean[] ativos = new boolean[999];
        String[] motivosInativacao = new String[999];

        //Matriz de venda
        int[][] matrizEntradas = new int[999][12];
        int[][] matrizVendas = new int[999][12];
        int[][] matrizPrejuizos = new int[999][12];

        int[] totalCadastrado = {0};

        boolean carregamentoConcluido = carregarDados(
            "mudas.txt",
            codigos,
            nomes,
            categorias,
            quantidades,
            descricoes,
            precosUnitarios,
            ativos,
            motivosInativacao,
            totalCadastrado
        );
        boolean historicoCarregado = carregarMovimentacoes(
            "movimentacoes.txt", 
            codigos,
            quantidades, 
            totalCadastrado[0], 
            matrizEntradas, 
            matrizVendas, 
            matrizPrejuizos
        );
        if(carregamentoConcluido) {
            System.out.println("Dados carregados com sucesso !");
            System.out.println("Total de mudas cadastradas: " + totalCadastrado[0]);
        } else {
            System.out.println("Não foi possível carregar os dados !");
        }
        if(!historicoCarregado) {
            System.out.println("Não foi possível carregar o histórico.");
        }

        int opcao;
        do { 
            System.out.println("\n========== GARDENYANG ==========");
            System.out.println("1 - Cadastrar Nova Muda");
            System.out.println("2 - Listar Todas as Mudas");
            System.out.println("3 - Consultar Muda por Código");
            System.out.println("4 - Inativar Muda");
            System.out.println("5 - Alterar muda");
            System.out.println("6 - Registrar Movimentação");
            System.out.println("7 - Exibir Matriz de Entradas");
            System.out.println("8 - Exibir Matriz de Vendas");
            System.out.println("9 - Exibir Matriz de Prejuizos");
            System.out.println("0 - Sair");
            System.out.println("================================");
            System.out.print("Digite uma opção: ");
            
            opcao = input.nextInt();
            input.nextLine();

            switch(opcao) {
                case 1:
                    executarCadastroMuda(
                        input, 
                        codigos, 
                        nomes, 
                        categorias, 
                        quantidades, 
                        descricoes, 
                        precosUnitarios, 
                        ativos, 
                        motivosInativacao,
                        totalCadastrado
                    );
                    break;
                case 2:
                    listarTodasMudas(nomes, totalCadastrado[0]);
                    break;
                case 3:
                    System.out.print("Digite o código da muda: ");
                    String codigoBusca = input.nextLine();

                    consultarMuda(
                        codigos,
                        nomes,
                        categorias,
                        quantidades,
                        descricoes,
                        precosUnitarios,
                        ativos,
                        motivosInativacao,
                        totalCadastrado[0],
                        codigoBusca
                    );
                    break;
                case 4:
                    System.out.print("Digite o código da muda: ");
                    String codigoInativa = input.nextLine();

                    inativarMuda(
                        input, 
                        codigos, 
                        ativos, 
                        motivosInativacao, 
                        nomes, 
                        categorias, 
                        quantidades, 
                        descricoes, 
                        precosUnitarios, 
                        totalCadastrado[0], 
                        codigoInativa
                    );
                    break;
                case 5:
                    System.out.print("Digite o código da muda: ");
                    String codigoAlteracao = input.nextLine();

                    alterarMuda(
                        input, 
                        codigos, 
                        nomes, 
                        categorias, 
                        quantidades, 
                        descricoes, 
                        precosUnitarios, 
                        ativos, 
                        motivosInativacao, 
                        totalCadastrado[0], 
                        codigoAlteracao
                    );
                    break;
                case 6:
                    System.out.print("Digite o código da muda: ");
                    String codigoMovimentacao = input.nextLine();

                    registrarMovimentacao(
                        input, 
                        codigos, 
                        nomes, 
                        quantidades,
                        ativos, 
                        totalCadastrado[0],
                        codigoMovimentacao,
                        matrizEntradas, 
                        matrizVendas, 
                        matrizPrejuizos
                    );
                    break;
                case 7:
                    exibirMatrizMovimentacao(
                        codigos, 
                        nomes, 
                        totalCadastrado[0],
                        matrizEntradas, 
                        "ENTRADAS"
                    );
                    break;
                case 8:
                    exibirMatrizMovimentacao(
                        codigos, 
                        nomes, 
                        totalCadastrado[0], 
                        matrizVendas, 
                        "VENDAS"
                    );
                    break;
                case 9:
                    exibirMatrizMovimentacao(
                        codigos, 
                        nomes, 
                        totalCadastrado[0], 
                        matrizPrejuizos, 
                        "PREJUÍZOS"
                    );
                    break;
                case 0:
                    System.out.println("Encerrando o GardenYang...");
                    break;
                default:
                    System.out.println("Opção inválida !");
                    break;
            }
        } while(opcao != 0);
 
        input.close();
    }

    //Método arquivos
    public static boolean salvarMudas(
        String arquivo,
        String[] codigos,
        String[] nomes,
        String[] categorias,
        int[] quantidades,
        String[] descricoes,
        double[] precosUnitarios,
        boolean [] ativos,
        String[] motivosInativacao,
        int totalCadastrado
    ) {
        try(BufferedWriter registrer = new BufferedWriter(new FileWriter(arquivo))) {
            for(int i = 0; i < totalCadastrado; i++) {
                String linha = codigos[i] + ";" + nomes[i] + ";"
                    + categorias[i] + ";" + quantidades[i] + ";"
                    + descricoes[i] + ";" + Double.toString(precosUnitarios[i])
                    + ";" + ativos[i] + ";" + motivosInativacao[i];

                registrer.write(linha);
                registrer.newLine();
            }
            return true;

        } catch(IOException e) {
            return false;
        }
    }

    public static boolean carregarMudas(
        String arquivo,
        String[] codigos,
        String[] nomes,
        String[] categorias,
        int[] quantidades,
        String[] descricoes,
        double[] precosUnitarios,
        boolean[] ativos,
        String[] motivosInativacao,
        int[] totalCadastrado
    ) {
        try(BufferedReader leitor = new BufferedReader(new FileReader(arquivo))) {
            String linha;
            int total = 0;
            while((linha = leitor.readLine()) != null) {
                String[] dados = linha.split(";", -1);

                if(dados.length == 8 && total < codigos.length) {
                    try{
                        codigos[total] = dados[0];
                        nomes[total] = dados[1];
                        categorias[total] = dados[2];
                        quantidades[total]= Integer.parseInt(dados[3]);
                        descricoes[total] = dados[4];
                        precosUnitarios[total] = Double.parseDouble(dados[5]);
                        ativos[total] = Boolean.parseBoolean(dados[6]);
                        motivosInativacao[total] = dados[7];
                        total++;
                    } catch(NumberFormatException e) {
                        System.out.println("Registro inválido ignorado: " + linha);
                    }
                }
            }
            totalCadastrado[0] = total;
            return true;

        } catch(IOException e) {
            return false;
        }
    }

    public static boolean carregarDados(
        String arquivo,
        String[] codigos,
        String[] nomes,
        String[] categorias,
        int[] quantidades,
        String[] descricoes,
        double[] precosUnitarios,
        boolean[] ativos,
        String[] motivosInativacao,
        int[] totalCadastrado
    ) {
        boolean carregamentoConcluido = carregarMudas(
            arquivo,
            codigos,
            nomes,
            categorias,
            quantidades,
            descricoes,
            precosUnitarios,
            ativos,
            motivosInativacao,
            totalCadastrado
        );

        return carregamentoConcluido;
    }

    public static boolean anexarMovimentacao(
        String arquivo,
        String codigo,
        String nome,
        String tipoMovimentacao,
        int quantidade,
        int mes
    ) {
        try(BufferedWriter registrer = new BufferedWriter(new FileWriter(arquivo, true))) {
            String linha = codigo + ";" + nome + ";" + tipoMovimentacao + ";" 
                + quantidade + ";" + mes;
            registrer.write(linha);
            registrer.newLine();
            
            return true;
        } catch(IOException e) {
            return false;
        }
    }

    public static boolean carregarMovimentacoes(
        String arquivo,
        String[] codigos,
        int[] quantidades,
        int totalCadastrado,
        int[][] matrizEntrada,
        int[][] matrizVenda,
        int[][] matrizPrejuizo
    ) {
        //Inicializar matriz antes de abrir arquivo.
        for(int i = 0; i < totalCadastrado; i++) {
            for(int j = 0; j < 12; j++) {
                matrizEntrada[i][j] = 0;
            }
        }
        for(int i = 0; i < totalCadastrado; i++) {
            for(int j = 0; j < 12; j++) {
                matrizVenda[i][j] = 0;
            }
        }
        for(int i = 0; i < totalCadastrado; i++) {
            for(int j = 0; j < 12; j++) {
                matrizPrejuizo[i][j] = 0;
            }
        }
        for(int i = 0; i < totalCadastrado; i++) {
            quantidades[i] = 0;
        } 
        try(BufferedReader leitor = new BufferedReader(new FileReader(arquivo))) {
            String linha;
            while((linha = leitor.readLine()) != null) {
                String[] dado = linha.split(";", -1);

                if(dado.length == 5) {
                    int result = buscarMudaPorCodigo(codigos, totalCadastrado, dado[0]);

                    try{
                        int quantidade = Integer.parseInt(dado[3]);
                        int mes = Integer.parseInt(dado[4]);

                        if(result >= 0) {
                            if(dado[2].equals("REATIVACAO")) {
                                quantidades[result] = 0;
                            } else if(mes >= 1 && mes <= 12 && quantidade > 0) {
                                if(dado[2].equals("ENTRADA")) {
                                    matrizEntrada[result][mes - 1] += quantidade;
                                    quantidades[result] += quantidade;
                                } else if(dado[2].equals("VENDA")) {
                                    matrizVenda[result][mes - 1] += quantidade;
                                    quantidades[result] -= quantidade;
                                } else if(dado[2].equals("PREJUIZO")) {
                                    matrizPrejuizo[result][mes - 1] += quantidade;
                                    quantidades[result] -= quantidade;
                                }
                            }
                        }
                    } catch(NumberFormatException e) {
                        System.out.println("Movimentação inválida ignorada: " + linha);
                    }
                }
            }
            return true;
        } catch(IOException e) {
            return false;
        }
    }
}
 