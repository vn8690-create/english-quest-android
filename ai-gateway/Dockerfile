FROM gradle:8.8-jdk21 AS build
WORKDIR /app
COPY . .
RUN gradle :ai-gateway:installDist --no-daemon

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/ai-gateway/build/install/ai-gateway ./
ENV PORT=8080
EXPOSE 8080
# Set GEMINI_API_KEY via Google Cloud Secret Manager / runtime environment ONLY
ENTRYPOINT ["/app/bin/ai-gateway"]
