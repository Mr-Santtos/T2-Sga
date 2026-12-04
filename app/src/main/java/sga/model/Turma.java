package sga.model;

import java.util.regex.Pattern;

public class Turma {

    private static final Pattern FORMATO_SEMESTRE = Pattern.compile("^\\d{4}\\.[12]$");

    private int idTurma;
    private int idDisciplina;
    private int idProfessor;
    private String semestre;
    private int vagas;
    private int totalAulas;

    public Turma(int idTurma, int idDisciplina, int idProfessor, String semestre, int vagas, int totalAulas) {
        this.idTurma = idTurma;
        setIdDisciplina(idDisciplina);
        setIdProfessor(idProfessor);
        setSemestre(semestre);
        setVagas(vagas);
        setTotalAulas(totalAulas);
    }

    public Turma(int idDisciplina, int idProfessor, String semestre, int vagas, int totalAulas) {
        this(0, idDisciplina, idProfessor, semestre, vagas, totalAulas);
    }

    public int getIdTurma() {
        return idTurma;
    }

    public void setIdTurma(int idTurma) {
        this.idTurma = idTurma;
    }

    public int getIdDisciplina() {
        return idDisciplina;
    }

    public final void setIdDisciplina(int idDisciplina) {
        if (idDisciplina <= 0) {
            throw new IllegalArgumentException("Disciplina inválida.");
        }
        this.idDisciplina = idDisciplina;
    }

    public int getIdProfessor() {
        return idProfessor;
    }

    public final void setIdProfessor(int idProfessor) {
        if (idProfessor <= 0) {
            throw new IllegalArgumentException("Professor inválido.");
        }
        this.idProfessor = idProfessor;
    }

    public String getSemestre() {
        return semestre;
    }

    public final void setSemestre(String semestre) {
        if (semestre == null || !FORMATO_SEMESTRE.matcher(semestre.trim()).matches()) {
            throw new IllegalArgumentException("Semestre deve estar no formato AAAA.S (ex.: 2026.2).");
        }
        this.semestre = semestre.trim();
    }

    public int getVagas() {
        return vagas;
    }

    public final void setVagas(int vagas) {
        if (vagas <= 0) {
            throw new IllegalArgumentException("Vagas deve ser maior que zero.");
        }
        this.vagas = vagas;
    }

    public int getTotalAulas() {
        return totalAulas;
    }

    public final void setTotalAulas(int totalAulas) {
        if (totalAulas <= 0) {
            throw new IllegalArgumentException("Total de aulas deve ser maior que zero.");
        }
        this.totalAulas = totalAulas;
    }

    @Override
    public String toString() {
        return "Turma " + idTurma + " - " + semestre;
    }
}
