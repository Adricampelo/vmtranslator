# VMTranslator

Tradutor da linguagem VM para Assembly Hack, desenvolvido a partir dos
Projects 07 e 08 do Nand2Tetris (_The Elements of Computing Systems_).
O programa recebe um arquivo `.vm` ou um diretório com arquivos `.vm` e gera
um único arquivo `.asm`.

## Integrantes

| Nome completo                 | Matrícula   |
| ----------------------------- | ----------- |
| Adrielle Campelo Cunha Cajado | 20250013499 |
| Gabriela Florencio da Silva   | 20240065491 |

## Linguagem e ferramentas

- **Linguagem:** Java 17
- **Gerenciador de build e dependências:** Apache Maven
- **Testes automatizados:** JUnit 5 (5.10.2)

## Estrutura do projeto

```
vmtranslator/
├── pom.xml
├── src/
│   ├── main/java/
│   │   ├── parser/       Parser: lê o .vm, remove comentários e classifica os comandos
│   │   ├── codewriter/   CodeWriter: gera o Assembly Hack de cada comando
│   │   └── main/         Main: integra Parser e CodeWriter (arquivo ou diretório)
│   └── test/java/        Testes unitários (JUnit 5)
└── tests/                Testes oficiais dos Projects 07 e 08 (.vm, .tst, .cmp)
```

## Como compilar

Com Maven:

```bash
mvn compile
```

Sem Maven, apenas com o JDK (Windows, PowerShell):

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src\main\java -Filter *.java).FullName
```

## Como executar

O programa recebe **um** argumento: um arquivo `.vm` ou um diretório.

| Entrada            | Saída                                                              |
| ------------------ | ------------------------------------------------------------------ |
| `Xxx.vm`           | `Xxx.asm`, na mesma pasta                                          |
| `Xxx/` (diretório) | `Xxx/Xxx.asm`, com todos os `.vm` do diretório traduzidos em ordem |

Para **arquivo**:

```bash
java -cp out main.Main tests/SimpleFunction/SimpleFunction.vm
```

Para **diretório**:

```bash
java -cp out main.Main tests/FibonacciElement
```

Se o build foi feito com Maven, troque `out` por `target/classes`.

O código de inicialização (`SP = 256` e `call Sys.init 0`) só é gerado quando a
entrada é um diretório que contém o arquivo `Sys.vm`.

## Como executar os testes unitários

```bash
mvn test
```

## Funcionalidades implementadas

**Parte 1: aritmética e acesso à memória (Project 07)**

- Comandos aritméticos e lógicos: `add`, `sub`, `neg`, `eq`, `gt`, `lt`, `and`, `or`, `not`
- `push` e `pop` nos segmentos `constant`, `local`, `argument`, `this`, `that`, `temp`, `pointer` e `static`
- Rótulos únicos nas comparações (`eq`, `gt`, `lt`)

**Parte 2: controle de fluxo e funções (Project 08)**

- `label`, `goto` e `if-goto`, com rótulos no escopo da função (`função$rótulo`)
- `function`, `call` e `return`, com rótulos de retorno únicos (`chamador$ret.N`)
- Inicialização do ambiente (`SP = 256` e `call Sys.init 0`)
- Tradução de diretórios com vários arquivos `.vm` em um único `.asm`
- Segmento `static` separado por arquivo (`Arquivo.i`)

## Resultados dos testes oficiais

Todos os testes foram executados no CPU Emulator do Nand2Tetris e terminaram
com `Comparison ended successfully`.

| #   | Projeto    | Teste                          | Resultado |
| --- | ---------- | ------------------------------ | --------- |
| 1   | Project 07 | StackArithmetic/SimpleAdd      | Passou    |
| 2   | Project 07 | StackArithmetic/StackTest      | Passou    |
| 3   | Project 07 | MemoryAccess/BasicTest         | Passou    |
| 4   | Project 07 | MemoryAccess/PointerTest       | Passou    |
| 5   | Project 07 | MemoryAccess/StaticTest        | Passou    |
| 6   | Project 08 | ProgramFlow/BasicLoop          | Passou    |
| 7   | Project 08 | ProgramFlow/FibonacciSeries    | Passou    |
| 8   | Project 08 | FunctionCalls/SimpleFunction   | Passou    |
| 9   | Project 08 | FunctionCalls/NestedCall       | Passou    |
| 10  | Project 08 | FunctionCalls/FibonacciElement | Passou    |
| 11  | Project 08 | FunctionCalls/StaticsTest      | Passou    |

## Histórico de desenvolvimento

O desenvolvimento seguiu as duas etapas do enunciado. A tag `parte1` marca o
fim da Parte 1 (os cinco testes do Project 07 passando):

```bash
git log --oneline
git show parte1
```

## Vídeo de demonstração
https://youtu.be/1VQxTEjKRLI
