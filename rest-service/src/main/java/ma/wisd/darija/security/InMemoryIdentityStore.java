package ma.wisd.darija.security;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.security.enterprise.credential.UsernamePasswordCredential;
import jakarta.security.enterprise.identitystore.CredentialValidationResult;
import jakarta.security.enterprise.identitystore.IdentityStore;
import ma.wisd.darija.config.AppSettings;

import java.util.Set;

@ApplicationScoped
public class InMemoryIdentityStore implements IdentityStore {

    @Override
    public CredentialValidationResult validate(jakarta.security.enterprise.credential.Credential credential) {
        if (!(credential instanceof UsernamePasswordCredential userPassword)) {
            return CredentialValidationResult.NOT_VALIDATED_RESULT;
        }

        String expectedUser = AppSettings.get("TRANSLATOR_USER", "admin");
        String expectedPassword = AppSettings.get("TRANSLATOR_PASSWORD", "admin123");

        if (expectedUser.equals(userPassword.getCaller())
                && userPassword.getPassword().compareTo(expectedPassword)) {
            return new CredentialValidationResult(userPassword.getCaller(), Set.of("user"));
        }
        return CredentialValidationResult.INVALID_RESULT;
    }
}
