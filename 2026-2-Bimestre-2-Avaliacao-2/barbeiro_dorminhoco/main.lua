-- Atividade 2.2 - Problemas Clássicos de Concorrência
-- Problema: Barbeiro Dorminhoco
-- Integrantes: Denju e André
-- Linguagem: Lua 5.4 + Lua Lanes

local lanes = require("lanes").configure()

local QUANTIDADE_CADEIRAS_ESPERA = 3
local QUANTIDADE_CLIENTES = 8

local barbearia = lanes.linda()

-- A fila de espera possui capacidade limitada.
barbearia:limit("fila", QUANTIDADE_CADEIRAS_ESPERA)

local function barbeiro(canal)
    local atendidos = {}
    local api_lanes = require("lanes")

    while true do
        -- Se a fila estiver vazia, o barbeiro fica bloqueado aguardando.
        local _, cliente = canal:receive(nil, "fila")

        if cliente == "ENCERRAR" then
            break
        end

        atendidos[#atendidos + 1] = cliente

        -- Simula o tempo de atendimento. A fila pode receber clientes
        -- enquanto o barbeiro está ocupado.
        api_lanes.sleep(0.20)
    end

    return atendidos
end

local function cliente(id, canal)
    -- Timeout zero: se as cadeiras estiverem ocupadas, não fica bloqueado.
    local conseguiu_esperar = canal:send(0, "fila", id)

    if conseguiu_esperar then
        return "Cliente " .. id .. ": entrou na fila de espera."
    end

    return "Cliente " .. id .. ": sala de espera cheia; foi embora."
end

local criar_barbeiro = lanes.gen("*", barbeiro)
local criar_cliente = lanes.gen("*", cliente)

-- O barbeiro começa esperando clientes.
local tarefa_barbeiro = criar_barbeiro(barbearia)

local tarefas_clientes = {}

-- Os clientes chegam em sequência rápida, enquanto o barbeiro atende.
for i = 1, QUANTIDADE_CLIENTES do
    tarefas_clientes[i] = criar_cliente(i, barbearia)
end

print("=== BARBEIRO DORMINHOCO ===")
for i = 1, #tarefas_clientes do
    print(tarefas_clientes[i][1])
end

-- O envio aguarda espaço na fila se necessário; o barbeiro então encerra.
barbearia:send("fila", "ENCERRAR")

local clientes_atendidos = tarefa_barbeiro[1]

print("--- Resultado do barbeiro ---")
for i = 1, #clientes_atendidos do
    print("Barbeiro: atendeu o cliente " .. clientes_atendidos[i] .. ".")
end

print("Total atendido: " .. #clientes_atendidos)
print("Simulação finalizada.")
