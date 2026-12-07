# Class diagram

Structure du service REST Jakarta EE (`ma.wisd.darija`) et des clients.

```mermaid
classDiagram
    class RestApplication {
        <<Application>>
        +/api
    }

    class TranslatorResource {
        -GeminiTranslationService translationService
        +translate(text) Response
        +translate(request) Response
    }

    class GeminiTranslationService {
        -HttpClient httpClient
        -List~String~ MODELS
        +translate(sourceText) String
        -call(model, apiKey, body) HttpResponse
        -extractText(body) String
    }

    class AppSettings {
        <<utility>>
        +get(key, fallbacks) String
        -loadDotEnv() Map
    }

    class BasicAuthenticationFilter {
        <<ContainerRequestFilter>>
        -InMemoryIdentityStore identityStore
        +filter(requestContext) void
    }

    class InMemoryIdentityStore {
        <<IdentityStore>>
        +validate(credential) CredentialValidationResult
    }

    class CorsFilter {
        <<ContainerResponseFilter>>
        +filter(req, res) void
    }

    class OptionsPreflightFilter {
        <<ContainerRequestFilter>>
        +filter(requestContext) void
    }

    class TranslationRequest {
        +String text
    }

    class TranslationResponse {
        +String source
        +String translation
    }

    class ErrorResponse {
        +String error
    }

    class ChromeSidePanel {
        +translate() void
        +speak() void
    }

    class PhpIndex {
        +POST text
    }

    class PythonTranslate {
        +translate(text, url, user, password) String
    }

    class PythonGui {
        +on_translate() void
        -_call_api(text) void
    }

    class MobileApp {
        +translate() void
        +speak() void
    }

    RestApplication --> TranslatorResource : registers
    TranslatorResource --> GeminiTranslationService : uses
    TranslatorResource --> TranslationRequest
    TranslatorResource --> TranslationResponse
    TranslatorResource --> ErrorResponse
    GeminiTranslationService --> AppSettings : GEMINI_API_KEY
    BasicAuthenticationFilter --> InMemoryIdentityStore : validate
    InMemoryIdentityStore --> AppSettings : user / password
    ChromeSidePanel ..> TranslatorResource : HTTP GET
    PhpIndex ..> TranslatorResource : HTTP GET
    PythonGui --> PythonTranslate
    PythonTranslate ..> TranslatorResource : HTTP GET
    MobileApp ..> TranslatorResource : HTTP GET
```
