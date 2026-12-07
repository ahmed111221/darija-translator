# Deployment diagram

Nœuds physiques et artefacts du projet Darija Translator.

```mermaid
flowchart TB
    subgraph clientNode ["Workstation / device"]
        Chrome["<<device>> Chrome\nManifest V3 side panel"]
        PhpProc["<<executionEnvironment>> PHP 8\n:8000"]
        PyGui["<<executionEnvironment>> Python 3 + Tkinter\ngui.py"]
        Expo["<<device>> iOS Simulator / Expo Go"]
        HttpTools["curl / Postman"]
        PhpWar["index.php"]
        PhpProc --- PhpWar
    end

    subgraph serverNode ["Application server"]
        WF["<<executionEnvironment>> WildFly 33\nHTTP :8080"]
        WAR["<<artifact>> darija-translator.war"]
        WF --- WAR
        WAR --- TR["TranslatorResource /api/translator"]
        WAR --- AUTH["BasicAuthenticationFilter"]
        WAR --- GEM["GeminiTranslationService"]
    end

    subgraph cloud ["Google Cloud"]
        Gemini["<<artifact>> Gemini generateContent\nflash-lite models"]
    end

    Chrome -->|"HTTP GET + Username/Password"| TR
    PhpProc -->|"HTTP GET"| TR
    PyGui -->|"HTTP GET"| TR
    Expo -->|"HTTP GET localhost:8080"| TR
    HttpTools -->|"HTTP Basic or headers"| TR
    AUTH --> TR
    TR --> GEM
    GEM -->|"HTTPS"| Gemini
```

## Correspondance des nœuds

| Nœud | Artefact / process |
|---|---|
| Chrome | `chrome-extension/` (side panel, context menu) |
| PHP | `clients/php/index.php` via `php -S localhost:8000` |
| Python | `clients/python/gui.py` (UI) et `translate.py` (CLI) |
| Mobile | `clients/mobile/` Expo Go sur Device Hub / iOS |
| WildFly | `rest-service/target/darija-translator.war` |
| Gemini | API Google, clé lue depuis `.env` |
