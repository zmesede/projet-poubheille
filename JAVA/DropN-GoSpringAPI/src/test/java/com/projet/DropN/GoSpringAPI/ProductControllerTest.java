package com.projet.DropN.GoSpringAPI;

import com.projet.DropN.GoSpringAPI.controller.ProductController;
import com.projet.DropN.GoSpringAPI.controller.ProductDTO;
import com.projet.DropN.GoSpringAPI.entity.Product;
import com.projet.DropN.GoSpringAPI.repository.ProductRepository;
import com.projet.DropN.GoSpringAPI.service.MQTTService;
import com.projet.DropN.GoSpringAPI.service.OpenFoodFactsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private OpenFoodFactsService openFoodFactsService;

    @Mock
    private MQTTService mqttService;

    @InjectMocks
    private ProductController productController;

    @BeforeEach
    void setUp() {
        // Pas besoin de MockitoAnnotations.openMocks(this) avec @ExtendWith(MockitoExtension.class)
    }

    @Test
    void testGetProductFromDatabase() {
        // Préparation
        String barcode = "3017620422003"; // Exemple: Nutella
        Product product = new Product();
        product.setBarcode(barcode);
        product.setName("Nutella");
        product.setImageUrl("http://image.url");
        product.setIngredients("Sucre, huile de palme, noisettes, cacao maigre");
        product.setPackaging("Pot en verre");

        when(productRepository.findById(barcode)).thenReturn(Optional.of(product));
        doNothing().when(mqttService).publish(anyString(), any(ProductDTO.class));

        // Exécution
        Mono<ProductDTO> result = productController.getProduct(barcode);

        // Vérification
        StepVerifier.create(result)
                .expectNextMatches(dto ->
                        dto.getName().equals("Nutella") &&
                                dto.getImageUrl().equals("http://image.url") &&
                                dto.getIngredients().equals("Sucre, huile de palme, noisettes, cacao maigre") &&
                                dto.getPackaging().equals("Pot en verre")
                )
                .verifyComplete();

        verify(mqttService).publish(eq(barcode), any(ProductDTO.class));
    }

    @Test
    void testGetProductFromOpenFoodFacts() {
        // Préparation
        String barcode = "3017620422003"; // Exemple: Nutella
        ProductDTO dto = new ProductDTO("Nutella", "http://image.url",
                "Sucre, huile de palme, noisettes, cacao maigre", "Pot en verre");

        when(productRepository.findById(barcode)).thenReturn(Optional.empty());
        when(openFoodFactsService.getProductByBarcode(barcode)).thenReturn(Mono.just(dto));
        doNothing().when(openFoodFactsService).saveProduct(any(ProductDTO.class), anyString());

        // Exécution
        Mono<ProductDTO> result = productController.getProduct(barcode);

        // Vérification
        StepVerifier.create(result)
                .expectNextMatches(resultDto ->
                        resultDto.getName().equals("Nutella") &&
                                resultDto.getImageUrl().equals("http://image.url")
                )
                .verifyComplete();

        verify(openFoodFactsService).saveProduct(any(ProductDTO.class), eq(barcode));
    }

    @Test
    void testGetBinStatus() {
        // Préparation
        when(mqttService.getLastMessage()).thenReturn("La poubelle est pleine");

        // Exécution
        Mono<String> result = productController.getBinStatus();

        // Vérification
        StepVerifier.create(result)
                .expectNext("La poubelle est pleine")
                .verifyComplete();
    }

    @Test
    void testBaseControllerPing() {
        // Préparation
        ProductController.BaseController baseController = productController.new BaseController();

        // Exécution
        String result = baseController.ping();

        // Vérification
        assertEquals("pong", result);
    }
}