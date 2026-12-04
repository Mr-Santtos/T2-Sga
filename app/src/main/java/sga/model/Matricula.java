package sga.model;

import java.time.LocalDate;

/**
 * Matrícula de um aluno em uma turma.
 * media_final e situacao são calculadas pelo BANCO (functions e triggers);
 * a aplicação só lê esses valores, não reimplementa as regras.
 */
public class Matricula {

    private int idMatricula;
    private int idAluno;
    private int idTurma;
    private LocalDate dataMatricula;
    private Double n1;
    private Double n2;
    private Double exame;
    private int faltas;
    private Double mediaFinal;
    private String situacao;

    // Campos extras, preenchidos só quando a consulta traz o JOIN (histórico, lista por turma)
    private String semestre;
    private String disciplina;
    private String nomeAluno;
    private Double frequencia;

    /** Matrícula nova: só aluno e turma; o resto o banco preenche. */
    public Matricula(int idAluno, int idTurma) {
        this.idAluno = idAluno;
        this.idTurma = idTurma;
    }

    /** Construtor completo (usado pelo DAO ao ler do banco). */
    public Matricula(int idMatricula, int idAluno, int idTurma, LocalDate dataMatricula,
                     Double n1, Double n2, Double exame, int faltas, Double mediaFinal, String situacao) {
        this.idMatricula = idMatricula;
        this.idAluno = idAluno;
        this.idTurma = idTurma;
        this.dataMatricula = dataMatricula;
        this.n1 = n1;
        this.n2 = n2;
        this.exame = exame;
        this.faltas = faltas;
        this.mediaFinal = mediaFinal;
        this.situacao = situacao;
    }

    private static Double validarNota(Double nota, String campo) {
        if (nota != null && (nota < 0 || nota > 10)) {
            throw new IllegalArgumentException(campo + " deve estar entre 0 e 10.");
        }
        return nota;
    }

    public int getIdMatricula() {
        return idMatricula;
    }

    public void setIdMatricula(int idMatricula) {
        this.idMatricula = idMatricula;
    }

    public int getIdAluno() {
        return idAluno;
    }

    public int getIdTurma() {
        return idTurma;
    }

    public LocalDate getDataMatricula() {
        return dataMatricula;
    }

    public Double getN1() {
        return n1;
    }

    public void setN1(Double n1) {
        this.n1 = validarNota(n1, "N1");
    }

    public Double getN2() {
        return n2;
    }

    public void setN2(Double n2) {
        this.n2 = validarNota(n2, "N2");
    }

    public Double getExame() {
        return exame;
    }

    public void setExame(Double exame) {
        this.exame = validarNota(exame, "Exame");
    }

    public int getFaltas() {
        return faltas;
    }

    public void setFaltas(int faltas) {
        if (faltas < 0) {
            throw new IllegalArgumentException("Faltas não pode ser negativo.");
        }
        this.faltas = faltas;
    }

    public Double getMediaFinal() {
        return mediaFinal;
    }

    public String getSituacao() {
        return situacao;
    }

    public String getSemestre() {
        return semestre;
    }

    public String getDisciplina() {
        return disciplina;
    }

    public String getNomeAluno() {
        return nomeAluno;
    }

    public Double getFrequencia() {
        return frequencia;
    }

    /** Dados que só aparecem em consultas com JOIN. */
    public void setDadosDeConsulta(String semestre, String disciplina, String nomeAluno, Double frequencia) {
        this.semestre = semestre;
        this.disciplina = disciplina;
        this.nomeAluno = nomeAluno;
        this.frequencia = frequencia;
    }

    @Override
    public String toString() {
        return "Matrícula " + idMatricula + " (aluno " + idAluno + ", turma " + idTurma + ") - " + situacao;
    }
}
