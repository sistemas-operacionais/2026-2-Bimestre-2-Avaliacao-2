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
