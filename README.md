# Kiroshi Trainer 0.3.0

Cliente para duelos combinados no **Minecraft Java 1.8.9**. Cada participante entra pelo IP do servidor usando seu próprio cliente compatível. O Kiroshi roda no computador de quem o escolheu. Não exige plugin no servidor nem instalação pelos adversários.

[**Baixar Kiroshi-1.8.9.jar**](https://github.com/ffogasso/KiroshiTrainer/raw/refs/heads/main/dist/Kiroshi-1.8.9.jar)

## Como jogar

1. Abra a versão original 1.8.9 uma vez, se ainda não fez isso. Feche o jogo e o launcher.
2. Coloque o único arquivo `Kiroshi-1.8.9.jar` diretamente em `%APPDATA%\.minecraft\versions` e dê dois cliques nele. Não extraia o arquivo. O instalador usa Java 8 ou superior.
3. Reabra o Minecraft Launcher. Em **Instalações**, habilite a exibição das versões modificadas, clique em **Nova instalação** e selecione **Kiroshi-1.8.9**. Mantenha o diretório do jogo padrão e o Java da 1.8.9.
4. Clique em **Jogar**. O perfil usa Forge 11.15.1.2318 internamente. A primeira execução requer internet para o launcher baixar as bibliotecas que faltam. Não é preciso instalar Forge à parte.
5. Em **Multijogador → Conexão direta**, informe o IP e a porta do servidor. Com **K**, marque os rivais que combinaram o duelo e escolha as habilidades.

Se o Windows abrir o JAR como arquivo compactado, abra o PowerShell em `versions` e execute `java -jar .\Kiroshi-1.8.9.jar`. Se já existir um perfil diferente com o mesmo nome, o instalador avisa e preserva a pasta. Renomeie a pasta anterior com o launcher fechado e tente outra vez.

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

## Arquivos locais

O JAR cria a pasta `versions/Kiroshi-1.8.9` com o descritor da versão e o cliente. Ele pode ser retirado da pasta `versions` após a instalação. O instalador não altera os dados de conta nem substitui o jogo original. Mantenha a pasta criada para usar a versão.

## Desenvolvimento

Com Python 3.9 ou superior, um JDK com destino Java 8 e a versão original 1.8.9 instalada, execute na raiz do repositório:

```powershell
python build.py
python package.py
python verify.py
```

O primeiro script compila o [cliente](client/src/kiroshi) e testa os controles. O segundo inclui o cliente e o descritor no instalador em `dist`. O terceiro testa a instalação em uma pasta temporária vazia, a reinstalação, o reparo e a proteção contra conflitos. Esses testes não iniciam o Minecraft nem conectam a um servidor.
