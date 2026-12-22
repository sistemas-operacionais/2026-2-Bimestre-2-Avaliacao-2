# Relato — Atividade 2.2: Problemas clássicos de concorrência

**Integrantes:** Caio Arthur Cardozo Da Silva e Loíde Barros Fragoso  
**Linguagem:** Scala 3  
**Versões utilizadas:** Scala 3.3.6 e sbt 1.10.7

## Introdução

Este relato apresenta a implementação dos quatro problemas clássicos de concorrência propostos na atividade: Jantar dos Filósofos, Produtor-Consumidor, Leitores e Escritores e Barbeiro Dorminhoco.

Os programas foram desenvolvidos em Scala 3, utilizando recursos de concorrência disponíveis na biblioteca padrão da JVM, como threads, locks, semáforos, filas bloqueantes e mecanismos de sincronização. O objetivo é demonstrar como coordenar tarefas que executam concorrentemente e compartilham recursos, evitando condições de corrida e situações de bloqueio.

Cada seção apresenta o funcionamento da solução, os principais mecanismos utilizados e o código-fonte correspondente.

## 1. Jantar dos Filósofos

### Funcionamento

O problema representa cinco filósofos sentados ao redor de uma mesa. Cada filósofo alterna entre pensar e comer. Para comer, precisa adquirir os dois garfos que estão ao seu lado. Como os garfos são compartilhados, é necessário controlar o acesso para impedir que duas threads utilizem o mesmo garfo ao mesmo tempo.

Nesta implementação, cada garfo é representado por um objeto `ReentrantLock`. Quatro filósofos tentam adquirir primeiro o garfo esquerdo e depois o direito. O último filósofo faz o caminho inverso. Essa diferença na ordem de aquisição quebra a espera circular que poderia causar deadlock. Os locks são liberados em blocos `finally`, garantindo a liberação mesmo se ocorrer uma exceção durante a refeição.

Cada filósofo realiza três refeições.

### Código-fonte — `JantarFilosofos.scala`

```scala
package concorrencia

import java.util.concurrent.locks.ReentrantLock

object JantarFilosofos:
  private val quantidade = 5
  private val refeicoes = 3
  private val garfos = Array.fill(quantidade)(new ReentrantLock())

  private def pensar(id: Int): Unit =
    println(s"Filósofo $id está pensando.")
    Thread.sleep(150)

  private def comer(id: Int): Unit =
    println(s"Filósofo $id está comendo.")
    Thread.sleep(200)

  private def executar(id: Int): Unit =
    val garfoEsquerdo = id
    val garfoDireito = (id + 1) % quantidade

    // O último filósofo inverte a ordem de aquisição para quebrar
    // a espera circular que poderia provocar deadlock.
    val (primeiro, segundo) =
      if id == quantidade - 1 then (garfoDireito, garfoEsquerdo)
      else (garfoEsquerdo, garfoDireito)

    for _ <- 1 to refeicoes do
      pensar(id)
      garfos(primeiro).lock()
      try
        garfos(segundo).lock()
        try
          comer(id)
        finally
          garfos(segundo).unlock()
      finally
        garfos(primeiro).unlock()

    println(s"Filósofo $id terminou suas refeições.")

  def main(args: Array[String]): Unit =
    println("=== Problema do Jantar dos Filósofos ===")
    val threads = (0 until quantidade).map { id =>
      new Thread(() => executar(id), s"Filosofo-$id")
    }
    threads.foreach(_.start())
    threads.foreach(_.join())
    println("Todos os filósofos terminaram.")
```

### Como executar

Na pasta `scala`, execute:

```bash
sbt "runMain concorrencia.JantarFilosofos"
```

O programa inicia cinco threads. As mensagens indicam quando cada filósofo está pensando, comendo e quando conclui suas refeições. A ordem das mensagens pode variar entre execuções devido ao escalonamento das threads.

## 2. Produtor-Consumidor

### Funcionamento

O problema do Produtor-Consumidor envolve duas tarefas que compartilham um buffer: o produtor insere itens e o consumidor retira esses itens. É necessário impedir que o produtor insira elementos quando o buffer estiver cheio ou que o consumidor tente retirar elementos quando estiver vazio.

A implementação utiliza uma `ArrayBlockingQueue` com capacidade para cinco elementos. O método `put` aguarda quando a fila está cheia, enquanto `take` aguarda quando está vazia. O produtor gera dez itens e, ao terminar, envia um valor especial que funciona como sinal de encerramento para o consumidor.

### Código-fonte — `ProdutorConsumidor.scala`

```scala
package concorrencia

import java.util.concurrent.ArrayBlockingQueue

object ProdutorConsumidor:
  private val capacidade = 5
  private val quantidadeItens = 10
  private val encerramento = -1
  private val fila = new ArrayBlockingQueue[Int](capacidade)

  def main(args: Array[String]): Unit =
    println("=== Problema do Produtor-Consumidor ===")

    val produtor = new Thread(() => {
      for item <- 1 to quantidadeItens do
        Thread.sleep(100)
        fila.put(item) // Aguarda se o buffer estiver cheio.
        println(s"Produtor colocou o item $item na fila.")

      fila.put(encerramento)
      println("Produtor encerrou a produção.")
    }, "Produtor")

    val consumidor = new Thread(() => {
      var continuar = true
      while continuar do
        val item = fila.take() // Aguarda se o buffer estiver vazio.
        if item == encerramento then
          continuar = false
          println("Consumidor recebeu o sinal de encerramento.")
        else
          println(s"Consumidor retirou o item $item da fila.")
          Thread.sleep(180)

      println("Consumidor encerrou o consumo.")
    }, "Consumidor")

    produtor.start()
    consumidor.start()
    produtor.join()
    consumidor.join()
    println("Produtor e consumidor finalizaram.")
```

### Como executar

Na pasta `scala`, execute:

```bash
sbt "runMain concorrencia.ProdutorConsumidor"
```

Durante a execução, o terminal mostra os itens sendo inseridos pelo produtor e retirados pelo consumidor. Como as duas threads trabalham em ritmos diferentes, a fila pode ficar cheia ou vazia em determinados momentos, fazendo com que os métodos bloqueantes aguardem automaticamente.

## 3. Leitores e Escritores

### Funcionamento

O problema dos Leitores e Escritores representa o acesso concorrente a um dado compartilhado. Vários leitores podem consultar o dado ao mesmo tempo, mas um escritor precisa ter acesso exclusivo para modificá-lo.

A solução utiliza dois semáforos. O semáforo `mutex` protege o contador de leitores ativos, enquanto `recurso` controla o acesso ao dado compartilhado. Quando o primeiro leitor entra, ele adquire o recurso. Os leitores seguintes podem ler simultaneamente. Quando o último leitor termina, libera o recurso. Os escritores precisam adquirir esse mesmo recurso antes de modificar o valor.

Esta estratégia permite leituras simultâneas e escrita exclusiva, mas não garante justiça entre leitores e escritores. Em determinadas condições, escritores podem sofrer starvation.

### Código-fonte — `LeitorEscritor.scala`

```scala
package concorrencia

import java.util.concurrent.Semaphore

object LeitorEscritor:
  // mutex protege o contador; recurso garante exclusividade sobre o dado.
  private val mutex = new Semaphore(1)
  private val recurso = new Semaphore(1)
  private var leitoresAtivos = 0
  private var dadoCompartilhado = 0

  private def ler(id: Int): Unit =
    mutex.acquire()
    try
      leitoresAtivos += 1
      if leitoresAtivos == 1 then recurso.acquire()
    finally
      mutex.release()

    try
      println(s"Leitor $id está lendo o valor $dadoCompartilhado.")
      Thread.sleep(180)
    finally
      mutex.acquire()
      try
        leitoresAtivos -= 1
        if leitoresAtivos == 0 then recurso.release()
      finally
        mutex.release()

  private def escrever(id: Int): Unit =
    recurso.acquire()
    try
      dadoCompartilhado += 1
      println(s"Escritor $id atualizou o valor para $dadoCompartilhado.")
      Thread.sleep(250)
    finally
      recurso.release()

  def main(args: Array[String]): Unit =
    println("=== Problema dos Leitores e Escritores ===")
    val leitores = (1 to 4).map { id =>
      new Thread(() => ler(id), s"Leitor-$id")
    }
    val escritores = (1 to 2).map { id =>
      new Thread(() => escrever(id), s"Escritor-$id")
    }

    // Intervalos curtos ajudam a visualizar diferentes intercalamentos.
    leitores(0).start()
    leitores(1).start()
    Thread.sleep(80)
    escritores(0).start()
    Thread.sleep(80)
    leitores(2).start()
    escritores(1).start()
    leitores(3).start()

    (leitores ++ escritores).foreach(_.join())
    println("Todas as operações de leitura e escrita terminaram.")
```

### Como executar

Na pasta `scala`, execute:

```bash
sbt "runMain concorrencia.LeitorEscritor"
```

O programa inicia quatro leitores e dois escritores. As mensagens permitem observar leitores acessando o mesmo valor e escritores atualizando o dado de forma exclusiva. A ordem das operações pode variar conforme o escalonamento das threads.

## 4. Barbeiro Dorminhoco

### Funcionamento

O problema representa uma barbearia com um barbeiro e uma quantidade limitada de cadeiras na sala de espera. Quando não há clientes, o barbeiro fica bloqueado aguardando novos atendimentos. Quando um cliente chega, ele ocupa uma cadeira disponível. Se todas estiverem ocupadas, o cliente vai embora.

A implementação utiliza uma fila bloqueante com capacidade para três clientes, um semáforo `mutex` para proteger o acesso à fila e outro semáforo, `clientesProntos`, para avisar ao barbeiro quando há trabalho. Cada cliente possui seu próprio `CountDownLatch`, permitindo que ele aguarde a confirmação do seu atendimento específico. Depois que todos os clientes terminam, um cliente especial sinaliza o encerramento do expediente.

### Código-fonte — `BarbeiroDorminhoco.scala`

```scala
package concorrencia

import java.util.concurrent.{ArrayBlockingQueue, CountDownLatch, Semaphore}

object BarbeiroDorminhoco:
  private val quantidadeCadeiras = 3
  private val quantidadeClientes = 10
  private val sinalParada = -1

  private case class Cliente(id: Int, atendimentoConcluido: CountDownLatch)

  private val salaEspera = new ArrayBlockingQueue[Cliente](quantidadeCadeiras)
  private val mutex = new Semaphore(1)
  private val clientesProntos = new Semaphore(0)

  def main(args: Array[String]): Unit =
    println("=== Problema do Barbeiro Dorminhoco ===")

    val barbeiro = new Thread(() => {
      var trabalhando = true
      while trabalhando do
        // Sem clientes, acquire bloqueia a thread: o barbeiro "dorme".
        clientesProntos.acquire()
        mutex.acquire()
        val cliente = salaEspera.poll()
        mutex.release()

        if cliente == null then
          println("Barbeiro acordou, mas não encontrou cliente.")
        else if cliente.id == sinalParada then
          trabalhando = false
        else
          println(s"Barbeiro começou a atender o cliente ${cliente.id}.")
          Thread.sleep(250)
          println(s"Barbeiro terminou o atendimento do cliente ${cliente.id}.")
          cliente.atendimentoConcluido.countDown()

      println("Barbeiro encerrou o expediente.")
    }, "Barbeiro")

    def chegada(id: Int): Unit =
      val cliente = Cliente(id, new CountDownLatch(1))
      mutex.acquire()
      val conseguiuLugar = salaEspera.offer(cliente)
      mutex.release()

      if conseguiuLugar then
        println(s"Cliente $id sentou na sala de espera.")
        clientesProntos.release()
        cliente.atendimentoConcluido.await()
        println(s"Cliente $id foi atendido e saiu.")
      else
        println(s"Cliente $id foi embora: não havia cadeira disponível.")

    barbeiro.start()

    val clientes = (1 to quantidadeClientes).map { id =>
      new Thread(() => {
        Thread.sleep(id * 35L)
        chegada(id)
      }, s"Cliente-$id")
    }

    clientes.foreach(_.start())
    clientes.foreach(_.join())

    // Todos terminaram; envia um sinal especial para encerrar o barbeiro.
    val parada = Cliente(sinalParada, new CountDownLatch(0))
    mutex.acquire()
    salaEspera.put(parada)
    mutex.release()
    clientesProntos.release()

    barbeiro.join()
    println("Simulação do barbeiro dorminhoco finalizada.")
```

### Como executar

Na pasta `scala`, execute:

```bash
sbt "runMain concorrencia.BarbeiroDorminhoco"
```

O terminal mostra a chegada dos clientes, os que conseguem aguardar, os atendimentos realizados e os clientes que vão embora quando não há cadeiras disponíveis. Ao final, o barbeiro encerra o expediente.

## Vídeos de demonstração

As gravações de execução dos programas estão disponíveis no YouTube:

1. [Assistir à demonstração 1](https://youtu.be/9B6iyij0q30?is=j91Vde7UIW5AFcn3)
2. [Assistir à demonstração 2](https://youtu.be/g5a_MXNy5X4?is=7EW6Qv8RSViXKSO8)
3. [Assistir à demonstração 3](https://youtu.be/ATrfTXgRNqA?is=aHnsolKOze1rlop9)
4. [Assistir à demonstração 4](https://youtu.be/pWEFOVZ42LA?is=gnmzVXS29DYVQbGk)

## Considerações finais

A implementação dos quatro problemas permitiu praticar diferentes mecanismos de sincronização e coordenação entre threads em Scala 3. O Jantar dos Filósofos utiliza locks para controlar recursos compartilhados; o Produtor-Consumidor utiliza uma fila bloqueante para coordenar a troca de itens; Leitores e Escritores utilizam semáforos para permitir leituras simultâneas e escrita exclusiva; e o Barbeiro Dorminhoco combina fila, semáforos e sinalização individual de atendimento.

Os exemplos demonstram que a concorrência exige atenção ao compartilhamento de recursos, à ordem de aquisição de bloqueios e à comunicação entre tarefas. Também foi possível observar que a saída pode mudar de uma execução para outra, pois o escalonamento das threads não segue necessariamente uma ordem fixa.

## Estrutura dos arquivos

Os códigos-fonte apresentados neste relato também estão organizados individualmente na pasta `src/main/scala`. Para executar os programas, é necessário estar na pasta `scala` e utilizar os comandos indicados em cada seção.
