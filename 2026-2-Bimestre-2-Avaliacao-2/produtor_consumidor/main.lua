-- Atividade 2.2 - Problemas Clássicos de Concorrência
-- Problema: Produtor e Consumidor
-- Integrantes: Denju e André
-- Linguagem: Lua 5.4 + Lua Lanes

local lanes = require("lanes").configure()

local CAPACIDADE_BUFFER = 2
local QUANTIDADE_ITENS = 6

local buffer = lanes.linda()

-- Limita a fila a dois itens. Quando estiver cheia, o produtor espera.
buffer:limit("itens", CAPACIDADE_BUFFER)

local function produtor(canal, quantidade)
    for item = 1, quantidade do
        canal:send("itens", item)
    end

    -- Mensagem especial para avisar que não haverá novos itens.
    canal:send("itens", "FIM")

    return "Produtor: enviou " .. quantidade .. " itens."
end

local function consumidor(canal)
    local recebidos = {}

    while true do
        local _, item = canal:receive(nil, "itens")

        if item == "FIM" then
            break
        end

        recebidos[#recebidos + 1] = item
    end

    return recebidos
end

local criar_produtor = lanes.gen("*", produtor)
local criar_consumidor = lanes.gen("*", consumidor)

-- O consumidor é iniciado primeiro para aguardar os itens.
local tarefa_consumidor = criar_consumidor(buffer)
local tarefa_produtor = criar_produtor(buffer, QUANTIDADE_ITENS)

local itens_recebidos = tarefa_consumidor[1]

print("=== PRODUTOR E CONSUMIDOR ===")
print(tarefa_produtor[1])

for i = 1, #itens_recebidos do
    print("Consumidor: recebeu o item " .. itens_recebidos[i] .. ".")
end

print("Consumidor: recebeu todos os itens e encerrou.")
print("Simulação finalizada.")
