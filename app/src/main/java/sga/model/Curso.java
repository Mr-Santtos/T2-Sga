package sga.model;

import java.util.List;

public class Curso {

    public static final List<String> TURNOS_VALIDOS = List.of("Matutino", "Vespertino", "Noturno");

    private int idCurso;
    private String nome;
    private int cargaHorariaTotal;
    private String turno;

    public Curso(int idCurso, String nome, int cargaHorariaTotal, String turno) {
        this.idCurso = idCurso;
        setNome(nome);
        setCargaHorariaTotal(cargaHorariaTotal);
        setTurno(turno);
    }

    public Curso(String nome, int cargaHorariaTotal, String turno) {
        this(0, nome, cargaHorariaTotal, turno);
    }

    public int getIdCurso() {
        return idCurso;
    }

    public void setIdCurso(int idCurso) {
        this.idCurso = idCurso;
    }

    public String getNome() {
        return nome;
    }

    public final void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome do curso é obrigatório.");
        }
        this.nome = nome.trim();
    }

    public int getCargaHorariaTotal() {
        return cargaHorariaTotal;
    }

    public final void setCargaHorariaTotal(int cargaHorariaTotal) {
        if (cargaHorariaTotal <= 0) {
            throw new IllegalArgumentException("Carga horária total deve ser maior que zero.");
        }
        this.cargaHorariaTotal = cargaHorariaTotal;
    }

    public String getTurno() {
        return turno;
    }

    public final void setTurno(String turno) {
        if (!TURNOS_VALIDOS.contains(turno)) {
            throw new IllegalArgumentException("Turno inválido. Use: " + String.join(", ", TURNOS_VALIDOS));
        }
        this.turno = turno;
    }

    @Override
    public String toString() {
        return nome + " (" + turno + ")";
    }
}
