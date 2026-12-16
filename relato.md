# Relatório — Atividade 2.2: Problemas clássicos de concorrência

**Disciplina:** Sistemas Operacionais  
**Curso:** Tecnologia em Análise e Desenvolvimento de Sistemas (TADS)  
**Tecnologia utilizada:** TypeScript / Node.js  
**Integrantes:** Luiz Rodrigues, Jadson De Medeiros e Arkângelo Maycon

---

## 1. Introdução

Este relatório apresenta a implementação, em TypeScript com Node.js, de quatro problemas clássicos de concorrência: jantar dos filósofos, produtor e consumidor, leitores e escritores e barbeiro dorminhoco. O foco principal está nas decisões de programação e nos mecanismos de sincronização utilizados em cada solução.

## 2. Objetivos

Implementar os quatro cenários de concorrência, controlar o acesso aos recursos compartilhados e verificar o comportamento das tarefas assíncronas. O projeto também busca organizar os mecanismos comuns em um módulo reutilizável e utilizar a verificação estrita de tipos do TypeScript.

## 3. Tecnologia e mecanismos compartilhados

O projeto utiliza TypeScript e Node.js. As funções `async`, `await` e `Promise` permitem organizar operações assíncronas. Elas não criam, por si só, threads nativas: neste projeto, as tarefas avançam de forma concorrente dentro do event loop do Node.js.

Os mecanismos de sincronização foram implementados no próprio projeto, em `src/core/synchronization.ts`, e reutilizados pelos quatro problemas.

### 3.1 Classe `Semaphore`

Trecho do código:

```typescript
export class Semaphore {
  // private: só a própria classe mexe aqui
  private permits: number; // Guarda quantas permissões/vagas estão livres agora

  // readonly: impede trocar a lista inteira por outra, mas permite dar push() e shift()
  private readonly waiters: Array<() => void> = []; // Fila de funções (resolve) esperando vaga

  constructor(initialPermits: number) {
    // Valida se é inteiro e >= 0 (não aceita negativo nem número quebrado)
    if (!Number.isInteger(initialPermits) || initialPermits < 0) {
      throw new Error(
        "A quantidade inicial de permissões deve ser um inteiro não negativo.",
      );
    }
    this.permits = initialPermits; // Define a quantidade inicial de fichas
  }
```

**Explicação**

A classe `Semaphore` representa um semáforo. O atributo `permits` guarda a quantidade de permissões disponíveis. Já `waiters` é uma fila de funções que serão chamadas quando uma permissão for liberada.

Os atributos são `private`, portanto só podem ser acessados diretamente de dentro da classe. O modificador `readonly` impede que a referência da fila `waiters` seja substituída por outra, embora seus elementos ainda possam ser adicionados ou removidos.

O construtor recebe a quantidade inicial de permissões e valida esse valor com `Number.isInteger()` e a comparação com zero. Assim, o semáforo não pode começar com uma quantidade negativa ou fracionária de permissões.

O método de aquisição é:

```typescript
acquire(): Promise<void> {
    if (this.permits > 0) {
      this.permits -= 1; // Tem vaga livre: gasta 1 permissão
      return Promise.resolve(); // Libera a tarefa imediatamente
    }
    // Sem vaga: cria uma Promise pausada e guarda o 'resolve' dela na fila waiters.
    // A tarefa espera aqui SEM travar o event loop do Node.js.
    return new Promise<void>((resolve) => this.waiters.push(resolve));
  }
```

**Explicação**

O método `acquire()` tenta obter uma permissão. Se `permits` for maior que zero, ele diminui o contador e retorna uma Promise já resolvida. Se não houver permissões, cria uma Promise e guarda sua função `resolve` na fila `waiters`.

Quando uma tarefa chega a esse segundo caso, ela fica aguardando. Isso é feito sem bloquear o event loop: a continuação da tarefa só ocorre quando a Promise é resolvida.

A liberação é feita por:

```typescript
release(): void {
    const next = this.waiters.shift(); // Tira a primeira tarefa que estava na fila de espera
    if (next) next(); // Se tinha alguém esperando, chama resolve() para acordar ela
    else this.permits += 1; // Se a fila estava vazia, devolve 1 permissão para o contador
  }
```

**Explicação**

O método `release()` verifica se existe alguma tarefa aguardando. `shift()` retira a primeira função da fila. Se ela existir, é chamada para resolver a Promise da tarefa que estava esperando. Caso não exista ninguém aguardando, o contador `permits` é incrementado, deixando uma permissão disponível para uma aquisição futura.

Dessa forma, `acquire()` e `release()` formam o mecanismo básico de espera e sinalização utilizado nos problemas.

### 3.2 Classe `Mutex`

Trecho do código:

```typescript
export class Mutex {
  // Mutex nada mais é que um Semáforo com 1 única permissão (só 1 entra por vez)
  private readonly semaphore = new Semaphore(1);

  async acquire(): Promise<() => void> {
    await this.semaphore.acquire(); // Pega a única permissão (ou espera liberar)
    let released = false; // Flag de segurança para evitar liberar duas vezes

    // Devolve a função de destravar
    return () => {
      if (released) throw new Error("Mutex liberado mais de uma vez."); // Erro se tentar soltar 2x
      released = true;
      this.semaphore.release(); // Devolve a permissão para o próximo da fila
    };
  }
```

**Explicação**

A classe `Mutex` foi construída utilizando um `Semaphore` que começa com uma única permissão. Como só existe essa permissão, apenas uma tarefa consegue adquirir o mutex por vez.

O método `acquire()` aguarda a permissão do semáforo e devolve uma função de liberação. A variável `released` impede que a mesma função libere o mutex duas vezes. Caso isso aconteça, o código lança um erro, ajudando a identificar um uso incorreto do mecanismo.

Para facilitar o uso, a classe também possui:

```typescript
// Tipo genérico <T>: aceita qualquer tipo de retorno mantendo a tipagem do TypeScript
  async runExclusive<T>(
    operation: () => T | Promise<T>
  ): Promise<T> {
    const release = await this.acquire(); // 1. Tranca o mutex antes de rodar
    try {
      return await operation(); // 2. Executa a região crítica protegida
    } finally {
      release(); // 3. Destranca SEMPRE no final, mesmo se der erro no try (evita travamento eterno)
    }
  }
```

**Explicação**

O método `runExclusive()` recebe uma operação e executa essa operação enquanto mantém o mutex adquirido. O tipo genérico `T` permite que a função retorne diferentes tipos de dados, sem perder a verificação de tipos do TypeScript.

O `try` executa a operação protegida. O `finally` libera o mutex independentemente de a operação terminar normalmente ou lançar um erro. Isso evita que uma falha deixe o recurso permanentemente bloqueado.

### 3.3 Funções auxiliares

```typescript
// Pausa só esta tarefa por X milissegundos sem bloquear o resto do programa
export function sleep(milliseconds: number): Promise<void> {
  return new Promise((resolve) => setTimeout(resolve, milliseconds));
}

// Sorteia um tempo inteiro entre min e max para variar a ordem das tarefas a cada execução
export function randomBetween(min: number, max: number): number {
  return Math.floor(Math.random() * (max - min + 1)) + min;
}
```

**Explicação**

A função `sleep()` retorna uma Promise que só é resolvida depois do tempo informado por `setTimeout()`. Ela é utilizada para simular intervalos de chegada, leitura, produção ou atendimento.

A função `randomBetween()` gera um número inteiro dentro do intervalo informado. Com ela, os tempos variam entre as execuções, tornando a ordem das tarefas menos previsível e permitindo observar diferentes intercalamentos.

---

## 4. Implementação dos problemas

## 4.1 — Luiz Rodrigues: jantar dos filósofos

Arquivo: `src/problems/diningPhilosophers.ts`

### Configuração e recursos

```typescript
import { Semaphore, sleep, randomBetween } from "../core/synchronization.js";

export async function runDiningPhilosophers(): Promise<void> {
  const total = 5; // 5 filósofos na mesa
  const mealsPerPhilosopher = 2; // Cada um vai comer 2 vezes

  // Cria 5 semáforos de 1 permissão (cada garfo só pode ser usado por 1 filósofo por vez)
  const forks = Array.from({ length: total }, () => new Semaphore(1));

  // ANTI-DEADLOCK: sala com N-1 (4) permissões.
  // Impede os 5 de pegarem 1 garfo cada ao mesmo tempo (quebra a espera circular).
  const room = new Semaphore(total - 1);
```

**Explicação**

O arquivo importa o semáforo e as duas funções auxiliares do módulo compartilhado. A função `runDiningPhilosophers()` é assíncrona e retorna `Promise<void>`, indicando que não devolve um resultado específico, mas sua execução precisa ser aguardada.

A constante `total` define cinco filósofos, enquanto `mealsPerPhilosopher` determina que cada um realizará duas refeições.

A expressão `Array.from()` cria um vetor com cinco semáforos, um para cada garfo. Cada um começa com uma permissão, representando um recurso que só pode ser utilizado por um filósofo de cada vez.

O semáforo `room` começa com quatro permissões (`total - 1`). Ele limita a quantidade de filósofos que podem tentar adquirir garfos simultaneamente. Essa restrição evita que os cinco filósofos ocupem, cada um, um garfo e fiquem todos esperando pelo segundo, situação que formaria uma espera circular.

### Execução concorrente dos filósofos

```typescript
console.log("\n=== JANTAR DOS FILÓSOFOS ===");

  // Promise.all cria as 5 tarefas assíncronas ao mesmo tempo e espera todas acabarem
  await Promise.all(Array.from({ length: total }, async (_, id) => {
    const left = id; // Garfo da esquerda
    const right = (id + 1) % total; // Garfo da direita (% fecha o círculo: filósofo 4 pega garfo 0)

    for (let meal = 1; meal <= mealsPerPhilosopher; meal += 1) {
      console.log(`Filósofo ${id + 1} está pensando.`);
      await sleep(randomBetween(80, 220)); // Tempo pensando

      await room.acquire(); // Pede permissão para entrar na sala (máx. 4)
      await forks[left]!.acquire(); // Pega garfo da esquerda (! garante ao TS que não é undefined)
      await forks[right]!.acquire(); // Pega garfo da direita
```

**Explicação**

`Array.from()` também é utilizado para criar uma tarefa assíncrona para cada filósofo. O parâmetro `id` identifica a posição do filósofo no vetor, começando em zero.

As variáveis `left` e `right` identificam os dois garfos necessários. O operador `%` faz com que o último filósofo volte ao primeiro garfo do vetor, fechando a disposição circular da mesa.

O laço `for` repete o ciclo de pensamento e alimentação duas vezes por filósofo. Antes de tentar pegar os garfos, cada tarefa aguarda um tempo aleatório.

Em seguida, o filósofo adquire uma permissão de `room` e depois adquire os dois semáforos correspondentes aos garfos. Os `await` garantem que ele só avance quando cada recurso estiver disponível. O `!` após o acesso ao vetor informa ao TypeScript que aquela posição foi considerada válida pelo programa.

### Liberação dos recursos

```typescript
console.log(`Filósofo ${id + 1} começou a comer (${meal}/${mealsPerPhilosopher}).`);
      await sleep(randomBetween(80, 180)); // Tempo comendo
      console.log(`Filósofo ${id + 1} terminou de comer.`);

      forks[right]!.release(); // Solta garfo da direita
      forks[left]!.release(); // Solta garfo da esquerda
      room.release(); // Libera vaga na sala para outro filósofo tentar
    }
  }));

  console.log("Todos os filósofos terminaram sem deadlock.\n");
}
```

**Explicação**

Depois de adquirir os dois garfos, o filósofo simula a refeição com outro intervalo aleatório. Ao terminar, libera os dois semáforos dos garfos e, por último, libera uma permissão de `room`.

A liberação é essencial: sem ela, outras tarefas poderiam permanecer aguardando recursos que nunca seriam disponibilizados. `Promise.all()` aguarda todas as cinco tarefas assíncronas terminarem antes de exibir a mensagem final.

---

## 4.2 — Luiz Rodrigues: produtor e consumidor

Arquivo: `src/problems/producerConsumer.ts`

### Configuração do buffer e dos semáforos

```typescript
import { Mutex, Semaphore, sleep, randomBetween } from "../core/synchronization.js";

export async function runProducerConsumer(): Promise<void> {
  const capacity = 4; // Tamanho máximo da caixa (buffer)
  const totalItems = 10; // Total de itens que o produtor vai fabricar
  const buffer: number[] = []; // Lista compartilhada
  const mutex = new Mutex(); // Cadeado para ninguém mexer no array ao mesmo tempo
  const empty = new Semaphore(capacity); // Começa com 4 vagas livres (controla o produtor)
  const full = new Semaphore(0); // Começa com 0 itens prontos (controla os consumidores)
  let nextItem = 1; // Próximo número a ser produzido
  let consumed = 0; // Contador de itens válidos consumidos
  const stop = -1; // Marcador especial para mandar os consumidores pararem
```

**Explicação**

O buffer é declarado como `number[]`, ou seja, uma lista que armazena números. Sua capacidade é quatro e o produtor deverá gerar dez itens.

O semáforo `empty` começa com quatro permissões, representando as quatro posições livres. O semáforo `full` começa com zero, pois o buffer está vazio e ainda não há itens para os consumidores retirarem.

O mutex protege as operações que modificam o buffer. `nextItem` guarda o próximo número que será produzido, `consumed` contabiliza os itens processados e `stop` define o valor especial usado para encerrar os consumidores.

### Rotina do produtor

```typescript
// ROTINA DO PRODUTOR
  const producer = async (): Promise<void> => {
    for (let i = 0; i < totalItems; i += 1) {
      await empty.acquire(); // Espera ter vaga livre no buffer (se tiver 4 itens, pausa aqui)
      const item = nextItem++; // Pega o número atual e já soma +1 para o próximo

      await mutex.runExclusive(() => {
        buffer.push(item); // Coloca no buffer com exclusão mútua
        console.log(`Produtor colocou ${item}. Buffer: [${buffer.join(", ")}]`);
      });

      full.release(); // Avisa aos consumidores que existe +1 item pronto
      await sleep(randomBetween(35, 100)); // Pausa aleatória entre produções
    }
```

**Explicação**

A função `producer` executa um laço dez vezes. Antes de inserir um item, o produtor precisa adquirir uma permissão de `empty`. Se as quatro posições estiverem ocupadas, ele aguardará até que algum consumidor libere espaço.

O operador `nextItem++` obtém o número atual e incrementa o contador para a próxima produção.

A inserção é feita dentro de `mutex.runExclusive()`, protegendo o buffer durante a alteração. Depois da inserção, `full.release()` sinaliza que existe mais um item disponível para consumo. Por fim, o produtor aguarda um intervalo aleatório antes de produzir novamente.

### Sinais de encerramento

```typescript
// ENCERRAMENTO: envia 2 marcadores (-1), um para cada consumidor sair do loop
    for (let i = 0; i < 2; i += 1) {
      await empty.acquire();
      await mutex.runExclusive(() => buffer.push(stop));
      full.release();
    }
  };
```

**Explicação**

Depois de produzir os dez itens, o produtor insere dois marcadores com o valor `-1`. Como existem dois consumidores, cada um receberá um marcador e poderá encerrar sua execução.

A inserção também respeita a capacidade do buffer: o produtor adquire `empty`, modifica a lista sob proteção do mutex e sinaliza `full`.

### Rotina dos consumidores

```typescript
// ROTINA DOS CONSUMIDORES (1 e 2)
  const consumer = async (id: number): Promise<void> => {
    while (true) {
      await full.acquire(); // Espera ter item pronto (se buffer vazio, pausa aqui)

      const item = await mutex.runExclusive(() => {
        const value = buffer.shift(); // Tira o primeiro item da fila com exclusão mútua
        if (value === undefined)
          throw new Error("Invariante violada: buffer vazio após adquirir item.");

        if (value !== stop) { // Só conta e imprime se não for o marcador -1
          consumed += 1;
          console.log(
            `Consumidor ${id} retirou ${value}. Buffer: [${buffer.join(", ")}]`,
          );
        }
        return value;
      });

      empty.release(); // Avisa ao produtor que liberou +1 espaço no buffer
      if (item === stop) break; // Se retirou -1, encerra o while(true) e finaliza
      await sleep(randomBetween(50, 130)); // Pausa aleatória entre consumos
    }
  };
```

**Explicação**

Cada consumidor executa um laço contínuo. Primeiro, adquire uma permissão de `full`, aguardando até existir um item disponível.

Depois, utiliza o mutex para remover o primeiro elemento do buffer com `shift()`. A verificação de `undefined` identifica uma situação inesperada: o consumidor recebeu um sinal de item disponível, mas encontrou o buffer vazio.

Se o valor retirado não for o marcador `stop`, o contador `consumed` é incrementado e a retirada é registrada. Em seguida, `empty.release()` informa que uma posição do buffer foi liberada.

Quando o consumidor retira o marcador `-1`, o `break` encerra seu laço. Caso tenha retirado um item normal, ele aguarda um intervalo aleatório antes de tentar consumir novamente.

### Inicialização e finalização

```typescript
// Roda produtor e os 2 consumidores juntos e espera todos terminarem
  await Promise.all([producer(), consumer(1), consumer(2)]);
  console.log(
    `Consumo finalizado: ${consumed} itens processados; buffer com ${buffer.length} item(ns).\n`,
  );
}
```

**Explicação**

`Promise.all()` inicia e aguarda o produtor e os dois consumidores. A função só continua quando os três terminam.

Ao final, o programa mostra quantos itens foram consumidos e quantos ainda existem no buffer. Os marcadores de encerramento não entram na contagem de itens processados.

---

## 4.3 — Arkangelo Maycon: leitores e escritores

Arquivo: `src/problems/readersWriters.ts`

### Configuração do recurso compartilhado

```typescript
import { Mutex, Semaphore, sleep, randomBetween } from "../core/synchronization.js";

export async function runReadersWriters(): Promise<void> {
  let sharedValue = 0;
  let activeReaders = 0;
  const readerCountMutex = new Mutex();
  // Portão de entrada impede que novos leitores ultrapassem escritores já aguardando.
  const turnstile = new Semaphore(1);
  const resource = new Semaphore(1);
```

**Explicação**

`sharedValue` representa o dado compartilhado que será lido e atualizado. `activeReaders` contabiliza quantos leitores estão utilizando o recurso naquele momento.

O mutex `readerCountMutex` protege essa contagem, pois ela é modificada pelas tarefas de leitura. O semáforo `resource` controla o acesso ao dado compartilhado e começa com uma permissão, permitindo que um escritor tenha acesso exclusivo.

O semáforo `turnstile` funciona como um portão de entrada. Ele organiza a passagem de leitores e escritores para evitar que novos leitores continuem entrando indefinidamente na frente de um escritor que já está aguardando.

### Rotina dos leitores

```typescript
const reader = async (id: number): Promise<void> => {
  for (let round = 0; round < 2; round += 1) {
    await turnstile.acquire();
    turnstile.release();
    await readerCountMutex.runExclusive(async () => {
      activeReaders += 1;
      if (activeReaders === 1) await resource.acquire();
    });
    console.log(`Leitor ${id} leu o valor ${sharedValue}. Leitores ativos: ${activeReaders}.`);
    await sleep(randomBetween(60, 140));
```

**Explicação**

Cada leitor realiza duas rodadas. Primeiro, passa pelo `turnstile`: adquire e libera o portão imediatamente. Essa passagem permite que um escritor que já tenha adquirido o portão impeça a entrada de novos leitores.

Depois, o leitor utiliza `readerCountMutex` para atualizar `activeReaders` com segurança. Quando a contagem passa a ser um, significa que aquele é o primeiro leitor. Nesse caso, ele adquire `resource`, impedindo que um escritor altere o dado durante a leitura.

Os leitores seguintes aumentam a contagem, mas não precisam adquirir novamente o recurso. Assim, várias leituras podem acontecer simultaneamente. O valor compartilhado é exibido e a tarefa aguarda um intervalo para simular o tempo de leitura.

### Saída dos leitores

```typescript
await readerCountMutex.runExclusive(() => {
  activeReaders -= 1;
  if (activeReaders === 0) resource.release();
});
await sleep(randomBetween(30, 90));
  }
};
```

**Explicação**

Ao terminar a leitura, o leitor entra novamente na região protegida pelo mutex e diminui `activeReaders`.

Se a contagem chegar a zero, significa que não há mais leitores utilizando o recurso. O último leitor libera `resource`, permitindo que um escritor consiga acessá-lo.

Depois, a tarefa aguarda um pequeno intervalo antes de iniciar a próxima rodada.

### Rotina dos escritores

```typescript
const writer = async (id: number): Promise<void> => {
  for (let round = 0; round < 2; round += 1) {
    await turnstile.acquire();
    await resource.acquire();
    sharedValue += 1;
    console.log(
      `Escritor ${id} atualizou o valor compartilhado para ${sharedValue}.`,
    );
    await sleep(randomBetween(70, 130));
    resource.release();
    turnstile.release();
    await sleep(randomBetween(40, 100));
  }
};
```

**Explicação**

Cada escritor também realiza duas rodadas. Primeiro, adquire o `turnstile`, fechando temporariamente a passagem para novos leitores. Depois, aguarda a permissão de `resource`, que só será liberada quando não houver leitores ativos nem outro escritor utilizando o dado.

Com o acesso exclusivo garantido, o escritor incrementa `sharedValue` e registra o novo valor. Após simular o tempo de escrita, libera `resource` e `turnstile`, permitindo que outras tarefas avancem.

### Execução conjunta

```typescript
await Promise.all([reader(1), reader(2), reader(3), writer(1), writer(2)]);
console.log(`Valor final consistente: ${sharedValue}.\n`);
```

**Explicação**

O programa inicia três leitores e dois escritores ao mesmo tempo por meio de `Promise.all()`. Cada tarefa executa suas duas rodadas, respeitando os mecanismos de sincronização.

Ao final, o valor compartilhado é exibido. Como existem dois escritores e cada um incrementa o valor duas vezes, o resultado esperado é quatro.

---

## 4.4 — Arkângelo Maycon: barbeiro dorminhoco

Arquivo: `src/problems/sleepingBarber.ts`

### Importações e configuração

```typescript
import { Semaphore, Mutex, sleep, randomBetween } from "../core/synchronization.js";

export async function runSleepingBarber(): Promise<void> {
  const waitingChairs = 3;
  const totalClients = 9;
  const waitingRoom: number[] = [];
  const mutex = new Mutex();
  const customers = new Semaphore(0);
  const barberReady = new Semaphore(0);
  const completed = new Semaphore(0);
  let shopOpen = true;
```

**Explicação**

O arquivo importa os mecanismos de sincronização e as funções auxiliares criadas no módulo compartilhado. A função `runSleepingBarber()` é assíncrona e retorna `Promise<void>`.

A constante `waitingChairs` define três lugares na sala de espera, e `totalClients` determina que nove clientes tentarão atendimento. A fila `waitingRoom` é tipada como `number[]`, pois armazena os identificadores numéricos dos clientes.

O mutex protege as operações de consulta e alteração da fila. Os três semáforos têm funções distintas: `customers` sinaliza a chegada de clientes; `barberReady` sinaliza que o barbeiro chamou um cliente; e `completed` sinaliza a conclusão do atendimento. Todos começam com zero permissões porque ainda não ocorreu nenhum desses eventos.

A variável `shopOpen` indica se a barbearia continua aceitando clientes e realizando a simulação.

### Rotina do barbeiro

```typescript
console.log("\n=== BARBEIRO DORMINHOCO ===");
const barber = async (): Promise<void> => {
  while (shopOpen || waitingRoom.length > 0) {
    await customers.acquire();
    const client = await mutex.runExclusive(() => waitingRoom.shift());
    if (client === undefined) continue;
```

**Explicação**

A função `barber` representa a tarefa assíncrona do barbeiro. O `while` mantém a rotina ativa enquanto a barbearia estiver aberta ou ainda houver clientes na fila.

O `await customers.acquire()` faz o barbeiro aguardar um sinal de chegada. Quando recebe esse sinal, ele acessa a fila por meio de `mutex.runExclusive()` e remove o primeiro cliente com `shift()`.

A verificação de `undefined` evita que o código tente atender um valor inexistente. Isso também é útil no encerramento: o barbeiro pode receber um sinal apenas para acordar e verificar que não há mais clientes.

### Atendimento e sinalização

```typescript
console.log(
  `Barbeiro chamou o cliente ${client}. Cadeiras ocupadas: ${waitingRoom.length}/${waitingChairs}.`,
);
barberReady.release();
console.log(`Barbeiro está atendendo o cliente ${client}.`);
await sleep(randomBetween(100, 190));
console.log(`Barbeiro terminou o cliente ${client}.`);
completed.release();
```

**Explicação**

Depois de retirar o cliente da fila, o barbeiro registra qual cliente será atendido e quantas posições continuam ocupadas.

`barberReady.release()` libera um sinal para um cliente que esteja aguardando a chamada do barbeiro. Em seguida, `sleep(randomBetween(100, 190))` simula a duração do atendimento, escolhendo um intervalo aleatório em milissegundos.

Quando termina, o barbeiro registra a conclusão e chama `completed.release()`, sinalizando que um atendimento foi finalizado.

### Criação das tarefas dos clientes

```typescript
const clients = Array.from({ length: totalClients }, (_, index) => (async () => {
  const id = index + 1;
  await sleep(randomBetween(0, 180));
```

**Explicação**

`Array.from()` cria nove funções assíncronas, uma para cada cliente. O índice começa em zero, por isso `index + 1` é utilizado para gerar identificadores de 1 a 9.

Antes de chegar à barbearia, cada cliente aguarda um intervalo aleatório. Isso faz com que as chegadas ocorram em momentos diferentes durante a simulação.

### Entrada na fila

```typescript
const accepted = await mutex.runExclusive(() => {
  if (waitingRoom.length >= waitingChairs) return false;
  waitingRoom.push(id);
  console.log(
    `Cliente ${id} sentou. Esperando: ${waitingRoom.length}/${waitingChairs}.`,
  );
  return true;
});
```

**Explicação**

A tentativa de entrar na sala de espera é protegida pelo mutex. Isso é importante porque mais de um cliente pode chegar em intervalos próximos e tentar alterar a fila.

Dentro da operação protegida, o programa compara o tamanho atual de `waitingRoom` com o limite definido em `waitingChairs`. Se a fila já estiver cheia, retorna `false`. Caso contrário, `push()` adiciona o identificador do cliente e a operação retorna `true`.

O resultado fica armazenado em `accepted`, indicando se o cliente conseguiu ocupar uma cadeira.

### Espera pelo atendimento

```typescript
if (!accepted) {
  console.log(`Cliente ${id} encontrou a sala cheia e foi embora.`);
  return;
}
customers.release();
await barberReady.acquire();
await completed.acquire();
console.log(`Cliente ${id} saiu após o atendimento.`);
})());
```

**Explicação**

Se `accepted` for falso, o cliente registra que encontrou a sala cheia e encerra sua própria função com `return`.

Se foi aceito, chama `customers.release()` para sinalizar ao barbeiro que há alguém esperando. Em seguida, aguarda os sinais de `barberReady` e `completed`, que representam a chamada e a conclusão de um atendimento.

Ao receber os dois sinais, o cliente registra sua saída. Esses semáforos são contadores de sinais compartilhados; eles não carregam o identificador de um cliente específico. Por isso, a implementação coordena a sequência e a quantidade de sinais, mas não cria um canal individual de comunicação para cada cliente.

### Inicialização e encerramento

```typescript
const barberTask = barber();
await Promise.all(clients);
shopOpen = false;
// Acorda o barbeiro caso esteja aguardando para que ele verifique o encerramento.
customers.release();
await barberTask;
console.log("Barbearia fechada: todos os clientes aceitos foram atendidos.\n");
```

**Explicação**

Primeiro, `barber()` é chamado e sua Promise fica armazenada em `barberTask`. Depois, `Promise.all(clients)` aguarda que todas as tarefas dos clientes terminem.

Quando isso acontece, `shopOpen` recebe `false`, indicando que a simulação deve ser encerrada. O programa libera uma permissão em `customers` para acordar o barbeiro caso ele esteja aguardando. Assim, ele pode voltar ao início do `while`, verificar que a barbearia está fechada e que a fila está vazia, e então terminar.

Por último, `await barberTask` garante que a tarefa do barbeiro também tenha sido concluída antes da mensagem final.

### Observação sobre a sincronização dos sinais

Os semáforos `barberReady` e `completed` são compartilhados por todos os clientes. Eles armazenam sinais, mas não associam cada sinal ao identificador de quem está sendo atendido. Essa escolha mantém o exemplo simples e demonstra a coordenação por semáforos, mas uma associação individual mais rigorosa exigiria um mecanismo de comunicação por cliente, como uma Promise ou fila de conclusão específica para cada identificador.

---

## 5. Organização, Docker e execução do projeto

O projeto separa os mecanismos reutilizáveis das quatro simulações. Essa organização evita repetir a implementação de mutex e semáforo em cada arquivo e facilita a manutenção.

### 5.1 Por que utilizar Docker

O Docker permite empacotar a aplicação e o ambiente necessário para executá-la em um contêiner. Dessa forma, a execução não depende diretamente da versão do Node.js instalada no computador de cada integrante. O projeto define a imagem do Node.js, instala as dependências e executa os mesmos comandos dentro de um ambiente padronizado.

É importante diferenciar os conceitos: o Docker não implementa a concorrência do trabalho. A concorrência continua sendo realizada pelo código TypeScript e pelo event loop do Node.js. O Docker apenas fornece um ambiente isolado e reproduzível para executar a aplicação.

### 5.2 Arquivo `Dockerfile`

O `Dockerfile` descreve como construir a imagem da aplicação:

```dockerfile
FROM node:22-alpine
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci
COPY . .
CMD ["npm", "start"]
```

**Explicação**

- `FROM node:22-alpine`: escolhe uma imagem-base que já contém o Node.js 22. A variante Alpine é uma distribuição Linux enxuta.
- `WORKDIR /app`: define `/app` como a pasta de trabalho dentro do contêiner.
- `COPY package.json package-lock.json ./`: copia os arquivos que descrevem as dependências antes do restante do projeto. Isso permite que o Docker reaproveite a camada de instalação quando apenas o código-fonte mudar.
- `RUN npm ci`: instala exatamente as dependências registradas no `package-lock.json`. O projeto mantém `tsx` e TypeScript em dependências de desenvolvimento, portanto elas também precisam ser instaladas para executar `npm start` e `npm run check`.
- `COPY . .`: copia o restante dos arquivos do projeto para dentro da imagem.
- `CMD ["npm", "start"]`: define o comando padrão executado quando o contêiner é iniciado. Ele executa os quatro cenários em sequência, conforme o script `start` do `package.json`.

### 5.3 Arquivo `compose.yaml`

O Compose simplifica a construção e a inicialização do contêiner:

```yaml
services:
  concorrencia-typescript:
    build:
      context: .
      dockerfile: Dockerfile
    container_name: atividade-so-concorrencia
```

**Explicação**

- `services`: inicia a declaração dos serviços que o Compose gerencia.
- `concorrencia-typescript`: é o nome interno do serviço.
- `build`: informa que a imagem deve ser construída a partir dos arquivos do projeto.
- `context: .`: usa a pasta atual como contexto de construção.
- `dockerfile: Dockerfile`: indica qual arquivo contém as instruções para criar a imagem.
- `container_name`: define um nome fixo para o contêiner criado.

Como o `Dockerfile` já define o comando `npm start`, não é necessário repetir o comando no `compose.yaml`.

### 5.4 Arquivo `.dockerignore`

O `.dockerignore` informa quais arquivos não precisam ser enviados ao contexto de construção:

```text
node_modules
dist
.git
.env
*.log
```

**Explicação**

- `node_modules`: evita copiar dependências instaladas no computador do usuário. Elas serão instaladas dentro do contêiner pelo `npm ci`.
- `dist`: evita enviar arquivos compilados antigos ou gerados localmente.
- `.git`: evita incluir o histórico e os metadados do Git na imagem.
- `.env`: evita copiar arquivos de variáveis de ambiente que podem conter configurações locais ou informações privadas.
- `*.log`: ignora arquivos de registro que não são necessários para executar as simulações.

### 5.5 Como executar com Docker

Com o Docker instalado e em execução, abra o terminal na pasta que contém o `Dockerfile` e o `compose.yaml`.

Para construir a imagem e iniciar as quatro simulações:

```bash
docker compose up --build
```

**Explicação**

O comando `docker compose up` cria e inicia o serviço definido no `compose.yaml`. A opção `--build` solicita a construção da imagem antes da inicialização, garantindo que as alterações recentes no projeto sejam consideradas. As mensagens do programa aparecem no próprio terminal.

Para executar apenas um cenário, é possível sobrescrever o comando padrão. Por exemplo:

```bash
docker compose run --rm concorrencia-typescript npm run leitores-escritores
```

Nesse caso, o Compose cria um contêiner temporário para executar somente o cenário de leitores e escritores. A opção `--rm` remove esse contêiner ao final da execução.

Para verificar a tipagem dentro do contêiner:

```bash
docker compose run --rm concorrencia-typescript npm run check
```

Para encerrar e remover os recursos iniciados pelo Compose:

```bash
docker compose down
```

**Observação sobre o estado da configuração:** os arquivos `Dockerfile`, `compose.yaml` e `.dockerignore` fazem parte desta versão organizada do projeto. A configuração documenta como construir e executar a aplicação em contêiner; a execução real dos comandos depende de o Docker estar instalado e ativo no computador utilizado para os testes.

| Arquivo                              | Responsabilidade                                   |
| ------------------------------------ | -------------------------------------------------- |
| `src/core/synchronization.ts`        | Implementa mutex, semáforo e funções auxiliares.   |
| `src/problems/diningPhilosophers.ts` | Implementa o jantar dos filósofos.                 |
| `src/problems/producerConsumer.ts`   | Implementa produtor e consumidor.                  |
| `src/problems/readersWriters.ts`     | Implementa leitores e escritores.                  |
| `src/problems/sleepingBarber.ts`     | Implementa o barbeiro dorminhoco.                  |
| `src/index.ts`                       | Permite iniciar os cenários.                       |
| `Dockerfile`                         | Define a imagem e o comando padrão da aplicação.   |
| `compose.yaml`                       | Facilita construir e iniciar o contêiner.          |
| `.dockerignore`                      | Exclui arquivos desnecessários do contexto Docker. |

Para instalar as dependências e executar o projeto:

```bash
npm install
npm start
```

Cada cenário também pode ser executado separadamente:

```bash
npm run filosofos
npm run produtor-consumidor
npm run leitores-escritores
npm run barbeiro
```

A verificação estática do TypeScript é executada com:

```bash
npm run check
```

A configuração utiliza `strict: true`, ativando verificações mais rigorosas de tipos durante a compilação.

Além da execução diretamente pelo Node.js, o projeto pode ser executado em um contêiner Docker, conforme as configurações descritas na seção 5.

## 6. Considerações finais

A implementação permitiu comparar diferentes estratégias de sincronização em quatro cenários. O uso de TypeScript acrescentou tipagem estática, enquanto as Promises e os mecanismos implementados no projeto organizaram a espera e a liberação de recursos.

Os testes permitem observar que a ordem das mensagens pode variar devido aos intervalos aleatórios. Mesmo assim, cada cenário mantém suas regras de acesso por meio dos semáforos e mutexes.

É importante destacar que o projeto utiliza concorrência assíncrona no Node.js, dentro de um único processo. Isso não equivale à execução paralela de threads nativas em múltiplos núcleos. O objetivo é demonstrar a coordenação entre tarefas assíncronas que compartilham recursos.

## 7. Referências

- VÍDEO COM TESTES: https://youtu.be/kGFwrqa7r10?si=xRSQX4I5jIsOoHfE
- REPOSITÓRIO DA ATIVIDADE. **Atividade 2.2 — Problemas clássicos de concorrência**. Disponível em: https://github.com/sistemas-operacionais/2026-2-Bimestre-2-Avaliacao-2. Acesso em: 14 dez. 2026.
- MICROSOFT. **TypeScript Documentation**. Disponível em: https://www.typescriptlang.org/docs/. Acesso em: 14 dez. 2026.
- OPENJS FOUNDATION. **Node.js Documentation**. Disponível em: https://nodejs.org/docs/latest/api/. Acesso em: 14 dez. 2026.
