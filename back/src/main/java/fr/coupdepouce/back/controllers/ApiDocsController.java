package fr.coupdepouce.back.controllers;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// Doc de l'API avec Scalar : la page charge Scalar depuis son CDN et lit /v3/api-docs.
// Disponible seulement quand springdoc.api-docs.enabled vaut true (profil dev).
@Hidden
@RestController
@ConditionalOnProperty(name = "springdoc.api-docs.enabled", havingValue = "true")
public class ApiDocsController {

    private static final String SCALAR_PAGE = """
        <!doctype html>
        <html lang="fr">
        <head>
            <meta charset="utf-8">
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <title>Coup de pouce · API</title>
        </head>
        <body>
            <script id="api-reference" data-url="/v3/api-docs"></script>
            <script src="https://cdn.jsdelivr.net/npm/@scalar/api-reference@1.73.1"></script>
        </body>
        </html>
        """;

    @GetMapping(value = "/scalar", produces = MediaType.TEXT_HTML_VALUE)
    public String scalar() {
        return SCALAR_PAGE;
    }
}
