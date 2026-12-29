# KiroshiTrainer

Registre uma sequência de ataques de um treino PvP e acompanhe sua precisão e seu maior combo pelo terminal. O KiroshiTrainer é um projeto de estudo em Java inspirado no PvP do Minecraft 1.8.9.

O programa funciona offline e recebe os resultados pelo teclado. O apelido é local, sem conexão com o launcher ou o jogo. Os dados ficam em memória até você zerar a sessão ou fechar o programa.

## Um treino de seis ataques

Digite `A` para cada acerto e `E` para cada erro. Você pode enviar uma letra por vez ou a sequência inteira.

```text
KiroshiTrainer | Treino PvP
Apelido: Alex
A = acerto | E = erro | zerar | sair
Digite uma sequência, como AAEAAA, e pressione Enter.
> AAEAAA
Alex | Tentativas: 6 | Acertos: 5 | Erros: 1
Precisão: 83,33% | Combo atual: 3 | Melhor combo: 3
```

A precisão é a porcentagem de acertos entre as tentativas. Aqui, um combo é uma sequência de acertos consecutivos. Em `AAEAAA`, o erro encerra o primeiro combo de dois acertos. Os três acertos seguintes formam o novo recorde. Se você digitar mais um `A`, o combo passa para quatro.

| Entrada | Efeito |
| --- | --- |
| `A` ou `E` | Registra uma tentativa. |
| `AAEAAA` | Registra várias tentativas na ordem digitada. |
| `zerar` | Começa outra sessão com o mesmo apelido. |
| `sair` | Encerra o programa. |

Letras minúsculas também funcionam. Se houver um caractere inválido, como em `AA?`, a linha inteira é descartada.

## Executar no VS Code

Você precisa de um **JDK 8 ou superior** e do [Extension Pack for Java](https://marketplace.visualstudio.com/items?itemName=vscjava.vscode-java-pack). O projeto usa apenas a biblioteca padrão do Java.

1. Clone o repositório ou baixe o ZIP pelo botão **Code** e extraia os arquivos.
2. No VS Code, abra a pasta `KiroshiTrainer` que contém este README.
3. Abra [App.java](src/kiroshi/App.java) e clique em **Run** acima de `main`.
4. No terminal integrado, digite um apelido ou pressione Enter para usar `Visitante`.
5. Digite `AAEAAA` e compare o resultado com o exemplo.

## Executar pelo PowerShell

Se preferir o terminal, use os comandos abaixo com Git e o JDK instalados. Se você já abriu o terminal na raiz do projeto, comece em `New-Item`.

```powershell
git clone https://github.com/ffogasso/KiroshiTrainer.git
Set-Location KiroshiTrainer
New-Item -ItemType Directory -Force bin | Out-Null
javac -encoding UTF-8 -d bin src/kiroshi/TrainingSession.java src/kiroshi/App.java
java -cp bin kiroshi.App
```

## Entender o código

| Arquivo | Responsabilidade |
| --- | --- |
| [App.java](src/kiroshi/App.java) | Lê o apelido e os comandos, controla a sessão e exibe o resumo. |
| [TrainingSession.java](src/kiroshi/TrainingSession.java) | Valida sequências e calcula acertos, erros, precisão e combos. |
| [TrainingSessionTest.java](test/kiroshi/TrainingSessionTest.java) | Verifica as regras com sequências conhecidas. |

Para estudar o projeto, comece pelo método `record` em `TrainingSession`. Depois, veja como `App` usa o resultado para decidir se mostra as estatísticas ou pede outra entrada.

## Rodar os testes

Depois da compilação acima, execute na raiz do projeto ou abra [TrainingSessionTest.java](test/kiroshi/TrainingSessionTest.java) no VS Code e clique em **Run**.

```powershell
javac -encoding UTF-8 -cp bin -d bin test/kiroshi/TrainingSessionTest.java
java -cp bin kiroshi.TrainingSessionTest
```

O resultado esperado é `Todos os testes passaram.` Os testes cobrem a sessão vazia, o cálculo de precisão, a continuidade dos combos entre linhas, entradas inválidas e a independência entre sessões.
