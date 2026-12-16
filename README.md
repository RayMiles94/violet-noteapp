# Violet Notes

Angular -> gateway :8080 -> user-service :8081, note-service :8082, comment-service :8083 (found through Eureka :8761).
Blocking a user publishes to the Kafka topic `blocks`; note and comment services consume it and hide content both ways.

**About Zuul:** Spring Cloud removed Zuul in 2020, so the gateway uses Spring Cloud Gateway, its replacement.

## Requirements
JDK 25, Maven 3.9+, Docker with Compose, Node.js (current LTS).

## Run
1. Database and queue: `docker compose up -d`
2. Build: `mvn clean package -DskipTests`
3. Start each in its own terminal, Eureka first:

        java -jar eureka-server/target/eureka-server-1.0.jar
        java -jar user-service/target/user-service-1.0.jar
        java -jar note-service/target/note-service-1.0.jar
        java -jar comment-service/target/comment-service-1.0.jar
        java -jar gateway/target/gateway-1.0.jar

4. Frontend: `cd frontend && npm install && npm start`, then open http://localhost:4200

Allow about 30 seconds for services to register in Eureka (a 503 before that is normal).

## API
| Method | Path | Login |
|---|---|---|
| POST | /api/auth/register, /api/auth/login | no |
| GET | /api/users/me | yes |
| PUT | /api/users/{name}/follow or block ?on=true/false | yes |
| GET / POST | /api/notes | POST only |
| POST | /api/notes/{id}/react?vote=1 or -1 | yes |
| GET / POST | /api/comments (?noteId=) | POST only |

## Limits (development setup)
Set `APP_SECRET` (same value for gateway and user-service) and change the database passwords before any deployment.
Block events are not sent through an outbox, so one can be lost if Kafka is down. No automated tests.

## start the app
`
./start_microservice.sh
tail -f logs/*.log          # follow the logs (Ctrl+C only stops tail)
./stop_microservice.sh      # stop everything
`