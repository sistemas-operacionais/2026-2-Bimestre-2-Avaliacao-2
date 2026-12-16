# Relatório de Implementação: Problemas Clássicos de Concorrência

## 📌 Introdução

Este relato faz parte do processo avaliativo (Atividade 2.2) da disciplina de **Sistemas Operacionais** no curso superior de **Tecnologia em Análise e Desenvolvimento de Sistemas (TADS)**, ofertado pela **Diretoria Acadêmica de Gestão e Tecnologia da Informação (DIATINF)** do **Campus Natal-Central** do **Instituto Federal de Educação, Ciência e Tecnologia do Rio Grande do Norte (IFRN)**, sob orientação do Prof. [L. A. Minora](https://github.com/leonardo-minora/).

O objetivo principal deste trabalho é implementar, analisar e demonstrar soluções para os **problemas clássicos de concorrência** em diferentes tecnologias (com foco inicial em Java e conteinerização), evidenciando o controle de seções críticas, exclusão mútua e prevenção de *deadlocks* e *starvation*.

> **📹 Vídeos de Execução:** Os registros em vídeo referentes à execução dos códigos podem ser acessados por meio dos links abaixo:
> - Exemplo de código do Barbeiro Dorminhoco: https://youtu.be/0mB0aKt44Mc?si=o4XAAraUj1N3FG_A
> - Exemplo de código do Jantar dos Filósofos: https://youtu.be/ii__ACP9E9c?si=AEi_Q8FqgukMm9hW
> - Exemplo de código do Produtor Consumidor: https://youtu.be/WPYfUMlGND0?si=inwbNQ2eiEvVAWM6
> - Exemplo de código do Leitor Escritor: https://youtu.be/P_BjmMbEOCQ?si=dCPLREyVGmjzIHjW

## 👥 Equipe de Desenvolvimento

- Guilherme da Silva Cruz
- Maria Clara Batista Viana Silva
- José Vine Nunes Martins Araújo

---

## 💡 Informações Gerais e Conceitos Aplicados

Na programação concorrente, múltiplas tarefas (*threads* ou processos) disputam o acesso a recursos compartilhados. Sem mecanismos adequados de sincronização, ocorrem condições de corrida (*race conditions*), inconsistência de dados, impasses (*deadlocks*) ou inanição (*starvation*).

Para resolver os quatro problemas clássicos abordados nesta atividade, utilizamos primitivas fundamentais de sincronização:
- **Mutex (`ReentrantLock`):** Garante exclusão mútua, permitindo que apenas uma *thread* acesse uma seção crítica por vez.
- **Semáforos (`Semaphore`):** Controlam o acesso a recursos com capacidade limitada e permitem a sinalização entre tarefas através dos métodos `acquire()` e `release()`.
- **Variáveis de Condição / Monitores (`Condition`):** Permitem que *threads* aguardem até que uma condição específica de estado seja satisfeita usando `Condition` (ou estruturas que a encapsulam, como `ArrayBlockingQueue`) ou os métodos nativos do monitor de qualquer objeto dentro de um bloco `synchronized`.

---

## 🐳 Uso e Configuração do Ambiente (Docker)

Para garantir a padronização do ambiente de execução entre os membros da equipe e facilitar a avaliação, os códigos são compilados e executados em contêineres Docker isolados utilizando a imagem oficial do JDK 21 (`eclipse-temurin:21-jdk`).

```bash
# Padrão de construção e execução isolada via Docker
docker build -t <nome-da-imagem> .
docker run --rm <nome-da-imagem> <NomeDaClasse>
```

---

## 🛠️ Relato de Desenvolvimento e Implementações (Java)

Para implementar os problemas clássicos de sincronização em Java, utilizamos as ferramentas nativas da plataforma para controle de concorrência:

- **Gerenciamento de Threads:** Criação e ciclo de vida de tarefas concorrentes utilizando `Thread` e `Runnable`.
- **Exclusão Mútua e Sincronização:** Controle de acesso às seções críticas por meio de `ReentrantLock` e `Semaphore`.
- **Estruturas Concorrentes:** Uso de primitivas do pacote `java.util.concurrent` (como `ArrayBlockingQueue`) para coordenar produtores e consumidores com segurança (*thread-safe*).

### 🍝 1. Jantar dos Filósofos (*Dining Philosophers*)

**Descrição do Problema:** Cinco filósofos sentam-se ao redor de uma mesa circular, alternando entre pensar e comer. Entre cada par de filósofos há um garfo (recurso compartilhado). Para comer, um filósofo precisa pegar os dois garfos adjacentes (esquerdo e direito). O desafio é evitar que todos peguem o garfo da esquerda simultaneamente, causando um *deadlock*.

**Estratégia de Solução:** Quebra de simetria na aquisição dos recursos — os filósofos de índice `0` a `3` pegam primeiro o garfo da esquerda e depois o da direita, enquanto o último filósofo (índice `4`, correspondente a `N_FILOSOFOS - 1`) inverte a ordem, pegando primeiro o garfo da direita e depois o da esquerda.

#### 💻 Código Implementado (`JantarFilosofos.java`)

```java
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class JantarFilosofos {

    static final int N_FILOSOFOS = 5;
    static final int REFEICOES_POR_FILOSOFO = 3;

    static final Lock[] garfos = new Lock[N_FILOSOFOS];

    static void filosofo(int idFilosofo) {
        Lock garfoEsquerda = garfos[idFilosofo];
        Lock garfoDireita = garfos[(idFilosofo + 1) % N_FILOSOFOS];

        Lock primeiroGarfo;
        Lock segundoGarfo;
        if (idFilosofo == N_FILOSOFOS - 1) {
            primeiroGarfo = garfoDireita;
            segundoGarfo = garfoEsquerda;
        } else {
            primeiroGarfo = garfoEsquerda;
            segundoGarfo = garfoDireita;
        }

        for (int refeicao = 1; refeicao <= REFEICOES_POR_FILOSOFO; refeicao++) {
            System.out.println("[Filósofo " + idFilosofo + "] Está pensando...");
            dormir((long) (ThreadLocalRandom.current().nextDouble(0.5, 1.5) * 1000));

            System.out.println("[Filósofo " + idFilosofo + "] Está com fome e tentando pegar os garfos...");
            primeiroGarfo.lock();
            try {
                segundoGarfo.lock();
                try {
                    System.out.println("[Filósofo " + idFilosofo + "] COMENDO (refeição " + refeicao + "/" + REFEICOES_POR_FILOSOFO + ")!");
                    dormir((long) (ThreadLocalRandom.current().nextDouble(0.5, 1.2) * 1000));
                } finally {
                    segundoGarfo.unlock();
                }
            } finally {
                primeiroGarfo.unlock();
            }

            System.out.println("[Filósofo " + idFilosofo + "] Soltou os garfos e voltou a pensar.");
        }
    }

    private static void dormir(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        for (int i = 0; i < N_FILOSOFOS; i++) {
            garfos[i] = new ReentrantLock();
        }

        List<Thread> threadsFilosofos = new ArrayList<>();

        for (int i = 0; i < N_FILOSOFOS; i++) {
            final int id = i;
            Thread t = new Thread(() -> filosofo(id));
            threadsFilosofos.add(t);
            t.start();
        }

        for (Thread t : threadsFilosofos) {
            t.join();
        }

        System.out.println("\nTodos os filósofos terminaram suas refeições!");
    }
}
```

**📥 Execução do Código:**

A execução foi simulada em um ambiente totalmente isolado utilizando o **Docker**:

```bash
docker build -t jantar-filosofos .
docker run --rm jantar-filosofos JantarFilosofos
```

Saída do terminal do contêiner:
```text
[Filósofo 2] Está pensando...
[Filósofo 0] Está pensando...
[Filósofo 3] Está pensando...
[Filósofo 1] Está pensando...
[Filósofo 4] Está pensando...
[Filósofo 1] Está com fome e tentando pegar os garfos...
[Filósofo 1] COMENDO (refeição 1/3)!
[Filósofo 2] Está com fome e tentando pegar os garfos...
[Filósofo 3] Está com fome e tentando pegar os garfos...
[Filósofo 3] COMENDO (refeição 1/3)!
[Filósofo 0] Está com fome e tentando pegar os garfos...
[Filósofo 4] Está com fome e tentando pegar os garfos...
[Filósofo 0] COMENDO (refeição 1/3)!
[Filósofo 1] Soltou os garfos e voltou a pensar.
[Filósofo 1] Está pensando...
[Filósofo 3] Soltou os garfos e voltou a pensar.
[Filósofo 3] Está pensando...
[Filósofo 2] COMENDO (refeição 1/3)!
[Filósofo 2] Soltou os garfos e voltou a pensar.
[Filósofo 2] Está pensando...
[Filósofo 1] Está com fome e tentando pegar os garfos...
[Filósofo 3] Está com fome e tentando pegar os garfos...
[Filósofo 3] COMENDO (refeição 2/3)!
[Filósofo 2] Está com fome e tentando pegar os garfos...
[Filósofo 0] Soltou os garfos e voltou a pensar.
[Filósofo 0] Está pensando...
[Filósofo 3] Soltou os garfos e voltou a pensar.
[Filósofo 3] Está pensando...
[Filósofo 4] COMENDO (refeição 1/3)!
[Filósofo 2] COMENDO (refeição 2/3)!
[Filósofo 0] Está com fome e tentando pegar os garfos...
[Filósofo 4] Soltou os garfos e voltou a pensar.
[Filósofo 4] Está pensando...
[Filósofo 3] Está com fome e tentando pegar os garfos...
[Filósofo 2] Soltou os garfos e voltou a pensar.
[Filósofo 2] Está pensando...
[Filósofo 3] COMENDO (refeição 3/3)!
[Filósofo 1] COMENDO (refeição 2/3)!
[Filósofo 4] Está com fome e tentando pegar os garfos...
[Filósofo 1] Soltou os garfos e voltou a pensar.
[Filósofo 1] Está pensando...
[Filósofo 0] COMENDO (refeição 2/3)!
[Filósofo 3] Soltou os garfos e voltou a pensar.
[Filósofo 2] Está com fome e tentando pegar os garfos...
[Filósofo 2] COMENDO (refeição 3/3)!
[Filósofo 0] Soltou os garfos e voltou a pensar.
[Filósofo 0] Está pensando...
[Filósofo 4] COMENDO (refeição 2/3)!
[Filósofo 1] Está com fome e tentando pegar os garfos...
[Filósofo 2] Soltou os garfos e voltou a pensar.
[Filósofo 1] COMENDO (refeição 3/3)!
[Filósofo 4] Soltou os garfos e voltou a pensar.
[Filósofo 4] Está pensando...
[Filósofo 0] Está com fome e tentando pegar os garfos...
[Filósofo 1] Soltou os garfos e voltou a pensar.
[Filósofo 0] COMENDO (refeição 3/3)!
[Filósofo 4] Está com fome e tentando pegar os garfos...
[Filósofo 0] Soltou os garfos e voltou a pensar.
[Filósofo 4] COMENDO (refeição 3/3)!
[Filósofo 4] Soltou os garfos e voltou a pensar.

Todos os filósofos terminaram suas refeições!
```

## ⚠️ Desafios Encontrados e Soluções

1. **Impasse (*Deadlock*) por Espera Circular:**
   - **Problema:** Se todos os cinco filósofos pegarem simultaneamente o garfo à sua esquerda, nenhum conseguirá pegar o garfo à direita e todos ficarão bloqueados indefinidamente.
   - **Solução:** Quebra da simetria na ordem de aquisição dos recursos — os filósofos de `0` a `3` bloqueiam primeiro o garfo da esquerda e depois o da direita, enquanto o filósofo `4` (`N_FILOSOFOS - 1`) inverte a ordem, pegando primeiro o da direita.

2. **Exclusão Mútua e Liberação Garantida dos Garfos:**
   - **Problema:** Garantir que dois filósofos vizinhos não utilizem o mesmo garfo simultaneamente e que os recursos nunca fiquem presos em caso de exceção.
   - **Solução:** Representação de cada garfo como um `ReentrantLock` individual com liberação obrigatória (`unlock()`) dentro de blocos `try / finally`.

---

### 📦 2. Produtor e Consumidor (*Producer-Consumer*)

**Descrição do Problema:** Tarefas produtoras geram itens e os inserem em um *buffer* compartilhado de tamanho finito, enquanto tarefas consumidoras retiram esses itens para processamento. O produtor deve aguardar caso o *buffer* esteja cheio, e o consumidor deve aguardar caso esteja vazio.

**Estratégia de Solução:** Utilização da estrutura `ArrayBlockingQueue` (implementação de `BlockingQueue` com capacidade limitada), que encapsula internamente um `ReentrantLock` aliado a duas variáveis de condição (`notFull` e `notEmpty`), bloqueando automaticamente o produtor via `put()` quando o *buffer* está cheio e o consumidor via `take()` quando está vazio.

#### 💻 Código Implementado (`ProdutorConsumidor.java`)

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

A execução foi simulada em um ambiente totalmente isolado utilizando o **Docker**:

```bash
docker build -t produtor-consumidor .
docker run --rm produtor-consumidor ProdutorConsumidor
```

Saída do terminal do contêiner:
```text
[Produtor] Produziu Item-0 | Buffer: 1/5
[Consumidor] Consumiu Item-0 | Buffer: 0/5
[Produtor] Produziu Item-1 | Buffer: 1/5
[Consumidor] Consumiu Item-1 | Buffer: 0/5
[Produtor] Produziu Item-2 | Buffer: 1/5
[Consumidor] Consumiu Item-2 | Buffer: 0/5
[Produtor] Produziu Item-3 | Buffer: 1/5
[Consumidor] Consumiu Item-3 | Buffer: 0/5
[Produtor] Produziu Item-4 | Buffer: 1/5
[Produtor] Produziu Item-5 | Buffer: 2/5
[Consumidor] Consumiu Item-4 | Buffer: 1/5
[Produtor] Produziu Item-6 | Buffer: 2/5
[Consumidor] Consumiu Item-5 | Buffer: 1/5
[Produtor] Produziu Item-7 | Buffer: 2/5
[Produtor] Produziu Item-8 | Buffer: 3/5
[Consumidor] Consumiu Item-6 | Buffer: 2/5
[Produtor] Produziu Item-9 | Buffer: 3/5
[Consumidor] Consumiu Item-7 | Buffer: 2/5
[Consumidor] Consumiu Item-8 | Buffer: 1/5
[Consumidor] Consumiu Item-9 | Buffer: 0/5
```

## ⚠️ Desafios Encontrados e Soluções

1. **Condição de Corrida (*Race Condition*):**
   - **Problema:** Uma estrutura comum como `LinkedList` não é segura para *threads* (*thread-safe*). Se o Produtor adicionar um item no exato instante em que o Consumidor remove outro, os ponteiros internos da lista podem se corromper, causando perda de dados ou exceções (`NullPointerException` / `NoSuchElementException`).
   - **Solução:** Uso da `ArrayBlockingQueue`, que gerencia internamente a exclusão mútua por meio de um `ReentrantLock`. Enquanto uma *thread* manipula a fila, qualquer outra que tentar acessá-la fica bloqueada até a liberação do cadeado.

2. **Estouro de Capacidade (*Buffer Overflow*):**
   - **Problema:** Se o Produtor for mais rápido que o Consumidor, o *buffer* atinge sua capacidade máxima (`TAMANHO_BUFFER = 5`). O Produtor precisa aguardar até que haja espaço livre, em vez de descartar dados ou estourar o limite.
   - **Solução:** Utilização do método bloqueante `buffer.put(item)`. Internamente, se a fila estiver cheia, a condição `notFull.await()` suspende a *thread* produtora até que o Consumidor retire um elemento e sinalize `notFull.signal()`.

3. **Leitura de Buffer Vazio (*Buffer Underflow*):**
   - **Problema:** Se o Consumidor for mais rápido que o Produtor, o *buffer* esvazia. O Consumidor não pode tentar remover um elemento inexistente; ele deve aguardar até que um novo item seja inserido.
   - **Solução:** Utilização do método bloqueante `buffer.take()`. Internamente, se a fila estiver vazia, a condição `notEmpty.await()` coloca a *thread* consumidora para dormir até que o Produtor insira um novo item e sinalize `notEmpty.signal()`.

---

### 📚 3. Leitor e Escritor (*Readers-Writers*)

**Descrição do Problema:** Uma base de dados ou estrutura em memória é acessada concorrentemente por múltiplos leitores e escritores. Múltiplos leitores podem ler simultaneamente sem causar inconsistência, mas um escritor exige acesso exclusivo (nenhum outro leitor ou escritor pode acessar o recurso durante a escrita).

**Estratégia de Solução:** Utilização de um contador `leitoresAtivos` protegido por um semáforo binário (`mutexLeitores`) e um semáforo de controle exclusivo do recurso (`recurso`). O primeiro leitor a entrar bloqueia o semáforo `recurso`, e o último leitor a sair o libera.

#### 💻 Código Implementado (`LeitorEscritor.java`)

```java
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadLocalRandom;

public class LeitorEscritor {

    private final Semaphore mutexLeitores = new Semaphore(1);
    private final Semaphore recurso = new Semaphore(1);
    private int leitoresAtivos = 0;
    private int dadoCompartilhado = 0;

    public void ler(int idLeitor) {
        try {
            mutexLeitores.acquire();
            leitoresAtivos++;
            if (leitoresAtivos == 1) {
                recurso.acquire();
            }
            mutexLeitores.release();

            System.out.println("[Leitor " + idLeitor + "] Lendo valor: " + dadoCompartilhado
                    + " (Leitores ativos: " + leitoresAtivos + ")");
            Thread.sleep(ThreadLocalRandom.current().nextInt(400, 900));

            mutexLeitores.acquire();
            leitoresAtivos--;
            if (leitoresAtivos == 0) {
                recurso.release();
            }
            mutexLeitores.release();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void escrever(int idEscritor) {
        try {
            recurso.acquire();
            dadoCompartilhado += 10;
            System.out.println(">>> [Escritor " + idEscritor + "] Escreveu novo valor: " + dadoCompartilhado);
            Thread.sleep(ThreadLocalRandom.current().nextInt(700, 1200));
            System.out.println("<<< [Escritor " + idEscritor + "] Liberou o recurso.");
            recurso.release();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        LeitorEscritor sistema = new LeitorEscritor();
        Thread[] threads = new Thread[8];

        for (int i = 0; i < threads.length; i++) {
            final int id = i + 1;
            if (i % 3 == 0) {
                threads[i] = new Thread(() -> sistema.escrever(id));
            } else {
                threads[i] = new Thread(() -> sistema.ler(id));
            }
            threads[i].start();
            Thread.sleep(150);
        }

        for (Thread t : threads) {
            t.join();
        }
        System.out.println("=== Fim da simulacao Leitor-Escritor ===");
    }
}
```

**📥 Execução do Código:**

A execução foi simulada em um ambiente totalmente isolado utilizando o **Docker**:

```bash
docker build -t barbeiro-e-leitor-escritor .
docker run --rm barbeiro-e-leitor-escritor LeitorEscritor
```

Saída do terminal do contêiner:
```text
>>> [Escritor 1] Escreveu novo valor: 10
<<< [Escritor 1] Liberou o recurso.
[Leitor 2] Lendo valor: 10 (Leitores ativos: 1)
[Leitor 6] Lendo valor: 10 (Leitores ativos: 4)
[Leitor 3] Lendo valor: 10 (Leitores ativos: 2)
[Leitor 5] Lendo valor: 10 (Leitores ativos: 3)
[Leitor 8] Lendo valor: 10 (Leitores ativos: 5)
>>> [Escritor 4] Escreveu novo valor: 20
<<< [Escritor 4] Liberou o recurso.
>>> [Escritor 7] Escreveu novo valor: 30
<<< [Escritor 7] Liberou o recurso.
=== Fim da simulacao Leitor-Escritor ===
```

## ⚠️ Desafios Encontrados e Soluções

1. **Condição de Corrida no Contador de Leitores:**
   - **Problema:** Múltiplos leitores incrementando ou decrementando `leitoresAtivos` simultaneamente poderiam corromper a contagem e liberar o recurso antes da hora.
   - **Solução:** Proteção da variável `leitoresAtivos` com o semáforo binário `mutexLeitores` (`Semaphore(1)`), garantindo que apenas o primeiro leitor bloqueie o `recurso` e apenas o último o libere.

2. **Inanição (*Starvation*) de Escritores:**
   - **Problema:** Como a abordagem prioriza leitores (novos leitores podem entrar enquanto já houver leitura ativa), um fluxo contínuo de leitores pode atrasar indefinidamente a entrada de um escritor.
   - **Solução:** Controle do intervalo de chegada das *threads* no `main` para evidenciar tanto o paralelismo entre leitores quanto a exclusão mútua durante a escrita.

---

### 💈 4. Barbeiro Dorminhoco (*Sleeping Barber*)

**Descrição do Problema:** Uma barbearia possui um barbeiro, uma cadeira de corte e $N$ cadeiras na sala de espera. Se não houver clientes, o barbeiro dorme. Quando um cliente chega:
1. Se o barbeiro estiver dormindo, o cliente o acorda.
2. Se o barbeiro estiver ocupado e houver cadeira livre na espera, o cliente senta e aguarda.
3. Se todas as cadeiras da sala de espera estiverem ocupadas, o cliente vai embora.

**Estratégia de Solução:** Coordenação via três semáforos (`clientesProntos`, `barbeiroPronto` e `mutex`) e um contador compartilhado `cadeirasLivres`. O `mutex` protege a consulta e atualização do número de cadeiras disponíveis, enquanto `clientesProntos` e `barbeiroPronto` sincronizam o despertar do barbeiro e o início do atendimento.

#### 💻 Código Implementado (`BarbeiroDorminhoco.java`)

```java
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadLocalRandom;

public class BarbeiroDorminhoco {

    private static final int CADEIRAS_ESPERA = 3;
    private static final int TOTAL_CLIENTES = 10;

    private final Semaphore clientesProntos = new Semaphore(0);
    private final Semaphore barbeiroPronto = new Semaphore(0);
    private final Semaphore mutex = new Semaphore(1);
    private int cadeirasLivres = CADEIRAS_ESPERA;

    public void barbeiroTrabalha() {
        try {
            while (true) {
                System.out.println("[Barbeiro] Sem clientes. Indo dormir...");
                clientesProntos.acquire();

                mutex.acquire();
                cadeirasLivres++;
                mutex.release();

                barbeiroPronto.release();
                System.out.println("[Barbeiro] Cortando o cabelo...");
                Thread.sleep(ThreadLocalRandom.current().nextInt(600, 1200));
                System.out.println("[Barbeiro] Finalizou o corte.");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void clienteChega(int id) {
        try {
            mutex.acquire();
            if (cadeirasLivres > 0) {
                cadeirasLivres--;
                System.out.println("[Cliente " + id + "] Sentou na espera. Livres: " + cadeirasLivres);
                clientesProntos.release();
                mutex.release();

                barbeiroPronto.acquire();
                System.out.println("[Cliente " + id + "] Tendo o cabelo cortado.");
            } else {
                mutex.release();
                System.out.println("[Cliente " + id + "] Barbearia cheia! Foi embora.");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        BarbeiroDorminhoco barbearia = new BarbeiroDorminhoco();

        Thread threadBarbeiro = new Thread(barbearia::barbeiroTrabalha);
        threadBarbeiro.setDaemon(true);
        threadBarbeiro.start();

        Thread[] clientes = new Thread[TOTAL_CLIENTES];
        for (int i = 1; i <= TOTAL_CLIENTES; i++) {
            final int id = i;
            clientes[i - 1] = new Thread(() -> barbearia.clienteChega(id));
            clientes[i - 1].start();
            Thread.sleep(ThreadLocalRandom.current().nextInt(150, 500));
        }

        for (Thread c : clientes) {
            c.join();
        }
        Thread.sleep(1500);
        System.out.println("=== Fim da simulacao do Barbeiro ===");
    }
}
```

#### 📥 Execução e Saída do Terminal

A execução foi simulada em um ambiente totalmente isolado utilizando o **Docker**:

```bash
docker build -t barbeiro-e-leitor-escritor .
docker run --rm barbeiro-e-leitor-escritor BarbeiroDorminhoco
```

```text
[Barbeiro] Sem clientes. Indo dormir...
[Cliente 1] Sentou na espera. Livres: 2
[Barbeiro] Cortando o cabelo...
[Cliente 1] Tendo o cabelo cortado.
[Cliente 2] Sentou na espera. Livres: 2
[Cliente 3] Sentou na espera. Livres: 1
[Cliente 4] Sentou na espera. Livres: 0
[Cliente 5] Barbearia cheia! Foi embora.
[Barbeiro] Finalizou o corte.
[Barbeiro] Sem clientes. Indo dormir...
[Barbeiro] Cortando o cabelo...
[Cliente 2] Tendo o cabelo cortado.
[Cliente 6] Sentou na espera. Livres: 0
[Cliente 7] Barbearia cheia! Foi embora.
[Cliente 8] Barbearia cheia! Foi embora.
[Barbeiro] Finalizou o corte.
[Barbeiro] Sem clientes. Indo dormir...
[Barbeiro] Cortando o cabelo...
[Cliente 3] Tendo o cabelo cortado.
[Cliente 9] Sentou na espera. Livres: 0
[Cliente 10] Barbearia cheia! Foi embora.
[Barbeiro] Finalizou o corte.
[Barbeiro] Sem clientes. Indo dormir...
[Barbeiro] Cortando o cabelo...
[Cliente 4] Tendo o cabelo cortado.
[Barbeiro] Finalizou o corte.
[Barbeiro] Sem clientes. Indo dormir...
[Barbeiro] Cortando o cabelo...
[Cliente 6] Tendo o cabelo cortado.
[Barbeiro] Finalizou o corte.
[Barbeiro] Sem clientes. Indo dormir...
[Barbeiro] Cortando o cabelo...
[Cliente 9] Tendo o cabelo cortado.
[Barbeiro] Finalizou o corte.
[Barbeiro] Sem clientes. Indo dormir...
=== Fim da simulacao do Barbeiro ===
```

## ⚠️ Desafios Encontrados e Soluções

1. **Bloqueio Prolongado da Seção Crítica (*Serialização Indevida*):**
   - **Problema:** Inicialmente, manter o `mutex.acquire()` englobando o tempo de execução do corte (`Thread.sleep`) impedia que novos clientes entrassem na sala de espera para verificar se havia cadeiras vagas enquanto o barbeiro trabalhava.
   - **Solução:** Restringir o uso do `mutex` (`acquire()` / `release()`) estritamente à leitura e modificação da variável compartilhada `cadeirasLivres`, executando as simulações de tempo (`Thread.sleep`) fora da seção crítica.

2. **Encerramento Infinito da Thread do Barbeiro:**
   - **Problema:** Como o barbeiro opera em um laço contínuo `while (true)`, a JVM aguardaria indefinidamente a finalização dessa *thread* mesmo após todos os clientes terem sido atendidos.
   - **Solução:** Configurar a *thread* do barbeiro com `threadBarbeiro.setDaemon(true)` e utilizar `.join()` nas *threads* dos clientes, garantindo que o processo encerre de forma limpa assim que todas as tarefas clientes concluírem.

3. **Risco de Deadlock na Ordem de Aquisição de Semáforos:**
   - **Problema:** Se um cliente adquirisse `barbeiroPronto.acquire()` antes de liberar o `mutex` (`mutex.release()`), o barbeiro ficaria bloqueado tentando adquirir o mesmo `mutex` para liberar a cadeira, causando um impasse mútuo.
   - **Solução:** Garantir que o `mutex` seja sempre liberado imediatamente após atualizar `cadeirasLivres` e sinalizar `clientesProntos.release()`, antes de qualquer bloqueio em `barbeiroPronto.acquire()`.

---

## 🏁 Considerações Finais

A implementação dos problemas clássicos de concorrência permitiu aplicar na prática os conceitos teóricos de exclusão mútua, sincronização condicional e gerenciamento de recursos compartilhados em Sistemas Operacionais.

A partir do desenvolvimento em Java, ficou evidente que o maior desafio da programação concorrente não está na criação de *threads*, mas na delimitação precisa das seções críticas e na prevenção de estados inconsistentes como *deadlocks* e *race conditions*. A estruturação modular adotada prepara a base para a próxima etapa da atividade: a replicação dessas mesmas soluções em outras tecnologias e paradigmas (como Python com `threading` ou Go com *goroutines* e *channels*) para análise comparativa de desempenho e expressividade.