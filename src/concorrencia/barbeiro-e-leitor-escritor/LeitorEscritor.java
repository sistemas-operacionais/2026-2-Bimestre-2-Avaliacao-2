import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadLocalRandom;

public class LeitorEscritor {

    private final Semaphore mutexLeitores = new Semaphore(1);
    private final Semaphore recurso = new Semaphore(1);
    private int leitoresAtivos = 0;
    private int dadoCompartilhado = 0;

    public void ler(int idLeitor) {
        try {
            mutexLeitores.acquire();
            leitoresAtivos++;
            if (leitoresAtivos == 1) {
                recurso.acquire(); // Primeiro leitor bloqueia escritores
            }
            mutexLeitores.release();

            System.out.println("[Leitor " + idLeitor + "] Lendo valor: " + dadoCompartilhado
                    + " (Leitores ativos: " + leitoresAtivos + ")");
            Thread.sleep(ThreadLocalRandom.current().nextInt(400, 900));

            mutexLeitores.acquire();
            leitoresAtivos--;
            if (leitoresAtivos == 0) {
                recurso.release(); // Ultimo leitor libera o recurso para escritores
            }
            mutexLeitores.release();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void escrever(int idEscritor) {
        try {
            recurso.acquire(); // Acesso exclusivo
            dadoCompartilhado += 10;
            System.out.println(">>> [Escritor " + idEscritor + "] Escreveu novo valor: " + dadoCompartilhado);
            Thread.sleep(ThreadLocalRandom.current().nextInt(700, 1200));
            System.out.println("<<< [Escritor " + idEscritor + "] Liberou o recurso.");
            recurso.release();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        LeitorEscritor sistema = new LeitorEscritor();
        Thread[] threads = new Thread[8];

        for (int i = 0; i < threads.length; i++) {
            final int id = i + 1;
            if (i % 3 == 0) {
                threads[i] = new Thread(() -> sistema.escrever(id));
            } else {
                threads[i] = new Thread(() -> sistema.ler(id));
            }
            threads[i].start();
            Thread.sleep(150);
        }

        for (Thread t : threads) {
            t.join();
        }
        System.out.println("=== Fim da simulacao Leitor-Escritor ===");
    }
}