import random
import threading
import time

# Capacidade máxima do buffer compartilhado
TAMANHO_BUFFER = 5
TOTAL_ITENS = 10

buffer = []

# Mutex (Lock): garante exclusão mútua ao inserir ou remover do buffer
mutex = threading.Lock()

# Semáforo 'vazio': começa com a capacidade total (todas as vagas livres).
# Produtor faz .acquire() antes de produzir; Consumidor faz .release() após consumir.
sem_vazio = threading.Semaphore(TAMANHO_BUFFER)

# Semáforo 'cheio': começa em 0 (nenhum item pronto para consumo).
# Consumidor faz .acquire() para esperar item; Produtor faz .release() ao produzir.
sem_cheio = threading.Semaphore(0)


def produtor(id_produtor):
    for i in range(TOTAL_ITENS):
        item = f"Item-{id_produtor}.{i}"
        time.sleep(random.uniform(0.3, 0.8))  # Simula tempo de produção

        # 1. Aguarda haver pelo menos uma vaga livre no buffer
        sem_vazio.acquire()

        # 2. Entra na seção crítica para manipular o buffer com segurança
        with mutex:
            buffer.append(item)
            print(f"[Produtor {id_produtor}] Produziu {item} | Buffer ({len(buffer)}/{TAMANHO_BUFFER}): {buffer}")

        # 3. Sinaliza que há um novo item disponível para consumo
        sem_cheio.release()


def consumidor(id_consumidor):
    for _ in range(TOTAL_ITENS):
        # 1. Aguarda haver pelo menos um item disponível no buffer
        sem_cheio.acquire()

        # 2. Entra na seção crítica para retirar o item com segurança
        with mutex:
            item = buffer.pop(0)
            print(f"[Consumidor {id_consumidor}] Consumiu {item} | Buffer ({len(buffer)}/{TAMANHO_BUFFER}): {buffer}")

        # 3. Sinaliza que liberou uma vaga no buffer
        sem_vazio.release()

        time.sleep(random.uniform(0.5, 1.2))  # Simula tempo de processamento


if __name__ == "__main__":
    t_produtor = threading.Thread(target=produtor, args=(1,))
    t_consumidor = threading.Thread(target=consumidor, args=(1,))

    t_produtor.start()
    t_consumidor.start()

    t_produtor.join()
    t_consumidor.join()

    print("\nProdução e consumo finalizados!")