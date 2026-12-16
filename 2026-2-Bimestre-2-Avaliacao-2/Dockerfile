FROM nickblah/lua:5.4-luarocks

WORKDIR /app

# Instala Git e ferramentas de compilação
RUN apt-get update && apt-get install -y \
    git \
    build-essential \
    libc6-dev \
    && rm -rf /var/lib/apt/lists/*

COPY . .

RUN luarocks install lanes

CMD ["lua", "barbeiro_dorminhoco/main.lua"]
