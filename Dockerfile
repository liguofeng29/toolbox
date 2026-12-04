# Cloud Run で動かすコンテナ（doc/deployment.md）。
# jar は GitHub Actions で先にビルドしておく（./gradlew build）。ここでは JRE だけのイメージに入れて起動するだけ。
FROM eclipse-temurin:21-jre

# root ではない利用者で実行する
RUN useradd --system --no-create-home app
USER app

WORKDIR /app
COPY build/libs/toolbox.jar app.jar

# Cloud Run が渡すポート番号（PORT）は application.yml で読む。
# ヒープはコンテナのメモリの 75% までにする（残りはスレッドやクラスの情報などに使う）
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
