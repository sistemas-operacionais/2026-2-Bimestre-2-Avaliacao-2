# Imagem oficial do Node.js 22 em uma distribuição Alpine Linux.
FROM node:22-alpine

WORKDIR /app

COPY package.json package-lock.json ./

RUN npm ci

COPY . .

# Inicia as quatro simulações em sequência.
CMD ["npm", "start"]
