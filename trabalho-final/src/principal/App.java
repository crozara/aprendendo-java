package principal;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

import dao.AnimalDAO;
import dao.BaiaDAO;
import dao.DAOFactory;
import dao.InternacaoDAO;
import dao.exception.AcessoBancoException;
import modelo.Animal;
import modelo.Baia;
import modelo.EspeciePorte;
import modelo.Internacao;
import modelo.ProcedimentoRealizado;
import modelo.SituacaoCadastro;
import modelo.StatusInternacao;
import modelo.TipoBaia;
import modelo.TipoProcedimento;

public class App {
    public static void main(String[] args) {
        try (DAOFactory daoFactory = new DAOFactory();
            Scanner s = new Scanner(System.in)) {

            daoFactory.abrirConexao();

            AnimalDAO animalDAO = daoFactory.criarAnimalDAO();
            BaiaDAO baiaDAO = daoFactory.criarBaiaDAO();
            InternacaoDAO internacaoDAO = daoFactory.criarInternacaoDAO();

            int opcao = -1;
            do {
                System.out.println("\n===== SISTEMA VETCARE =====");
                System.out.println("1 - Animais");
                System.out.println("2 - Baias (Leitos)");
                System.out.println("3 - Internações");
                System.out.println("4 - Sair");
                System.out.print("Opção: ");
                opcao = s.nextInt();
                s.nextLine();

                switch (opcao) {
                    case 1:
                        menuAnimais(s, daoFactory, animalDAO);
                        break;
                    case 2:
                        menuBaias(s, daoFactory, baiaDAO);
                        break;
                    case 3:
                        menuInternacoes(s, daoFactory, animalDAO, baiaDAO, internacaoDAO);
                        break;
                    case 4:
                        System.out.println("Encerrando o sistema VetCare...");
                        break;
                    default:
                        System.out.println("Opção inválida!");
                }
            } while (opcao != 4);

        } catch (AcessoBancoException e) {
            System.err.println("Erro de conexão com o banco: " + e.getMessage());
        }
    }

    // Modulo de Animais

    private static void menuAnimais(Scanner s, DAOFactory daoFactory, AnimalDAO animalDAO) {
        int opcao = -1;
        do {
            System.out.println("\n--- Menu Animais ---");
            System.out.println("1 - Cadastrar");
            System.out.println("2 - Pesquisar");
            System.out.println("3 - Alterar");
            System.out.println("4 - Inativar");
            System.out.println("5 - Voltar");
            System.out.print("Opção: ");
            opcao = s.nextInt();
            s.nextLine();

            try {
                switch (opcao) {
                    case 1:
                        System.out.print("Nome do animal: ");
                        String nome = s.nextLine();
                        System.out.print("Nome do tutor: ");
                        String nomeTutor = s.nextLine();
                        System.out.print("CPF do tutor: ");
                        String cpfTutor = s.nextLine();
                        System.out.print("Contato do tutor: ");
                        String contatoTutor = s.nextLine();
                        EspeciePorte especiePorte = lerEspeciePorte(s);

                        Animal novoAnimal = new Animal(nome, nomeTutor, cpfTutor, especiePorte, contatoTutor);
                        Long codAnimal = animalDAO.cadastrar(novoAnimal);
                        System.out.println("Animal cadastrado com sucesso! Código: " + codAnimal);
                        break;

                    case 2:
                        pesquisarAnimais(s, animalDAO);
                        break;

                    case 3:
                        System.out.print("Código do animal para alterar: ");
                        Long codAlterar = s.nextLong();
                        s.nextLine();

                        Animal animalAlterar = animalDAO.buscarPorCodigo(codAlterar);
                        if (animalAlterar == null) {
                            System.out.println("Animal não encontrado!");
                            break;
                        }

                        System.out.print("Novo nome (" + animalAlterar.getNome() + "): ");
                        String novoNome = s.nextLine();
                        System.out.print("Novo tutor (" + animalAlterar.getNomeTutor() + "): ");
                        String novoTutor = s.nextLine();
                        System.out.print("Novo CPF (" + animalAlterar.getCpfTutor() + "): ");
                        String novoCpf = s.nextLine();
                        System.out.print("Novo contato (" + animalAlterar.getContatoTutor() + "): ");
                        String novoContato = s.nextLine();
                        EspeciePorte novaEspecie = lerEspeciePorte(s);

                        animalAlterar.atualizarCadastro(novoNome, novoTutor, novoCpf, novaEspecie, novoContato);
                        animalDAO.alterar(animalAlterar);
                        System.out.println("Cadastro do animal atualizado com sucesso!");
                        break;

                    case 4:
                        System.out.print("Código do animal para inativar: ");
                        Long codInativar = s.nextLong();
                        s.nextLine();

                        Animal animalInativar = animalDAO.buscarPorCodigo(codInativar);
                        if (animalInativar == null) {
                            System.out.println("Animal não encontrado!");
                            break;
                        }

                        animalDAO.inativar(animalInativar);
                        System.out.println("Animal inativado com sucesso!");
                        break;

                    case 5:
                        break;

                    default:
                        System.out.println("Opção inválida!");
                }
            } catch (AcessoBancoException e) {
                daoFactory.mostrarErro("Falha na operação de Animais", e);
            }
        } while (opcao != 5);
    }

    private static void pesquisarAnimais(Scanner s, AnimalDAO animalDAO) {
        int tipoBusca = -1;
        do {
            System.out.println("\n--- Pesquisar Animal ---");
            System.out.println("1 - Pelo código");
            System.out.println("2 - Pelo nome do animal");
            System.out.println("3 - Pelo nome/CPF tutor");
            System.out.println("4 - Voltar");
            System.out.print("Opção: ");
            tipoBusca = s.nextInt();
            s.nextLine();

            if (tipoBusca == 1) {
                System.out.print("Digite o código: ");
                Long cod = s.nextLong();
                s.nextLine();

                Animal a = animalDAO.buscarPorCodigo(cod);
                if (a == null) {
                    System.out.println("Nenhum animal encontrado.");
                } else {
                    imprimirAnimal(a);
                }
            } else if (tipoBusca == 2) {
                System.out.print("Digite parte do nome do animal: ");
                String termo = s.nextLine();

                List<Animal> lista = animalDAO.buscarPorNome(termo);
                if (lista.isEmpty()) {
                    System.out.println("Nenhum animal encontrado.");
                } else {
                    for (Animal a : lista) {
                        imprimirAnimal(a);
                    }
                }
            } else if (tipoBusca == 3) {
                System.out.print("Digite parte do nome ou CPF do tutor: ");
                String termo = s.nextLine();

                List<Animal> lista = animalDAO.buscarPorNomeOuCpf(termo);
                if (lista.isEmpty()) {
                    System.out.println("Nenhum animal encontrado.");
                } else {
                    for (Animal a : lista) {
                        imprimirAnimal(a);
                    }
                }
            } else if (tipoBusca != 4) {
                System.out.println("Opção inválida!");
            }
        } while (tipoBusca != 4);
    }

    // Modulo de Baias

    private static void menuBaias(Scanner s, DAOFactory daoFactory, BaiaDAO baiaDAO) {
        int opcao = -1;
        do {
            System.out.println("\n--- Menu Baias ---");
            System.out.println("1 - Cadastrar Baia");
            System.out.println("2 - Pesquisar Baias");
            System.out.println("3 - Alterar Baia");
            System.out.println("4 - Inativar Baia");
            System.out.println("5 - Voltar");
            System.out.print("Opção: ");
            opcao = s.nextInt();
            s.nextLine();

            try {
                switch (opcao) {
                    case 1:
                        System.out.print("Identificação da baia (ex: UTI-01): ");
                        String identificacao = s.nextLine();
                        TipoBaia tipo = lerTipoBaia(s);

                        Baia novaBaia = new Baia(identificacao, tipo);
                        Long codBaia = baiaDAO.cadastrar(novaBaia);
                        System.out.println("Baia cadastrada com sucesso! Código: " + codBaia);
                        break;

                    case 2:
                        pesquisarBaias(s, baiaDAO);
                        break;

                    case 3:
                        System.out.print("Código da baia para alterar: ");
                        Long codAlterar = s.nextLong();
                        s.nextLine();

                        Baia baiaAlterar = baiaDAO.buscarPorCodigo(codAlterar);
                        if (baiaAlterar == null) {
                            System.out.println("Baia não encontrada!");
                            break;
                        }

                        System.out.print("Nova identificação (" + baiaAlterar.getIdentificacao() + "): ");
                        String novaIdentificacao = s.nextLine();
                        TipoBaia novoTipo = lerTipoBaia(s);

                        baiaAlterar.atualizarCadastro(novaIdentificacao, novoTipo);
                        baiaDAO.alterar(baiaAlterar);
                        System.out.println("Dados da baia atualizados com sucesso!");
                        break;

                    case 4:
                        System.out.print("Código da baia para inativar: ");
                        Long codInativar = s.nextLong();
                        s.nextLine();

                        Baia baiaInativar = baiaDAO.buscarPorCodigo(codInativar);
                        if (baiaInativar == null) {
                            System.out.println("Baia não encontrada!");
                            break;
                        }

                        baiaDAO.inativar(baiaInativar);
                        System.out.println("Baia inativada com sucesso!");
                        break;

                    case 5:
                        break;

                    default:
                        System.out.println("Opção inválida!");
                }
            } catch (AcessoBancoException e) {
                daoFactory.mostrarErro("Falha na operação de Baias", e);
            }
        } while (opcao != 5);
    }

    private static void pesquisarBaias(Scanner s, BaiaDAO baiaDAO) {
        int tipoBusca = -1;
        do {
            System.out.println("\n--- Pesquisar Baias ---");
            System.out.println("1 - Pelo código");
            System.out.println("2 - Pela identificação");
            System.out.println("3 - Listar Baias Livres");
            System.out.println("4 - Voltar");
            System.out.print("Opção: ");
            tipoBusca = s.nextInt();
            s.nextLine();

            if (tipoBusca == 1) {
                System.out.print("Digite o código: ");
                Long cod = s.nextLong();
                s.nextLine();

                Baia b = baiaDAO.buscarPorCodigo(cod);
                if (b == null) {
                    System.out.println("Nenhuma baia encontrada.");
                } else {
                    imprimirBaia(b);
                }
            } else if (tipoBusca == 2) {
                System.out.print("Digite a identificação: ");
                String termo = s.nextLine();

                List<Baia> lista = baiaDAO.buscarPorIdentificacao(termo);
                if (lista.isEmpty()) {
                    System.out.println("Nenhuma baia encontrada.");
                } else {
                    for (Baia b : lista) {
                        imprimirBaia(b);
                    }
                }
            } else if (tipoBusca == 3) {
                System.out.println("Filtrar por TipoBaia: 0-TODOS | 1-COMUM | 2-ISOLAMENTO | 3-UTI");
                System.out.print("Escolha: ");
                int opTipo = s.nextInt();
                s.nextLine();

                TipoBaia filtro = null;
                if (opTipo == 1) {
                    filtro = TipoBaia.COMUM;
                } else if (opTipo == 2) {
                    filtro = TipoBaia.ISOLAMENTO;
                } else if (opTipo == 3) {
                    filtro = TipoBaia.UTI;
                }

                List<Baia> livres = baiaDAO.listarBaiaLivres(filtro);
                if (livres.isEmpty()) {
                    System.out.println("Nenhuma baia livre encontrada.");
                } else {
                    for (Baia b : livres) {
                        imprimirBaia(b);
                    }
                }
            } else if (tipoBusca != 4) {
                System.out.println("Opção inválida!");
            }
        } while (tipoBusca != 4);
    }

    // Modulo de Internações

    private static void menuInternacoes(Scanner s, DAOFactory daoFactory, AnimalDAO animalDAO, BaiaDAO baiaDAO, InternacaoDAO internacaoDAO) {
        int opcao = -1;
        do {
            System.out.println("\n--- Menu Internações ---");
            System.out.println("1 - Abrir Internação (Escolher Animal e Baia Livre)");
            System.out.println("2 - Lançar Procedimento em Internação Ativa");
            System.out.println("3 - Encerrar Internação (Alta/Óbito + Fatura)");
            System.out.println("4 - Pesquisar Internações / Prontuários");
            System.out.println("5 - Voltar");
            System.out.print("Opção: ");
            opcao = s.nextInt();
            s.nextLine();

            try {
                switch (opcao) {
                    case 1:
                        submenuAbrirInternacao(s, daoFactory, animalDAO, baiaDAO, internacaoDAO);
                        break;

                    case 2:
                        List<Internacao> ativasProc = internacaoDAO.listarAtivas();
                        if (ativasProc.isEmpty()) {
                            System.out.println("Nenhuma internação ativa no momento.");
                            break;
                        }

                        System.out.println("\nInternações ATIVAS:");
                        for (Internacao i : ativasProc) {
                            System.out.println("[" + i.getCodigo() + "] Animal: " + i.getAnimal().getNome() +
                                    " | Tutor: " + i.getAnimal().getNomeTutor() +
                                    " | Baia: " + i.getBaia().getIdentificacao());
                        }

                        System.out.print("Escolha o código da internação: ");
                        Long codIntProc = s.nextLong();
                        s.nextLine();

                        Internacao intProc = internacaoDAO.buscarPorCodigo(codIntProc);
                        if (intProc == null || intProc.getStatus() != StatusInternacao.ATIVA) {
                            System.out.println("Internação ativa não encontrada!");
                            break;
                        }

                        TipoProcedimento tipoProc = lerTipoProcedimento(s);
                        System.out.print("Descrição do procedimento: ");
                        String descricao = s.nextLine();
                        System.out.print("Valor base (R$): ");
                        double valorBase = s.nextDouble();
                        s.nextLine();

                        double fatorAnimal = intProc.getAnimal().getEspeciePorte().getFatorComplexidade();
                        ProcedimentoRealizado proc = new ProcedimentoRealizado(valorBase, fatorAnimal, tipoProc, descricao, LocalDateTime.now());

                        Long codProcGerado = internacaoDAO.registrarProcedimento(codIntProc, proc);
                        System.out.println("Procedimento registrado com sucesso! Código: " + codProcGerado);
                        break;

                    case 3:
                        List<Internacao> ativasEncerrar = internacaoDAO.listarAtivas();
                        if (ativasEncerrar.isEmpty()) {
                            System.out.println("Nenhuma internação ativa no momento.");
                            break;
                        }

                        System.out.println("\nInternações ATIVAS:");
                        for (Internacao i : ativasEncerrar) {
                            System.out.println("[" + i.getCodigo() + "] Animal: " + i.getAnimal().getNome() +
                                    " | Tutor: " + i.getAnimal().getNomeTutor() +
                                    " | Baia: " + i.getBaia().getIdentificacao());
                        }

                        System.out.print("Escolha o código da internação para encerrar: ");
                        Long codIntEncerrar = s.nextLong();
                        s.nextLine();

                        Internacao intEncerrar = internacaoDAO.buscarPorCodigo(codIntEncerrar);
                        if (intEncerrar == null || intEncerrar.getStatus() != StatusInternacao.ATIVA) {
                            System.out.println("Internação ativa não encontrada!");
                            break;
                        }

                        StatusInternacao desfecho = lerDesfecho(s);
                        String demonstrativo = intEncerrar.fecharContaHospitalar(desfecho);

                        daoFactory.iniciarTransacao();
                        try {
                            internacaoDAO.encerrarInternacao(intEncerrar);
                            baiaDAO.atualizarOcupacao(intEncerrar.getBaia().getCodigo(), false);
                            daoFactory.finalizarTransacao();
                            intEncerrar.getBaia().liberar();
                            System.out.println("\n" + demonstrativo);
                        } catch (Exception e) {
                            daoFactory.abortarTransacao();
                            daoFactory.mostrarErro("Erro ao encerrar internação", e);
                        }
                        break;

                    case 4:
                        pesquisarInternacoes(s, internacaoDAO);
                        break;

                    case 5:
                        break;

                    default:
                        System.out.println("Opção inválida!");
                }
            } catch (AcessoBancoException e) {
                daoFactory.mostrarErro("Falha na operação de Internações", e);
            } catch (IllegalStateException | IllegalArgumentException e) {
                System.out.println("Regra de negócio: " + e.getMessage());
            }
        } while (opcao != 5);
    }

    private static void submenuAbrirInternacao(Scanner s, DAOFactory daoFactory, AnimalDAO animalDAO, BaiaDAO baiaDAO, InternacaoDAO internacaoDAO) {
        Animal animalEscolhido = null;
        Baia baiaEscolhida = null;
        int opcao = -1;

        do {
            System.out.println("\n--- Abrir Internação ---");
            if (animalEscolhido != null) {
                System.out.println("Animal selecionado: [" + animalEscolhido.getCodigo() + "] " + animalEscolhido.getNome());
            } else {
                System.out.println("Animal selecionado: Nenhum");
            }

            if (baiaEscolhida != null) {
                System.out.println("Baia selecionada: [" + baiaEscolhida.getCodigo() + "] " + baiaEscolhida.getIdentificacao() + " (" + baiaEscolhida.getTipo() + ")");
            } else {
                System.out.println("Baia selecionada: Nenhuma");
            }

            System.out.println("1 - Pesquisar e Escolher Animal");
            System.out.println("2 - Pesquisar e Escolher Baia Livre");
            System.out.println("3 - Informar Veterinário e Confirmar");
            System.out.println("4 - Voltar");
            System.out.print("Opção: ");
            opcao = s.nextInt();
            s.nextLine();

            switch (opcao) {
                case 1:
                    pesquisarAnimais(s, animalDAO);
                    System.out.print("Digite o código do animal escolhido (ou 0 para cancelar): ");
                    Long codAnimal = s.nextLong();
                    s.nextLine();

                    if (codAnimal != 0) {
                        Animal a = animalDAO.buscarPorCodigo(codAnimal);
                        if (a == null) {
                            System.out.println("Animal não encontrado!");
                        } else if (a.getSituacao() == SituacaoCadastro.INATIVO) {
                            System.out.println("Não é possível selecionar um animal INATIVO!");
                        } else {
                            animalEscolhido = a;
                            System.out.println("Animal selecionado: " + animalEscolhido.getNome());
                        }
                    }
                    break;

                case 2:
                    System.out.println("Filtrar Baias Livres por TipoBaia: 0-TODOS | 1-COMUM | 2-ISOLAMENTO | 3-UTI");
                    System.out.print("Escolha: ");
                    int opTipo = s.nextInt();
                    s.nextLine();

                    TipoBaia filtro = null;
                    if (opTipo == 1) {
                        filtro = TipoBaia.COMUM;
                    } else if (opTipo == 2) {
                        filtro = TipoBaia.ISOLAMENTO;
                    } else if (opTipo == 3) {
                        filtro = TipoBaia.UTI;
                    }

                    List<Baia> livres = baiaDAO.listarBaiaLivres(filtro);
                    if (livres.isEmpty()) {
                        System.out.println("Nenhuma baia livre encontrada.");
                        break;
                    }

                    for (Baia b : livres) {
                        imprimirBaia(b);
                    }

                    System.out.print("Digite o código da baia livre escolhida (ou 0 para cancelar): ");
                    Long codBaia = s.nextLong();
                    s.nextLine();

                    if (codBaia != 0) {
                        Baia b = baiaDAO.buscarPorCodigo(codBaia);
                        if (b == null) {
                            System.out.println("Baia não encontrada!");
                        } else if (b.getSituacao() == SituacaoCadastro.INATIVO || b.isOcupada()) {
                            System.out.println("Esta baia não está disponível!");
                        } else {
                            baiaEscolhida = b;
                            System.out.println("Baia selecionada: " + baiaEscolhida.getIdentificacao());
                        }
                    }
                    break;

                case 3:
                    if (animalEscolhido == null || baiaEscolhida == null) {
                        System.out.println("Selecione primeiro um animal ativo e uma baia livre!");
                        break;
                    }

                    System.out.print("Veterinário responsável: ");
                    String veterinario = s.nextLine();

                    Internacao novaInternacao = new Internacao(animalEscolhido, baiaEscolhida, veterinario);

                    daoFactory.iniciarTransacao();
                    try {
                        Long codInternacao = internacaoDAO.abrirInternacao(novaInternacao);
                        baiaDAO.atualizarOcupacao(baiaEscolhida.getCodigo(), true);
                        daoFactory.finalizarTransacao();
                        baiaEscolhida.ocupar();
                        System.out.println("Internação aberta com sucesso! Código: " + codInternacao);
                        opcao = 4;
                    } catch (Exception e) {
                        daoFactory.abortarTransacao();
                        daoFactory.mostrarErro("Erro ao abrir internação", e);
                    }
                    break;

                case 4:
                    break;

                default:
                    System.out.println("Opção inválida!");
            }
        } while (opcao != 4);
    }

    private static void pesquisarInternacoes(Scanner s, InternacaoDAO internacaoDAO) {
        DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        int tipoBusca = -1;

        do {
            System.out.println("\n--- Pesquisar Internações ---");
            System.out.println("1 - Por Animal ou CPF/Nome do Tutor");
            System.out.println("2 - Por Período de Data de Entrada");
            System.out.println("3 - Por Período de Data de Saída");
            System.out.println("4 - Voltar");
            System.out.print("Opção: ");
            tipoBusca = s.nextInt();
            s.nextLine();

            if (tipoBusca == 1) {
                System.out.println("Buscar por: 1 - Código da internação | 2 - Nome do animal ou Nome/CPF do tutor");
                System.out.print("Escolha: ");
                int op = s.nextInt();
                s.nextLine();

                if (op == 1) {
                    System.out.print("Digite o código da internação: ");
                    Long cod = s.nextLong();
                    s.nextLine();

                    Internacao i = internacaoDAO.buscarPorCodigo(cod);
                    if (i == null) {
                        System.out.println("Nenhuma internação encontrada.");
                    } else {
                        imprimirInternacao(i);
                    }
                } else if (op == 2) {
                    System.out.print("Digite o nome do animal, nome ou CPF do tutor: ");
                    String termo = s.nextLine();

                    List<Internacao> lista = internacaoDAO.buscarPorAnimalOuTutor(termo);
                    imprimirListaInternacoes(lista);
                } else {
                    System.out.println("Opção inválida!");
                }
            } else if (tipoBusca == 2) {
                System.out.print("Data inicial (dd/MM/yyyy ou Enter para omitir): ");
                String iniStr = s.nextLine();
                System.out.print("Data final (dd/MM/yyyy ou Enter para omitir): ");
                String fimStr = s.nextLine();

                LocalDate inicio = null;
                if (!iniStr.isEmpty()) {
                    inicio = LocalDate.parse(iniStr, formatoData);
                }
                LocalDate fim = null;
                if (!fimStr.isEmpty()) {
                    fim = LocalDate.parse(fimStr, formatoData);
                }

                List<Internacao> lista = internacaoDAO.buscarPorPeriodoEntrada(inicio, fim);
                imprimirListaInternacoes(lista);
            } else if (tipoBusca == 3) {
                System.out.print("Data inicial (dd/MM/yyyy ou Enter para omitir): ");
                String iniStr = s.nextLine();
                System.out.print("Data final (dd/MM/yyyy ou Enter para omitir): ");
                String fimStr = s.nextLine();

                LocalDate inicio = null;
                if (!iniStr.isEmpty()) {
                    inicio = LocalDate.parse(iniStr, formatoData);
                }
                LocalDate fim = null;
                if (!fimStr.isEmpty()) {
                    fim = LocalDate.parse(fimStr, formatoData);
                }

                List<Internacao> lista = internacaoDAO.buscarPorPeriodoSaida(inicio, fim);
                imprimirListaInternacoes(lista);
            } else if (tipoBusca != 4) {
                System.out.println("Opção inválida!");
            }
        } while (tipoBusca != 4);
    }

    //Aux

    private static EspeciePorte lerEspeciePorte(Scanner s) {
        while (true) {
            System.out.println("Espécie/Porte: 1-FELINO | 2-CANINO_PEQUENO | 3-CANINO_GRANDE | 4-SILVESTRE");
            System.out.print("Escolha: ");
            int op = s.nextInt();
            s.nextLine();
            switch (op) {
                case 1: return EspeciePorte.FELINO;
                case 2: return EspeciePorte.CANINO_PEQUENO;
                case 3: return EspeciePorte.CANINO_GRANDE;
                case 4: return EspeciePorte.SILVESTRE;
                default: System.out.println("Opção inválida! Tente novamente.");
            }
        }
    }

    private static TipoBaia lerTipoBaia(Scanner s) {
        while (true) {
            System.out.println("Tipo da Baia: 1-COMUM | 2-ISOLAMENTO | 3-UTI");
            System.out.print("Escolha: ");
            int op = s.nextInt();
            s.nextLine();
            switch (op) {
                case 1: return TipoBaia.COMUM;
                case 2: return TipoBaia.ISOLAMENTO;
                case 3: return TipoBaia.UTI;
                default: System.out.println("Opção inválida! Tente novamente.");
            }
        }
    }

    private static TipoProcedimento lerTipoProcedimento(Scanner s) {
        while (true) {
            System.out.println("Tipo do Procedimento: 1-MEDICACAO | 2-EXAME_IMAGEM | 3-CIRURGIA");
            System.out.print("Escolha: ");
            int op = s.nextInt();
            s.nextLine();
            switch (op) {
                case 1: return TipoProcedimento.MEDICACAO;
                case 2: return TipoProcedimento.EXAME_IMAGEM;
                case 3: return TipoProcedimento.CIRURGIA;
                default: System.out.println("Opção inválida! Tente novamente.");
            }
        }
    }

    private static StatusInternacao lerDesfecho(Scanner s) {
        while (true) {
            System.out.println("Desfecho da Internação: 1-ALTA_MEDICA | 2-OBITO");
            System.out.print("Escolha: ");
            int op = s.nextInt();
            s.nextLine();
            switch (op) {
                case 1: return StatusInternacao.ALTA_MEDICA;
                case 2: return StatusInternacao.OBITO;
                default: System.out.println("Opção inválida! Tente novamente.");
            }
        }
    }

    private static void imprimirAnimal(Animal a) {
        System.out.println("[" + a.getCodigo() + "] " + a.getNome() + " (" + a.getEspeciePorte() + ") | Tutor: " +
                a.getNomeTutor() + " | CPF: " + a.getCpfTutor() + " | Contato: " + a.getContatoTutor() +
                " | Situação: " + a.getSituacao());
    }

    private static void imprimirBaia(Baia b) {
        System.out.println("[" + b.getCodigo() + "] " + b.getIdentificacao() + " (" + b.getTipo() + ") | Ocupada: " +
                b.isOcupada() + " | Situação: " + b.getSituacao());
    }

    private static void imprimirListaInternacoes(List<Internacao> lista) {
        if (lista.isEmpty()) {
            System.out.println("Nenhuma internação encontrada.");
        } else {
            for (Internacao i : lista) {
                imprimirInternacao(i);
            }
        }
    }

    private static void imprimirInternacao(Internacao i) {
        System.out.println("-------------------------------------------------");
        System.out.println("Internação [" + i.getCodigo() + "] | Status: " + i.getStatus());
        System.out.println("Animal: " + i.getAnimal().getNome() + " (Tutor: " + i.getAnimal().getNomeTutor() + ")");
        System.out.println("Baia: " + i.getBaia().getIdentificacao() + " (" + i.getBaia().getTipo() + ") | Vet: " + i.getVeterinarioResponsavel());
        System.out.println("Entrada: " + i.getDataEntrada() + " " + i.getHoraEntrada());

        if (i.getDataSaida() != null) {
            System.out.println("Saída: " + i.getDataSaida() + " " + i.getHoraSaida());
        } else {
            System.out.println("Saída: Em andamento");
        }
        
        System.out.println(String.format("Valor total faturado: R$ %.2f", i.getValorTotalFaturado()));

        if (i.getProcedimentos().isEmpty()) {
            System.out.println("Procedimentos: nenhum registrado.");
        } else {
            System.out.println("Procedimentos realizados:");
            for (ProcedimentoRealizado p : i.getProcedimentos()) {
                System.out.println(" -> " + p.gerarLinhaFatura());
            }
        }
    }
}