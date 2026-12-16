# Atividade 2.2 — Problemas clássicos de concorrência

Implementação em **TypeScript** dos quatro problemas indicados no repositório-base da disciplina de Sistemas Operacionais:

1. Jantar dos filósofos;
2. Produtor e consumidor;
3. Leitores e escritores;
4. Barbeiro dorminhoco.

O objetivo é demonstrar como tarefas concorrentes compartilham recursos e como mecanismos de sincronização evitam condições de corrida, inconsistências e deadlocks.

## Requisitos

- Node.js 20 ou superior;
- npm.

## Instalação e execução

```bash
npm install
npm start
```

O comando `npm start` executa os quatro cenários em sequência. Também é possível executar cada cenário isoladamente:

```bash
npm run filosofos
npm run produtor-consumidor
npm run leitores-escritores
npm run barbeiro
```

Verificação estática de tipos:

```bash
npm run check
```

## Organização

```text
src/
├── core/
│   └── synchronization.ts    # Mutex, Semaphore e funções auxiliares
├── problems/
│   ├── diningPhilosophers.ts
│   ├── producerConsumer.ts
│   ├── readersWriters.ts
│   └── sleepingBarber.ts
└── index.ts                  # Entrada e seleção dos cenários
relato.md                     # Relatório e roteiro de apresentação
Equipes/README.md             # Integrantes e perfis GitHub
```

## Estratégias de sincronização

| Problema | Recursos compartilhados | Estratégia |
|---|---|---|
| Jantar dos filósofos | Garfos | Um semáforo por garfo e semáforo de entrada com N−1 permissões, evitando espera circular. |
| Produtor e consumidor | Buffer limitado | Semáforos para posições vazias e itens disponíveis; mutex para proteger a fila. |
| Leitores e escritores | Dado compartilhado | Leitores podem compartilhar a leitura; escritores obtêm acesso exclusivo. Um portão reduz a possibilidade de postergação de escritores. |
| Barbeiro dorminhoco | Cadeiras e atendimento | Fila de espera limitada, semáforos de clientes e barbeiro, e mutex para proteger a fila. |

## Observação sobre concorrência

As simulações usam operações assíncronas do Node.js e primitivas de sincronização implementadas no projeto. Elas modelam tarefas concorrentes e seus pontos de coordenação em um único processo/event loop; não representam execução paralela em múltiplos núcleos por threads nativas.

## Equipes

Consulte [Equipes/README.md](Equipes/README.md).

## Referência

Repositório-base da atividade: https://github.com/sistemas-operacionais/2026-2-Bimestre-2-Avaliacao-2


## Execução com Docker

Com o Docker instalado e em execução, construa a imagem e execute os quatro cenários:

```bash
docker compose up --build
```

Para executar apenas um cenário:

```bash
docker compose run --rm concorrencia-typescript npm run leitores-escritores
```

Para verificar os tipos dentro do contêiner:

```bash
docker compose run --rm concorrencia-typescript npm run check
```

O `Dockerfile` define a imagem Node.js e o comando padrão. O `compose.yaml` facilita a inicialização, enquanto `.dockerignore` exclui arquivos locais que não precisam fazer parte da imagem.
