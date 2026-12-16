import { Mutex, Semaphore, sleep, randomBetween } from "../core/synchronization.js";

export async function runReadersWriters(): Promise<void> {
  let sharedValue = 0;
  let activeReaders = 0;
  const readerCountMutex = new Mutex();
  // Portão de entrada impede que novos leitores ultrapassem escritores já aguardando.
  const turnstile = new Semaphore(1);
  const resource = new Semaphore(1);

  console.log("\n=== LEITORES E ESCRITORES ===");
  const reader = async (id: number): Promise<void> => {
    for (let round = 0; round < 2; round += 1) {
      await turnstile.acquire();
      turnstile.release();
      await readerCountMutex.runExclusive(async () => {
        activeReaders += 1;
        if (activeReaders === 1) await resource.acquire();
      });
      console.log(`Leitor ${id} leu o valor ${sharedValue}. Leitores ativos: ${activeReaders}.`);
      await sleep(randomBetween(60, 140));
      await readerCountMutex.runExclusive(() => {
        activeReaders -= 1;
        if (activeReaders === 0) resource.release();
      });
      await sleep(randomBetween(30, 90));
    }
  };

  const writer = async (id: number): Promise<void> => {
    for (let round = 0; round < 2; round += 1) {
      await turnstile.acquire();
      await resource.acquire();
      sharedValue += 1;
      console.log(`Escritor ${id} atualizou o valor compartilhado para ${sharedValue}.`);
      await sleep(randomBetween(70, 130));
      resource.release();
      turnstile.release();
      await sleep(randomBetween(40, 100));
    }
  };

  await Promise.all([reader(1), reader(2), reader(3), writer(1), writer(2)]);
  console.log(`Valor final consistente: ${sharedValue}.\n`);
}
