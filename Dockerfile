# syntax=docker/dockerfile:1
# 多階段建置：
#   stage 1（build）  有 JDK + Maven，負責把程式編譯成 jar      → 很大，但用完就丟
#   stage 2（runtime）只有 JRE + jar，真正拿去跑的 image          → 小、攻擊面少

# ---------- stage 1：編譯 ----------
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app

# 先只複製 Maven 設定並下載依賴：pom.xml 沒改時，這一層會直接用快取，不用每次重新下載
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN --mount=type=cache,target=/root/.m2 ./mvnw -B -q dependency:go-offline

# 再複製原始碼並打包；測試交給 CI（Testcontainers 需要 Docker，build 環境裡沒有）
COPY src src
RUN --mount=type=cache,target=/root/.m2 ./mvnw -B -q package -DskipTests \
    && cp target/*.jar app.jar

# ---------- stage 2：執行 ----------
FROM eclipse-temurin:25-jre
WORKDIR /app

# curl 給 healthcheck 用（JRE image 預設沒有）
RUN apt-get update && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

# 不用 root 執行：程式被攻破時，攻擊者拿到的權限比較小
RUN useradd --system --uid 1001 spring
USER spring

COPY --from=build /app/app.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
