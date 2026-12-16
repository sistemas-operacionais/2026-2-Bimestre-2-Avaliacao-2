-- Atividade 2.2 - Problemas Clássicos de Concorrência
-- Problema: Jantar dos Filósofos
-- Integrantes: Denju e André
-- Linguagem: Lua 5.4 + Lua Lanes

local lanes = require("lanes").configure()

local QUANTIDADE_FILOSOFOS = 5
local garfos = lanes.linda()

-- Cada garfo começa disponível (um token por garfo).
for i = 1, QUANTIDADE_FILOSOFOS do
    garfos:send("garfo_" .. i, true)
end

local function filosofo(id, canal_garfos)
    local garfo_esquerdo = id
    local garfo_direito = (id % QUANTIDADE_FILOSOFOS) + 1

    -- Todos pegam primeiro o garfo de menor número.
    -- Essa ordem fixa evita o ciclo de espera (deadlock).
    local primeiro = math.min(garfo_esquerdo, garfo_direito)
    local segundo = math.max(garfo_esquerdo, garfo_direito)

    canal_garfos:receive(nil, "garfo_" .. primeiro)
    canal_garfos:receive(nil, "garfo_" .. segundo)

    local resultado = string.format(
        "Filósofo %d pegou os garfos %d e %d, está comendo.",
        id, garfo_esquerdo, garfo_direito
    )

    -- Devolve os recursos para que outros filósofos possam utilizá-los.
    canal_garfos:send("garfo_" .. segundo, true)
    canal_garfos:send("garfo_" .. primeiro, true)

    return resultado .. " Terminou e liberou os garfos."
end

local criar_filosofo = lanes.gen("*", filosofo)
local tarefas = {}

for i = 1, QUANTIDADE_FILOSOFOS do
    tarefas[i] = criar_filosofo(i, garfos)
end

print("=== JANTAR DOS FILÓSOFOS ===")
for i = 1, #tarefas do
    print(tarefas[i][1])
end

print("Simulação finalizada: os cinco filósofos terminaram.")
