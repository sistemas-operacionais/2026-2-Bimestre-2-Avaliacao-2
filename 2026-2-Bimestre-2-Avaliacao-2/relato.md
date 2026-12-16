# RELATO — ATIVIDADE 2.2
## Problemas Clássicos de Concorrência

**Disciplina:** Sistemas Operacionais  
**Curso:** Tecnologia em Análise e Desenvolvimento de Sistemas (TADS) — IFRN  
**Professor:** Leonardo A. Minora  
**Integrantes:** Denju Gabriel e André  
**Linguagem utilizada:** Lua 5.4

## 1. Objetivo

A atividade teve como objetivo estudar e implementar soluções para problemas clássicos de concorrência, compreendendo como diferentes tarefas podem executar simultaneamente e como a sincronização evita conflitos no acesso a recursos compartilhados.

## 2. Tecnologias utilizadas

Foi utilizada a linguagem Lua 5.4 em conjunto com a biblioteca Lua Lanes, que permite executar tarefas em paralelo por meio de estados Lua independentes. Para comunicação e sincronização entre essas tarefas, foi utilizado o mecanismo Linda, disponibilizado pela biblioteca.

O ambiente de execução foi preparado com Docker e LuaRocks.

## 3. Implementações

### 3.1 Jantar dos Filósofos

O problema representa cinco filósofos que precisam utilizar dois garfos para comer. Cada garfo foi representado por um recurso controlado por um canal Linda. Para evitar deadlock, os filósofos solicitam os garfos sempre em ordem crescente de identificação. Depois de comer, os recursos são devolvidos para que outros filósofos possam utilizá-los.

### 3.2 Produtor e Consumidor

O produtor envia seis itens para um buffer compartilhado, enquanto o consumidor recebe os itens. O buffer possui capacidade limitada a dois elementos. Quando está cheio, o envio aguarda espaço; quando está vazio, o consumidor aguarda a chegada de um item. Uma mensagem especial indica o encerramento da produção.

### 3.3 Leitores e Escritores

O problema controla o acesso a um documento compartilhado. Mais de um leitor pode consultar o documento ao mesmo tempo, mas um escritor precisa obter acesso exclusivo para atualizar sua versão. Um contador registra a quantidade de leitores ativos, enquanto tokens de sincronização controlam o acesso ao recurso.

### 3.4 Barbeiro Dorminhoco

O problema representa uma barbearia com um barbeiro e três cadeiras de espera. O barbeiro aguarda quando não há clientes. Os clientes tentam entrar na fila; quando não existe vaga disponível, deixam a barbearia. O atendimento é simulado com um pequeno intervalo para representar o tempo de corte.

## 4. Testes realizados

Preencher esta seção depois de executar os quatro programas.

| Programa | Resultado observado |
|---|---|
| Jantar dos Filósofos | A preencher após execução |
| Produtor e Consumidor | A preencher após execução |
| Leitores e Escritores | A preencher após execução |
| Barbeiro Dorminhoco | A preencher após execução |

## 5. Dificuldades encontradas

Registrar as dificuldades que realmente ocorreram durante a instalação da biblioteca, a configuração do ambiente, a execução dos programas e a compreensão dos mecanismos de sincronização.

## 6. Conclusão

A atividade permite observar a importância da concorrência e da sincronização em Sistemas Operacionais. Os quatro problemas demonstram situações diferentes de disputa por recursos, comunicação entre tarefas, controle de acesso e coordenação da execução. A implementação em Lua com Lua Lanes possibilita estudar esses conceitos em programas executáveis.

## 7. Referências

- LUA LANES. **Lua Lanes — multithreading in Lua**. Disponível em: https://lualanes.github.io/lanes/. Acesso em: 13 dez. 2026.
- Repositório da atividade: https://github.com/sistemas-operacionais/2026-2-Bimestre-2-Avaliacao-2
