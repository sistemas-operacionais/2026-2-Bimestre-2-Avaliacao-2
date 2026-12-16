-- Atividade 2.2 - Problemas Clássicos de Concorrência
-- Problema: Leitores e Escritores
-- Integrantes: Denju e André
-- Linguagem: Lua 5.4 + Lua Lanes

local lanes = require("lanes").configure()

local compartilhado = lanes.linda()

-- Tokens usados como semáforos binários.
compartilhado:send("mutex_leitores", true)
compartilhado:send("recurso_livre", true)

-- Dados que representam o recurso compartilhado.
compartilhado:set("quantidade_leitores", 0)
compartilhado:set("versao_documento", 0)

local function adquirir(canal, chave)
    canal:receive(nil, chave)
end

local function liberar(canal, chave)
    canal:send(chave, true)
end

local function leitor(id, canal)
    -- Protege a atualização do contador de leitores.
    adquirir(canal, "mutex_leitores")

    local quantidade = canal:get("quantidade_leitores") or 0
    quantidade = quantidade + 1
    canal:set("quantidade_leitores", quantidade)

    -- O primeiro leitor bloqueia escritores.
    if quantidade == 1 then
        adquirir(canal, "recurso_livre")
    end

    liberar(canal, "mutex_leitores")

    -- Vários leitores podem consultar o documento ao mesmo tempo.
    local versao = canal:get("versao_documento") or 0
    local resultado = string.format(
        "Leitor %d consultou o documento na versão %d.",
        id, versao
    )

    -- Atualiza o contador ao terminar a leitura.
    adquirir(canal, "mutex_leitores")

    quantidade = canal:get("quantidade_leitores") or 0
    quantidade = quantidade - 1
    canal:set("quantidade_leitores", quantidade)

    -- O último leitor libera o recurso para escritores.
    if quantidade == 0 then
        liberar(canal, "recurso_livre")
    end

    liberar(canal, "mutex_leitores")

    return resultado
end

local function escritor(id, canal)
    -- Escritor precisa de acesso exclusivo ao documento.
    adquirir(canal, "recurso_livre")

    local versao = canal:get("versao_documento") or 0
    versao = versao + 1
    canal:set("versao_documento", versao)

    liberar(canal, "recurso_livre")

    return string.format(
        "Escritor %d atualizou o documento para a versão %d.",
        id, versao
    )
end

local criar_leitor = lanes.gen("*", leitor)
local criar_escritor = lanes.gen("*", escritor)

local tarefas = {
    criar_leitor(1, compartilhado),
    criar_leitor(2, compartilhado),
    criar_escritor(1, compartilhado),
    criar_leitor(3, compartilhado),
    criar_escritor(2, compartilhado)
}

print("=== LEITORES E ESCRITORES ===")
for i = 1, #tarefas do
    print(tarefas[i][1])
end

print("Versão final do documento: " ..
    tostring(compartilhado:get("versao_documento")))
print("Simulação finalizada.")
