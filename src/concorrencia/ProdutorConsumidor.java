package concorrencia;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ThreadLocalRandom;

public class ProdutorConsumidor {
    private static final int TAMANHO_BUFFER=5;
    private static final int TOTAL_ITENS=10;
    public static void main(String[] args){
        BlockingQueue<String> buffer=new ArrayBlockingQueue<>(TAMANHO_BUFFER);
        Thread produtor=new Thread(() -> {
            try{
                for(int i=0; i<TOTAL_ITENS;i++){
                    String item ="Item-" +i;
                    Thread.sleep(ThreadLocalRandom.current().nextInt(300,800));
                    buffer.put(item);
                    System.out.println("[Produtor] Produziu " + item + " | Buffer: "+ buffer.size() + "/" + TAMANHO_BUFFER);
                }
            }catch (InterruptedException e){
                Thread.currentThread().interrupt();
            }
        });
        Thread consumidor = new Thread(() -> {
            try{
                for(int i=0;i<TOTAL_ITENS;i++){
                    String item =buffer.take(); 
                    System.out.println("[Consumidor] Consumiu " + item + " | Buffer: "+ buffer.size() + "/" + TAMANHO_BUFFER);
                    Thread.sleep(ThreadLocalRandom.current().nextInt(500, 1200));
                }
            }catch (InterruptedException e){
                Thread.currentThread().interrupt();
            }
        });
        produtor.start();
        consumidor.start();
    }
    
}
