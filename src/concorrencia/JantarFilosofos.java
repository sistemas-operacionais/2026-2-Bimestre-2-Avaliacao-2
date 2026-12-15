package concorrencia;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class JantarFilosofos {

    static final int N_FILOSOFOS = 5;
    static final int REFEICOES_POR_FILOSOFO = 3;

    static final Lock[] garfos = new Lock[N_FILOSOFOS];

    static void filosofo(int idFilosofo) {
        Lock garfoEsquerda = garfos[idFilosofo];
        Lock garfoDireita = garfos[(idFilosofo + 1) % N_FILOSOFOS];

        Lock primeiroGarfo;
        Lock segundoGarfo;
        if (idFilosofo == N_FILOSOFOS - 1) {
            primeiroGarfo = garfoDireita;
            segundoGarfo = garfoEsquerda;
        } else {
            primeiroGarfo = garfoEsquerda;
            segundoGarfo = garfoDireita;
        }

        for (int refeicao = 1; refeicao <= REFEICOES_POR_FILOSOFO; refeicao++) {
            System.out.println("[Filósofo " + idFilosofo + "] Está pensando...");
            dormir((long) (ThreadLocalRandom.current().nextDouble(0.5, 1.5) * 1000));

            System.out.println("[Filósofo " + idFilosofo + "] Está com fome e tentando pegar os garfos...");
            primeiroGarfo.lock();
            try {
                segundoGarfo.lock();
                try {
                    System.out.println("[Filósofo " + idFilosofo + "] COMENDO (refeição " + refeicao + "/" + REFEICOES_POR_FILOSOFO + ")!");
                    dormir((long) (ThreadLocalRandom.current().nextDouble(0.5, 1.2) * 1000));
                } finally {
                    segundoGarfo.unlock();
                }
            } finally {
                primeiroGarfo.unlock();
            }

            System.out.println("[Filósofo " + idFilosofo + "] Soltou os garfos e voltou a pensar.");
        }
    }

    private static void dormir(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        for (int i = 0; i < N_FILOSOFOS; i++) {
            garfos[i] = new ReentrantLock();
        }

        List<Thread> threadsFilosofos = new ArrayList<>();

        for (int i = 0; i < N_FILOSOFOS; i++) {
            final int id = i;
            Thread t = new Thread(() -> filosofo(id));
            threadsFilosofos.add(t);
            t.start();
        }

        for (Thread t : threadsFilosofos) {
            t.join();
        }

        System.out.println("\nTodos os filósofos terminaram suas refeições!");
    }
}