package sga.view;

import java.util.List;
import java.util.Locale;

import sga.model.Aluno;
import sga.model.Curso;
import sga.model.DesempenhoTurma;
import sga.model.Disciplina;
import sga.model.LotacaoTurma;
import sga.model.Matricula;
import sga.model.Professor;
import sga.model.Turma;
import sga.service.CadastroService;
import sga.service.MatriculaService;
import sga.service.RegraNegocioException;
import sga.service.RelatorioService;

/** Interface de console: só lê e mostra dados, toda regra fica no banco. */
public class MenuConsole {

    /** Ação de menu que pode falhar por regra de negócio. */
    @FunctionalInterface
    private interface Acao {
        void executar() throws RegraNegocioException;
    }

    private final Entrada entrada = new Entrada();
    private final CadastroService cadastro = new CadastroService();
    private final MatriculaService matriculas = new MatriculaService();
    private final RelatorioService relatorios = new RelatorioService();

    public void iniciar() {
        int opcao;
        do {
            System.out.println("\n===== SGA - Sistema de Gestão Acadêmica =====");
            System.out.println("1 - Cadastros");
            System.out.println("2 - Matricular aluno");
            System.out.println("3 - Lançar notas / exame");
            System.out.println("4 - Relatórios");
            System.out.println("0 - Sair");
            opcao = entrada.lerInt("Opção");
            switch (opcao) {
                case 1 -> menuCadastros();
                case 2 -> tratar(this::matricularAluno);
                case 3 -> menuNotas();
                case 4 -> menuRelatorios();
                case 0 -> System.out.println("Até logo!");
                default -> System.out.println("Opção inválida.");
            }
        } while (opcao != 0);
    }

    /** Executa a ação e mostra a mensagem de erro (do banco ou da validação) sem derrubar o programa. */
    private void tratar(Acao acao) {
        try {
            acao.executar();
        } catch (RegraNegocioException | IllegalArgumentException e) {
            System.out.println("\n[ERRO] " + e.getMessage());
        } catch (IllegalStateException e) {
            System.out.println("\n[CONFIGURAÇÃO] " + e.getMessage());
        }
    }

    // ===================================================================
    // Cadastros
    // ===================================================================

    private void menuCadastros() {
        int opcao;
        do {
            System.out.println("\n--- Cadastros ---");
            System.out.println("1 - Cursos");
            System.out.println("2 - Disciplinas");
            System.out.println("3 - Professores");
            System.out.println("4 - Alunos");
            System.out.println("5 - Turmas");
            System.out.println("0 - Voltar");
            opcao = entrada.lerInt("Opção");
            switch (opcao) {
                case 1 -> menuCursos();
                case 2 -> menuDisciplinas();
                case 3 -> menuProfessores();
                case 4 -> menuAlunos();
                case 5 -> menuTurmas();
                case 0 -> { }
                default -> System.out.println("Opção inválida.");
            }
        } while (opcao != 0);
    }

    private void menuCursos() {
        System.out.println("\n--- Cursos ---\n1 - Cadastrar\n2 - Listar\n0 - Voltar");
        switch (entrada.lerInt("Opção")) {
            case 1 -> tratar(() -> {
                String nome = entrada.lerTexto("Nome do curso");
                int carga = entrada.lerInt("Carga horária total");
                String turno = entrada.lerTexto("Turno (Matutino, Vespertino ou Noturno)");
                Curso curso = cadastro.cadastrarCurso(nome, carga, turno);
                System.out.println("Curso cadastrado com id " + curso.getIdCurso() + ".");
            });
            case 2 -> tratar(() -> {
                System.out.printf("%-4s %-40s %-8s %-10s%n", "ID", "Nome", "Carga", "Turno");
                for (Curso c : cadastro.listarCursos()) {
                    System.out.printf("%-4d %-40s %-8d %-10s%n", c.getIdCurso(), c.getNome(),
                            c.getCargaHorariaTotal(), c.getTurno());
                }
            });
            default -> { }
        }
    }

    private void menuDisciplinas() {
        System.out.println("\n--- Disciplinas ---\n1 - Cadastrar\n2 - Listar\n3 - Adicionar pré-requisito\n0 - Voltar");
        switch (entrada.lerInt("Opção")) {
            case 1 -> tratar(() -> {
                int idCurso = entrada.lerInt("ID do curso");
                String nome = entrada.lerTexto("Nome da disciplina");
                int carga = entrada.lerInt("Carga horária");
                int periodo = entrada.lerInt("Período (1 a 12)");
                Disciplina d = cadastro.cadastrarDisciplina(idCurso, nome, carga, periodo);
                System.out.println("Disciplina cadastrada com id " + d.getIdDisciplina() + ".");
            });
            case 2 -> tratar(() -> {
                System.out.printf("%-4s %-6s %-38s %-7s %-7s%n", "ID", "Curso", "Nome", "Carga", "Período");
                for (Disciplina d : cadastro.listarDisciplinas()) {
                    System.out.printf("%-4d %-6d %-38s %-7d %-7d%n", d.getIdDisciplina(), d.getIdCurso(),
                            d.getNome(), d.getCargaHoraria(), d.getPeriodo());
                    for (Disciplina req : cadastro.listarPreRequisitos(d.getIdDisciplina())) {
                        System.out.println("       exige: " + req.getNome());
                    }
                }
            });
            case 3 -> tratar(() -> {
                int idDisciplina = entrada.lerInt("ID da disciplina");
                int idRequisito = entrada.lerInt("ID da disciplina que é pré-requisito");
                cadastro.adicionarPreRequisito(idDisciplina, idRequisito);
                System.out.println("Pré-requisito cadastrado.");
            });
            default -> { }
        }
    }

    private void menuProfessores() {
        System.out.println("\n--- Professores ---\n1 - Cadastrar\n2 - Listar\n0 - Voltar");
        switch (entrada.lerInt("Opção")) {
            case 1 -> tratar(() -> {
                String nome = entrada.lerTexto("Nome");
                String cpf = entrada.lerTexto("CPF");
                String email = entrada.lerTexto("E-mail");
                String titulacao = entrada.lerTexto("Titulação (Graduado, Especialista, Mestre ou Doutor)");
                var admissao = entrada.lerData("Data de admissão");
                Professor p = cadastro.cadastrarProfessor(nome, cpf, email, titulacao, admissao);
                System.out.println("Professor cadastrado com id " + p.getIdProfessor() + ".");
            });
            case 2 -> tratar(() -> {
                System.out.printf("%-4s %-34s %-14s%n", "ID", "Professor", "CPF");
                for (Professor p : cadastro.listarProfessores()) {
                    System.out.printf("%-4d %-34s %-14s%n", p.getIdProfessor(), p.getIdentificacao(), p.getCpf());
                }
            });
            default -> { }
        }
    }

    private void menuAlunos() {
        System.out.println("\n--- Alunos ---\n1 - Cadastrar\n2 - Listar\n3 - Alterar status (Ativo/Trancado/Formado)\n0 - Voltar");
        switch (entrada.lerInt("Opção")) {
            case 1 -> tratar(() -> {
                String ra = entrada.lerTexto("RA");
                String nome = entrada.lerTexto("Nome");
                String cpf = entrada.lerTexto("CPF");
                String email = entrada.lerTexto("E-mail");
                var nascimento = entrada.lerData("Data de nascimento");
                int idCurso = entrada.lerInt("ID do curso");
                Aluno a = cadastro.cadastrarAluno(ra, nome, cpf, email, nascimento, idCurso);
                System.out.println("Aluno cadastrado com id " + a.getIdAluno() + ".");
            });
            case 2 -> tratar(() -> {
                System.out.printf("%-4s %-14s %-32s %-6s %-9s%n", "ID", "Identificação", "Nome", "Curso", "Status");
                for (Aluno a : cadastro.listarAlunos()) {
                    System.out.printf("%-4d %-14s %-32s %-6d %-9s%n", a.getIdAluno(), a.getIdentificacao(),
                            a.getNome(), a.getIdCurso(), a.getStatus());
                }
            });
            case 3 -> tratar(() -> {
                int id = entrada.lerInt("ID do aluno");
                String status = entrada.lerTexto("Novo status (Ativo, Trancado ou Formado)");
                Aluno a = cadastro.alterarStatusAluno(id, status);
                System.out.println(a.getNome() + " agora está " + a.getStatus() + ".");
            });
            default -> { }
        }
    }

    private void menuTurmas() {
        System.out.println("\n--- Turmas ---\n1 - Abrir turma\n2 - Listar\n0 - Voltar");
        switch (entrada.lerInt("Opção")) {
            case 1 -> tratar(() -> {
                int idDisciplina = entrada.lerInt("ID da disciplina");
                int idProfessor = entrada.lerInt("ID do professor");
                String semestre = entrada.lerTexto("Semestre (ex.: 2026.2)");
                int vagas = entrada.lerInt("Vagas");
                int totalAulas = entrada.lerInt("Total de aulas");
                Turma t = cadastro.abrirTurma(idDisciplina, idProfessor, semestre, vagas, totalAulas);
                System.out.println("Turma aberta com id " + t.getIdTurma() + ".");
            });
            case 2 -> tratar(() -> {
                System.out.printf("%-4s %-11s %-9s %-6s %-6s %-6s%n", "ID", "Disciplina", "Professor", "Sem.", "Vagas", "Aulas");
                for (Turma t : cadastro.listarTurmas()) {
                    System.out.printf("%-4d %-11d %-9d %-6s %-6d %-6d%n", t.getIdTurma(), t.getIdDisciplina(),
                            t.getIdProfessor(), t.getSemestre(), t.getVagas(), t.getTotalAulas());
                }
            });
            default -> { }
        }
    }

    // ===================================================================
    // Matrícula
    // ===================================================================

    private void matricularAluno() throws RegraNegocioException {
        System.out.println("\n--- Matricular aluno ---");
        int idAluno = entrada.lerInt("ID do aluno");
        int idTurma = entrada.lerInt("ID da turma");
        Matricula m = matriculas.matricular(idAluno, idTurma);
        System.out.println("Matrícula realizada! Número da matrícula: " + m.getIdMatricula());
    }

    // ===================================================================
    // Notas e exame
    // ===================================================================

    private void menuNotas() {
        int opcao;
        do {
            System.out.println("\n--- Notas e exame ---");
            System.out.println("1 - Listar matrículas de uma turma");
            System.out.println("2 - Lançar N1, N2 e faltas");
            System.out.println("3 - Lançar exame");
            System.out.println("0 - Voltar");
            opcao = entrada.lerInt("Opção");
            switch (opcao) {
                case 1 -> tratar(this::listarMatriculasDaTurma);
                case 2 -> tratar(this::lancarNotas);
                case 3 -> tratar(this::lancarExame);
                case 0 -> { }
                default -> System.out.println("Opção inválida.");
            }
        } while (opcao != 0);
    }

    private void listarMatriculasDaTurma() throws RegraNegocioException {
        int idTurma = entrada.lerInt("ID da turma");
        System.out.printf("%-9s %-30s %-6s %-6s %-6s %-7s %-7s %-20s%n",
                "Matrícula", "Aluno", "N1", "N2", "Exame", "Faltas", "Média", "Situação");
        for (Matricula m : matriculas.listarPorTurma(idTurma)) {
            System.out.printf("%-9d %-30s %-6s %-6s %-6s %-7d %-7s %-20s%n", m.getIdMatricula(), m.getNomeAluno(),
                    formatar(m.getN1()), formatar(m.getN2()), formatar(m.getExame()), m.getFaltas(),
                    formatar(m.getMediaFinal()), m.getSituacao());
        }
    }

    private void lancarNotas() throws RegraNegocioException {
        int idMatricula = entrada.lerInt("ID da matrícula");
        Double n1 = entrada.lerDecimalOpcional("N1");
        Double n2 = entrada.lerDecimalOpcional("N2");
        int faltas = entrada.lerInt("Faltas");
        mostrarResultado(matriculas.lancarNotas(idMatricula, n1, n2, faltas));
    }

    private void lancarExame() throws RegraNegocioException {
        int idMatricula = entrada.lerInt("ID da matrícula");
        double exame = entrada.lerDecimal("Nota do exame");
        mostrarResultado(matriculas.lancarExame(idMatricula, exame));
    }

    private void mostrarResultado(Matricula m) {
        System.out.printf("Matrícula %d -> N1 %s | N2 %s | Exame %s | Faltas %d | Média final %s | Situação: %s%n",
                m.getIdMatricula(), formatar(m.getN1()), formatar(m.getN2()), formatar(m.getExame()),
                m.getFaltas(), formatar(m.getMediaFinal()), m.getSituacao());
    }

    // ===================================================================
    // Relatórios
    // ===================================================================

    private void menuRelatorios() {
        int opcao;
        do {
            System.out.println("\n--- Relatórios ---");
            System.out.println("1 - Lotação das turmas");
            System.out.println("2 - Desempenho das turmas");
            System.out.println("3 - Histórico de um aluno");
            System.out.println("0 - Voltar");
            opcao = entrada.lerInt("Opção");
            switch (opcao) {
                case 1 -> tratar(this::relatorioLotacao);
                case 2 -> tratar(this::relatorioDesempenho);
                case 3 -> tratar(this::relatorioHistorico);
                case 0 -> { }
                default -> System.out.println("Opção inválida.");
            }
        } while (opcao != 0);
    }

    private void relatorioLotacao() throws RegraNegocioException {
        System.out.printf("%-4s %-34s %-26s %-7s %-6s %-6s %-9s %-7s%n",
                "ID", "Disciplina", "Professor", "Sem.", "Vagas", "Matr.", "Restantes", "Ocup.%");
        for (LotacaoTurma t : relatorios.lotacaoDasTurmas()) {
            System.out.printf("%-4d %-34s %-26s %-7s %-6d %-6d %-9d %-7s%n", t.idTurma(),
                    t.disciplina(), t.professor(), t.semestre(), t.vagas(), t.matriculados(),
                    t.vagasRestantes(), formatar(t.pctOcupacao()));
        }
    }

    private void relatorioDesempenho() throws RegraNegocioException {
        System.out.printf("%-4s %-34s %-7s %-7s %-7s %-7s %-7s %-9s %-9s%n",
                "ID", "Disciplina", "Sem.", "Alunos", "Média", "Maior", "Menor", "Aprov.%", "Reprov.%");
        for (DesempenhoTurma t : relatorios.desempenhoDasTurmas()) {
            System.out.printf("%-4d %-34s %-7s %-7d %-7s %-7s %-7s %-9s %-9s%n", t.idTurma(), t.disciplina(),
                    t.semestre(), t.totalAlunos(), formatar(t.mediaTurma()), formatar(t.maiorNota()),
                    formatar(t.menorNota()), formatar(t.pctAprovados()), formatar(t.pctReprovados()));
        }
    }

    private void relatorioHistorico() throws RegraNegocioException {
        int idAluno = entrada.lerInt("ID do aluno");
        Aluno aluno = cadastro.buscarAluno(idAluno);
        System.out.println("Ordenar por: 1 - semestre (padrão)  2 - média final (maior primeiro)");
        int ordem = entrada.lerInt("Opção");
        List<Matricula> historico = ordem == 2
                ? matriculas.historicoPorMedia(idAluno)
                : matriculas.historicoPorSemestre(idAluno);

        System.out.println("\nHistórico de " + aluno.getNome() + " (" + aluno.getIdentificacao() + ")");
        System.out.printf("%-7s %-34s %-6s %-6s %-6s %-7s %-8s %-7s %-20s%n",
                "Sem.", "Disciplina", "N1", "N2", "Exame", "Faltas", "Freq.%", "Média", "Situação");
        for (Matricula m : historico) {
            System.out.printf("%-7s %-34s %-6s %-6s %-6s %-7d %-8s %-7s %-20s%n", m.getSemestre(),
                    m.getDisciplina(), formatar(m.getN1()), formatar(m.getN2()), formatar(m.getExame()),
                    m.getFaltas(), formatar(m.getFrequencia()), formatar(m.getMediaFinal()), m.getSituacao());
        }
        Double cr = relatorios.coeficienteRendimento(idAluno);
        System.out.println("Coeficiente de rendimento (CR): " + formatar(cr));
    }

    /** Número com 2 casas e vírgula; "-" quando não há valor. */
    private static String formatar(Double valor) {
        return valor == null ? "-" : String.format(Locale.forLanguageTag("pt-BR"), "%.2f", valor);
    }
}
