import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadLocalRandom;

public class BarbeiroDorminhoco {

    private static final int CADEIRAS_ESPERA = 3;
    private static final int TOTAL_CLIENTES = 10;

    private final Semaphore clientesProntos = new Semaphore(0);
    private final Semaphore barbeiroPronto = new Semaphore(0);
    private final Semaphore mutex = new Semaphore(1);
    private int cadeirasLivres = CADEIRAS_ESPERA;

    public void barbeiroTrabalha() {
        try {
            while (true) {
                System.out.println("[Barbeiro] Sem clientes. Indo dormir...");
                clientesProntos.acquire();

                mutex.acquire();
                cadeirasLivres++;
                mutex.release();

                barbeiroPronto.release();
                System.out.println("[Barbeiro] Cortando o cabelo...");
                Thread.sleep(ThreadLocalRandom.current().nextInt(600, 1200));
                System.out.println("[Barbeiro] Finalizou o corte.");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void clienteChega(int id) {
        try {
            mutex.acquire();
            if (cadeirasLivres > 0) {
                cadeirasLivres--;
                System.out.println("[Cliente " + id + "] Sentou na espera. Livres: " + cadeirasLivres);
                clientesProntos.release();
                mutex.release();

                barbeiroPronto.acquire();
                System.out.println("[Cliente " + id + "] Tendo o cabelo cortado.");
            } else {
                mutex.release();
                System.out.println("[Cliente " + id + "] Barbearia cheia! Foi embora.");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        BarbeiroDorminhoco barbearia = new BarbeiroDorminhoco();

        Thread threadBarbeiro = new Thread(barbearia::barbeiroTrabalha);
        threadBarbeiro.setDaemon(true);
        threadBarbeiro.start();

        Thread[] clientes = new Thread[TOTAL_CLIENTES];
        for (int i = 1; i <= TOTAL_CLIENTES; i++) {
            final int id = i;
            clientes[i - 1] = new Thread(() -> barbearia.clienteChega(id));
            clientes[i - 1].start();
            Thread.sleep(ThreadLocalRandom.current().nextInt(150, 500));
        }

        for (Thread c : clientes) {
            c.join();
        }
        Thread.sleep(1500);
        System.out.println("=== Fim da simulacao do Barbeiro ===");
    }
}