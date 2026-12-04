package sga.model;

import java.time.LocalDate;
import java.util.List;

public class Professor extends Pessoa {

    public static final List<String> TITULACOES_VALIDAS = List.of("Graduado", "Especialista", "Mestre", "Doutor");

    private int idProfessor;
    private String titulacao;
    private LocalDate dataAdmissao;

    public Professor(int idProfessor, String nome, String cpf, String email,
                     String titulacao, LocalDate dataAdmissao) {
        super(nome, cpf, email);
        this.idProfessor = idProfessor;
        setTitulacao(titulacao);
        setDataAdmissao(dataAdmissao);
    }

    /** Professor novo, ainda sem id. */
    public Professor(String nome, String cpf, String email, String titulacao, LocalDate dataAdmissao) {
        this(0, nome, cpf, email, titulacao, dataAdmissao);
    }

    @Override
    public String getIdentificacao() {
        return titulacao + " " + getNome();
    }

    /** Aqui o nome já vem dentro da identificação. */
    @Override
    public String toString() {
        return getIdentificacao();
    }

    public int getIdProfessor() {
        return idProfessor;
    }

    public void setIdProfessor(int idProfessor) {
        this.idProfessor = idProfessor;
    }

    public String getTitulacao() {
        return titulacao;
    }

    public final void setTitulacao(String titulacao) {
        if (!TITULACOES_VALIDAS.contains(titulacao)) {
            throw new IllegalArgumentException("Titulação inválida. Use: " + String.join(", ", TITULACOES_VALIDAS));
        }
        this.titulacao = titulacao;
    }

    public LocalDate getDataAdmissao() {
        return dataAdmissao;
    }

    public final void setDataAdmissao(LocalDate dataAdmissao) {
        if (dataAdmissao == null || dataAdmissao.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Data de admissão inválida.");
        }
        this.dataAdmissao = dataAdmissao;
    }
}
