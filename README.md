# SGA - Sistema de Gestão Acadêmica (T2)

Banco MySQL 8 + aplicação Java em camadas (JDBC, console).

## Estrutura

```
sga/
├── sql/
│   ├── 01_schema.sql        banco, 8 tabelas, restrições, índices
│   ├── 02_dados.sql         3 cursos, 6 disciplinas, 5 professores, 20 alunos, 6 turmas, 35 matrículas
│   ├── 03_programacao.sql   functions, views, triggers, procedures
│   └── 04_testes.sql        os 8 testes obrigatórios + extras
├── docs/
│   └── modelo_er_e_3fn.md   modelo ER (conceitual/lógico) e justificativa da 3FN
└── app/                     projeto Maven (Eclipse)
    └── src/main/java/sga/{model,dao,service,view,util}, Main.java
```

## Banco (DBeaver)

1. Conecte no MySQL 8 como `root` (precisa de privilégio para criar functions/triggers).
2. Abra e execute, nesta ordem: `01_schema.sql`, `02_dados.sql`, `03_programacao.sql`, `04_testes.sql`
   (script inteiro: **Alt+X**).
3. Os scripts 03 e 04 usam `DELIMITER $$`. Se o seu DBeaver reclamar, selecione cada bloco
   (de `CREATE` até `END$$`), troque `$$` por `;` e rode com **Ctrl+Enter**.
4. O `04_testes.sql` pode ser repetido; cada teste que deve falhar mostra uma linha
   `OK: erro esperado`. Para recomeçar do zero, rode 01, 02 e 03 de novo.

## Aplicação (Eclipse)

1. **File → Import → Maven → Existing Maven Projects** e escolha a pasta `app`.
2. Em `src/main/resources`, copie `config.properties.example` para `config.properties`
   e coloque a sua senha do MySQL (esse arquivo não vai para o Git).
3. Botão direito em `Main.java` → **Run As → Java Application**.
4. Precisa de JDK 17+ (confira em *Window → Preferences → Java → Installed JREs*).
   Linux: `sudo apt install openjdk-17-jdk`. Windows: instale o Temurin ou o Oracle JDK 17 ou superior.
   Pelo terminal (com Maven): `mvn compile exec:java`.
5. No Windows, se os acentos aparecerem quebrados no console do Eclipse, use
   *Run → Run Configurations → Common → Encoding: UTF-8*.

## Decisões de projeto (vale citar no relatório)

- **Frequência (RN04):** mínimo de 75%, comparado em um só lugar (`fn_situacao_valores`).
  Exatamente 75% aprova; para exigir *mais que* 75%, troque `<` por `<=` na linha marcada `[RN04]`.
- **Ordem das regras:** falta > nota > exame. Nota 9 com 30% de faltas = Reprovado por falta.
- **Exame:** só entra no cálculo quando a média está na faixa de exame (4,0 a 6,99).
- **Situação "Cursando":** matrícula com N1 ou N2 ainda não lançadas.
- **Coluna extra `turma.encerrada`:** usada por `sp_fechar_semestre`; turma encerrada
  não aceita matrícula nem notas.
- **Trigger extra `trg_calcula_situacao_insert`:** calcula média e situação já na inserção.
- **A aplicação não repete regra de negócio:** chama as procedures e lê as views;
  as mensagens `SIGNAL` do banco viram `RegraNegocioException`.
- **Matrícula não é excluída** (histórico acadêmico); aluno com histórico também não
  (`trg_bloqueia_exclusao_aluno`): use o status Trancado/Formado.
- Os CPFs dos dados de exemplo são fictícios, mas com dígitos verificadores válidos.
