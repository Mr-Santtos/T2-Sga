# Modelo ER e normalização (3FN) - SGA

## Modelo Entidade-Relacionamento (conceitual e lógico)

```mermaid
erDiagram
    CURSO ||--o{ DISCIPLINA : "possui"
    CURSO ||--o{ ALUNO : "tem matriculados"
    DISCIPLINA ||--o{ PRE_REQUISITO : "exige"
    DISCIPLINA ||--o{ PRE_REQUISITO : "é exigida por"
    DISCIPLINA ||--o{ TURMA : "é ofertada em"
    PROFESSOR ||--o{ TURMA : "ministra"
    ALUNO ||--o{ MATRICULA : "realiza"
    TURMA ||--o{ MATRICULA : "recebe"
    MATRICULA ||--o{ LOG_NOTA : "audita"

    CURSO {
        int id_curso PK
        varchar nome UK
        int carga_horaria_total
        varchar turno "Matutino|Vespertino|Noturno"
    }
    DISCIPLINA {
        int id_disciplina PK
        int id_curso FK
        varchar nome "UK com id_curso"
        int carga_horaria
        tinyint periodo
    }
    PRE_REQUISITO {
        int id_disciplina PK, FK
        int id_disciplina_requisito PK, FK
    }
    PROFESSOR {
        int id_professor PK
        varchar nome
        char cpf UK
        varchar email UK
        varchar titulacao
        date data_admissao
    }
    ALUNO {
        int id_aluno PK
        varchar ra UK
        varchar nome
        char cpf UK
        varchar email UK
        date data_nascimento
        int id_curso FK
        varchar status "Ativo|Trancado|Formado"
    }
    TURMA {
        int id_turma PK
        int id_disciplina FK
        int id_professor FK
        char semestre "AAAA.S"
        int vagas
        int total_aulas
        tinyint encerrada
    }
    MATRICULA {
        int id_matricula PK
        int id_aluno FK "UK com id_turma"
        int id_turma FK
        date data_matricula
        decimal n1
        decimal n2
        decimal exame
        int faltas
        decimal media_final
        varchar situacao
    }
    LOG_NOTA {
        int id_log PK
        int id_matricula FK
        varchar campo "n1|n2|exame"
        decimal valor_antigo
        decimal valor_novo
        varchar usuario
        datetime data_alteracao
    }
```

Cardinalidades: um curso tem várias disciplinas e vários alunos; uma disciplina tem várias turmas;
um professor ministra várias turmas; a matrícula é a entidade associativa (N:N) entre aluno e turma;
`pre_requisito` é o autorrelacionamento N:N de disciplina.

## Justificativa da normalização (3FN)

**1FN:** todos os atributos são atômicos e cada tabela tem chave primária; não há grupos repetidos
(N1, N2 e exame são colunas distintas, com significados distintos, e não uma lista).
**2FN:** nas tabelas com chave simples não há dependência parcial; em `pre_requisito` (chave composta) não há
atributos além da própria chave, e `matricula` usa a chave substituta `id_matricula` com
`UNIQUE (id_aluno, id_turma)`, de modo que todos os atributos dependem da matrícula inteira.
**3FN:** nenhum atributo não-chave depende de outro não-chave: o nome do curso fica só em `curso` (o aluno guarda
apenas `id_curso`), o nome da disciplina só em `disciplina` (a turma guarda `id_disciplina`) e os dados do professor
só em `professor`, evitando redundância e anomalias de atualização.

**Exceção consciente:** `media_final` e `situacao` em `matricula` são atributos derivados (dependem de `n1`, `n2`,
`exame` e `faltas`), o que tecnicamente viola a 3FN. Foram mantidos porque o roteiro exige essas colunas na tabela e
porque guardá-las acelera views e relatórios; a consistência é garantida no próprio banco pelas functions
`fn_calcular_media` e `fn_situacao_valores` e pelos triggers `trg_calcula_situacao_insert` e `trg_atualiza_situacao`,
de modo que nunca são digitadas à mão. `log_nota` é uma tabela à parte porque o histórico de alterações é uma
relação 1:N (várias alterações por matrícula).
