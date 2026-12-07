package ma.wisd.darija.dto;

public class TranslationResponse {

    private String source;
    private String translation;

    public TranslationResponse() {
    }

    public TranslationResponse(String source, String translation) {
        this.source = source;
        this.translation = translation;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getTranslation() {
        return translation;
    }

    public void setTranslation(String translation) {
        this.translation = translation;
    }
}
