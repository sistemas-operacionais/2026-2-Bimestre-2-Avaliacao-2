import { Semaphore, sleep, randomBetween } from "../core/synchronization.js";

export async function runDiningPhilosophers(): Promise<void> {
  const total = 5;
  const mealsPerPhilosopher = 2;
  const forks = Array.from({ length: total }, () => new Semaphore(1));
  // No máximo N-1 filósofos tentam pegar garfos simultaneamente: evita espera circular.
  const room = new Semaphore(total - 1);

  console.log("\n=== JANTAR DOS FILÓSOFOS ===");
  await Promise.all(Array.from({ length: total }, async (_, id) => {
    const left = id;
    const right = (id + 1) % total;
    for (let meal = 1; meal <= mealsPerPhilosopher; meal += 1) {
      console.log(`Filósofo ${id + 1} está pensando.`);
      await sleep(randomBetween(80, 220));
      await room.acquire();
      await forks[left]!.acquire();
      await forks[right]!.acquire();
      console.log(`Filósofo ${id + 1} começou a comer (${meal}/${mealsPerPhilosopher}).`);
      await sleep(randomBetween(80, 180));
      console.log(`Filósofo ${id + 1} terminou de comer.`);
      forks[right]!.release();
      forks[left]!.release();
      room.release();
    }
  }));
  console.log("Todos os filósofos terminaram sem deadlock.\n");
}
