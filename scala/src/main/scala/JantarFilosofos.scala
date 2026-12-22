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
