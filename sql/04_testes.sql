-- =====================================================================
-- SGA - T2
-- 04_testes.sql : roteiro de testes obrigatório
--
-- Rode DEPOIS de 01, 02 e 03. Os testes matriculam o aluno 14 na turma 6
-- e mexem nas notas dessa matrícula; o início do script apaga essa matrícula
-- de teste, então ele pode ser repetido quantas vezes quiser.
-- (Só o teste opcional sp_fechar_semestre, no fim, é definitivo: depois dele
-- recrie o banco rodando 01, 02 e 03.)
--
-- Testes que DEVEM FALHAR usam o helper sp_teste_erro_esperado, que executa
-- o comando, captura o erro e mostra uma linha "OK: erro esperado".
-- Assim o script inteiro roda sem parar no primeiro erro.
-- Cada SELECT/CALL abaixo gera uma aba de resultado no cliente.
--
-- Dados usados (de 02_dados.sql):
--   aluno 13 = Trancado | aluno 20 = Formado | aluno 14 = Ativo, sem Lógica
--   aluno 4  = reprovado em Lógica | turma 5 = lotada (5/5)
--   turma 6  = Lógica 2026.2 (aberta) | turma 2 = POO (exige Lógica)
-- =====================================================================

USE sga;

-- Limpa a matrícula de teste de execuções anteriores (aluno 14 na turma 6)
DELETE FROM log_nota
 WHERE id_matricula IN (SELECT id_matricula FROM matricula WHERE id_aluno = 14 AND id_turma = 6);
DELETE FROM matricula WHERE id_aluno = 14 AND id_turma = 6;

DELIMITER $$

DROP PROCEDURE IF EXISTS sp_teste_erro_esperado$$
CREATE PROCEDURE sp_teste_erro_esperado(IN p_descricao VARCHAR(150), IN p_comando TEXT)
BEGIN
    DECLARE v_errno INT DEFAULT NULL;
    DECLARE v_msg   TEXT DEFAULT NULL;
    DECLARE CONTINUE HANDLER FOR SQLEXCEPTION
    BEGIN
        GET DIAGNOSTICS CONDITION 1 v_errno = MYSQL_ERRNO, v_msg = MESSAGE_TEXT;
    END;

    SET @cmd_teste = p_comando;
    PREPARE st_teste FROM @cmd_teste;
    EXECUTE st_teste;
    DEALLOCATE PREPARE st_teste;

    SELECT p_descricao AS teste,
           IF(v_errno IS NULL, 'FALHA: deveria ter dado erro, mas passou', 'OK: erro esperado') AS resultado,
           v_errno AS codigo_erro,
           v_msg   AS mensagem;
END$$

DELIMITER ;

-- =====================================================================
-- TESTE 1 - Matricular aluno em turma lotada -> deve falhar
-- =====================================================================
CALL sp_teste_erro_esperado('1) Matricular aluno 14 na turma 5 (lotada, 5/5)',
                            'CALL sp_matricular_aluno(14, 5)');

-- =====================================================================
-- TESTE 2 - Matricular aluno sem pré-requisito -> deve falhar
-- =====================================================================
CALL sp_teste_erro_esperado('2a) Aluno 14 (nunca cursou Lógica) na turma 2 (POO exige Lógica)',
                            'CALL sp_matricular_aluno(14, 2)');
CALL sp_teste_erro_esperado('2b) Aluno 4 (REPROVADO em Lógica) na turma 3 (Banco de Dados exige Lógica)',
                            'CALL sp_matricular_aluno(4, 3)');

-- =====================================================================
-- TESTE 3 - Matricular aluno trancado -> deve falhar
-- =====================================================================
CALL sp_teste_erro_esperado('3a) Aluno 13 (Trancado) na turma 6',
                            'CALL sp_matricular_aluno(13, 6)');
CALL sp_teste_erro_esperado('3b) Aluno 20 (Formado) na turma 6',
                            'CALL sp_matricular_aluno(20, 6)');

-- =====================================================================
-- TESTE 4 - Lançar nota 11 -> deve falhar (CHECK / RN07)
-- =====================================================================
CALL sp_teste_erro_esperado('4a) UPDATE direto com n1 = 11 (barrado pelo CHECK ck_mat_n1)',
                            'UPDATE matricula SET n1 = 11 WHERE id_matricula = 1');
CALL sp_teste_erro_esperado('4b) sp_lancar_notas com nota 11 (barrada pela procedure)',
                            'CALL sp_lancar_notas(1, 11, 5, 0)');
SELECT 'Conferência: a matrícula 1 continua com as notas originais' AS verificacao,
       n1, n2, media_final, situacao
  FROM matricula WHERE id_matricula = 1;

-- =====================================================================
-- TESTE 5 - Notas que levam a exame, depois exame -> situação final correta
--   N1 = 5,0 e N2 = 6,0  -> média 5,50  -> "Em exame"
--   exame = 6,0          -> (5,50 + 6,0) / 2 = 5,75 -> "Aprovado" (>= 5,0)
-- =====================================================================
CALL sp_matricular_aluno(14, 6);                       -- matrícula válida (turma 6 tem vagas)
SELECT id_matricula INTO @mat FROM matricula WHERE id_aluno = 14 AND id_turma = 6;

SELECT '5a) Matrícula criada: ainda sem notas' AS passo, id_matricula, n1, n2, exame, media_final, situacao
  FROM matricula WHERE id_matricula = @mat;

CALL sp_teste_erro_esperado('5b) Lançar exame antes de estar "Em exame" -> deve falhar',
                            CONCAT('CALL sp_lancar_exame(', @mat, ', 7)'));

CALL sp_lancar_notas(@mat, 5.0, 6.0, 2);
SELECT '5c) Após N1=5,0 N2=6,0 (esperado: média 5.50, Em exame)' AS passo,
       n1, n2, exame, faltas, media_final, situacao
  FROM matricula WHERE id_matricula = @mat;

CALL sp_lancar_exame(@mat, 6.0);
SELECT '5d) Após exame=6,0 (esperado: média final 5.75, Aprovado)' AS passo,
       n1, n2, exame, faltas, media_final, situacao
  FROM matricula WHERE id_matricula = @mat;

CALL sp_teste_erro_esperado('5e) Lançar exame de novo (já Aprovado) -> deve falhar',
                            CONCAT('CALL sp_lancar_exame(', @mat, ', 8)'));

-- =====================================================================
-- TESTE 6 - Nota 9 e 30% de faltas -> "Reprovado por falta" (RN04)
--   turma 6 tem 40 aulas; 12 faltas = 30% -> frequência 70% (< 75%)
-- =====================================================================
CALL sp_lancar_notas(@mat, 9.0, 9.0, 12);
SELECT '6a) Nota 9 e 12 faltas em 40 aulas (esperado: média 9.00, freq 70.00, Reprovado por falta)' AS passo,
       n1, n2, faltas, media_final,
       fn_frequencia(@mat) AS frequencia,
       fn_situacao(@mat)   AS situacao_pela_funcao,
       situacao            AS situacao_gravada
  FROM matricula WHERE id_matricula = @mat;

SELECT '6b) Caso já carregado: aluno 6 na turma 1 (nota 9, 12 faltas)' AS passo,
       aluno, disciplina, semestre, media_final, faltas, frequencia, situacao
  FROM vw_boletim WHERE id_aluno = 6 AND semestre = '2026.1';

SELECT '6c) Limite de frequência: aluno 10 tem exatamente 75,00% (10 faltas em 40) e passa' AS passo,
       aluno, media_final, faltas, frequencia, situacao
  FROM vw_boletim WHERE id_aluno = 10 AND semestre = '2026.1';

-- =====================================================================
-- TESTE 7 - Alterar uma nota -> registro aparece em log_nota (RN08)
-- =====================================================================
UPDATE matricula SET n2 = 8.5 WHERE id_matricula = @mat;

SELECT '7) Auditoria da matrícula de teste (n1, n2 e exame, em ordem cronológica)' AS passo;
SELECT id_log, id_matricula, campo, valor_antigo, valor_novo, usuario, data_alteracao
  FROM log_nota
 WHERE id_matricula = @mat
 ORDER BY id_log;

-- =====================================================================
-- TESTE 8 - Consultar as três views e conferir com cálculo manual
-- =====================================================================

-- 8a) vw_boletim de um aluno
SELECT '8a) vw_boletim - aluno 1 (Ana Beatriz)' AS view_testada;
SELECT * FROM vw_boletim WHERE id_aluno = 1 ORDER BY semestre, disciplina;

-- 8b) vw_turmas_lotacao  (esperado: T1 12/15=80,00 | T2 7/10=70,00 | T3 5/8=62,50 |
--                                   T4 6/8=75,00 | T5 5/5=100,00 | T6 1/6=16,67)
SELECT '8b) vw_turmas_lotacao' AS view_testada;
SELECT * FROM vw_turmas_lotacao ORDER BY id_turma;

-- 8c) vw_desempenho_turma - turma 1 (Lógica 2026.1) conferida com cálculo manual
--   médias finais: 8,50 7,75 6,25 4,75 2,75 9,00 9,00 4,50 7,00 6,63 7,00 4,50
--   soma = 77,63  ->  77,63 / 12 = 6,47 | maior 9,00 | menor 2,75
--   aprovados: 7 de 12 = 58,33% | reprovados (nota ou falta): 4 de 12 = 33,33%
SELECT '8c) vw_desempenho_turma - turma 1: valor da view x cálculo manual' AS view_testada;
SELECT 'media_turma' AS campo, media_turma AS valor_da_view, 6.47 AS calculo_manual,
       IF(media_turma = 6.47, 'CONFERE', 'DIVERGE') AS conferencia
  FROM vw_desempenho_turma WHERE id_turma = 1
UNION ALL
SELECT 'maior_nota', maior_nota, 9.00, IF(maior_nota = 9.00, 'CONFERE', 'DIVERGE')
  FROM vw_desempenho_turma WHERE id_turma = 1
UNION ALL
SELECT 'menor_nota', menor_nota, 2.75, IF(menor_nota = 2.75, 'CONFERE', 'DIVERGE')
  FROM vw_desempenho_turma WHERE id_turma = 1
UNION ALL
SELECT 'pct_aprovados', pct_aprovados, 58.33, IF(pct_aprovados = 58.33, 'CONFERE', 'DIVERGE')
  FROM vw_desempenho_turma WHERE id_turma = 1
UNION ALL
SELECT 'pct_reprovados', pct_reprovados, 33.33, IF(pct_reprovados = 33.33, 'CONFERE', 'DIVERGE')
  FROM vw_desempenho_turma WHERE id_turma = 1;

SELECT '8d) vw_desempenho_turma - todas as turmas' AS view_testada;
SELECT * FROM vw_desempenho_turma ORDER BY id_turma;

-- =====================================================================
-- EXTRAS: functions e procedures restantes
-- =====================================================================

-- CR do aluno 1: (8,50 + 8,75 + 7,75) / 3 disciplinas de 80h = 8,33
SELECT 'fn_cr_aluno(1) - esperado 8.33' AS teste, fn_cr_aluno(1) AS resultado;

-- Histórico completo, ordenado por semestre
CALL sp_historico_aluno(1);

-- Aluno com histórico não pode ser excluído (trigger opcional)
CALL sp_teste_erro_esperado('Extra) DELETE do aluno 1, que possui histórico -> deve falhar',
                            'DELETE FROM aluno WHERE id_aluno = 1');

-- =====================================================================
-- (OPCIONAL) Fechamento do semestre 2026.1  -- ALTERA DADOS DE FORMA DEFINITIVA
-- Quem estiver "Em exame" sem exame lançado (aluno 8 na turma 1 e aluno 16 na
-- turma 4) passa a "Reprovado por nota" e as turmas ficam encerradas.
-- Descomente para testar e recrie o banco (01, 02, 03) depois.
-- =====================================================================
-- CALL sp_fechar_semestre('2026.1');
-- SELECT id_turma, semestre, encerrada FROM turma;
-- SELECT aluno, disciplina, situacao FROM vw_boletim WHERE semestre = '2026.1' AND id_aluno IN (8, 16);

DROP PROCEDURE IF EXISTS sp_teste_erro_esperado;
