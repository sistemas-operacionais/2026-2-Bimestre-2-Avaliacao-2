import { Semaphore, Mutex, sleep, randomBetween } from "../core/synchronization.js";

export async function runSleepingBarber(): Promise<void> {
  const waitingChairs = 3;
  const totalClients = 9;
  const waitingRoom: number[] = [];
  const mutex = new Mutex();
  const customers = new Semaphore(0);
  const barberReady = new Semaphore(0);
  const completed = new Semaphore(0);
  let shopOpen = true;

  console.log("\n=== BARBEIRO DORMINHOCO ===");
  const barber = async (): Promise<void> => {
    while (shopOpen || waitingRoom.length > 0) {
      await customers.acquire();
      const client = await mutex.runExclusive(() => waitingRoom.shift());
      if (client === undefined) continue;
      console.log(`Barbeiro chamou o cliente ${client}. Cadeiras ocupadas: ${waitingRoom.length}/${waitingChairs}.`);
      barberReady.release();
      console.log(`Barbeiro está atendendo o cliente ${client}.`);
      await sleep(randomBetween(100, 190));
      console.log(`Barbeiro terminou o cliente ${client}.`);
      completed.release();
    }
  };

  const clients = Array.from({ length: totalClients }, (_, index) => (async () => {
    const id = index + 1;
    await sleep(randomBetween(0, 180));
    const accepted = await mutex.runExclusive(() => {
      if (waitingRoom.length >= waitingChairs) return false;
      waitingRoom.push(id);
      console.log(`Cliente ${id} sentou. Esperando: ${waitingRoom.length}/${waitingChairs}.`);
      return true;
    });
    if (!accepted) {
      console.log(`Cliente ${id} encontrou a sala cheia e foi embora.`);
      return;
    }
    customers.release();
    await barberReady.acquire();
    await completed.acquire();
    console.log(`Cliente ${id} saiu após o atendimento.`);
  })());

  const barberTask = barber();
  await Promise.all(clients);
  shopOpen = false;
  // Acorda o barbeiro caso esteja aguardando para que ele verifique o encerramento.
  customers.release();
  await barberTask;
  console.log("Barbearia fechada: todos os clientes aceitos foram atendidos.\n");
}
