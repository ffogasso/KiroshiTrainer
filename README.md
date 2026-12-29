# KiroshiTrainer

**Arena PvP com quatro habilidades para partidas privadas de Minecraft Java 1.8.9.** Cada participante usa um menu de inventário para montar sua combinação durante a partida. O apelido vem do próprio servidor.

[Baixar o plugin 0.2.0](https://github.com/ffogasso/KiroshiTrainer/raw/refs/heads/main/dist/KiroshiTrainer-0.2.0.jar) · [Configuração](src/main/resources/config.yml) · [Código Java](src/main/java/kiroshi) · [Testes](src/test/java/kiroshi)

## Primeira partida

1. Com o servidor **Spigot 1.8.8** desligado, coloque uma única cópia de [KiroshiTrainer-0.2.0.jar](dist/KiroshiTrainer-0.2.0.jar) na pasta `plugins` do servidor. Inicie o servidor com PvP ativo.
2. Entre com o Minecraft Java **1.8.9**. Como administrador, fique no centro do local escolhido e use `/kt abrir`.
3. Em Sobrevivência, cada jogador, inclusive o administrador se for jogar, usa `/kt entrar` dentro do raio de 32 blocos.
4. Clique nos ícones do menu para ativar as habilidades. Todas começam desligadas. Pressione Esc para jogar. Use `/kt` ou agache duas vezes em até oito ticks para reabrir o menu.
5. Pouse antes de desligar o voo ou sair. Use `/kt sair` para deixar a rodada e `/kt fechar` para encerrá-la para todos.

O servidor executa as habilidades. Os jogadores podem usar a versão normal do jogo, sem instalar Forge ou copiar o plugin para o computador. A arena usa o mundo atual e preserva as regras de dano, morte e queda de itens. Escolha um espaço de treino e guarde itens importantes antes da partida.

## Menu de habilidades

| Ícone | Habilidade | Efeito padrão |
| --- | --- | --- |
| Espada | **KillAura** | Ataca um rival por vez, priorizando o mais próximo na linha de visão, até 3 blocos. Causa 2 pontos de dano base a cada 12 ticks. |
| Bigorna | **AntiKB** | Zera o primeiro impulso após um golpe corpo a corpo de outro participante. O dano continua valendo. |
| Bússola | **ESP** | Exibe direção e distância dos rivais em um placar lateral. Um ponto vermelho indica a direção dos rivais à frente. |
| Pena | **Fly** | Libera o voo. Toque duas vezes na tecla de pulo para decolar ou pousar. |

As setas do ESP acompanham a direção da sua câmera. O número vermelho indica a distância em blocos. Os sinais `+` e `-` indicam rivais mais de dois blocos acima ou abaixo. O radar usa partículas e placar, sem desenhar contornos nos personagens.

## Comandos e acesso

`/kt` é o atalho de `/kiroshi`. Só pode haver uma arena aberta por servidor.

| Comando | Função | Acesso padrão |
| --- | --- | --- |
| `/kt abrir` | Define a posição atual como centro da arena. | Operador |
| `/kt status` | Mostra o mundo, o centro, o raio e a ocupação. | Todos |
| `/kt entrar` | Entra na rodada e abre o menu. | Jogadores em Sobrevivência |
| `/kt` | Reabre o menu sem apagar as escolhas. | Participantes |
| `/kt sair` | Desliga as habilidades e sai da rodada. | Participantes |
| `/kt fechar` | Encerra a arena. Também funciona pelo console. | Operador |

As permissões são `kiroshi.admin` e `kiroshi.jogar`. As configurações de [config.yml](src/main/resources/config.yml) são copiadas para `plugins/KiroshiTrainer/config.yml` ao iniciar pela primeira vez. Edite essa cópia e reinicie o servidor para aplicar as alterações.

### Limites da arena

- A área é esférica. Sair do raio, morrer, mudar de mundo ou modo de jogo e desconectar encerram a participação. Para voltar, use `/kt entrar`.
- O plugin separa participantes dos demais jogadores para golpes diretos e projéteis de jogadores. A área não tem proteção de terreno, explosões ou dano ambiental.
- O AntiKB associa um impulso ao golpe no mesmo tick ou no seguinte. Outro impulso nesse intervalo também pode ser afetado.
- O ESP ocupa temporariamente o placar lateral. Plugins de placar, proteção ou movimentação podem interferir. Teste a combinação em uma cópia do seu servidor.
- A arena começa fechada após cada reinício. As escolhas duram só até a saída de cada participante.

## Perfil opcional no launcher

Para identificar a instalação no menu de versões, há um [perfil Kiroshi-1.8.9](launcher/Kiroshi-1.8.9/Kiroshi-1.8.9.json) que herda o cliente original. O perfil é apenas um atalho. As habilidades dependem do servidor.

No Windows, execute a versão 1.8.9 original uma vez e feche o launcher. Copie a pasta completa `launcher/Kiroshi-1.8.9` para `%APPDATA%\.minecraft\versions\`. Se o launcher aceitar versões locais herdadas, selecione `Kiroshi-1.8.9` ao criar uma instalação. Se a opção não aparecer, use a versão original 1.8.9.

## Desenvolvimento no VS Code

Abra a pasta que contém [pom.xml](pom.xml) com o Extension Pack for Java. Para compilar, use um JDK e Maven 3.9. A API do Spigot é fornecida pelo servidor e fica fora do JAR. O código gera classes compatíveis com Java 8.

```powershell
git clone https://github.com/ffogasso/KiroshiTrainer.git
Set-Location KiroshiTrainer
mvn clean package
```

O Maven executa os testes e gera `target/KiroshiTrainer.jar`. Use esse arquivo no lugar do JAR pré-compilado ao testar suas alterações.

| Parte | Responsabilidade |
| --- | --- |
| [KiroshiPlugin](src/main/java/kiroshi/KiroshiPlugin.java) | Comandos, eventos e ciclo da partida. |
| [Arena](src/main/java/kiroshi/Arena.java) | Limites, participantes e seleção de rivais. |
| [Fighter](src/main/java/kiroshi/Fighter.java) | Habilidades ativas de cada jogador e restauração do voo. |
| [Ability](src/main/java/kiroshi/Ability.java) e [Panel](src/main/java/kiroshi/Panel.java) | Ícones, descrições e botões do inventário. |
| [Radar](src/main/java/kiroshi/Radar.java) | Direção relativa, distância, placar e partículas. |

### Verificação em jogo

Os testes de `mvn test` usam jogadores simulados e leem os arquivos de configuração. Para conferir o comportamento no servidor, entre com dois participantes e deixe um terceiro fora da rodada.

- [ ] Apenas os participantes aparecem no radar. Vire a câmera e confira as setas.
- [ ] Uma parede interrompe a Aura. O jogador de fora não recebe ataques da Aura.
- [ ] Compare o recuo com a bigorna ligada e desligada.
- [ ] Ligue o voo, decole, pouse e saia. Verifique se a permissão de voo anterior foi restaurada.
- [ ] Feche a arena e confirme que o menu e o placar da partida foram removidos.
