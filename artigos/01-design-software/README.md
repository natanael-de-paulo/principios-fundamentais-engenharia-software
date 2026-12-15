# Artigo 01 — O que significa projetar um software?

**Abstração, decomposição e decisões de engenharia**

Implementação didática do problema **KWIC (Key Word in Context)**, utilizado por David Parnas em seu estudo de 1972 sobre decomposição de sistemas em módulos.

O código compara duas organizações do indexador: uma estruturada pelas etapas do processamento e outra que isola a política de ordenação por meio de um `Comparator<String>`.

## Requisitos

- Java 21 ou superior
- Terminal com `javac` e `java` disponíveis

## Executar

Na raiz do repositório:

```bash
cd artigos/01-design-software/poc-java
javac -encoding UTF-8 Kwic.java KwicTestes.java
java -Dfile.encoding=UTF-8 KwicTestes
```

A execução bem-sucedida imprime o resultado de cada verificação e finaliza com `TOTAL: 16/16 testes passaram`.

## O que os testes verificam

- As duas variantes geram o mesmo índice para o conjunto de entrada utilizado.
- A política de ordenação de `PorDecisoes` pode ser trocada sem modificar o indexador.
- Entradas vazias, espaços repetidos e valores nulos são tratados conforme o contrato implementado.
- Arquivos UTF-8 podem ser lidos e enviados ao indexador.
- O resultado é estruturalmente não modificável e determinístico para as entradas verificadas.

## Limitações

A implementação demonstra comportamentos funcionais específicos. Não há benchmark de desempenho, análise estatística de defeitos ou estudo empírico de manutenibilidade. O projeto não corresponde ao código original publicado por Parnas.

## Referências

- PARNAS, David L. [*On the Criteria To Be Used in Decomposing Systems into Modules*](https://doi.org/10.1145/361598.361623). *Communications of the ACM*, 1972.
- IEEE Computer Society. [*Guide to the Software Engineering Body of Knowledge*](https://www.computer.org/education/bodies-of-knowledge/software-engineering).
- Oracle. [*Files — Java SE 21*](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/nio/file/Files.html).
