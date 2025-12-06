# 🎮 ArenaForge

> **Sistema de jogo multiplayer em tempo real com arquitetura de microserviços distribuídos**

ArenaForge é uma plataforma de combate PvP em tempo real construída com Spring Boot, Apache Kafka e Redis, demonstrando padrões modernos de arquitetura escalável e processamento de eventos.

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Kafka](https://img.shields.io/badge/Kafka-7.6.0-black.svg)](https://kafka.apache.org/)
[![Docker](https://img.shields.io/badge/Docker-Ready-blue.svg)](https://www.docker.com/)

---

## 📋 Índice

- [Características](#-características)
- [Arquitetura](#-arquitetura)
- [Pré-requisitos](#-pré-requisitos)
- [Instalação Rápida](#-instalação-rápida)
- [Estrutura do Projeto](#-estrutura-do-projeto)
- [Serviços](#-serviços)
- [Guia de Uso](#-guia-de-uso)
- [API Reference](#-api-reference)
- [Monitoramento](#-monitoramento)
- [Desenvolvimento](#-desenvolvimento)
- [Troubleshooting](#-troubleshooting)
- [Roadmap](#-roadmap)
- [Contribuindo](#-contribuindo)
- [Licença](#-licença)

---

## ✨ Características

### 🎯 Core Features
- ⚡ **Tempo Real**: WebSocket para comunicação bidirecional instantânea
- 🔄 **Event Sourcing**: Kafka Streams para processamento autoritativo de eventos
- 🏆 **Leaderboard Dinâmico**: Ranking em tempo real usando Redis Sorted Sets
- 🤖 **Sistema de Bots**: Bots autônomos para testes de carga
- 🛡️ **Anti-Cheat**: Detecção de speed hacks usando análise de velocidade
- 📊 **Observabilidade**: Métricas Prometheus e logs centralizados

### 🏗️ Arquitetura
- 🔀 **API Gateway**: Rate limiting e roteamento centralizado
- 🎮 **Combat Engine**: Motor de física e colisões server-side
- 🎯 **Matchmaking**: Gerenciamento de sessões e broadcast
- 📈 **Leaderboard**: Sistema de ranking persistente
- 🚨 **Fraud Detection**: Detecção de anomalias em tempo real

---

## 🏛️ Arquitetura

```
┌─────────────────────────────────────────────────────────────────┐
│                         CLIENTE (Browser)                        │
│                         WebSocket Client                         │
└───────────────────────────┬─────────────────────────────────────┘
                            │
                            ▼
┌───────────────────────────────────────────────────────────────────┐
│                      GATEWAY SERVICE (8080)                       │
│              Rate Limiting • Authentication • Routing             │
└───────────────────────────┬───────────────────────────────────────┘
                            │
                            ▼
┌───────────────────────────────────────────────────────────────────┐
│                   MATCHMAKING SERVICE (8081)                      │
│                    WebSocket Handler • STOMP                      │
└──────────┬───────────────────────────────────────┬────────────────┘
           │                                       │
           ▼                                       ▼
    ┌──────────────┐                      ┌──────────────┐
    │    KAFKA     │◄────────────────────►│    REDIS     │
    │   (9092)     │                      │   (6379)     │
    └──────┬───────┘                      └──────┬───────┘
           │                                     │
           │ player-actions                      │ leaderboard
           │ game-state                          │ sorted set
           │ bans                                │
           │                                     │
    ┌──────▼──────────────────────────────┐     │
    │  COMBAT ENGINE SERVICE (8082)       │     │
    │  Kafka Streams • Game Logic         │     │
    │  Physics • Collision • Respawn      │     │
    └──────┬──────────────────────────────┘     │
           │                                     │
           │ game-state                          │
           │                                     │
    ┌──────▼──────────────────────────────┐     │
    │  LEADERBOARD SERVICE (8084)         │◄────┘
    │  Redis ZSet • REST API              │
    └─────────────────────────────────────┘
           
    ┌─────────────────────────────────────┐
    │  FRAUD DETECTOR SERVICE (8085)      │
    │  Speed Hack Detection               │
    └─────────────────────────────────────┘
           
    ┌─────────────────────────────────────┐
    │  BOTS SERVICE (15 réplicas)         │
    │  Automated Testing • Load Gen       │
    └─────────────────────────────────────┘
```

### 🔄 Fluxo de Dados

1. **Cliente** envia movimento via WebSocket → **Gateway**
2. **Gateway** aplica rate limiting → encaminha para **Matchmaking**
3. **Matchmaking** publica evento no Kafka topic `player-actions`
4. **Combat Engine** consome eventos, processa física/colisões
5. **Combat Engine** publica estado autoritativo em `game-state`
6. **Matchmaking** consome `game-state` e faz broadcast para clientes
7. **Leaderboard** consome `game-state` e atualiza Redis
8. **Fraud Detector** monitora `player-actions` e detecta anomalias

---

## 🔧 Pré-requisitos

### Obrigatórios
- **Java 21+** - [Download](https://www.oracle.com/java/technologies/downloads/)
- **Maven 3.8+** - [Download](https://maven.apache.org/download.cgi)
- **Docker 20+** - [Download](https://www.docker.com/get-started)
- **Docker Compose V2** - [Guia](https://docs.docker.com/compose/install/)

### Verificação
```bash
java -version    # Java 21+
mvn -version     # Maven 3.8+
docker --version # Docker 20+
docker compose version # Compose v2.x
```

---

## 🚀 Instalação Rápida

### 1️⃣ Clone o Repositório
```bash
git clone https://github.com/alexanderbs3/arenaforge.git
cd arenaforge/arenaforge-parent
```

### 2️⃣ Build do Projeto
```bash
mvn clean install -DskipTests
```

### 3️⃣ Suba a Infraestrutura
```bash
cd docker

# Subir Kafka e Redis
docker compose up -d zookeeper kafka redis

# Aguardar inicialização (15 segundos)
sleep 15

# Subir serviços principais
docker compose up -d gateway-service matchmaking-service combat-engine-service leaderboard-service fraud-detector-service

# Subir bots
docker compose up -d bots-service
```

### 4️⃣ Verificar Status
```bash
# Ver containers rodando
docker compose ps

# Ver logs em tempo real
docker compose logs -f

# Testar API
curl http://localhost:8084/api/leaderboard
```

### ⚡ Script Automatizado

Salve como `start.sh`:
```bash
#!/bin/bash
echo "🔨 Building projeto..."
mvn clean install -DskipTests

echo "🐳 Subindo infraestrutura..."
cd docker
docker compose up -d zookeeper kafka redis

echo "⏳ Aguardando Kafka e Redis (15s)..."
sleep 15

echo "🚀 Subindo serviços..."
docker compose up -d gateway-service matchmaking-service combat-engine-service leaderboard-service fraud-detector-service

echo "🤖 Subindo bots..."
docker compose up -d bots-service

echo "✅ Sistema iniciado!"
echo "📊 Leaderboard: http://localhost:8084/api/leaderboard"
echo "🔍 Gateway Health: http://localhost:8080/actuator/health"
echo "📝 Ver logs: docker compose logs -f"
```

Execute:
```bash
chmod +x start.sh
./start.sh
```

---

## 📁 Estrutura do Projeto

```
arenaforge/
├── arenaforge-parent/
│   ├── gateway-service/              # API Gateway + Rate Limiting
│   │   ├── src/main/java/com/arenaforge/gateway/
│   │   │   ├── config/
│   │   │   │   ├── RateLimiterConfig.java
│   │   │   │   └── SecurityConfig.java
│   │   │   └── GatewayServiceApplication.java
│   │   ├── src/main/resources/
│   │   │   └── application.yml
│   │   ├── Dockerfile
│   │   └── pom.xml
│   │
│   ├── matchmaking-service/          # WebSocket + STOMP
│   │   ├── src/main/java/com/arenaforge/matchmaking/
│   │   │   ├── config/
│   │   │   │   └── WebSocketConfig.java
│   │   │   ├── handler/
│   │   │   │   └── GameHandler.java
│   │   │   └── MatchmakingServiceApplication.java
│   │   ├── src/main/resources/
│   │   │   └── application.yml
│   │   ├── Dockerfile
│   │   └── pom.xml
│   │
│   ├── combat-engine-service/        # Game Logic + Kafka Streams
│   │   ├── src/main/java/com/arenaforge/combat/
│   │   │   └── CombatEngineApplication.java
│   │   ├── src/main/resources/
│   │   │   └── application.yml
│   │   ├── Dockerfile
│   │   └── pom.xml
│   │
│   ├── leaderboard-service/          # Redis + REST API
│   │   ├── src/main/java/com/arenaforge/leaderboard/
│   │   │   └── LeaderboardServiceApplication.java
│   │   ├── src/main/resources/
│   │   │   └── application.yml
│   │   ├── Dockerfile
│   │   └── pom.xml
│   │
│   ├── fraud-detector-service/       # Anti-Cheat
│   │   ├── src/main/java/com/arenaforge/fraud/
│   │   │   └── FraudDetectorApplication.java
│   │   ├── src/main/resources/
│   │   │   └── application.yml
│   │   ├── Dockerfile
│   │   └── pom.xml
│   │
│   ├── bots-service/                 # Load Testing Bots
│   │   ├── src/main/java/com/arenaforge/bots/
│   │   │   └── BotClient.java
│   │   ├── src/main/resources/
│   │   │   └── application.yml
│   │   ├── Dockerfile
│   │   └── pom.xml
│   │
│   ├── docker/                       # Docker Compose
│   │   ├── docker-compose.yml
│   │   └── prometheus.yml
│   │
│   └── pom.xml                       # Parent POM
│
└── README.md
```

---

## 🎯 Serviços

### 🚪 Gateway Service (Port 8080)
**Responsabilidade**: Ponto de entrada único, rate limiting, roteamento

**Tecnologias**: Spring Cloud Gateway, Redis, Spring Security

**Endpoints**:
- `ws://localhost:8080/ws` - WebSocket para jogo
- `http://localhost:8080/actuator/health` - Health check
- `http://localhost:8080/actuator/prometheus` - Métricas

**Rate Limiting**:
- 100 requisições/minuto por IP
- Burst capacity: 200 requisições

---

### 🎮 Matchmaking Service (Port 8081)
**Responsabilidade**: Gerenciamento de sessões WebSocket, mensageria STOMP

**Tecnologias**: Spring WebSocket, STOMP, Kafka Producer/Consumer

**Fluxo**:
1. Recebe movimentos via `/app/move`
2. Publica em Kafka `player-actions`
3. Consome `game-state` do Combat Engine
4. Faz broadcast via `/topic/positions`

---

### ⚔️ Combat Engine Service (Port 8082)
**Responsabilidade**: Lógica de jogo autoritativa, física, colisões

**Tecnologias**: Kafka Streams, Jackson

**Funcionalidades**:
- ✅ Detecção de colisão (raio 50px)
- ✅ Sistema de dano (20 HP por hit)
- ✅ Respawn automático (5 segundos)
- ✅ Contagem de kills
- ✅ Agregação de estado em tempo real

**Topics**:
- **Consume**: `player-actions`
- **Produce**: `game-state`

---

### 🏆 Leaderboard Service (Port 8084)
**Responsabilidade**: Ranking de jogadores em tempo real

**Tecnologias**: Redis Sorted Sets, Spring Data Redis

**Endpoint**:
```bash
GET /api/leaderboard
```

**Resposta**:
```json
[
  {
    "player": "BOT_1234",
    "kills": 15
  },
  {
    "player": "PLAYER_567",
    "kills": 12
  }
]
```

---

### 🛡️ Fraud Detector Service (Port 8085)
**Responsabilidade**: Detecção de speed hacks e anomalias

**Tecnologias**: Kafka Consumer, Machine Learning (ONNX Runtime)

**Detecção**:
- Calcula velocidade entre movimentos
- Velocidade > 1000 px/s = BAN automático
- Publica bans no topic `bans`

---

### 🤖 Bots Service (15 réplicas)
**Responsabilidade**: Testes de carga, simulação de jogadores

**Comportamento**:
- Movimento aleatório a cada 150ms
- Coordenadas X: 100-900, Y: 100-500
- Cada bot tem ID único `BOT_####`

**Escalar**:
```bash
docker compose up -d --scale bots-service=30
```

---

## 📖 Guia de Uso

### 🎮 Conectar Cliente WebSocket

**JavaScript (Browser)**:
```javascript
const ws = new WebSocket('ws://localhost:8080/ws');

ws.onopen = () => {
    console.log('Conectado ao ArenaForge!');
    
    // Enviar movimento a cada 100ms
    setInterval(() => {
        const move = {
            playerId: 'PLAYER_' + Date.now(),
            x: Math.random() * 1000,
            y: Math.random() * 600
        };
        ws.send(JSON.stringify(move));
    }, 100);
};

ws.onmessage = (event) => {
    const gameState = JSON.parse(event.data);
    console.log('Estado do jogo:', gameState);
    
    // gameState.players contém todos os jogadores
    // gameState.kills contém ranking
};

ws.onerror = (error) => {
    console.error('Erro WebSocket:', error);
};
```

---

### 📊 Consultar Leaderboard

**cURL**:
```bash
curl http://localhost:8084/api/leaderboard | jq
```

**JavaScript**:
```javascript
fetch('http://localhost:8084/api/leaderboard')
    .then(res => res.json())
    .then(data => console.log('Top 10:', data));
```

**Python**:
```python
import requests
response = requests.get('http://localhost:8084/api/leaderboard')
print(response.json())
```

---

### 🔍 Monitorar Kafka

**Ver mensagens do game-state**:
```bash
docker exec -it docker-kafka-1 kafka-console-consumer \
  --bootstrap-server localhost:9092 \
  --topic game-state \
  --from-beginning
```

**Listar tópicos**:
```bash
docker exec -it docker-kafka-1 kafka-topics \
  --list \
  --bootstrap-server localhost:9092
```

**Criar tópico manualmente**:
```bash
docker exec -it docker-kafka-1 kafka-topics \
  --create \
  --topic custom-topic \
  --bootstrap-server localhost:9092 \
  --partitions 3 \
  --replication-factor 1
```

---

### 🗄️ Acessar Redis

```bash
# Entrar no Redis CLI
docker exec -it docker-redis-1 redis-cli

# Ver ranking completo
ZRANGE leaderboard 0 -1 WITHSCORES

# Ver top 10
ZREVRANGE leaderboard 0 9 WITHSCORES

# Ver score de um jogador
ZSCORE leaderboard BOT_1234

# Limpar leaderboard
DEL leaderboard
```

---

## 📊 Monitoramento

### 📈 Métricas Prometheus

**Gateway Metrics**:
```bash
curl http://localhost:8080/actuator/prometheus
```

**Métricas disponíveis**:
- `http_server_requests_seconds` - Latência de requisições
- `jvm_memory_used_bytes` - Uso de memória
- `kafka_producer_record_send_total` - Mensagens enviadas ao Kafka
- `redis_commands_duration_seconds` - Latência do Redis

---

### 📝 Logs

**Ver logs de todos os serviços**:
```bash
docker compose logs -f
```

**Logs de serviço específico**:
```bash
docker compose logs -f combat-engine-service
docker compose logs -f gateway-service
docker compose logs -f fraud-detector-service
```

**Filtrar por palavra-chave**:
```bash
docker compose logs -f | grep ERROR
docker compose logs -f | grep BANIDO
docker compose logs -f | grep "KILL"
```

---

### 📦 Status dos Containers

```bash
# Ver status
docker compose ps

# Ver uso de recursos
docker stats

# Ver rede
docker network ls
docker network inspect docker_default
```

---

## 🛠️ Desenvolvimento

### 🔄 Hot Reload

Para desenvolvimento local sem Docker:

**Terminal 1 - Kafka & Redis**:
```bash
cd docker
docker compose up zookeeper kafka redis
```

**Terminal 2 - Gateway**:
```bash
cd gateway-service
mvn spring-boot:run
```

**Terminal 3 - Matchmaking**:
```bash
cd matchmaking-service
mvn spring-boot:run
```

**Terminal 4 - Combat Engine**:
```bash
cd combat-engine-service
mvn spring-boot:run
```

---

### 🧪 Testes

```bash
# Rodar todos os testes
mvn test

# Testes de um serviço específico
cd gateway-service
mvn test

# Testes de integração
mvn verify

# Coverage
mvn jacoco:report
```

---

### 🏗️ Build Individual

```bash
# Build de um serviço
cd gateway-service
mvn clean package -DskipTests

# Rebuild Docker image
docker compose build gateway-service

# Restart apenas este serviço
docker compose up -d --build gateway-service
```

---

## 🐛 Troubleshooting

### ❌ Erro: "ContainerConfig" KeyError

**Problema**: Docker Compose 1.x incompatível

**Solução**:
```bash
# Instalar Docker Compose V2
sudo apt install docker-compose-plugin

# Usar comando sem hífen
docker compose up -d
```

---

### ❌ Kafka não conecta

**Sintomas**: Serviços não conseguem publicar/consumir

**Soluções**:
```bash
# Verificar se Kafka está rodando
docker compose ps kafka

# Ver logs do Kafka
docker compose logs kafka

# Restart Kafka e Zookeeper
docker compose restart zookeeper kafka

# Aguardar 15s e restartar serviços
sleep 15
docker compose restart combat-engine-service matchmaking-service
```

---

### ❌ Redis Connection Refused

**Soluções**:
```bash
# Verificar Redis
docker exec -it docker-redis-1 redis-cli ping

# Restart Redis
docker compose restart redis

# Verificar logs
docker compose logs redis
```

---

### ❌ Porta já em uso

**Erro**: `Bind for 0.0.0.0:8080 failed: port is already allocated`

**Soluções**:
```bash
# Ver quem está usando a porta
lsof -i :8080

# Matar processo
kill -9 <PID>

# Ou alterar porta no docker-compose.yml
ports:
  - "8090:8080"  # mapeia 8090 externo para 8080 interno
```

---

### ❌ Build falha com "Cannot resolve dependencies"

**Soluções**:
```bash
# Limpar cache Maven
mvn dependency:purge-local-repository

# Forçar update
mvn clean install -U

# Ver dependências
mvn dependency:tree
```

---

## 🗺️ Roadmap

### 🎯 Versão 2.0
- [ ] Sistema de autenticação JWT
- [ ] Persistência de partidas (PostgreSQL)
- [ ] Replays de partidas
- [ ] Chat in-game
- [ ] Sistema de habilidades especiais

### 🎮 Versão 2.5
- [ ] Machine Learning para matchmaking por skill
- [ ] Sistema de clãs/guildas
- [ ] Torneios automatizados
- [ ] Interface web (React)

### 🚀 Versão 3.0
- [ ] Deploy Kubernetes
- [ ] Multi-region
- [ ] GraphQL API
- [ ] Mobile app (React Native)

---

## 🤝 Contribuindo

Contribuições são bem-vindas! Por favor:

1. Fork o projeto
2. Crie uma branch (`git checkout -b feature/NovaFeature`)
3. Commit suas mudanças (`git commit -m 'Add: Nova feature incrível'`)
4. Push para a branch (`git push origin feature/NovaFeature`)
5. Abra um Pull Request

### 📏 Padrões de Código

- Java: seguir Google Java Style Guide
- Commits: usar Conventional Commits
- Testes: mínimo 80% coverage
- Documentação: JavaDoc para classes públicas

---

## 📜 Licença

Este projeto está sob a licença MIT. Veja o arquivo [LICENSE](LICENSE) para mais detalhes.

---

## 👥 Autores

- **Seu Nome** - *Trabalho Inicial* - [GitHub](https://github.com/seu-usuario)

---

## 🙏 Agradecimentos

- Spring Boot Team
- Apache Kafka Community
- Redis Labs
- Docker Inc.

---

<div align="center">

**⭐ Se este projeto te ajudou, dê uma estrela! ⭐**

ArenaForge 

</div># arena-forge
