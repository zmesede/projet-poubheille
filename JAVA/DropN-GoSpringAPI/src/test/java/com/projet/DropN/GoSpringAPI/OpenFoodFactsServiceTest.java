package com.projet.DropN.GoSpringAPI;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.projet.DropN.GoSpringAPI.controller.ProductDTO;
import com.projet.DropN.GoSpringAPI.repository.ProductRepository;
import com.projet.DropN.GoSpringAPI.service.OpenFoodFactsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OpenFoodFactsServiceTest {

    @Mock
    private WebClient.Builder webClientBuilder;

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;

    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @Mock
    private ProductRepository productRepository;

    private ObjectMapper objectMapper;
    private OpenFoodFactsService service;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();

        // Création d'une version modifiée du service qui utilise nos mocks
        service = new OpenFoodFactsService(productRepository) {
            @Override
            protected WebClient createWebClient() {
                return webClient;
            }
        };
    }

    // Test avec un produit complet
    @Test
    void testGetProductByBarcodeComplete() {
        // Création d'un JSON de réponse simulé
        String responseJson = createCompleteProductJson();

        // Configuration du mock pour retourner notre JSON
        when(responseSpec.bodyToMono(String.class)).thenReturn(Mono.just(responseJson));

        // Appel de la méthode à tester
        Mono<ProductDTO> result = service.getProductByBarcode("3017620422003");

        // Vérification du résultat
        StepVerifier.create(result)
                .expectNextMatches(productDTO ->
                        "Nutella".equals(productDTO.getName()) &&
                                "http://example.com/nutella.jpg".equals(productDTO.getImageUrl()) &&
                                "Sucre, huile de palme, noisettes 13%, cacao maigre 7.4%".equals(productDTO.getIngredients()) &&
                                "Pot en verre".equals(productDTO.getPackaging())
                )
                .verifyComplete();
    }

    // Test avec un produit partiellement renseigné (sans ingrédients et packaging)
    @Test
    void testGetProductByBarcodePartial() {
        // Création d'un JSON de réponse simulé avec données partielles
        String responseJson = createPartialProductJson();

        // Configuration du mock pour retourner notre JSON
        when(responseSpec.bodyToMono(String.class)).thenReturn(Mono.just(responseJson));

        // Appel de la méthode à tester
        Mono<ProductDTO> result = service.getProductByBarcode("3017620422003");

        // Vérification du résultat
        StepVerifier.create(result)
                .expectNextMatches(productDTO ->
                        "Nutella".equals(productDTO.getName()) &&
                                "http://example.com/nutella.jpg".equals(productDTO.getImageUrl()) &&
                                "Ingrédients non disponibles".equals(productDTO.getIngredients()) &&
                                "Packaging non disponible".equals(productDTO.getPackaging())
                )
                .verifyComplete();
    }

    // Test avec une réponse ne contenant pas de nœud product
    @Test
    void testGetProductByBarcodeNoProduct() {
        // Création d'un JSON de réponse sans produit
        String responseJson = "{ \"status\": 0, \"status_verbose\": \"product not found\" }";

        // Configuration du mock pour retourner notre JSON
        when(responseSpec.bodyToMono(String.class)).thenReturn(Mono.just(responseJson));

        // Appel de la méthode à tester
        Mono<ProductDTO> result = service.getProductByBarcode("invalid-barcode");

        // Vérification du résultat (devrait être null)
        StepVerifier.create(result)
                .expectNextMatches(productDTO -> productDTO == null)
                .verifyComplete();
    }

    // Test avec une exception pendant le parsing JSON
    @Test
    void testGetProductByBarcodeWithException() {
        // Création d'un JSON invalide qui causera une exception
        String invalidJson = "{ this is not valid JSON }";

        // Configuration du mock pour retourner notre JSON invalide
        when(responseSpec.bodyToMono(String.class)).thenReturn(Mono.just(invalidJson));

        // Appel de la méthode à tester
        Mono<ProductDTO> result = service.getProductByBarcode("3017620422003");

        // Vérification du résultat (devrait être null à cause de l'exception)
        StepVerifier.create(result)
                .expectNextMatches(productDTO -> productDTO == null)
                .verifyComplete();
    }

    // Méthode utilitaire pour créer un JSON de produit complet
    private String createCompleteProductJson() {
        try {
            ObjectNode rootNode = objectMapper.createObjectNode();
            ObjectNode productNode = objectMapper.createObjectNode();

            productNode.put("product_name", "Nutella");
            productNode.put("image_url", "http://example.com/nutella.jpg");
            productNode.put("ingredients_text", "Sucre, huile de palme, noisettes 13%, cacao maigre 7.4%");
            productNode.put("packaging", "Pot en verre");

            rootNode.set("product", productNode);

            return objectMapper.writeValueAsString(rootNode);
        } catch (Exception e) {
            return "{}";
        }
    }

    // Méthode utilitaire pour créer un JSON de produit partiel
    private String createPartialProductJson() {
        try {
            ObjectNode rootNode = objectMapper.createObjectNode();
            ObjectNode productNode = objectMapper.createObjectNode();

            productNode.put("product_name", "Nutella");
            productNode.put("image_url", "http://example.com/nutella.jpg");
            // Pas d'ingrédients ni de packaging

            rootNode.set("product", productNode);

            return objectMapper.writeValueAsString(rootNode);
        } catch (Exception e) {
            return "{}";
        }
    }

    // Classe interne pour étendre OpenFoodFactsService et remplacer la création de WebClient
    abstract class TestOpenFoodFactsService extends OpenFoodFactsService {
        public TestOpenFoodFactsService(ProductRepository productRepository) {
            super(productRepository);
        }

        @Override
        protected WebClient createWebClient() {
            return webClient;
        }
    }

    @Test
    void testSaveProductDoesNotThrow() {
        ProductDTO dto = new ProductDTO("name", "image", "ingredients", "packaging");
        assertDoesNotThrow(() -> service.saveProduct(dto, "123"));

        verify(productRepository).save(argThat(product ->
                product.getBarcode().equals("123") &&
                        product.getName().equals("name") &&
                        product.getImageUrl().equals("image") &&
                        product.getIngredients().equals("ingredients") &&
                        product.getPackaging().equals("packaging")
        ));
    }
}
