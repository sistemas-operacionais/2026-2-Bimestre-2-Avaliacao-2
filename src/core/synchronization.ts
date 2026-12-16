/** Primitivas assíncronas de sincronização usadas nas quatro simulações. */
export class Semaphore {
  private permits: number;
  private readonly waiters: Array<() => void> = [];

  constructor(initialPermits: number) {
    if (!Number.isInteger(initialPermits) || initialPermits < 0) {
      throw new Error("A quantidade inicial de permissões deve ser um inteiro não negativo.");
    }
    this.permits = initialPermits;
  }

  acquire(): Promise<void> {
    if (this.permits > 0) {
      this.permits -= 1;
      return Promise.resolve();
    }
    return new Promise<void>((resolve) => this.waiters.push(resolve));
  }

  release(): void {
    const next = this.waiters.shift();
    if (next) next();
    else this.permits += 1;
  }
}

export class Mutex {
  private readonly semaphore = new Semaphore(1);

  async acquire(): Promise<() => void> {
    await this.semaphore.acquire();
    let released = false;
    return () => {
      if (released) throw new Error("Mutex liberado mais de uma vez.");
      released = true;
      this.semaphore.release();
    };
  }

  async runExclusive<T>(operation: () => T | Promise<T>): Promise<T> {
    const release = await this.acquire();
    try {
      return await operation();
    } finally {
      release();
    }
  }
}

export function sleep(milliseconds: number): Promise<void> {
  return new Promise((resolve) => setTimeout(resolve, milliseconds));
}

export function randomBetween(min: number, max: number): number {
  return Math.floor(Math.random() * (max - min + 1)) + min;
}
