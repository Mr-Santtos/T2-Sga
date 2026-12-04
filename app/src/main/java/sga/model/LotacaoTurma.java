package sga.model;

/** Uma linha da view vw_turmas_lotacao. */
public record LotacaoTurma(int idTurma, String disciplina, String professor, String semestre,
                           int vagas, int matriculados, int vagasRestantes, double pctOcupacao) {
}
