package concorrencia;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class ProdutorConsumidor {
    private static final int TAMANHO_BUFFER = 5;
    private static final int TOTAL_ITENS = 10;

    public static void main(String[] args) {
        Queue<String> buffer = new LinkedList<>();
        
        // Primitivas explícitas
        Lock mutex = new ReentrantLock();
        Condition naoCheio = mutex.newCondition();
        Condition naoVazio = mutex.newCondition();

        Thread produtor = new Thread(() -> {
            try {
                for (int i = 0; i < TOTAL_ITENS; i++) {
                    String item = "Item-" + i;
                    Thread.sleep(ThreadLocalRandom.current().nextInt(300, 800));

                    mutex.lock(); // Entra na seção crítica
                    try {
                        // Sempre use 'while' para evitar despertar espúrio
                        while (buffer.size() == TAMANHO_BUFFER) {
                            naoCheio.await(); // Libera o lock e dorme até haver espaço
                        }
                        buffer.add(item);
                        System.out.println("[Produtor] Produziu " + item + " | Buffer: " + buffer.size() + "/" + TAMANHO_BUFFER);
                        naoVazio.signal(); // Acorda o consumidor
                    } finally {
                        mutex.unlock(); // Garante liberação do lock
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        Thread consumidor = new Thread(() -> {
            try {
                for (int i = 0; i < TOTAL_ITENS; i++) {
                    String item;
                    mutex.lock(); // Entra na seção crítica
                    try {
                        while (buffer.isEmpty()) {
                            naoVazio.await(); // Libera o lock e dorme até haver item
                        }
                        item = buffer.remove();
                        System.out.println("[Consumidor] Consumiu " + item + " | Buffer: " + buffer.size() + "/" + TAMANHO_BUFFER);
                        naoCheio.signal(); // Acorda o produtor
                    } finally {
                        mutex.unlock(); // Garante liberação do lock
                    }
                    Thread.sleep(ThreadLocalRandom.current().nextInt(500, 1200));
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        produtor.start();
        consumidor.start();
    }
}