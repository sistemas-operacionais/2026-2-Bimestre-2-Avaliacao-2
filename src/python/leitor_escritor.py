import random
import threading
import time

# Recurso compartilhado (simula um banco de dados ou arquivo)
dado_compartilhado = 0
leitores_ativos = 0

# Mutex (Lock): protege a variável 'leitores_ativos'
mutex_leitores = threading.Lock()

# Semáforo 'escrita': garante acesso exclusivo para escritores (ou para o grupo de leitores)
sem_escrita = threading.Semaphore(1)


def leitor(id_leitor):
    global leitores_ativos

    for _ in range(3):
        time.sleep(random.uniform(0.4, 1.2))

        # 1. Protocolo de entrada do leitor
        with mutex_leitores:
            leitores_ativos += 1
            # Se for o PRIMEIRO leitor, bloqueia a entrada de escritores
            if leitores_ativos == 1:
                sem_escrita.acquire()
            print(f"[Leitor {id_leitor}] Entrou para ler. Leitores ativos: {leitores_ativos}")

        # 2. Seção crítica de leitura (vários leitores executam aqui simultaneamente)
        print(f"[Leitor {id_leitor}] Lendo valor: {dado_compartilhado}")
        time.sleep(random.uniform(0.3, 0.7))

        # 3. Protocolo de saída do leitor
        with mutex_leitores:
            leitores_ativos -= 1
            print(f"[Leitor {id_leitor}] Saiu da leitura. Leitores ativos: {leitores_ativos}")
            # Se for o ÚLTIMO leitor, libera o acesso para os escritores
            if leitores_ativos == 0:
                sem_escrita.release()


def escritor(id_escritor):
    global dado_compartilhado

    for _ in range(3):
        time.sleep(random.uniform(0.8, 1.8))

        # 1. Solicita acesso exclusivo (aguarda leitores terminarem e bloqueia novos)
        sem_escrita.acquire()

        # 2. Seção crítica de escrita (apenas 1 escritor por vez, 0 leitores)
        dado_compartilhado += 10
        print(f"--- [Escritor {id_escritor}] ALTEROU o dado para: {dado_compartilhado} ---")
        time.sleep(random.uniform(0.5, 1.0))

        # 3. Libera o recurso compartilhado
        sem_escrita.release()


if __name__ == "__main__":
    threads = []

    for i in range(1, 4):  # 3 Leitores
        threads.append(threading.Thread(target=leitor, args=(i,)))

    for i in range(1, 3):  # 2 Escritores
        threads.append(threading.Thread(target=escritor, args=(i,)))

    for t in threads:
        t.start()

    for t in threads:
        t.join()

    print("\nOperações de leitura e escrita encerradas!")