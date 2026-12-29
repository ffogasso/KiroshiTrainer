# Kiroshi Trainer 0.3.0

Cliente para duelos combinados no **Minecraft Java 1.8.9**. Cada participante entra pelo IP do servidor usando seu próprio cliente compatível. O Kiroshi roda no computador de quem o escolheu. Não exige plugin no servidor nem instalação pelos adversários.

[Instalador Windows (.exe)](https://github.com/ffogasso/KiroshiTrainer/raw/refs/heads/main/dist/KiroshiSetup.exe) · [Instalador Java (.jar)](https://github.com/ffogasso/KiroshiTrainer/raw/refs/heads/main/dist/KiroshiSetup.jar) · [Código do cliente](client/src/kiroshi) · [Código do instalador](installer/src/main/java/kiroshi/Installer.java)

## Como entrar no servidor

1. Execute a versão original 1.8.9 uma vez. Instale o [Forge 1.8.9, build 11.15.1.2318](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.8.9.html) com **Install client**, abra o perfil Forge uma vez e feche o jogo e o launcher.
2. Baixe **um** dos instaladores acima. No Windows, abra `KiroshiSetup.exe`. Ele precisa de Java instalado no sistema. Para o JAR, use `java -jar KiroshiSetup.jar`. O executável não é assinado digitalmente.
3. Selecione a pasta raiz do Minecraft que contém `versions`, normalmente `%APPDATA%\.minecraft`. Confira o destino antes de confirmar.
4. Reabra o launcher e crie uma instalação. Habilite a exibição de versões modificadas, selecione **Kiroshi-1.8.9** e mantenha o diretório de jogo padrão. Use Java 8 para essa versão do Forge.
5. No jogo, abra **Multijogador → Conexão direta**, informe o endereço do servidor, com a porta se necessário, e entre normalmente.
6. Pressione **K** e marque na aba **Rivais** os nicks dos amigos que combinaram o duelo. Se alguém entrar depois, feche o painel e abra novamente. Escolha as habilidades, ajuste as barras, clique em **Ligar** e volte ao jogo com **Esc**.

Se o antigo plugin da versão 0.2.0 estiver no seu servidor, remova-o com o servidor desligado antes de testar para evitar efeitos duplicados. O instalador não altera o servidor.

## Controles

- **Botão esquerdo** abre uma seção. **Botão direito** sobre a habilidade alterna seu estado.
- Arraste a barra ou use **−** e **+** para mudar um valor. **Restaurar** repõe os valores iniciais da seção.
- **Limpar** desmarca todos os rivais. Marcadores e ataques só consideram rivais selecionados, visíveis e de outra equipe.
- O arquivo `config/kiroshi.properties` guarda os valores das barras. A seleção de rivais e os botões de ativação são zerados ao trocar de conexão.
- Se **K** já tiver outra função, altere a tecla em **Opções → Controles → Kiroshi**.

| Seção | Ajustes | Comportamento |
| --- | --- | --- |
| KillAura | Alcance de 1 a 3 blocos, intervalo de 3 a 20 ticks, campo horizontal de 15° a 360° | Tenta atacar um rival visível de cada vez, priorizando o mais próximo. Pausa durante o uso de itens e o ataque manual. |
| AntiKB | Duração de 1 a 6 ticks e impulso mínimo de 0,05 a 0,50 | Tenta um contrapasso ao receber dano se as teclas de movimento estiverem soltas. Não anula a velocidade aplicada pelo servidor. Pode reagir também a dano ambiental. |
| ESP | Raio de 4 a 64 blocos, mapa de 48 a 100 px, mapa/lista/ambos | A frente do jogador corresponde ao topo do mapa. A lista mostra até seis rivais visíveis. Paredes interrompem a visão. |
| Fly | De 10% a 100% da velocidade concedida | Ajusta o voo já autorizado pelo servidor. Use o controle normal de voo. Em Sobrevivência sem permissão, o painel indica que está indisponível. |

Use em partidas privadas que permitam essas mecânicas. O servidor valida as ações e pode rejeitá-las. O cliente não altera regras de rede, não desativa verificações e não garante compatibilidade com outros mods.

## O que é instalado

O instalador local cria uma versão a partir do descritor do Forge já instalado. Acrescenta o cliente pela opção de carregamento de mods do Forge. Não substitui o JAR do Minecraft nem modifica as contas do launcher.

| Caminho relativo à pasta do jogo | Conteúdo |
| --- | --- |
| `versions/Kiroshi-1.8.9/Kiroshi-1.8.9.json` | Versão que aparece no launcher |
| `versions/Kiroshi-1.8.9/kiroshi-client-0.3.0.jar` | Menu e funções do cliente |

Se já existir a pasta do perfil opcional da versão 0.2.0, guarde uma cópia e renomeie a pasta antiga com o launcher fechado. O instalador recusa substituir um perfil diferente. Para desinstalar, remova a instalação no launcher e a pasta do perfil Kiroshi. O Forge continua instalado.

## Compilar no VS Code

Use Python 3.9 ou posterior, um JDK com suporte ao destino Java 8 e Maven 3.9. O código usa nomes SRG da versão 1.8.9, como `func_71410_x` para obter a instância do jogo. Abra a pasta do projeto no VS Code e rode no PowerShell:

```powershell
python build.py
mvn -f installer/pom.xml clean package
```

Se o jogo estiver em outra pasta, passe o caminho da cópia original de `1.8.9.jar` como primeiro argumento de `build.py`. A primeira execução baixa ferramentas e bibliotecas, confere os arquivos, cria a API local em `.build/lib`, compila o cliente e executa [os testes](client/test/kiroshi/Checks.java). A etapa Maven inclui o cliente nos dois instaladores em `installer/target`. Somente os instaladores publicados ficam em [dist](dist).

Para conferir a instalação sem iniciar o Minecraft, copie os instaladores gerados para `dist` e execute `python verify.py CAMINHO_DO_INSTALADOR_OFICIAL_FORGE.jar`. O teste usa uma pasta temporária e valida o descritor, as classes Java 8, a reinstalação e a proteção contra conflitos.

**Validação da versão 0.3.0** — Os testes de configuração e geometria e a instalação em diretório temporário foram executados. A abertura nativa no Windows, o tamanho do painel no jogo e uma partida com clientes diferentes ainda precisam de validação em jogo.
