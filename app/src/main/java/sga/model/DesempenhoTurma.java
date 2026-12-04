package sga.model;

/** Uma linha da view vw_desempenho_turma (valores nulos quando a turma ainda não tem notas). */
public record DesempenhoTurma(int idTurma, String disciplina, String semestre, int totalAlunos,
                              Double mediaTurma, Double maiorNota, Double menorNota,
                              Double pctAprovados, Double pctReprovados) {
}
