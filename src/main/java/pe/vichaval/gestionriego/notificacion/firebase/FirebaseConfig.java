package pe.vichaval.gestionriego.notificacion.firebase;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.FirebaseMessaging;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FirebaseConfig {

    @Bean
    @Conditional(FirebaseEnabledCondition.class)
    FirebaseApp firebaseApp(
            @Value("${vichayal.firebase.project-id}") String projectId,
            @Value("${FIREBASE_SERVICE_ACCOUNT_JSON:}") String serviceAccountJson
    ) throws IOException {

        if (!FirebaseApp.getApps().isEmpty()) {
            return FirebaseApp.getInstance();
        }

        GoogleCredentials credentials;

        if (serviceAccountJson != null
                && !serviceAccountJson.isBlank()) {

            byte[] decoded =
                    Base64.getDecoder()
                            .decode(serviceAccountJson);

            credentials =
                    GoogleCredentials.fromStream(
                            new ByteArrayInputStream(
                                    decoded
                            )
                    );

        } else {

            credentials =
                    GoogleCredentials
                            .getApplicationDefault();
        }

        FirebaseOptions options =
                FirebaseOptions.builder()
                        .setCredentials(credentials)
                        .setProjectId(projectId)
                        .build();

        return FirebaseApp.initializeApp(options);
    }

    @Bean
    @Conditional(FirebaseEnabledCondition.class)
    FirebaseMessaging firebaseMessaging(
            FirebaseApp app
    ) {
        return FirebaseMessaging.getInstance(app);
    }
}