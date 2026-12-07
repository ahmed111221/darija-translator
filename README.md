# Darija Translator

Jakarta EE 10 REST service on **WildFly** that translates English (or other source text) into Moroccan Darija using Google Gemini. Clients: Chrome Manifest V3 side panel, PHP, Python, and React Native (Expo).

Do **not** commit API keys. Copy `.env.example` to `.env` at the project root. The REST service reads that file at startup, so you do not pass keys on the WildFly command line.

## Architecture

- REST class: `TranslatorResource.translate(...)`
- Base URL: `http://localhost:8080/darija-translator/api`
- Auth: HTTP Basic (`admin` / `admin123` by default, overridable with `TRANSLATOR_USER` / `TRANSLATOR_PASSWORD`)
- LLM: Gemini `gemini-3.1-flash-lite` via `GEMINI_API_KEY`

## Prerequisites

- JDK 17+ (Temurin 21 is fine; the WAR is compiled for Java 17)
- Maven 3.9+ or the included wrapper `rest-service/mvnw`
- Chrome (for the extension)
- PHP (optional web client)
- Python 3.10+ (optional CLI)
- Node.js 18+ (optional Expo app)

## Run the REST service (WildFly)

```bash
cd rest-service
./mvnw wildfly:run
```

Keys come from `../.env` (`GEMINI_API_KEY`, `TRANSLATOR_USER`, `TRANSLATOR_PASSWORD`). Restart WildFly after changing `.env`.

The `wildfly-maven-plugin` downloads WildFly 33 and deploys `darija-translator.war`.

### curl

Unauthorized (expect **401**):

```bash
curl -i "http://localhost:8080/darija-translator/api/translator?text=Hello"
```

Empty text (expect **400**):

```bash
curl -i -u admin:admin123 "http://localhost:8080/darija-translator/api/translator"
```

Successful GET:

```bash
curl -s -u admin:admin123 \
  "http://localhost:8080/darija-translator/api/translator?text=Hello,%20how%20are%20you?"
```

POST JSON:

```bash
curl -s -u admin:admin123 \
  -H "Content-Type: application/json" \
  -d '{"text":"Good morning, my friend"}' \
  http://localhost:8080/darija-translator/api/translator
```

Import [postman/DarijaTranslator.postman_collection.json](postman/DarijaTranslator.postman_collection.json) for the same cases.

## Chrome extension (Manifest V3)

1. Open `chrome://extensions`, enable **Developer mode**.
2. **Load unpacked** → select `chrome-extension/`.
3. Select text on a page, right-click **Translate to Darija**, or click the extension icon.
4. Selected text is copied into the side panel; click **Translate to Darija**.
5. Optional: **Read aloud** uses the browser speech API.

Default API URL: `http://localhost:8080/darija-translator/api/translator`.

## PHP client

```bash
php -S localhost:8000 -t clients/php
```

Open http://localhost:8000

## Python client

```bash
python3 -m venv .venv
source .venv/bin/activate
pip install -r clients/python/requirements.txt
python clients/python/translate.py "Hello, how are you?"
```

## React Native (Expo)

```bash
cd clients/mobile
npm install
npx expo start
```

On the **Android emulator**, the API host must be `10.0.2.2` (already the default). On a physical device, use your computer’s LAN IP and ensure WildFly is reachable.

## UML

- [docs/class-diagram.md](docs/class-diagram.md)
- [docs/deployment-diagram.md](docs/deployment-diagram.md)
- [docs/use-case-and-sequence.md](docs/use-case-and-sequence.md)
- [docs/demo-script.md](docs/demo-script.md) — outline for the 5-minute demo video

## Project layout

```
rest-service/          Jakarta REST WAR + WildFly Maven plugin
chrome-extension/      Manifest V3 side panel + context menu
clients/php/
clients/python/
clients/mobile/        Expo app
postman/
docs/
```
# darija-translator
