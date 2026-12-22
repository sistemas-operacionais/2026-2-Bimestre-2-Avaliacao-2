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
