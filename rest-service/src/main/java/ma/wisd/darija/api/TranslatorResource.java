package ma.wisd.darija.api;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import ma.wisd.darija.dto.ErrorResponse;
import ma.wisd.darija.dto.TranslationRequest;
import ma.wisd.darija.dto.TranslationResponse;
import ma.wisd.darija.service.GeminiTranslationService;

@Path("/translator")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("user")
public class TranslatorResource {

    @Inject
    GeminiTranslationService translationService;

    @GET
    public Response translate(@QueryParam("text") String text) {
        return translateText(text);
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response translate(TranslationRequest request) {
        String text = request == null ? null : request.getText();
        return translateText(text);
    }

    private Response translateText(String text) {
        if (text == null || text.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("Parameter 'text' is required"))
                    .build();
        }
        try {
            String translation = translationService.translate(text.trim());
            return Response.ok(new TranslationResponse(text.trim(), translation)).build();
        } catch (IllegalStateException e) {
            return Response.status(Response.Status.SERVICE_UNAVAILABLE)
                    .entity(new ErrorResponse(e.getMessage()))
                    .build();
        } catch (Exception e) {
            String message = e.getMessage() == null ? "Translation failed" : e.getMessage();
            if (message.contains("503") || message.contains("429") || message.contains("busy")) {
                message = "Gemini is busy. Please try again.";
            } else if (message.length() > 120) {
                message = "Translation failed. Please try again.";
            }
            return Response.status(Response.Status.BAD_GATEWAY)
                    .entity(new ErrorResponse(message))
                    .build();
        }
    }
}
