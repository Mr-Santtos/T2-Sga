package sga.model;

import java.time.LocalDate;
import java.util.List;

public class Aluno extends Pessoa {

    public static final List<String> STATUS_VALIDOS = List.of("Ativo", "Trancado", "Formado");

    private int idAluno;
    private String ra;
    private LocalDate dataNascimento;
    private int idCurso;
    private String status;

    /** Construtor completo (usado pelo DAO ao ler do banco). */
    public Aluno(int idAluno, String ra, String nome, String cpf, String email,
                 LocalDate dataNascimento, int idCurso, String status) {
        super(nome, cpf, email);
        this.idAluno = idAluno;
        setRa(ra);
        setDataNascimento(dataNascimento);
        setIdCurso(idCurso);
        setStatus(status);
    }

    /** Aluno novo: ainda sem id e com status Ativo. */
    public Aluno(String ra, String nome, String cpf, String email, LocalDate dataNascimento, int idCurso) {
        this(0, ra, nome, cpf, email, dataNascimento, idCurso, "Ativo");
    }

    @Override
    public String getIdentificacao() {
        return "RA " + ra;
    }

    public int getIdAluno() {
        return idAluno;
    }

    public void setIdAluno(int idAluno) {
        this.idAluno = idAluno;
    }

    public String getRa() {
        return ra;
    }

    public final void setRa(String ra) {
        if (ra == null || ra.isBlank()) {
            throw new IllegalArgumentException("RA é obrigatório.");
        }
        this.ra = ra.trim();
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public final void setDataNascimento(LocalDate dataNascimento) {
        if (dataNascimento == null || dataNascimento.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Data de nascimento inválida.");
        }
        this.dataNascimento = dataNascimento;
    }

    public int getIdCurso() {
        return idCurso;
    }

    public final void setIdCurso(int idCurso) {
        if (idCurso <= 0) {
            throw new IllegalArgumentException("Curso inválido.");
        }
        this.idCurso = idCurso;
    }

    public String getStatus() {
        return status;
    }

    public final void setStatus(String status) {
        if (!STATUS_VALIDOS.contains(status)) {
            throw new IllegalArgumentException("Status inválido. Use: " + String.join(", ", STATUS_VALIDOS));
        }
        this.status = status;
    }
}
