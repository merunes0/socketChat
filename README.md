# Socket Chat 

## Based on
Tutorial by **Nam Ha Minh** (codejava.net, 2019)  
[How to Create a Chat Console Application in Java using Socket](https://www.codejava.net/java-se/networking/how-to-create-a-chat-console-application-in-java-using-socket)

## Tech Stack
- Java 17+
- Gradle
- PostgreSQL
- HikariCP

## Quick Start

```bash
# Start server
./gradlew run --args="port"

# Start client (new terminal)
java -cp "build/classes/java/main:$(find ~/.gradle/caches -name '*.jar' | tr '\n' ':')" org.example.client.ChatClient localhost port
