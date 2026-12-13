# Relatório de Implementação: Problemas Clássicos de Concorrência

## 📌 Introdução

Este relato faz parte do processo avaliativo (Atividade 2.2) da disciplina de **Sistemas Operacionais** no curso superior de **Tecnologia em Análise e Desenvolvimento de Sistemas (TADS)**, ofertado pela **Diretoria Acadêmica de Gestão e Tecnologia da Informação (DIATINF)** do **Campus Natal-Central** do **Instituto Federal de Educação, Ciência e Tecnologia do Rio Grande do Norte (IFRN)**, sob orientação do Prof. [L. A. Minora](https://github.com/leonardo-minora/).

O objetivo principal deste trabalho é implementar, analisar e demonstrar soluções para os **problemas clássicos de concorrência** em diferentes tecnologias (com foco inicial em Python e conteinerização), evidenciando o controle de seções críticas, exclusão mútua e prevenção de *deadlocks* e *starvation*.

> **📹 Vídeos de Execução:** Os registros em vídeo referentes à execução dos códigos podem ser acessados na pasta compartilhada do grupo *(atualizar link se necessário)*.

---

## 👥 Equipe de Desenvolvimento

- Guilherme da Silva Cruz
- Maria Clara Batista Viana Silva
- José Vine Nunes Martins Araújo

---

## 💡 Informações Gerais e Conceitos Aplicados

Na programação concorrente, múltiplas tarefas (*threads* ou processos) disputam o acesso a recursos compartilhados. Sem mecanismos adequados de sincronização, ocorrem condições de corrida (*race conditions*), inconsistência de dados, impasses (*deadlocks*) ou inanição (*starvation*).

Para resolver os quatro problemas clássicos abordados nesta atividade, utilizamos primitivas fundamentais de sincronização:
- **Mutex (`threading.Lock`):** Garante exclusão mútua, permitindo que apenas uma *thread* acesse uma seção crítica por vez.
- **Semáforos (`threading.Semaphore`):** Controlam o acesso a recursos com capacidade limitada e permitem a sinalização entre tarefas (dormir/acordar).
- **Variáveis de Condição / Monitores (`threading.Condition`):** Permitem que *threads* aguardem até que uma condição específica de estado seja satisfeita.

---

## 🐳 Uso e Configuração do Ambiente (Docker)

Para garantir a padronização do ambiente de execução entre os membros da equipe e facilitar a avaliação, os códigos podem ser executados diretamente via interpretador Python 3 ou isolados em contêineres Docker utilizando uma imagem oficial leve (`java:3.11-slim`).

```bash
# Exemplo de execução isolada via Docker sem necessidade de instalação local
docker run --rm -v "$PWD":/app -w /app java:3.11-slim java barbeiro.java
```

---

## 🛠️ Relato de Desenvolvimento e Implementações (Java)

Para implementar os problemas clássicos de sincronização em Java, utilizamos as ferramentas nativas da plataforma para controle de concorrência:

* **Gerenciamento de Threads:** Criação e ciclo de vida de tarefas concorrentes utilizando `Thread` e `Runnable`.
* **Exclusão Mútua e Sincronização:** Controle de acesso às seções críticas por meio de `ReentrantLock`, `Semaphore` e blocos `synchronized`.
* **Estruturas Concorrentes:** Uso de primitivas do pacote `java.util.concurrent` (como `BlockingQueue` e `ReentrantReadWriteLock`) para coordenar produtores, consumidores, leitores e escritores com segurança (*thread-safe*).

### 🍝 1. Jantar dos Filósofos (*Dining Philosophers*)

**Descrição do Problema:** Cinco filósofos sentam-se ao redor de uma mesa circular, alternando entre pensar e comer. Entre cada par de filósofos há um garfo (recurso compartilhado). Para comer, um filósofo precisa pegar os dois garfos adjacentes (esquerdo e direito). O desafio é evitar que todos peguem o garfo da esquerda simultaneamente, causando um *deadlock*.

**Estratégia de Solução:** Quebra de simetria na aquisição dos recursos (filósofos de índice par pegam primeiro o garfo da esquerda e depois o da direita; filósofos de índice ímpar pegam na ordem inversa) ou limitação de filósofos na mesa por semáforo.

#### 💻 Código Implementado (`JantarFilosofos.java`)

```java
# TODO: Adicionar implementação de JantarFilosofos.java
```


**📥 Execução do Código:**

A execução foi simulada em um ambiente totalmente isolado utilizando o **Docker**:

Bash 
```bash
docker build -t 
docker run --rm 
```
Saída do terminal do contêiner:
Terminal
```text

```

---

### 📦 2. Produtor e Consumidor (*Producer-Consumer*)

**Descrição do Problema:** Tarefas produtoras geram itens e os inserem em um *buffer* compartilhado de tamanho finito, enquanto tarefas consumidoras retiram esses itens para processamento. O produtor deve aguardar caso o *buffer* esteja cheio, e o consumidor deve aguardar caso esteja vazio.

**Estratégia de Solução:** Uso de um `Lock` (mutex) para proteger o acesso ao *buffer* aliado a dois semáforos contadores: `vagas_disponiveis` (iniciado com o tamanho máximo do *buffer*) e `itens_disponiveis` (iniciado em `0`).

#### 💻 Código Implementado (`ProdutoConsumidor.java`)

```java
package concorrencia;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ThreadLocalRandom;

public class ProdutorConsumidor {
    private static final int TAMANHO_BUFFER=5;
    private static final int TOTAL_ITENS=10;
    public static void main(String[] args){
        BlockingQueue<String> buffer=new ArrayBlockingQueue<>(TAMANHO_BUFFER);
        Thread produtor=new Thread(() -> {
            try{
                for(int i=0; i<TOTAL_ITENS;i++){
                    String item ="Item-" +i;
                    Thread.sleep(ThreadLocalRandom.current().nextInt(300,800));
                    buffer.put(item);
                    System.out.println("[Produtor] Produziu " + item + " | Buffer: "+ buffer.size() + "/" + TAMANHO_BUFFER);
                }
            }catch (InterruptedException e){
                Thread.currentThread().interrupt();
            }
        });
        Thread consumidor = new Thread(() -> {
            try{
                for(int i=0;i<TOTAL_ITENS;i++){
                    String item =buffer.take(); 
                    System.out.println("[Consumidor] Consumiu " + item + " | Buffer: "+ buffer.size() + "/" + TAMANHO_BUFFER);
                    Thread.sleep(ThreadLocalRandom.current().nextInt(500, 1200));
                }
            }catch (InterruptedException e){
                Thread.currentThread().interrupt();
            }
        });
        produtor.start();
        consumidor.start();
    }   
}
```

**📥 Execução do Código:**

A execução foi simulada em um ambiente totalmente isolado utilizando o **Docker**:

Bash 
```bash
docker build -t 
docker run --rm 
```
Saída do terminal do contêiner:
Terminal
```text

```

---

### 📚 3. Leitor e Escritor (*Readers-Writers*)

**Descrição do Problema:** Uma base de dados ou estrutura em memória é acessada concorrentemente por múltiplos leitores e escritores. Múltiplos leitores podem ler simultaneamente sem causar inconsistência, mas um escritor exige acesso exclusivo (nenhum outro leitor ou escritor pode acessar o recurso durante a escrita).

**Estratégia de Solução:** Utilização de um contador `leitores_ativos` protegido por um mutex (`mutex_leitores`) e um semáforo de escrita (`sem_escrita`). O primeiro leitor a entrar bloqueia o semáforo de escrita, e o último leitor a sair o libera.

#### 💻 Código Implementado (`LeitorEscritor.java`)

```java
# TODO: Adicionar implementação de LeitorEscritor.java
```

**📥 Execução do Código:**

A execução foi simulada em um ambiente totalmente isolado utilizando o **Docker**:

Bash 
```bash
docker build -t 
docker run --rm 
```
Saída do terminal do contêiner:
Terminal
```text

```

---

### 💈 4. Problema do Barbeiro Dorminhoco (*Sleeping Barber*)

**Descrição do Problema:** Uma barbearia possui um barbeiro, uma cadeira de corte e $N$ cadeiras na sala de espera. Se não houver clientes, o barbeiro dorme. Quando um cliente chega:
1. Se o barbeiro estiver dormindo, o cliente o acorda.
2. Se o barbeiro estiver ocupado e houver cadeira livre na espera, o cliente senta e aguarda.
3. Se todas as cadeiras da sala de espera estiverem ocupadas, o cliente vai embora.

#### 💻 Código Implementado (`barbeiro.java`)

```java
# TODO: Adicionar implementação de barbeiro.java
```

#### 📥 Execução e Saída do Terminal

```bash
java barbeiro.java
```

```text

```

---

## ⚠️ Desafios Encontrados e Soluções

1. **Bloqueio Prolongado da Seção Crítica (*Serialização Indevida*):**
   - **Problema:** Inicialmente, manter o `with mutex:` englobando o tempo de execução do corte (`time.sleep`) impedia que novos clientes entrassem na sala de espera para verificar se havia cadeiras vagas enquanto o barbeiro trabalhava.
   - **Solução:** Restringir o uso do `mutex` estritamente à leitura e modificação da variável compartilhada `clientes_esperando`, executando as simulações de tempo (`sleep`) fora do bloco bloqueado.

2. **Encerramento Infinito da Thread do Barbeiro:**
   - **Problema:** Como o barbeiro opera em um laço `while True`, o programa principal ficava travado aguardando a finalização da *thread* mesmo após todos os clientes terem sido atendidos.
   - **Solução:** Configurar a *thread* do barbeiro com `daemon=True` e utilizar `.join()` nas *threads* dos clientes, garantindo que o processo encerre de forma limpa assim que todas as tarefas clientes concluírem.

3. **Risco de Deadlock na Ordem de Aquisição de Recursos:**
   - **Problema:** Em problemas com múltiplos recursos (como o Jantar dos Filósofos e Leitor/Escritor), adquirir semáforos em ordem circular ou aninhar `Lock` dentro de `Semaphore.acquire()` pode travar todas as *threads* indefinidamente.
   - **Solução:** Padronizar a hierarquia de aquisição (sempre adquirir o `mutex` de controle de estado antes de sinalizar semáforos, e nunca bloquear aguardando outro recurso dentro de um `mutex`).

4. **Observação sobre o GIL (*Global Interpreter Lock*) no Python:**
   - **Problema:** Em CPython, o GIL impede a execução simultânea de *bytecodes* Python em múltiplos núcleos de CPU para tarefas *CPU-bound*.
   - **Solução:** Utilização de chamadas bloqueantes de I/O e temporizadores (`time.sleep`) para forçar a preempção e o chaveamento de contexto entre as *threads* pelo escalonador, evidenciando o comportamento concorrente real.

---

## 🏁 Considerações Finais

A implementação dos problemas clássicos de concorrência permitiu aplicar na prática os conceitos teóricos de exclusão mútua, sincronização condicional e gerenciamento de recursos compartilhados em Sistemas Operacionais.

A partir do desenvolvimento em Python, ficou evidente que o maior desafio da programação concorrente não está na criação de *threads*, mas na delimitação precisa das seções críticas e na prevenção de estados inconsistentes como *deadlocks* e *race conditions*. A estruturação modular adotada prepara a base para a próxima etapa da atividade: a replicação dessas mesmas soluções em outras tecnologias e paradigmas (como Java com `ReentrantLock`/`Semaphore` ou Go com *goroutines* e *channels*) para análise comparativa de desempenho e expressividade.