package sga.model;

public class Disciplina {

    private int idDisciplina;
    private int idCurso;
    private String nome;
    private int cargaHoraria;
    private int periodo;

    public Disciplina(int idDisciplina, int idCurso, String nome, int cargaHoraria, int periodo) {
        this.idDisciplina = idDisciplina;
        setIdCurso(idCurso);
        setNome(nome);
        setCargaHoraria(cargaHoraria);
        setPeriodo(periodo);
    }

    public Disciplina(int idCurso, String nome, int cargaHoraria, int periodo) {
        this(0, idCurso, nome, cargaHoraria, periodo);
    }

    public int getIdDisciplina() {
        return idDisciplina;
    }

    public void setIdDisciplina(int idDisciplina) {
        this.idDisciplina = idDisciplina;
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

    public String getNome() {
        return nome;
    }

    public final void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome da disciplina é obrigatório.");
        }
        this.nome = nome.trim();
    }

    public int getCargaHoraria() {
        return cargaHoraria;
    }

    public final void setCargaHoraria(int cargaHoraria) {
        if (cargaHoraria <= 0) {
            throw new IllegalArgumentException("Carga horária deve ser maior que zero.");
        }
        this.cargaHoraria = cargaHoraria;
    }

    public int getPeriodo() {
        return periodo;
    }

    public final void setPeriodo(int periodo) {
        if (periodo < 1 || periodo > 12) {
            throw new IllegalArgumentException("Período deve estar entre 1 e 12.");
        }
        this.periodo = periodo;
    }

    @Override
    public String toString() {
        return nome + " (" + cargaHoraria + "h, " + periodo + "º período)";
    }
}
