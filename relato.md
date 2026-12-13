# Relatório de Implementação: Problemas Clássicos de Concorrência

## 📌 Introdução

Este relato faz parte do processo avaliativo (Atividade 2.2) da disciplina de **Sistemas Operacionais** no curso superior de **Tecnologia em Análise e Desenvolvimento de Sistemas (TADS)**, ofertado pela **Diretoria Acadêmica de Gestão e Tecnologia da Informação (DIATINF)** do **Campus Natal-Central** do **Instituto Federal de Educação, Ciência e Tecnologia do Rio Grande do Norte (IFRN)**, sob orientação do Prof. [L. A. Minora](https://github.com/leonardo-minora/).

O objetivo principal deste trabalho é implementar, analisar e demonstrar soluções para os **problemas clássicos de concorrência** em diferentes tecnologias (com foco inicial em Java e conteinerização), evidenciando o controle de seções críticas, exclusão mútua e prevenção de *deadlocks* e *starvation*.

> **📹 Vídeos de Execução:** Os registros em vídeo referentes à execução dos códigos podem ser acessados por meio dos links abaixo:

Exemplo de código do Barbeiro Dorminhoco: https://youtu.be/0mB0aKt44Mc?si=o4XAAraUj1N3FG_A

Exemplo de código do Jantar dos Filósofos: https://youtu.be/ii__ACP9E9c?si=AEi_Q8FqgukMm9hW

Exemplo de código do Produtor Consumidor: https://youtu.be/WPYfUMlGND0?si=inwbNQ2eiEvVAWM6

Exemplo de código do Leitor Escritor: https://youtu.be/P_BjmMbEOCQ?si=dCPLREyVGmjzIHjW


## 👥 Equipe de Desenvolvimento

- Guilherme da Silva Cruz
- Maria Clara Batista Viana Silva
- José Vine Nunes Martins Araújo

---

## 💡 Informações Gerais e Conceitos Aplicados

Na programação concorrente, múltiplas tarefas (*threads* ou processos) disputam o acesso a recursos compartilhados. Sem mecanismos adequados de sincronização, ocorrem condições de corrida (*race conditions*), inconsistência de dados, impasses (*deadlocks*) ou inanição (*starvation*).

Para resolver os quatro problemas clássicos abordados nesta atividade, utilizamos primitivas fundamentais de sincronização:
- **Mutex (`ReetrantLock`):** Garante exclusão mútua, permitindo que apenas uma *thread* acesse uma seção crítica por vez.
- **Semáforos (`Semaphore`):** Controlam o acesso a recursos com capacidade limitada e permitem a sinalização entre tarefas através dos métodos acquire() e release().
- **Variáveis de Condição / Monitores (`Condition`):** Permitem que *threads* aguardem até que uma condição específica de estado seja satisfeita usando Condition ou os métodos nativos do monitor de qualquer objeto dentro de um bloco *synchronized*.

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

A execução foi simulada em um ambiente totalmente isolado utilizando o **Docker**:

Bash 
```bash
docker build -t barbeiro-e-leitor-escritor
docker run --rm barbeiro-e-leitor-escritor LeitorEscritor
```
Saída do terminal do contêiner:
Terminal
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

---

### 💈 4. Problema do Barbeiro Dorminhoco (*Sleeping Barber*)

**Descrição do Problema:** Uma barbearia possui um barbeiro, uma cadeira de corte e $N$ cadeiras na sala de espera. Se não houver clientes, o barbeiro dorme. Quando um cliente chega:
1. Se o barbeiro estiver dormindo, o cliente o acorda.
2. Se o barbeiro estiver ocupado e houver cadeira livre na espera, o cliente senta e aguarda.
3. Se todas as cadeiras da sala de espera estiverem ocupadas, o cliente vai embora.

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

```bash
docker build -t barbeiro-e-leitor-escritor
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