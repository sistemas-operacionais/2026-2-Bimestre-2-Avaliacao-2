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
