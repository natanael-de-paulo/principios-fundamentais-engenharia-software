# Artigo 02 — Modularidade, coesão e acoplamento

**Por que nem toda divisão facilita mudanças?**

Esta prova de conceito em Java 21 compara duas organizações de uma consulta de validade de sessões. Uma concentra leitura do arquivo, regra temporal, acesso ao relógio e formatação; a outra distribui essas responsabilidades e explicita as dependências.

O objetivo é investigar **quais decisões atravessam as fronteiras entre componentes** e como podemos substituir uma fonte de dados sem modificar o serviço de consulta.

## Requisitos

- Java 21 ou superior, com `javac`, `java` e `jdeps`
- Bash para executar o script

## Executar

Na raiz do repositório:

```bash
cd artigos/02-modularidade-coesao-acoplamento/poc-java
bash executar-testes.sh
```

A execução compila o código, executa as verificações e analisa dependências estáticas com `jdeps`. Os resultados ficam em `poc-java/build/`, pasta ignorada pelo Git.

**Resultado esperado:** `TOTAL: 35/35 verificações aprovadas`.

## Estrutura da PoC

- `referencia/ConsultaConcentrada`: implementação didática que reúne diferentes decisões.
- `dominio/`: entidade `Sessao`, estados e regra de validade.
- `aplicacao/`: serviço `ConsultarSessao` e contrato `RepositorioSessoes`.
- `infraestrutura/`: repositórios em memória e CSV e formatação do resultado.
- `testes/Verificacoes`: runner de testes reproduzíveis.
- `exemplos/sessoes.csv`: registros sintéticos para a consulta.

## Regras do exercício

Uma sessão está `AGENDADA` antes do início, `ATIVA` entre o início e o vencimento e `EXPIRADA` **a partir do instante exato do vencimento**. O prazo padrão do exemplo é de 30 minutos.

O `RepositorioArquivoCsv` lê um arquivo UTF-8 com duas colunas, **sem cabeçalho**, no formato `id,inicio`:

```csv
sessao-01,2026-01-01T10:00:00Z
sessao-02,2026-01-01T11:00:00Z
```

O CSV é propositalmente simplificado: não aceita campos entre aspas, vírgulas internas nem quebras de linha dentro de campos. **Não é um leitor CSV de produção**.

## O que verificamos

As 35 verificações abrangem os limites temporais da sessão, a troca de fonte de dados sem alteração do serviço, o uso de relógio fixo, entradas inválidas e formatações alternativas. A análise com `jdeps` confere a ausência de referências estáticas diretas de `aplicacao` e `dominio` para `infraestrutura`.

## Limitações

O exercício usa dados sintéticos. Os testes não demonstram ganho de desempenho, redução de defeitos ou maior facilidade de manutenção em sistemas reais. `jdeps` examina dependências estáticas do bytecode, não todos os fatores de qualidade de um design.

## Referências

- PARNAS, David L. [*On the Criteria To Be Used in Decomposing Systems into Modules*](https://doi.org/10.1145/361598.361623). 1972.
- STEVENS, W.; MYERS, G.; CONSTANTINE, L. [*Structured Design*](https://doi.org/10.1147/sj.132.0115). 1974.
- IEEE Computer Society. [*SWEBOK — Software Design*](https://swebokwiki.org/Chapter_2:_Software_Design).
- Oracle. [`Clock`, Java SE 21](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/time/Clock.html).
- Oracle. [`jdeps`, Java SE 21](https://docs.oracle.com/en/java/javase/21/docs/specs/man/jdeps.html).
