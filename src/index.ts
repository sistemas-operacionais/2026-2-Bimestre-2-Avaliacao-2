import { runDiningPhilosophers } from "./problems/diningPhilosophers.js";
import { runProducerConsumer } from "./problems/producerConsumer.js";
import { runReadersWriters } from "./problems/readersWriters.js";
import { runSleepingBarber } from "./problems/sleepingBarber.js";

const scenarios: Record<string, () => Promise<void>> = {
  filosofos: runDiningPhilosophers,
  "produtor-consumidor": runProducerConsumer,
  "leitores-escritores": runReadersWriters,
  barbeiro: runSleepingBarber,
};

async function main(): Promise<void> {
  const selected = process.argv[2]?.toLowerCase();
  if (selected) {
    const scenario = scenarios[selected];
    if (!scenario) {
      console.error(`Cenário desconhecido: ${selected}\nOpções: ${Object.keys(scenarios).join(", ")}`);
      process.exitCode = 1;
      return;
    }
    await scenario();
    return;
  }
  console.log("\nATIVIDADE 2.2 — PROBLEMAS CLÁSSICOS DE CONCORRÊNCIA\n");
  for (const [name, scenario] of Object.entries(scenarios)) {
    console.log(`Executando: ${name}`);
    await scenario();
  }
  console.log("Todas as simulações foram concluídas.");
}

main().catch((error: unknown) => {
  console.error("Falha durante a simulação:", error);
  process.exitCode = 1;
});
