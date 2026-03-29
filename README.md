# gRPC Kotlin Chat Application Challenge

A real-time, bi-directional chat application built with Spring Boot, pure Kotlin Coroutines, gRPC, and PostgreSQL.

## 🏗 Design Decisions
- **Kotlin Coroutines (`Flow` / `SharedFlow`)**: Instead of relying exclusively on outdated `StreamObserver` callbacks common in standard Java gRPC designs, this project idiotmatically utilizes Kotlin Coroutines. `MutableSharedFlow` handles broadcasting messages concurrently to all active streaming clients without thread blocking or complex callback chains.
- **Separation of Concerns**: The Client and Server are cleanly decoupled into independent Gradle projects (`chat-client` and `chat-server`). This makes it significantly easier to test, dockerize them individually, or swap out the console client for a React/Next.js frontend in the future.
- **Spring Boot gRPC Integration**: Leveraged the `net.devh` spring-boot-starter for automated gRPC server lifecycle management rather than manually binding Netty.
- **Database Independence (JPA)**: Entity models run purely on Spring Data JPA with a PostgreSQL dialect for robust scaling and persistent data retention.

## 🚀 How to Run

### 1. Prerequisites
- Java 17+
- A PostgreSQL instance running on `localhost:5432` 

*Alternatively, you can just use the provided `docker-compose.yml` to effortlessly spin up a Postgres database!*
```bash
cd chat-server
docker-compose up -d
```

### 2. Start the gRPC Server
Open a terminal and start the chat server:
```bash
cd chat-server
./gradlew bootRun
```
The server will boot up and immediately listen for gRPC connections on port `9090`.

### 3. Start a Chat Client
Open a second terminal and start a client instance (we recommend using plain console to avoid Gradle logs hiding your messages):
```bash
cd chat-client
./gradlew run -q --console=plain
```
It will prompt you to enter a username to join the chat system. 

### 4. Start Multiple Clients
You can open as many terminals as you like, run the `chat-client` command, and log in with different usernames. Any message sent from one terminal will instantly and accurately broadcast in real-time to all other connected clients across the server!
