import { Mutex, Semaphore, sleep, randomBetween } from "../core/synchronization.js";

export async function runProducerConsumer(): Promise<void> {
  const capacity = 4;
  const totalItems = 10;
  const buffer: number[] = [];
  const mutex = new Mutex();
  const empty = new Semaphore(capacity);
  const full = new Semaphore(0);
  let nextItem = 1;
  let consumed = 0;
  const stop = -1;

  console.log("\n=== PRODUTOR E CONSUMIDOR ===");
  const producer = async (): Promise<void> => {
    for (let i = 0; i < totalItems; i += 1) {
      await empty.acquire();
      const item = nextItem++;
      await mutex.runExclusive(() => {
        buffer.push(item);
        console.log(`Produtor colocou ${item}. Buffer: [${buffer.join(", ")}]`);
      });
      full.release();
      await sleep(randomBetween(35, 100));
    }
    // Marcadores de encerramento permitem que todos os consumidores terminem sem bloqueio.
    for (let i = 0; i < 2; i += 1) {
      await empty.acquire();
      await mutex.runExclusive(() => buffer.push(stop));
      full.release();
    }
  };

  const consumer = async (id: number): Promise<void> => {
    while (true) {
      await full.acquire();
      const item = await mutex.runExclusive(() => {
        const value = buffer.shift();
        if (value === undefined) throw new Error("Invariante violada: buffer vazio após adquirir item.");
        if (value !== stop) {
          consumed += 1;
          console.log(`Consumidor ${id} retirou ${value}. Buffer: [${buffer.join(", ")}]`);
        }
        return value;
      });
      empty.release();
      if (item === stop) break;
      await sleep(randomBetween(50, 130));
    }
  };

  // Dois consumidores recebem um marcador de encerramento cada.
  await Promise.all([producer(), consumer(1), consumer(2)]);
  console.log(`Consumo finalizado: ${consumed} itens processados; buffer com ${buffer.length} item(ns).\n`);
}
