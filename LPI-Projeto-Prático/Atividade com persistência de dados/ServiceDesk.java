import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;


/*
 * Aluno(a): Gabriel Centenaro Sampaio Neuville
 * RA: 2040482612017
 *
 * 9. Reflexão: do conceito à prática
 *
 * 1. Se o departamento Comercial passar a se chamar Vendas, será
 * necessário alterar o cadastro no arquivo e no sistema. Os chamados
 * antigos continuarão com o nome Comercial, pois armazenamos o nome
 * e não o código. Considero uma desvantagem para consultar o histórico,
 * pois os registros ficarão separados.
 *
 * 2. Sem o modo append, o arquivo seria sobrescrito e os chamados
 * anteriores seriam perdidos. O conceito de persistência de dados
 * garante que os registros permaneçam armazenados. Assim, a contagem
 * das linhas permite gerar o próximo protocolo sem repeti-lo.
 *
 * 3. Um exemplo é o sistema de estoque de uma loja. O funcionário
 * digita o código de um produto e o sistema localiza seu nome,
 * como acontece quando um código de barras identifica uma mercadoria.
 */
public class ServiceDesk 
{
    static final int MAX_DEPARTAMENTOS = 20;
    static final String ARQ_DEPARTAMENTOS = "departamentos.txt";
    static final String ARQ_CHAMADOS = "chamados.txt";
    static final String ARQ_RESUMO = "resumo_atendimento.txt";

    public static void main(String[] args) 
    {
        int[] codigos = new int[MAX_DEPARTAMENTOS];
        String[] nomes = new String[MAX_DEPARTAMENTOS];
        int[] contagem = new int[MAX_DEPARTAMENTOS];
        Scanner input = new Scanner(System.in);
           
        //Carregar Departamentos
        int carregar = carregarDepartamentos(ARQ_DEPARTAMENTOS, codigos, nomes);
        if(carregar == 0) {
            System.out.println("Infelizmente não existe departamentos disponíveis.");
            input.close();
            return;
        }

        exibirDepartamentos(codigos, nomes, carregar);
        
        
        //Inserir conteúdo pelo atendente
        int codigoDepartamento = -1;
        String nome;
        String problema;

        do {
            try {
                System.out.print("Código do departamento (0 = encerrar): ");
                String entrada = input.nextLine();
                codigoDepartamento = Integer.parseInt(entrada);

                //CADASTRO DE NOVO DEPARTAMENTO
                if(codigoDepartamento == -1) {
                    if(carregar >= MAX_DEPARTAMENTOS) {
                        System.out.println("Limite de departamentos atingido.");
                    } else {
                        System.out.print("Novo código do departamento: ");
                        int novoCodigo = Integer.parseInt(input.nextLine());

                        int indiceNovo = buscarDepartamento(novoCodigo, codigos, carregar);

                        if(novoCodigo <= 0) {
                            System.out.println("O código deve ser positivo.");
                        } else if(indiceNovo >= 0) {
                            System.out.println("Código já cadastrado.");
                        } else {
                            System.out.print("Nome do departamento: ");
                            String novoNome = input.nextLine().trim();

                            if(novoNome.isEmpty() || novoNome.contains(";")) {
                                System.out.println("Nome inválido.");
                            } else {
                                boolean cadastro = false;

                                try(BufferedWriter gravador = new BufferedWriter(new FileWriter(ARQ_DEPARTAMENTOS, true))) {
                                    gravador.write(novoCodigo + ";" + novoNome);
                                    gravador.newLine();
                                    cadastro = true;
                                
                                } catch(IOException e) {
                                    System.out.println("Erro ao cadastrar departamento: " + e.getMessage());
                                }

                                //Atualiza os vetores somente após gravar
                                if(cadastro) {
                                    codigos[carregar] = novoCodigo;
                                    nomes[carregar] = novoNome;
                                    carregar++;
                                    System.out.println("Departamento cadastrado!");
                                }
                            }
                        }
                    }


                //ATENDIMENTO DE CHAMADOS
                } else if(codigoDepartamento != 0) {
                    int indice = buscarDepartamento(codigoDepartamento, codigos, carregar);

                    if(indice >= 0) {
                        System.out.println("Departamento: " + nomes[indice]);
                        
                        System.out.print("Solicitante: ");
                        nome = input.nextLine();
                        System.out.print("Descrição do problema: ");
                        problema = input.nextLine();

                        int chamado = proximoProtocolo(ARQ_CHAMADOS);

                        if(chamado > 0) {
                            boolean registro = registrarChamado(ARQ_CHAMADOS, chamado, nome, nomes[indice], problema);

                        if(registro) {
                            contagem[indice]++;
                            System.out.printf("Chamado #%04d registrado para %s.%n", chamado, nomes[indice]);
                        }

                        } else {
                            System.out.println("Não foi possível gerar o protocolo.");
                        }
                    } else {
                        System.out.println("Código " + codigoDepartamento + " não cadastrado.");
                        exibirDepartamentos(codigos, nomes, carregar);
                    }
                }

            } catch(NumberFormatException e) {
                System.out.println("Digitar apenas números.");
            }
        } while(codigoDepartamento != 0);

        

        gravarResumo(ARQ_RESUMO, nomes, contagem, carregar);

        System.out.println("\n--- resumo_atendimento.txt ---");
        exibirArquivo(ARQ_RESUMO);

        System.out.println("\n=== RELATÓRIO HISTÓRICO ===");
        relatorioHistorico(ARQ_CHAMADOS, nomes, carregar);

        input.close();
    }

    public static int carregarDepartamentos(String arquivo, int[] codigos, String[] nomes) 
    {
        int qtd = 0;
        int numeroLinha = 1;

        try(BufferedReader leitor = new BufferedReader(new FileReader(arquivo))) {
            String linha;

            //Descartar cabeçalho
            linha = leitor.readLine();

            while((linha = leitor.readLine()) != null) 
            {
                numeroLinha++;

                try {
                    //Divisão da linha
                    String[] dados = linha.split(";");
                    
                    if(dados.length == 2 && qtd < codigos.length) {

                        int codigoConvertido = Integer.parseInt(dados[0]);
                
                        //Armazenamento de vetores
                        codigos[qtd] = codigoConvertido;
                        nomes[qtd] = dados[1];
                        qtd++;
                    } else {
                        System.out.println("Linha inválida ou limite atingido: " + linha);
                    }
                } catch(NumberFormatException e) {
                    System.out.println("Linha " + numeroLinha + " ignorada: " + linha);
                } 

            }

        } catch(FileNotFoundException e) {
            System.out.println("Arquivo não encontrado: " + arquivo);
        } catch(IOException e) {
            System.out.println("Erro de leitura: " + e.getMessage());
        }

        return qtd;
    }

    public static void exibirDepartamentos(int[] codigos, String[] nomes, int qtd) 
    {
        System.out.println("--- Departamentos disponíveis ---");

        //Percursso dos departamentos
        for(int i = 0; i < qtd; i++) {
            System.out.printf("%d - %s%n", codigos[i], nomes[i]);
        }
    }

    public static int buscarDepartamento(int cod, int[] codigos, int qtd) 
    {
        for(int i = 0; i < qtd; i++) {
            if(cod == codigos[i]) {
                return i;
            } 
        }
        return -1;
    }

    public static int proximoProtocolo(String arquivo) 
    {
        int qtd = 0;

        try(BufferedReader leitor = new BufferedReader(new FileReader(arquivo))) {
           String linha;

            while((linha = leitor.readLine()) != null) 
            {
                qtd++;
            }

            return qtd + 1;

        } catch(FileNotFoundException e) {

            return 1;

        } catch(IOException e) {
            System.out.println("Erro ao ler chamados: " + e.getMessage());
            return 0;
        }
    }

    public static String limpar(String texto) 
    {
        String limpeza = texto.replace(";", ",").trim();
        return limpeza;
    }

    public static boolean registrarChamado(String arquivo, int protocolo, String solicitante, String departamento, String descricao) 
    {
        try(BufferedWriter gravador = new BufferedWriter(new FileWriter(arquivo, true))) {
            String chamadoFormatado = String.format("%04d;%s;%s;%s",
                protocolo,
                limpar(solicitante),
                departamento.trim(),
                limpar(descricao)
            );

            //Gravar
            gravador.write(chamadoFormatado);
            gravador.newLine(); //Adição de uma nova linha para próximo registro

            return true;

        } catch(IOException e) {
            System.out.println("Erro ao gravar chamado" + e.getMessage());
            return false;
        }
    }

    public static void gravarResumo(String arquivo, String[] nomes, int[] contagem, int qtd) 
    {
        try(BufferedWriter gravador = new BufferedWriter(new FileWriter(arquivo, false))) {
            int total = 0;

            gravador.write("DEPARTAMENTO;CHAMADOS");
            gravador.newLine();

            for(int i = 0; i < qtd; i++) {
                if(contagem[i] > 0) {
                    String departamentoFormatado = String.format("%s;%d",
                        nomes[i].trim(),
                        contagem[i]
                    );

                    gravador.write(departamentoFormatado);
                    gravador.newLine();

                    total += contagem[i];
                }
            }

           gravador.write("TOTAL;" + total);
           gravador.newLine();

        } catch(IOException e) {
           System.out.println("Erro ao gravar resumo: " + e.getMessage());
        }
    }

    public static void exibirArquivo(String arquivo) 
    {   
        try(BufferedReader leitor = new BufferedReader(new FileReader(arquivo))) {
            String linha;

            while((linha = leitor.readLine()) != null) 
            {
               System.out.println(linha);
            }

        }catch(IOException e) {
            System.out.println("Erro ao abrir arquivo: " + e.getMessage());
        }
    }

    public static void relatorioHistorico(String arqChamados, String[] nomes, int qtd) 
    {
        int[] historico = new int[qtd];

        try(BufferedReader leitor = new BufferedReader(new FileReader(arqChamados))) {
            String linha;
            int total = 0;
            while((linha = leitor.readLine()) != null) 
            {
                String[] dados = linha.split(";");

                if(dados.length >= 3) {
                    for(int i = 0; i < qtd; i++) 
                    {
                        if(dados[2].equals(nomes[i])) {
                            historico[i]++;
                        }
                    }
                }

            }

            for(int i = 0; i < historico.length; i++) {
                    System.out.println("Nomes: " + nomes[i] + " | histórico: " + historico[i]);
                    total += historico[i];
                }
            System.out.println(total);

        } catch(IOException e) {
            System.out.println("Erro ao gerar histórico");
        }
    }
}