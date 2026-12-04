-- =====================================================================
-- SGA - T2
-- 03_programacao.sql : functions, views, triggers e stored procedures
--
-- Ordem de criação (cada item usa o anterior):
--   1) functions  2) views  3) triggers  4) procedures  5) recálculo inicial
--
-- Executar com um usuário com privilégio de criar rotinas e triggers
-- (ex.: root). Os blocos usam DELIMITER $$ (mysql, Workbench). Se o seu
-- cliente não aceitar DELIMITER, rode cada CREATE (de CREATE até END)
-- separadamente, terminando com ';' no lugar de '$$'.
--
-- Regra de frequência (RN04): o aluno precisa de pelo menos 75% de
-- presença. Está em UM lugar só: a função fn_situacao_valores
-- (constante c_freq_minima). Se o professor exigir ESTRITAMENTE mais
-- de 75%, troque "<" por "<=" na comparação marcada com [RN04].
-- =====================================================================

USE sga;

DELIMITER $$

-- =====================================================================
-- 1) FUNCTIONS
-- =====================================================================

-- RN01 e RN03 -----------------------------------------------------------
-- média = (N1+N2)/2. Se houver exame e a média estiver na faixa de exame
-- (4,0 <= média < 7,0), média final = (média + exame)/2.
-- Se a média já aprova ou já reprova, o exame é ignorado.
DROP FUNCTION IF EXISTS fn_calcular_media$$
CREATE FUNCTION fn_calcular_media(p_n1 DECIMAL(4,2), p_n2 DECIMAL(4,2), p_exame DECIMAL(4,2))
RETURNS DECIMAL(4,2)
DETERMINISTIC
BEGIN
    DECLARE v_media DECIMAL(8,4);

    IF p_n1 IS NULL OR p_n2 IS NULL THEN
        RETURN NULL;
    END IF;

    SET v_media = (p_n1 + p_n2) / 2;

    IF p_exame IS NOT NULL AND v_media >= 4 AND v_media < 7 THEN
        SET v_media = (v_media + p_exame) / 2;
    END IF;

    RETURN ROUND(v_media, 2);
END$$

-- Percentual de frequência a partir dos valores --------------------------
-- (total_aulas - faltas) / total_aulas * 100
DROP FUNCTION IF EXISTS fn_percentual_frequencia$$
CREATE FUNCTION fn_percentual_frequencia(p_total_aulas INT, p_faltas INT)
RETURNS DECIMAL(5,2)
DETERMINISTIC
BEGIN
    IF p_total_aulas IS NULL OR p_total_aulas <= 0 OR p_faltas IS NULL THEN
        RETURN NULL;
    END IF;
    RETURN ROUND((p_total_aulas - p_faltas) / p_total_aulas * 100, 2);
END$$

-- fn_frequencia(id_matricula) --------------------------------------------
DROP FUNCTION IF EXISTS fn_frequencia$$
CREATE FUNCTION fn_frequencia(p_id_matricula INT)
RETURNS DECIMAL(5,2)
READS SQL DATA
BEGIN
    DECLARE v_total  INT;
    DECLARE v_faltas INT;

    SELECT t.total_aulas, m.faltas
      INTO v_total, v_faltas
      FROM matricula m
      JOIN turma t ON t.id_turma = m.id_turma
     WHERE m.id_matricula = p_id_matricula;

    RETURN fn_percentual_frequencia(v_total, v_faltas);
END$$

-- Situação a partir dos valores (usada pelos triggers) -------------------
-- RN04 (falta) > RN02 (nota) > RN03 (exame)
DROP FUNCTION IF EXISTS fn_situacao_valores$$
CREATE FUNCTION fn_situacao_valores(p_n1 DECIMAL(4,2), p_n2 DECIMAL(4,2), p_exame DECIMAL(4,2),
                                    p_faltas INT, p_total_aulas INT)
RETURNS VARCHAR(20)
DETERMINISTIC
BEGIN
    DECLARE c_freq_minima DECIMAL(5,2) DEFAULT 75.00;
    DECLARE v_freq  DECIMAL(5,2);
    DECLARE v_media DECIMAL(8,4);

    -- RN04: reprova por falta antes de olhar a nota
    SET v_freq = fn_percentual_frequencia(p_total_aulas, p_faltas);
    IF v_freq IS NOT NULL AND v_freq < c_freq_minima THEN          -- [RN04]
        RETURN 'Reprovado por falta';
    END IF;

    -- notas ainda incompletas
    IF p_n1 IS NULL OR p_n2 IS NULL THEN
        RETURN 'Cursando';
    END IF;

    SET v_media = (p_n1 + p_n2) / 2;

    IF v_media >= 7 THEN                                           -- RN02
        RETURN 'Aprovado';
    ELSEIF v_media < 4 THEN
        RETURN 'Reprovado por nota';
    END IF;

    -- faixa de exame (4,0 <= média < 7,0)
    IF p_exame IS NULL THEN
        RETURN 'Em exame';
    END IF;

    IF fn_calcular_media(p_n1, p_n2, p_exame) >= 5 THEN            -- RN03
        RETURN 'Aprovado';
    END IF;
    RETURN 'Reprovado por nota';
END$$

-- fn_situacao(id_matricula) ----------------------------------------------
DROP FUNCTION IF EXISTS fn_situacao$$
CREATE FUNCTION fn_situacao(p_id_matricula INT)
RETURNS VARCHAR(20)
READS SQL DATA
BEGIN
    DECLARE v_n1     DECIMAL(4,2);
    DECLARE v_n2     DECIMAL(4,2);
    DECLARE v_exame  DECIMAL(4,2);
    DECLARE v_faltas INT;
    DECLARE v_total  INT;

    SELECT m.n1, m.n2, m.exame, m.faltas, t.total_aulas
      INTO v_n1, v_n2, v_exame, v_faltas, v_total
      FROM matricula m
      JOIN turma t ON t.id_turma = m.id_turma
     WHERE m.id_matricula = p_id_matricula;

    IF v_total IS NULL THEN
        RETURN NULL;
    END IF;

    RETURN fn_situacao_valores(v_n1, v_n2, v_exame, v_faltas, v_total);
END$$

-- fn_cr_aluno(id_aluno) (opcional) ---------------------------------------
-- Coeficiente de rendimento: média das médias finais ponderada pela carga
-- horária da disciplina. Considera só matrículas já encerradas (aprovado ou
-- reprovado); reprovado por falta entra com a média que o aluno tinha.
DROP FUNCTION IF EXISTS fn_cr_aluno$$
CREATE FUNCTION fn_cr_aluno(p_id_aluno INT)
RETURNS DECIMAL(4,2)
READS SQL DATA
BEGIN
    DECLARE v_cr DECIMAL(8,4);

    SELECT SUM(m.media_final * d.carga_horaria) / SUM(d.carga_horaria)
      INTO v_cr
      FROM matricula m
      JOIN turma t      ON t.id_turma = m.id_turma
      JOIN disciplina d ON d.id_disciplina = t.id_disciplina
     WHERE m.id_aluno = p_id_aluno
       AND m.media_final IS NOT NULL
       AND m.situacao IN ('Aprovado', 'Reprovado por nota', 'Reprovado por falta');

    RETURN ROUND(v_cr, 2);
END$$

DELIMITER ;

-- =====================================================================
-- 2) VIEWS
-- =====================================================================

CREATE OR REPLACE VIEW vw_boletim AS
SELECT m.id_matricula,
       a.id_aluno,
       a.nome                                   AS aluno,
       a.ra,
       d.nome                                   AS disciplina,
       t.semestre,
       m.n1,
       m.n2,
       m.exame,
       m.media_final,
       m.faltas,
       fn_percentual_frequencia(t.total_aulas, m.faltas) AS frequencia,
       m.situacao
  FROM matricula m
  JOIN aluno a      ON a.id_aluno = m.id_aluno
  JOIN turma t      ON t.id_turma = m.id_turma
  JOIN disciplina d ON d.id_disciplina = t.id_disciplina;

CREATE OR REPLACE VIEW vw_turmas_lotacao AS
SELECT t.id_turma,
       d.nome                                              AS disciplina,
       p.nome                                              AS professor,
       t.semestre,
       t.vagas,
       COUNT(m.id_matricula)                               AS matriculados,
       t.vagas - COUNT(m.id_matricula)                     AS vagas_restantes,
       ROUND(COUNT(m.id_matricula) / t.vagas * 100, 2)     AS pct_ocupacao
  FROM turma t
  JOIN disciplina d      ON d.id_disciplina = t.id_disciplina
  JOIN professor p       ON p.id_professor  = t.id_professor
  LEFT JOIN matricula m  ON m.id_turma      = t.id_turma
 GROUP BY t.id_turma, d.nome, p.nome, t.semestre, t.vagas;

-- Percentuais calculados sobre TODAS as matrículas da turma
-- (quem está "Cursando" ou "Em exame" não entra em aprovados nem reprovados).
CREATE OR REPLACE VIEW vw_desempenho_turma AS
SELECT t.id_turma,
       d.nome                                                     AS disciplina,
       t.semestre,
       COUNT(m.id_matricula)                                      AS total_alunos,
       ROUND(AVG(m.media_final), 2)                               AS media_turma,
       MAX(m.media_final)                                         AS maior_nota,
       MIN(m.media_final)                                         AS menor_nota,
       ROUND(100 * SUM(m.situacao = 'Aprovado')
                 / COUNT(m.id_matricula), 2)                      AS pct_aprovados,
       ROUND(100 * SUM(m.situacao IN ('Reprovado por nota', 'Reprovado por falta'))
                 / COUNT(m.id_matricula), 2)                      AS pct_reprovados
  FROM turma t
  JOIN disciplina d      ON d.id_disciplina = t.id_disciplina
  LEFT JOIN matricula m  ON m.id_turma      = t.id_turma
 GROUP BY t.id_turma, d.nome, t.semestre;

-- =====================================================================
-- 3) TRIGGERS
-- =====================================================================

DELIMITER $$

-- Bloqueia matrícula em turma cheia (RN05) -------------------------------
DROP TRIGGER IF EXISTS trg_valida_vagas$$
CREATE TRIGGER trg_valida_vagas
BEFORE INSERT ON matricula
FOR EACH ROW
BEGIN
    DECLARE v_vagas    INT;
    DECLARE v_ocupadas INT;

    SELECT vagas INTO v_vagas FROM turma WHERE id_turma = NEW.id_turma;
    SELECT COUNT(*) INTO v_ocupadas FROM matricula WHERE id_turma = NEW.id_turma;

    IF v_vagas IS NOT NULL AND v_ocupadas >= v_vagas THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Turma lotada: não há vagas disponíveis (RN05).';
    END IF;
END$$

-- (extra) calcula média e situação já na inserção, para que cargas diretas
-- de matrícula com notas também fiquem consistentes -----------------------
DROP TRIGGER IF EXISTS trg_calcula_situacao_insert$$
CREATE TRIGGER trg_calcula_situacao_insert
BEFORE INSERT ON matricula
FOR EACH ROW
FOLLOWS trg_valida_vagas
BEGIN
    DECLARE v_total INT;

    SELECT total_aulas INTO v_total FROM turma WHERE id_turma = NEW.id_turma;

    SET NEW.media_final = fn_calcular_media(NEW.n1, NEW.n2, NEW.exame);
    SET NEW.situacao    = fn_situacao_valores(NEW.n1, NEW.n2, NEW.exame, NEW.faltas, v_total);
END$$

-- Recalcula média e situação quando notas ou faltas mudam ----------------
-- (só recalcula se algo mudou; assim uma alteração manual de situação, como
--  a de sp_fechar_semestre, não é desfeita)
DROP TRIGGER IF EXISTS trg_atualiza_situacao$$
CREATE TRIGGER trg_atualiza_situacao
BEFORE UPDATE ON matricula
FOR EACH ROW
BEGIN
    DECLARE v_total INT;

    IF NOT (NEW.n1     <=> OLD.n1
        AND NEW.n2     <=> OLD.n2
        AND NEW.exame  <=> OLD.exame
        AND NEW.faltas <=> OLD.faltas) THEN

        SELECT total_aulas INTO v_total FROM turma WHERE id_turma = NEW.id_turma;

        SET NEW.media_final = fn_calcular_media(NEW.n1, NEW.n2, NEW.exame);
        SET NEW.situacao    = fn_situacao_valores(NEW.n1, NEW.n2, NEW.exame, NEW.faltas, v_total);
    END IF;
END$$

-- Auditoria de notas (RN08) ----------------------------------------------
DROP TRIGGER IF EXISTS trg_auditoria_nota$$
CREATE TRIGGER trg_auditoria_nota
AFTER UPDATE ON matricula
FOR EACH ROW
BEGIN
    IF NOT (OLD.n1 <=> NEW.n1) THEN
        INSERT INTO log_nota (id_matricula, campo, valor_antigo, valor_novo, usuario)
        VALUES (NEW.id_matricula, 'n1', OLD.n1, NEW.n1, CURRENT_USER());
    END IF;
    IF NOT (OLD.n2 <=> NEW.n2) THEN
        INSERT INTO log_nota (id_matricula, campo, valor_antigo, valor_novo, usuario)
        VALUES (NEW.id_matricula, 'n2', OLD.n2, NEW.n2, CURRENT_USER());
    END IF;
    IF NOT (OLD.exame <=> NEW.exame) THEN
        INSERT INTO log_nota (id_matricula, campo, valor_antigo, valor_novo, usuario)
        VALUES (NEW.id_matricula, 'exame', OLD.exame, NEW.exame, CURRENT_USER());
    END IF;
END$$

-- (opcional) impede excluir aluno com histórico --------------------------
DROP TRIGGER IF EXISTS trg_bloqueia_exclusao_aluno$$
CREATE TRIGGER trg_bloqueia_exclusao_aluno
BEFORE DELETE ON aluno
FOR EACH ROW
BEGIN
    IF EXISTS (SELECT 1 FROM matricula WHERE id_aluno = OLD.id_aluno) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Aluno possui histórico: não exclua, altere o status para Trancado ou Formado.';
    END IF;
END$$

-- =====================================================================
-- 4) STORED PROCEDURES
-- =====================================================================

-- Matricula aluno em turma: RN09 (status), RN05 (vagas), RN06 (pré-req) ---
DROP PROCEDURE IF EXISTS sp_matricular_aluno$$
CREATE PROCEDURE sp_matricular_aluno(IN p_id_aluno INT, IN p_id_turma INT)
BEGIN
    DECLARE v_status     VARCHAR(10);
    DECLARE v_id_disc    INT;
    DECLARE v_vagas      INT;
    DECLARE v_encerrada  TINYINT;
    DECLARE v_ocupadas   INT;
    DECLARE v_pendentes  INT;
    DECLARE v_lista      VARCHAR(500);
    DECLARE v_msg        VARCHAR(128);

    SELECT status INTO v_status FROM aluno WHERE id_aluno = p_id_aluno;
    IF v_status IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Aluno não encontrado.';
    END IF;

    SELECT id_disciplina, vagas, encerrada
      INTO v_id_disc, v_vagas, v_encerrada
      FROM turma
     WHERE id_turma = p_id_turma;
    IF v_id_disc IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Turma não encontrada.';
    END IF;

    IF v_encerrada = 1 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Turma encerrada: não aceita novas matrículas.';
    END IF;

    -- RN09
    IF v_status IN ('Trancado', 'Formado') THEN
        SET v_msg = CONCAT('Aluno com status ', v_status, ' não pode se matricular (RN09).');
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = v_msg;
    END IF;

    IF EXISTS (SELECT 1 FROM matricula WHERE id_aluno = p_id_aluno AND id_turma = p_id_turma) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Aluno já matriculado nesta turma.';
    END IF;

    -- RN05
    SELECT COUNT(*) INTO v_ocupadas FROM matricula WHERE id_turma = p_id_turma;
    IF v_ocupadas >= v_vagas THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Turma lotada: não há vagas disponíveis (RN05).';
    END IF;

    -- RN06: todo pré-requisito precisa ter uma matrícula 'Aprovado'
    SELECT COUNT(*), GROUP_CONCAT(dr.nome SEPARATOR ', ')
      INTO v_pendentes, v_lista
      FROM pre_requisito pr
      JOIN disciplina dr ON dr.id_disciplina = pr.id_disciplina_requisito
     WHERE pr.id_disciplina = v_id_disc
       AND NOT EXISTS (SELECT 1
                         FROM matricula m
                         JOIN turma t2 ON t2.id_turma = m.id_turma
                        WHERE m.id_aluno = p_id_aluno
                          AND t2.id_disciplina = pr.id_disciplina_requisito
                          AND m.situacao = 'Aprovado');
    IF v_pendentes > 0 THEN
        SET v_msg = LEFT(CONCAT('Pré-requisito não cumprido (RN06): ', v_lista), 128);
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = v_msg;
    END IF;

    INSERT INTO matricula (id_aluno, id_turma) VALUES (p_id_aluno, p_id_turma);
END$$

-- Lança N1, N2 e faltas; o trigger trg_atualiza_situacao recalcula tudo ---
DROP PROCEDURE IF EXISTS sp_lancar_notas$$
CREATE PROCEDURE sp_lancar_notas(IN p_id_matricula INT, IN p_n1 DECIMAL(4,2),
                                 IN p_n2 DECIMAL(4,2), IN p_faltas INT)
BEGIN
    DECLARE v_total     INT;
    DECLARE v_encerrada TINYINT;

    SELECT t.total_aulas, t.encerrada
      INTO v_total, v_encerrada
      FROM matricula m
      JOIN turma t ON t.id_turma = m.id_turma
     WHERE m.id_matricula = p_id_matricula;

    IF v_total IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Matrícula não encontrada.';
    END IF;
    IF v_encerrada = 1 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Turma encerrada: notas não podem mais ser lançadas.';
    END IF;

    -- RN07
    IF (p_n1 IS NOT NULL AND (p_n1 < 0 OR p_n1 > 10))
       OR (p_n2 IS NOT NULL AND (p_n2 < 0 OR p_n2 > 10)) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Notas devem estar entre 0 e 10 (RN07).';
    END IF;

    IF p_faltas IS NULL OR p_faltas < 0 OR p_faltas > v_total THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Faltas inválidas: informe um valor entre 0 e o total de aulas da turma.';
    END IF;

    UPDATE matricula
       SET n1 = p_n1, n2 = p_n2, faltas = p_faltas
     WHERE id_matricula = p_id_matricula;
END$$

-- Lança o exame: só aceita se a situação for 'Em exame' ------------------
DROP PROCEDURE IF EXISTS sp_lancar_exame$$
CREATE PROCEDURE sp_lancar_exame(IN p_id_matricula INT, IN p_exame DECIMAL(4,2))
BEGIN
    DECLARE v_situacao  VARCHAR(20);
    DECLARE v_encerrada TINYINT;
    DECLARE v_msg       VARCHAR(128);

    SELECT m.situacao, t.encerrada
      INTO v_situacao, v_encerrada
      FROM matricula m
      JOIN turma t ON t.id_turma = m.id_turma
     WHERE m.id_matricula = p_id_matricula;

    IF v_situacao IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Matrícula não encontrada.';
    END IF;
    IF v_encerrada = 1 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Turma encerrada: exame não pode mais ser lançado.';
    END IF;
    IF v_situacao <> 'Em exame' THEN
        SET v_msg = CONCAT('Exame só é aceito para situação Em exame (atual: ', v_situacao, ').');
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = v_msg;
    END IF;
    IF p_exame IS NULL OR p_exame < 0 OR p_exame > 10 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'A nota do exame deve estar entre 0 e 10 (RN07).';
    END IF;

    UPDATE matricula SET exame = p_exame WHERE id_matricula = p_id_matricula;
END$$

-- Histórico completo do aluno, ordenado por semestre ---------------------
DROP PROCEDURE IF EXISTS sp_historico_aluno$$
CREATE PROCEDURE sp_historico_aluno(IN p_id_aluno INT)
BEGIN
    IF NOT EXISTS (SELECT 1 FROM aluno WHERE id_aluno = p_id_aluno) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Aluno não encontrado.';
    END IF;

    SELECT m.id_matricula,
           t.semestre,
           d.nome                                              AS disciplina,
           d.carga_horaria,
           m.n1, m.n2, m.exame, m.media_final, m.faltas,
           fn_percentual_frequencia(t.total_aulas, m.faltas)   AS frequencia,
           m.situacao
      FROM matricula m
      JOIN turma t      ON t.id_turma = m.id_turma
      JOIN disciplina d ON d.id_disciplina = t.id_disciplina
     WHERE m.id_aluno = p_id_aluno
     ORDER BY t.semestre, d.nome;
END$$

-- (desafio) Fecha todas as turmas do semestre, com cursor e transação ----
-- Quem ainda está 'Cursando' ou 'Em exame' (sem exame) é reprovado por nota
-- e a turma passa a 'encerrada'. Qualquer erro desfaz tudo (ROLLBACK).
DROP PROCEDURE IF EXISTS sp_fechar_semestre$$
CREATE PROCEDURE sp_fechar_semestre(IN p_semestre CHAR(6))
BEGIN
    DECLARE v_fim          INT DEFAULT 0;
    DECLARE v_id_matricula INT;
    DECLARE v_reprovadas   INT DEFAULT 0;
    DECLARE v_turmas       INT DEFAULT 0;

    DECLARE cur_pendentes CURSOR FOR
        SELECT m.id_matricula
          FROM matricula m
          JOIN turma t ON t.id_turma = m.id_turma
         WHERE t.semestre = p_semestre
           AND t.encerrada = 0
           AND m.situacao IN ('Cursando', 'Em exame');

    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_fim = 1;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    IF NOT EXISTS (SELECT 1 FROM turma WHERE semestre = p_semestre AND encerrada = 0) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Não há turmas abertas neste semestre.';
    END IF;

    START TRANSACTION;

    OPEN cur_pendentes;
    leitura: LOOP
        FETCH cur_pendentes INTO v_id_matricula;
        IF v_fim = 1 THEN
            LEAVE leitura;
        END IF;

        UPDATE matricula
           SET situacao = 'Reprovado por nota'
         WHERE id_matricula = v_id_matricula;

        SET v_reprovadas = v_reprovadas + 1;
    END LOOP;
    CLOSE cur_pendentes;

    SELECT COUNT(*) INTO v_turmas FROM turma WHERE semestre = p_semestre AND encerrada = 0;
    UPDATE turma SET encerrada = 1 WHERE semestre = p_semestre AND encerrada = 0;

    COMMIT;

    SELECT p_semestre   AS semestre,
           v_turmas     AS turmas_encerradas,
           v_reprovadas AS matriculas_reprovadas_no_fechamento;
END$$

DELIMITER ;

-- =====================================================================
-- 5) RECÁLCULO INICIAL
-- Se 02_dados.sql foi executado ANTES deste script, as matrículas
-- carregadas ainda não têm média/situação. Este UPDATE preenche tudo
-- (não gera log_nota, porque n1/n2/exame não mudam).
-- =====================================================================
UPDATE matricula m
  JOIN turma t ON t.id_turma = m.id_turma
   SET m.media_final = fn_calcular_media(m.n1, m.n2, m.exame),
       m.situacao    = fn_situacao_valores(m.n1, m.n2, m.exame, m.faltas, t.total_aulas)
 WHERE t.encerrada = 0;
