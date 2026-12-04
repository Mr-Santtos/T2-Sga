-- =====================================================================
-- SGA - T2
-- 02_dados.sql : carga de dados de exemplo
--   3 cursos | 6 disciplinas | 5 professores | 20 alunos
--   6 turmas | 35 matrículas (com aprovados, exame e reprovados)
--
-- Todos os CPFs abaixo são FICTÍCIOS, mas têm dígitos verificadores válidos
-- (a aplicação Java valida o CPF ao ler do banco).
-- Rode este script logo depois de 01_schema.sql, com o banco recém-criado.
-- As colunas media_final e situacao das matrículas são preenchidas pelo
-- trigger trg_calcula_situacao_insert (ou pelo recálculo no fim de
-- 03_programacao.sql, caso este script rode antes dos triggers existirem).
-- =====================================================================

USE sga;

-- ---------------------------------------------------------------------
-- Cursos
-- ---------------------------------------------------------------------
INSERT INTO curso (id_curso, nome, carga_horaria_total, turno) VALUES
(1, 'Engenharia da Computação',                 3600, 'Noturno'),
(2, 'Sistemas de Informação',                   3000, 'Noturno'),
(3, 'Análise e Desenvolvimento de Sistemas',    2400, 'Matutino');

-- ---------------------------------------------------------------------
-- Disciplinas
-- ---------------------------------------------------------------------
INSERT INTO disciplina (id_disciplina, id_curso, nome, carga_horaria, periodo) VALUES
(1, 1, 'Lógica de Programação',              80, 1),
(2, 1, 'Programação Orientada a Objetos',    80, 2),
(3, 1, 'Banco de Dados',                     80, 3),
(4, 1, 'Estruturas de Dados',                80, 3),
(5, 2, 'Redes de Computadores',              80, 2),
(6, 3, 'Gestão de Projetos',                 60, 1);

-- Pré-requisitos: POO e Banco de Dados exigem Lógica; Estruturas exige POO
INSERT INTO pre_requisito (id_disciplina, id_disciplina_requisito) VALUES
(2, 1),
(3, 1),
(4, 2);

-- ---------------------------------------------------------------------
-- Professores
-- ---------------------------------------------------------------------
INSERT INTO professor (id_professor, nome, cpf, email, titulacao, data_admissao) VALUES
(1, 'Carlos Eduardo Menezes',  '12345678062', 'carlos.menezes@fastech.edu.br',   'Mestre',       '2018-02-05'),
(2, 'Fernanda Alves Ribeiro',  '12346469947', 'fernanda.ribeiro@fastech.edu.br', 'Doutor',       '2015-08-10'),
(3, 'Rodrigo Pacheco Lima',    '12347261819', 'rodrigo.lima@fastech.edu.br',     'Mestre',       '2020-03-16'),
(4, 'Juliana Torres Nunes',    '12348053756', 'juliana.nunes@fastech.edu.br',    'Especialista', '2021-07-01'),
(5, 'Marcos Vinícius Carvalho','12348845695', 'marcos.carvalho@fastech.edu.br',  'Doutor',       '2012-02-20');

-- ---------------------------------------------------------------------
-- Alunos (13 = Trancado, 20 = Formado, demais Ativos)
-- ---------------------------------------------------------------------
INSERT INTO aluno (id_aluno, ra, nome, cpf, email, data_nascimento, id_curso, status) VALUES
( 1, '20250001', 'Ana Beatriz Souza',      '12349637522', 'ana.souza@aluno.fastech.edu.br',       '2005-03-14', 1, 'Ativo'),
( 2, '20250002', 'Bruno Henrique Lima',    '12350429440', 'bruno.lima@aluno.fastech.edu.br',      '2004-11-02', 1, 'Ativo'),
( 3, '20250003', 'Camila Ferreira Dias',   '12351221311', 'camila.dias@aluno.fastech.edu.br',     '2005-07-21', 1, 'Ativo'),
( 4, '20250004', 'Daniel Rocha Martins',   '12352013259', 'daniel.martins@aluno.fastech.edu.br',  '2004-01-30', 1, 'Ativo'),
( 5, '20250005', 'Eduarda Nunes Pereira',  '12352805198', 'eduarda.pereira@aluno.fastech.edu.br', '2005-09-09', 1, 'Ativo'),
( 6, '20250006', 'Felipe Augusto Costa',   '12353597009', 'felipe.costa@aluno.fastech.edu.br',    '2003-12-25', 1, 'Ativo'),
( 7, '20250007', 'Gabriela Moraes Teixeira','12354388993','gabriela.teixeira@aluno.fastech.edu.br','2005-05-17', 1, 'Ativo'),
( 8, '20250008', 'Henrique Duarte Freitas','12355180865', 'henrique.freitas@aluno.fastech.edu.br','2004-08-03', 1, 'Ativo'),
( 9, '20250009', 'Isabela Campos Barros',  '12355972702', 'isabela.barros@aluno.fastech.edu.br',  '2005-02-11', 1, 'Ativo'),
(10, '20250010', 'João Pedro Andrade',     '12356764631', 'joao.andrade@aluno.fastech.edu.br',    '2004-06-28', 1, 'Ativo'),
(11, '20250011', 'Karina Lopes Vieira',    '12357556579', 'karina.vieira@aluno.fastech.edu.br',   '2005-10-05', 1, 'Ativo'),
(12, '20250012', 'Lucas Gabriel Santos',   '12358348406', 'lucas.santos@aluno.fastech.edu.br',    '2004-04-19', 1, 'Ativo'),
(13, '20250013', 'Mariana Cunha Ribeiro',  '12359140388', 'mariana.ribeiro@aluno.fastech.edu.br', '2003-09-12', 1, 'Trancado'),
(14, '20260001', 'Nicolas Araújo Pinto',   '12359932217', 'nicolas.pinto@aluno.fastech.edu.br',   '2006-01-08', 1, 'Ativo'),
(15, '20250015', 'Olívia Castro Mendes',   '12360724134', 'olivia.mendes@aluno.fastech.edu.br',   '2005-06-23', 2, 'Ativo'),
(16, '20250016', 'Pedro Henrique Gomes',   '12361516071', 'pedro.gomes@aluno.fastech.edu.br',     '2004-12-14', 2, 'Ativo'),
(17, '20250017', 'Rafaela Monteiro Silva', '12362307956', 'rafaela.silva@aluno.fastech.edu.br',   '2005-08-30', 2, 'Ativo'),
(18, '20250018', 'Samuel Batista Cardoso', '12363099877', 'samuel.cardoso@aluno.fastech.edu.br',  '2004-03-07', 3, 'Ativo'),
(19, '20250019', 'Tatiane Oliveira Prado', '12363891740', 'tatiane.prado@aluno.fastech.edu.br',   '2005-11-26', 3, 'Ativo'),
(20, '20210020', 'Vinícius Moreira Leal',  '12364683688', 'vinicius.leal@aluno.fastech.edu.br',   '2000-05-02', 3, 'Formado');

-- ---------------------------------------------------------------------
-- Turmas
--   1: Lógica 2026.1 | 2: POO 2026.2 | 3: Banco de Dados 2026.2
--   4: Redes 2026.1  | 5: Gestão de Projetos 2026.2 (LOTADA: 5 de 5)
--   6: Lógica 2026.2 (vazia, aberta para novas matrículas)
-- ---------------------------------------------------------------------
INSERT INTO turma (id_turma, id_disciplina, id_professor, semestre, vagas, total_aulas) VALUES
(1, 1, 1, '2026.1', 15, 40),
(2, 2, 2, '2026.2', 10, 40),
(3, 3, 3, '2026.2',  8, 40),
(4, 5, 4, '2026.1',  8, 40),
(5, 6, 5, '2026.2',  5, 30),
(6, 1, 1, '2026.2',  6, 40);

-- ---------------------------------------------------------------------
-- Matrículas (35). Colunas: aluno, turma, data, n1, n2, exame, faltas
-- Média e situação são calculadas pelos triggers.
-- ---------------------------------------------------------------------

-- Turma 1 - Lógica 2026.1 (12 alunos, 40 aulas)
INSERT INTO matricula (id_aluno, id_turma, data_matricula, n1, n2, exame, faltas) VALUES
( 1, 1, '2026-02-09',  8.0,  9.0, NULL,  2),   -- 8,50  Aprovado
( 2, 1, '2026-02-09',  7.5,  8.0, NULL,  3),   -- 7,75  Aprovado
( 3, 1, '2026-02-09',  6.0,  7.0,  6.0,  4),   -- 6,50 -> exame 6,0 -> 6,25 Aprovado
( 4, 1, '2026-02-09',  5.0,  6.0,  4.0,  2),   -- 5,50 -> exame 4,0 -> 4,75 Reprovado por nota
( 5, 1, '2026-02-09',  3.0,  2.5, NULL,  5),   -- 2,75  Reprovado por nota
( 6, 1, '2026-02-09',  9.0,  9.0, NULL, 12),   -- nota 9 mas 70% de freq. -> Reprovado por falta
( 7, 1, '2026-02-09', 10.0,  8.0, NULL,  0),   -- 9,00  Aprovado
( 8, 1, '2026-02-09',  4.0,  5.0, NULL,  6),   -- 4,50  Em exame (exame ainda não lançado)
( 9, 1, '2026-02-09',  7.0,  7.0, NULL,  8),   -- 7,00  Aprovado (limite)
(10, 1, '2026-02-09',  6.5,  6.0,  7.0, 10),   -- 6,25 -> exame 7,0 -> 6,63 Aprovado (freq. exatamente 75%)
(11, 1, '2026-02-09',  8.0,  6.0, NULL,  1),   -- 7,00  Aprovado (limite)
(12, 1, '2026-02-09',  4.0,  4.0,  5.0,  3);   -- 4,00 -> exame 5,0 -> 4,50 Reprovado por nota

-- Turma 2 - POO 2026.2 (7 alunos aprovados em Lógica, 40 aulas)
INSERT INTO matricula (id_aluno, id_turma, data_matricula, n1, n2, exame, faltas) VALUES
( 1, 2, '2026-08-10',  9.0,  8.5, NULL,  1),   -- 8,75  Aprovado
( 2, 2, '2026-08-10',  7.0,  6.0, NULL,  2),   -- 6,50  Em exame
( 3, 2, '2026-08-10',  5.0,  5.5,  5.0,  3),   -- 5,25 -> exame 5,0 -> 5,13 Aprovado
( 7, 2, '2026-08-10', 10.0, NULL, NULL,  0),   -- só N1 lançada: Cursando
( 9, 2, '2026-08-10', NULL, NULL, NULL,  0),   -- sem notas: Cursando
(10, 2, '2026-08-10',  4.0,  3.0, NULL,  5),   -- 3,50  Reprovado por nota
(11, 2, '2026-08-10',  8.0,  7.0, NULL,  4);   -- 7,50  Aprovado

-- Turma 3 - Banco de Dados 2026.2 (5 alunos, 40 aulas)
INSERT INTO matricula (id_aluno, id_turma, data_matricula, n1, n2, exame, faltas) VALUES
( 1, 3, '2026-08-10',  8.0,  7.5, NULL,  0),   -- 7,75  Aprovado
( 2, 3, '2026-08-10',  6.0,  6.5, NULL,  2),   -- 6,25  Em exame
( 7, 3, '2026-08-10',  9.5,  9.0, NULL,  1),   -- 9,25  Aprovado
( 9, 3, '2026-08-10',  7.0, NULL, NULL,  0),   -- Cursando
(11, 3, '2026-08-10',  3.0,  3.5, NULL,  6);   -- 3,25  Reprovado por nota

-- Turma 4 - Redes 2026.1 (6 alunos, 40 aulas)
INSERT INTO matricula (id_aluno, id_turma, data_matricula, n1, n2, exame, faltas) VALUES
( 4, 4, '2026-02-09',  7.0,  7.0, NULL,  4),   -- 7,00  Aprovado
( 5, 4, '2026-02-09',  6.0,  8.0, NULL,  2),   -- 7,00  Aprovado
(15, 4, '2026-02-09',  8.0,  9.0, NULL,  0),   -- 8,50  Aprovado
(16, 4, '2026-02-09',  5.0,  5.0, NULL,  3),   -- 5,00  Em exame
(17, 4, '2026-02-09',  3.0,  4.0, NULL,  6),   -- 3,50  Reprovado por nota
(18, 4, '2026-02-09',  9.0,  9.0, NULL, 14);   -- 65% de freq. -> Reprovado por falta

-- Turma 5 - Gestão de Projetos 2026.2 (5 de 5 vagas = LOTADA, 30 aulas)
INSERT INTO matricula (id_aluno, id_turma, data_matricula, n1, n2, exame, faltas) VALUES
(19, 5, '2026-08-10',  8.0, NULL, NULL,  0),   -- Cursando
(18, 5, '2026-08-10',  7.0,  8.0, NULL,  2),   -- 7,50  Aprovado
( 6, 5, '2026-08-10',  9.0,  9.5, NULL,  1),   -- 9,25  Aprovado
( 8, 5, '2026-08-10',  5.0,  6.0, NULL,  3),   -- 5,50  Em exame
(12, 5, '2026-08-10', NULL, NULL, NULL,  0);   -- Cursando

-- Conferência rápida da carga
SELECT 'cursos'      AS tabela, COUNT(*) AS linhas FROM curso
UNION ALL SELECT 'disciplinas',  COUNT(*) FROM disciplina
UNION ALL SELECT 'professores',  COUNT(*) FROM professor
UNION ALL SELECT 'alunos',       COUNT(*) FROM aluno
UNION ALL SELECT 'turmas',       COUNT(*) FROM turma
UNION ALL SELECT 'matriculas',   COUNT(*) FROM matricula;
