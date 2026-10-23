# Flappy Bird com Rede Neural Artificial (RNA)

Um projeto educacional que implementa o jogo **Flappy Bird** com inteligência artificial usando **Redes Neurais Artificiais** para treinar aves a jogar de forma autônoma.

## 🎯 Objetivo

Treinar uma população de aves usando algoritmo genético e rede neural artificial para que aprendam a jogar Flappy Bird de forma independente, sem intervenção humana.

## 📋 Características

- **Jogo Flappy Bird**: Implementação clássica do jogo com tubo (pipes) que se movem
- **Rede Neural Artificial**: Rede neural com:
  - Camada de entrada: 5 neurônios (posição Y, velocidade, posição do tubo, etc.)
  - Camada oculta: 8 neurônios
  - Camada de saída: 1 neurônio (saltar ou não)
  - Função de ativação: Sigmoid

- **Algoritmo Genético**: 
  - População padrão de 300 aves
  - Seleção dos melhores indivíduos
  - Mutação para diversificação
  - Evolução contínua

- **Visualização**: 
  - Renderização em tempo real da rede neural do melhor pássaro
  - Indicadores de entrada da IA (DEBUG mode)
  - Zonas seguras (pipes) destacadas em vermelho

## 🏗️ Estrutura do Projeto

```
FlappyBirdRNA/
├── src/
│   ├── game/
│   │   ├── Bird.java                    # Classe do pássaro
│   │   ├── FlappyBird.java              # Classe principal
│   │   ├── GamePanel.java               # Painel do jogo
│   │   ├── Pipe.java                    # Classe do tubo
│   │   ├── PipePair.java                # Par de tubos
│   │   └── NeuralNetworkVisualizer.java # Visualizador da RNA
│   │
│   └── rna/
│       ├── NeuralNetwork.java           # Rede neural
│       ├── Neuron.java                  # Neurônio individual
│       └── Population.java              # Gerenciador da população
│
├── README.md
└── FlappyBirdRNA.iml
```

## 🧠 Como Funciona a RNA

### Entradas (Inputs):
1. **Y Position**: Posição vertical do pássaro
2. **Velocity**: Velocidade vertical do pássaro
3. **Next Pipe X**: Posição horizontal do próximo tubo
4. **Pipe Opening Y**: Posição Y da abertura do tubo
5. **Pipe Bottom Y**: Posição Y do final do tubo

### Processamento:
- Os 5 inputs são processados pela camada oculta (8 neurônios)
- Cada neurônio usa função de ativação Sigmoid
- A saída é comparada com threshold de 0.5
- Se saída > 0.5 → Pássaro salta

### Visualização:
- **Linhas Verdes**: Pesos positivos (influência positiva)
- **Linhas Vermelhas**: Pesos negativos (influência negativa)
- **Espessura**: Proporcional à magnitude do peso

## 🚀 Como Executar

### Requisitos:
- Java 11 ou superior
- IDE compatível com Java (IntelliJ IDEA, Eclipse, etc.)

### Passos:

1. Clone ou baixe o projeto
2. Abra em uma IDE Java
3. Compile o projeto
4. Execute a classe `FlappyBird.main()`

## ⚙️ Configurações

No arquivo `FlappyBird.java`:

```java
public static final int WIDTH = 500;           // Largura da janela
public static final int HEIGHT = 750;          // Altura da janela
public static final boolean DEBUG = false;     // Mostrar inputs (debug)
public static final boolean USER_PLAYING = false; // Controle manual
public static final boolean PLAYER_VS_AI = true; // Jogador contra a melhor IA
public static final boolean PIPE_MOVEMENT_ENABLED = true; // Movimento vertical dos pipes
public static final double PIPE_MOVEMENT_MIN_SPEED = 0.025;
public static final double PIPE_MOVEMENT_MAX_SPEED = 0.070;
public static final int PIPE_MOVEMENT_MIN_AMPLITUDE = 35;
public static final int PIPE_MOVEMENT_MAX_AMPLITUDE = 85;
```

Para jogar manualmente, altere `USER_PLAYING` para `true`. Use `Espaço` ou `W`
para fazer o pássaro subir. Com `false`, a IA controla a população normalmente.
Com `PLAYER_VS_AI` igual a `true` e `USER_PLAYING` igual a `true`, o jogador
disputa contra a melhor IA ao mesmo tempo. Deixe `PLAYER_VS_AI` como `false`
para jogar sozinho.
No modo X1, a IA é carregada automaticamente do arquivo `best_bird.nn`; se o
arquivo não existir, nenhuma IA aleatória será criada.
Para diferenciar as aves, o jogador aparece com opacidade total e a IA com
opacidade reduzida.

Para deixar os pipes parados, altere `PIPE_MOVEMENT_ENABLED` para `false`.
A velocidade e a amplitude são sorteadas entre os valores mínimo e máximo
configurados acima para cada par de pipes.

No arquivo `Population.java`:

```java
private static final int SIZE = 300;           // Tamanho da população
```

Para máquinas mais fortes, a população pode ser aumentada sem alterar o código:

```text
-Dflappy.population.size=1000
```

## 📊 Parâmetros da Evolução

- **Mutation Rate**: 0.1 (10% de chance de mutação)
- **Mutation Amount**: 0.5 (amplitude da mutação)
- **Pipe Spawn Interval**: 60 frames (frequência de aparecimento)
- **Pipe Gap**: 100 pixels (espaço entre tubos)

## 💾 Salvando/Carregando Modelos

O projeto permite salvar e carregar a melhor rede neural treinada:

```java
gamePanel.saveBest();   // Salva em "best_bird.nn"
gamePanel.loadBest();   // Carrega de "best_bird.nn"
```

Durante o jogo, use `Ctrl+S` para salvar a RNA atual e `Ctrl+L` para
carregar a RNA salva. Ao carregar, a ave em execução é reiniciada usando
exatamente os pesos salvos, sem mutação. Uma mensagem confirma cada operação
ou informa caso ocorra algum erro.

## 📈 O que Observar

1. **Geração 1**: Aves voam aleatoriamente
2. **Gerações 10-50**: Começam a aprender padrões
3. **Gerações 100+**: Aves conseguem passar por tubos consistentemente
4. **Gerações 500+**: Desempenho excelente com poucos erros

## 🔧 Tecnologias Utilizadas

- **Linguagem**: Java
- **GUI**: Swing
- **Paradigma**: Programação Orientada a Objetos
- **Algoritmo**: Genético com Seleção Natural
- **IA**: Redes Neurais Artificiais

## 📝 Notas de Desenvolvimento

- A rede neural é salva com `ObjectOutputStream` (serialização Java)
- Cada geração cria novos indivíduos baseados nos melhores da população anterior
- O fitness é determinado pela distância percorrida (número de zonas seguras)

## 🎓 Conceitos Aprendidos

- Fundamentos de Redes Neurais
- Algoritmos Genéticos
- Seleção Natural e Evolução
- Programação em Java
- Desenvolvimento de Jogos
- Otimização e Treinamento de IA

## 📄 Licença

Projeto educacional - Uso livre para fins de aprendizado.

## 👤 Autor

Desenvolvido como projeto de aprendizado em Inteligência Artificial.

---

**Divirta-se observando suas aves evoluírem! 🦅**
