-- =====================================================================
-- SGA - Sistema de Gestão Acadêmica (FASTECH) - T2
-- 01_schema.sql : criação do banco, tabelas, restrições e índices
-- SGBD: MySQL 8.0.16+ (CHECK só é aplicado a partir dessa versão)
-- =====================================================================

DROP DATABASE IF EXISTS sga;
CREATE DATABASE sga CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE sga;

-- ---------------------------------------------------------------------
-- curso
-- ---------------------------------------------------------------------
CREATE TABLE curso (
    id_curso            INT          NOT NULL AUTO_INCREMENT,
    nome                VARCHAR(100) NOT NULL,
    carga_horaria_total INT          NOT NULL,
    turno               VARCHAR(10)  NOT NULL,
    CONSTRAINT pk_curso        PRIMARY KEY (id_curso),
    CONSTRAINT uq_curso_nome   UNIQUE (nome),
    CONSTRAINT ck_curso_carga  CHECK (carga_horaria_total > 0),
    CONSTRAINT ck_curso_turno  CHECK (turno IN ('Matutino', 'Vespertino', 'Noturno'))
);

-- ---------------------------------------------------------------------
-- disciplina
-- ---------------------------------------------------------------------
CREATE TABLE disciplina (
    id_disciplina INT          NOT NULL AUTO_INCREMENT,
    id_curso      INT          NOT NULL,
    nome          VARCHAR(100) NOT NULL,
    carga_horaria INT          NOT NULL,
    periodo       TINYINT      NOT NULL,
    CONSTRAINT pk_disciplina       PRIMARY KEY (id_disciplina),
    CONSTRAINT fk_disciplina_curso FOREIGN KEY (id_curso) REFERENCES curso (id_curso),
    CONSTRAINT uq_disciplina       UNIQUE (id_curso, nome),
    CONSTRAINT ck_disc_carga       CHECK (carga_horaria > 0),
    CONSTRAINT ck_disc_periodo     CHECK (periodo BETWEEN 1 AND 12)
);

-- ---------------------------------------------------------------------
-- pre_requisito (autorrelacionamento de disciplina, PK composta)
-- ---------------------------------------------------------------------
CREATE TABLE pre_requisito (
    id_disciplina           INT NOT NULL,
    id_disciplina_requisito INT NOT NULL,
    CONSTRAINT pk_pre_requisito PRIMARY KEY (id_disciplina, id_disciplina_requisito),
    CONSTRAINT fk_prereq_disc   FOREIGN KEY (id_disciplina)           REFERENCES disciplina (id_disciplina),
    CONSTRAINT fk_prereq_req    FOREIGN KEY (id_disciplina_requisito) REFERENCES disciplina (id_disciplina),
    CONSTRAINT ck_prereq_difere CHECK (id_disciplina <> id_disciplina_requisito)
);

-- ---------------------------------------------------------------------
-- professor
-- ---------------------------------------------------------------------
CREATE TABLE professor (
    id_professor   INT          NOT NULL AUTO_INCREMENT,
    nome           VARCHAR(100) NOT NULL,
    cpf            CHAR(11)     NOT NULL,
    email          VARCHAR(120) NOT NULL,
    titulacao      VARCHAR(20)  NOT NULL,
    data_admissao  DATE         NOT NULL,
    CONSTRAINT pk_professor    PRIMARY KEY (id_professor),
    CONSTRAINT uq_prof_cpf     UNIQUE (cpf),
    CONSTRAINT uq_prof_email   UNIQUE (email),
    CONSTRAINT ck_prof_cpf     CHECK (cpf REGEXP '^[0-9]{11}$'),
    CONSTRAINT ck_prof_titulo  CHECK (titulacao IN ('Graduado', 'Especialista', 'Mestre', 'Doutor'))
);

-- ---------------------------------------------------------------------
-- aluno
-- ---------------------------------------------------------------------
CREATE TABLE aluno (
    id_aluno         INT          NOT NULL AUTO_INCREMENT,
    ra               VARCHAR(12)  NOT NULL,
    nome             VARCHAR(100) NOT NULL,
    cpf              CHAR(11)     NOT NULL,
    email            VARCHAR(120) NOT NULL,
    data_nascimento  DATE         NOT NULL,
    id_curso         INT          NOT NULL,
    status           VARCHAR(10)  NOT NULL DEFAULT 'Ativo',
    CONSTRAINT pk_aluno        PRIMARY KEY (id_aluno),
    CONSTRAINT uq_aluno_ra     UNIQUE (ra),
    CONSTRAINT uq_aluno_cpf    UNIQUE (cpf),
    CONSTRAINT uq_aluno_email  UNIQUE (email),
    CONSTRAINT fk_aluno_curso  FOREIGN KEY (id_curso) REFERENCES curso (id_curso),
    CONSTRAINT ck_aluno_cpf    CHECK (cpf REGEXP '^[0-9]{11}$'),
    CONSTRAINT ck_aluno_status CHECK (status IN ('Ativo', 'Trancado', 'Formado'))
);

-- ---------------------------------------------------------------------
-- turma
-- ---------------------------------------------------------------------
CREATE TABLE turma (
    id_turma      INT        NOT NULL AUTO_INCREMENT,
    id_disciplina INT        NOT NULL,
    id_professor  INT        NOT NULL,
    semestre      CHAR(6)    NOT NULL,                 -- formato 2026.2
    vagas         INT        NOT NULL,
    total_aulas   INT        NOT NULL,
    encerrada     TINYINT(1) NOT NULL DEFAULT 0,       -- usada por sp_fechar_semestre
    CONSTRAINT pk_turma       PRIMARY KEY (id_turma),
    CONSTRAINT fk_turma_disc  FOREIGN KEY (id_disciplina) REFERENCES disciplina (id_disciplina),
    CONSTRAINT fk_turma_prof  FOREIGN KEY (id_professor)  REFERENCES professor (id_professor),
    CONSTRAINT ck_turma_sem   CHECK (semestre REGEXP '^[0-9]{4}[.][12]$'),
    CONSTRAINT ck_turma_vagas CHECK (vagas > 0),
    CONSTRAINT ck_turma_aulas CHECK (total_aulas > 0)
);

-- ---------------------------------------------------------------------
-- matricula
--   situacao: Cursando (notas incompletas) | Aprovado | Em exame |
--             Reprovado por nota | Reprovado por falta
--   media_final e situacao são mantidas pelos triggers (não digitar à mão)
-- ---------------------------------------------------------------------
CREATE TABLE matricula (
    id_matricula   INT          NOT NULL AUTO_INCREMENT,
    id_aluno       INT          NOT NULL,
    id_turma       INT          NOT NULL,
    data_matricula DATE         NOT NULL DEFAULT (CURRENT_DATE),
    n1             DECIMAL(4,2) NULL,
    n2             DECIMAL(4,2) NULL,
    exame          DECIMAL(4,2) NULL,
    faltas         INT          NOT NULL DEFAULT 0,
    media_final    DECIMAL(4,2) NULL,
    situacao       VARCHAR(20)  NOT NULL DEFAULT 'Cursando',
    CONSTRAINT pk_matricula        PRIMARY KEY (id_matricula),
    CONSTRAINT uq_matricula        UNIQUE (id_aluno, id_turma),
    CONSTRAINT fk_matricula_aluno  FOREIGN KEY (id_aluno) REFERENCES aluno (id_aluno),
    CONSTRAINT fk_matricula_turma  FOREIGN KEY (id_turma) REFERENCES turma (id_turma),
    CONSTRAINT ck_mat_n1           CHECK (n1    BETWEEN 0 AND 10),
    CONSTRAINT ck_mat_n2           CHECK (n2    BETWEEN 0 AND 10),
    CONSTRAINT ck_mat_exame        CHECK (exame BETWEEN 0 AND 10),
    CONSTRAINT ck_mat_faltas       CHECK (faltas >= 0),
    CONSTRAINT ck_mat_situacao     CHECK (situacao IN ('Cursando', 'Aprovado', 'Em exame',
                                                       'Reprovado por nota', 'Reprovado por falta'))
);

-- ---------------------------------------------------------------------
-- log_nota (auditoria - RN08)
-- ---------------------------------------------------------------------
CREATE TABLE log_nota (
    id_log         INT          NOT NULL AUTO_INCREMENT,
    id_matricula   INT          NOT NULL,
    campo          VARCHAR(10)  NOT NULL,              -- n1, n2 ou exame
    valor_antigo   DECIMAL(4,2) NULL,
    valor_novo     DECIMAL(4,2) NULL,
    usuario        VARCHAR(100) NOT NULL,
    data_alteracao DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_log_nota PRIMARY KEY (id_log),
    CONSTRAINT fk_log_mat  FOREIGN KEY (id_matricula) REFERENCES matricula (id_matricula)
);

-- ---------------------------------------------------------------------
-- Índices para buscas frequentes
--   * cpf (aluno/professor): já indexado pelas restrições UNIQUE
--   * as FKs também criam índices automaticamente no InnoDB
-- ---------------------------------------------------------------------
CREATE INDEX idx_aluno_nome      ON aluno (nome);
CREATE INDEX idx_professor_nome  ON professor (nome);
CREATE INDEX idx_turma_semestre  ON turma (semestre);
CREATE INDEX idx_matricula_situ  ON matricula (situacao);
CREATE INDEX idx_log_nota_data   ON log_nota (data_alteracao);
