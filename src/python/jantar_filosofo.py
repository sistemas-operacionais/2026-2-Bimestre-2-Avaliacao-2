import random
import threading
import time

N_FILOSOFOS = 5
REFEICOES_POR_FILOSOFO = 3

# Cada garfo é um Mutex (Lock) compartilhado entre dois filósofos vizinhos
garfos = [threading.Lock() for _ in range(N_FILOSOFOS)]


def filosofo(id_filosofo):
    garfo_esquerda = garfos[id_filosofo]
    garfo_direita = garfos[(id_filosofo + 1) % N_FILOSOFOS]

    # Quebra de simetria para evitar Deadlock:
    # Filósofos pares pegam esquerda -> direita; ímpares (ou apenas o último) pegam direita -> esquerda
    if id_filosofo == N_FILOSOFOS - 1:
        primeiro_garfo, segundo_garfo = garfo_direita, garfo_esquerda
    else:
        primeiro_garfo, segundo_garfo = garfo_esquerda, garfo_direita

    for refeicao in range(1, REFEICOES_POR_FILOSOFO + 1):
        # 1. Pensando
        print(f"[Filósofo {id_filosofo}] Está pensando...")
        time.sleep(random.uniform(0.5, 1.5))

        # 2. Tentando pegar os dois garfos
        print(f"[Filósofo {id_filosofo}] Está com fome e tentando pegar os garfos...")
        with primeiro_garfo:
            with segundo_garfo:
                # 3. Seção crítica: comendo com os dois garfos em mãos
                print(f"[Filósofo {id_filosofo}] COMENDO (refeição {refeicao}/{REFEICOES_POR_FILOSOFO})!")
                time.sleep(random.uniform(0.5, 1.2))

        # Ao sair dos blocos 'with', ambos os garfos são devolvidos automaticamente
        print(f"[Filósofo {id_filosofo}] Soltou os garfos e voltou a pensar.")


if __name__ == "__main__":
    threads_filosofos = []

    for i in range(N_FILOSOFOS):
        t = threading.Thread(target=filosofo, args=(i,))
        threads_filosofos.append(t)
        t.start()

    for t in threads_filosofos:
        t.join()

    print("\nTodos os filósofos terminaram suas refeições!")