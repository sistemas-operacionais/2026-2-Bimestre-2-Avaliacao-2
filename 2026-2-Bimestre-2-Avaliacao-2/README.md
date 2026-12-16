# Atividade 2.2 — Problemas Clássicos de Concorrência

**Disciplina:** Sistemas Operacionais  
**Curso:** Tecnologia em Análise e Desenvolvimento de Sistemas (TADS) — IFRN  
**Professor:** Leonardo A. Minora  
**Integrantes:** Denju Gabriel e André  
**Linguagem:** Lua 5.4  
**Biblioteca de concorrência:** Lua Lanes

## Objetivo

Implementar soluções para quatro problemas clássicos de concorrência, demonstrando execução paralela, comunicação entre tarefas e sincronização no acesso a recursos compartilhados.

## Problemas implementados

1. **Jantar dos Filósofos** (`jantar_filosofos/main.lua`): representa filósofos que precisam de dois garfos para comer. Os garfos são controlados por tokens em uma Linda. A aquisição em ordem crescente evita espera circular.
2. **Produtor e Consumidor** (`produtor_consumidor/main.lua`): o produtor envia itens para um buffer limitado, enquanto o consumidor os recebe. A capacidade da fila demonstra o bloqueio do produtor quando o buffer está cheio.
3. **Leitores e Escritores** (`leitores_escritores/main.lua`): leitores podem consultar o documento simultaneamente. Escritores obtêm acesso exclusivo. Um contador de leitores e dois tokens de sincronização controlam o acesso.
4. **Barbeiro Dorminhoco** (`barbeiro_dorminhoco/main.lua`): o barbeiro aguarda clientes em uma fila com capacidade limitada. Clientes que chegam quando a fila está cheia vão embora.

## Organização

```text
.
├── README.md
├── relato.md
├── Dockerfile
├── jantar_filosofos/
│   └── main.lua
├── produtor_consumidor/
│   └── main.lua
├── leitores_escritores/
│   └── main.lua
└── barbeiro_dorminhoco/
    └── main.lua
```

## Tecnologias

- Lua 5.4
- Lua Lanes
- Linda: mecanismo de comunicação e sincronização disponibilizado pelo Lua Lanes
- Docker e LuaRocks para preparar o ambiente

## Como executar com Docker

Na pasta raiz do projeto, construa a imagem:

```bash
docker build -t atividade-2-2-lua .
```

Inicie o container:

```bash
docker run --privileged --rm -it -v "$(pwd)":/app -w /app atividade-2-2-lua
```

Dentro do container, execute um problema por vez:

```bash
lua jantar_filosofos/main.lua
lua produtor_consumidor/main.lua
lua leitores_escritores/main.lua
lua barbeiro_dorminhoco/main.lua
```

> No PowerShell, para montar a pasta atual, use `${PWD}` no lugar de `$(pwd)`:
>
> `docker run --privileged --rm -it -v "${PWD}:/app" -w /app atividade-2-2-lua`

## Como interpretar os resultados

- **Jantar dos Filósofos:** todos os filósofos devem concluir a refeição e liberar os garfos.
- **Produtor e Consumidor:** o consumidor deve receber os seis itens enviados pelo produtor.
- **Leitores e Escritores:** os leitores devem consultar uma versão do documento e os escritores devem atualizar a versão sem acesso simultâneo conflitante.
- **Barbeiro Dorminhoco:** os clientes devem ser atendidos ou deixar a barbearia quando a fila estiver cheia.

A ordem das mensagens pode variar entre execuções, pois as tarefas são concorrentes.

## Observação

Os resultados reais devem ser conferidos executando os programas no ambiente configurado. Não se deve considerar um teste aprovado antes de sua execução.
