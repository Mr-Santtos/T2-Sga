package sga.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import sga.dao.AlunoDAO;
import sga.dao.AlunoDAOImpl;
import sga.dao.CursoDAO;
import sga.dao.CursoDAOImpl;
import sga.dao.DisciplinaDAO;
import sga.dao.DisciplinaDAOImpl;
import sga.dao.ProfessorDAO;
import sga.dao.ProfessorDAOImpl;
import sga.dao.TurmaDAO;
import sga.dao.TurmaDAOImpl;
import sga.model.Aluno;
import sga.model.Curso;
import sga.model.Disciplina;
import sga.model.Professor;
import sga.model.Turma;

/**
 * Cadastros básicos. Os construtores do modelo validam os dados
 * (IllegalArgumentException); erros do banco viram RegraNegocioException.
 */
public class CadastroService {

    private final CursoDAO cursoDAO = new CursoDAOImpl();
    private final DisciplinaDAO disciplinaDAO = new DisciplinaDAOImpl();
    private final ProfessorDAO professorDAO = new ProfessorDAOImpl();
    private final AlunoDAO alunoDAO = new AlunoDAOImpl();
    private final TurmaDAO turmaDAO = new TurmaDAOImpl();

    // ---------------- Curso ----------------

    public Curso cadastrarCurso(String nome, int cargaHorariaTotal, String turno) throws RegraNegocioException {
        Curso curso = new Curso(nome, cargaHorariaTotal, turno);
        try {
            cursoDAO.inserir(curso);
            return curso;
        } catch (SQLException e) {
            throw TradutorErroBD.traduzir(e);
        }
    }

    public List<Curso> listarCursos() throws RegraNegocioException {
        try {
            return cursoDAO.listarTodos();
        } catch (SQLException e) {
            throw TradutorErroBD.traduzir(e);
        }
    }

    // ---------------- Disciplina ----------------

    public Disciplina cadastrarDisciplina(int idCurso, String nome, int cargaHoraria, int periodo)
            throws RegraNegocioException {
        Disciplina disciplina = new Disciplina(idCurso, nome, cargaHoraria, periodo);
        try {
            disciplinaDAO.inserir(disciplina);
            return disciplina;
        } catch (SQLException e) {
            throw TradutorErroBD.traduzir(e);
        }
    }

    public List<Disciplina> listarDisciplinas() throws RegraNegocioException {
        try {
            return disciplinaDAO.listarTodos();
        } catch (SQLException e) {
            throw TradutorErroBD.traduzir(e);
        }
    }

    public void adicionarPreRequisito(int idDisciplina, int idRequisito) throws RegraNegocioException {
        try {
            disciplinaDAO.adicionarPreRequisito(idDisciplina, idRequisito);
        } catch (SQLException e) {
            throw TradutorErroBD.traduzir(e);
        }
    }

    public List<Disciplina> listarPreRequisitos(int idDisciplina) throws RegraNegocioException {
        try {
            return disciplinaDAO.listarPreRequisitos(idDisciplina);
        } catch (SQLException e) {
            throw TradutorErroBD.traduzir(e);
        }
    }

    // ---------------- Professor ----------------

    public Professor cadastrarProfessor(String nome, String cpf, String email, String titulacao,
                                        LocalDate dataAdmissao) throws RegraNegocioException {
        Professor professor = new Professor(nome, cpf, email, titulacao, dataAdmissao);
        try {
            professorDAO.inserir(professor);
            return professor;
        } catch (SQLException e) {
            throw TradutorErroBD.traduzir(e);
        }
    }

    public List<Professor> listarProfessores() throws RegraNegocioException {
        try {
            return professorDAO.listarTodos();
        } catch (SQLException e) {
            throw TradutorErroBD.traduzir(e);
        }
    }

    // ---------------- Aluno ----------------

    public Aluno cadastrarAluno(String ra, String nome, String cpf, String email, LocalDate dataNascimento,
                                int idCurso) throws RegraNegocioException {
        Aluno aluno = new Aluno(ra, nome, cpf, email, dataNascimento, idCurso);
        try {
            alunoDAO.inserir(aluno);
            return aluno;
        } catch (SQLException e) {
            throw TradutorErroBD.traduzir(e);
        }
    }

    public List<Aluno> listarAlunos() throws RegraNegocioException {
        try {
            return alunoDAO.listarTodos();
        } catch (SQLException e) {
            throw TradutorErroBD.traduzir(e);
        }
    }

    public Aluno buscarAluno(int idAluno) throws RegraNegocioException {
        try {
            Aluno aluno = alunoDAO.buscarPorId(idAluno);
            if (aluno == null) {
                throw new RegraNegocioException("Aluno não encontrado.");
            }
            return aluno;
        } catch (SQLException e) {
            throw TradutorErroBD.traduzir(e);
        }
    }

    /** Muda o status (Ativo, Trancado, Formado); é o caminho certo em vez de excluir o aluno. */
    public Aluno alterarStatusAluno(int idAluno, String novoStatus) throws RegraNegocioException {
        Aluno aluno = buscarAluno(idAluno);
        aluno.setStatus(novoStatus);
        try {
            alunoDAO.atualizar(aluno);
            return aluno;
        } catch (SQLException e) {
            throw TradutorErroBD.traduzir(e);
        }
    }

    // ---------------- Turma ----------------

    public Turma abrirTurma(int idDisciplina, int idProfessor, String semestre, int vagas, int totalAulas)
            throws RegraNegocioException {
        Turma turma = new Turma(idDisciplina, idProfessor, semestre, vagas, totalAulas);
        try {
            turmaDAO.inserir(turma);
            return turma;
        } catch (SQLException e) {
            throw TradutorErroBD.traduzir(e);
        }
    }

    public List<Turma> listarTurmas() throws RegraNegocioException {
        try {
            return turmaDAO.listarTodos();
        } catch (SQLException e) {
            throw TradutorErroBD.traduzir(e);
        }
    }
}
