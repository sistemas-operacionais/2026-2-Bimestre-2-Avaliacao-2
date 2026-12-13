import random
import threading
import time

# Capacidade máxima de cadeiras na sala de espera (a cadeira de corte é à parte)
N_CADEIRAS = 3
TOTAL_CLIENTES = 7

# Contador compartilhado de quantos clientes estão sentados na sala de espera
clientes_esperando = 0

# Mutex (Lock): garante que apenas uma thread mexa em 'clientes_esperando' por vez
mutex = threading.Lock()

# Semáforo 'clientes': começa em 0 (nenhum cliente esperando).
# O barbeiro faz .acquire() para dormir; o cliente faz .release() para avisar que há cliente.
sem_clientes = threading.Semaphore(0)

# Semáforo 'barbeiro': começa em 0 (barbeiro ainda não chamou ninguém).
# O cliente faz .acquire() para esperar ser chamado; o barbeiro faz .release() para chamar.
sem_barbeiro = threading.Semaphore(0)


def cliente(id_cliente):
    global clientes_esperando

    # 1. Entra na seção crítica para olhar a sala de espera com segurança
    with mutex:
        if clientes_esperando < N_CADEIRAS:
            clientes_esperando += 1
            print(f"[Cliente {id_cliente}] Sentou na espera. Esperando agora: {clientes_esperando}/{N_CADEIRAS}")
            # Avisa que há mais um cliente (e acorda o barbeiro se ele estiver dormindo)
            sem_clientes.release()
        else:
            print(f"[Cliente {id_cliente}] Sala cheia ({N_CADEIRAS}/{N_CADEIRAS}). Foi embora!")
            return

    # 2. Espera o barbeiro chamar para a cadeira de corte
    sem_barbeiro.acquire()

    # 3. Recebe o corte (fora do mutex para não travar outros clientes)
    print(f"[Cliente {id_cliente}] Está tendo o cabelo cortado...")
    time.sleep(random.uniform(1.0, 2.0))
    print(f"[Cliente {id_cliente}] Corte finalizado e saiu da barbearia.")


def barbeiro():
    global clientes_esperando

    while True:
        # 1. Dorme se não houver clientes esperando (sem_clientes == 0)
        sem_clientes.acquire()

        # 2. Atualiza o contador da sala de espera com exclusão mútua
        with mutex:
            clientes_esperando -= 1
            print(f"[Barbeiro] Chamou 1 cliente. Vagas livres na espera: {N_CADEIRAS - clientes_esperando}/{N_CADEIRAS}")
            # Sinaliza ao cliente que ele pode ir para a cadeira de corte
            sem_barbeiro.release()

        # 3. Corta o cabelo (fora do mutex para não bloquear chegadas/saídas)
        print("[Barbeiro] Cortando cabelo...")
        time.sleep(random.uniform(1.2, 2.2))
        print("[Barbeiro] Terminou um corte.")


if __name__ == "__main__":
    # Cria e inicia a thread do barbeiro (daemon=True encerra junto com o programa principal)
    thread_barbeiro = threading.Thread(target=barbeiro, daemon=True)
    thread_barbeiro.start()

    # Cria e inicia as threads dos clientes em intervalos aleatórios
    threads_clientes = []
    for i in range(1, TOTAL_CLIENTES + 1):
        t = threading.Thread(target=cliente, args=(i,))
        threads_clientes.append(t)
        t.start()
        time.sleep(random.uniform(0.3, 0.9))

    # Aguarda todos os clientes finalizarem (cortando o cabelo ou indo embora)
    for t in threads_clientes:
        t.join()

    print("\nExpediente encerrado!")