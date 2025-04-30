package com.projet.DropN.GoSpringAPI.service;

import com.projet.DropN.GoSpringAPI.entity.Product;
import com.projet.DropN.GoSpringAPI.repository.ProductRepository;
import com.projet.DropN.GoSpringAPI.controller.ProductDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class OpenFoodFactsService {

    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    private final ProductRepository productRepository;

    public OpenFoodFactsService(ProductRepository productRepository) {
        this.webClient = createWebClient();
        this.objectMapper = new ObjectMapper();
        this.productRepository = productRepository;
    }

    protected WebClient createWebClient() {
        return WebClient.builder().baseUrl("https://world.openfoodfacts.org/api/v2").build();
    }

    public Mono<ProductDTO> getProductByBarcode(String barcode) {
        return webClient.get()
                .uri("/product/{barcode}.json", barcode)
                .retrieve()
                .bodyToMono(String.class)
                .map(json -> {
                    try {
                        JsonNode root = objectMapper.readTree(json);
                        JsonNode productNode = root.get("product");

                        if (productNode == null) {
                            return null;
                        }

                        return new ProductDTO(
                                productNode.get("product_name").asText(),
                                productNode.get("image_url").asText(),
                                productNode.has("ingredients_text") ? productNode.get("ingredients_text").asText() : "Ingrédients non disponibles",
                                productNode.has("packaging") ? productNode.get("packaging").asText() : "Packaging non disponible"
                        );

                    } catch (Exception e) {
                        e.printStackTrace();
                        return null;
                    }
                });
    }

    public void saveProduct(ProductDTO dto, String barcode) {
        Product product = new Product();
        product.setBarcode(barcode);
        product.setName(dto.getName());
        product.setImageUrl(dto.getImageUrl());
        product.setIngredients(dto.getIngredients());
        product.setPackaging(dto.getPackaging());
        productRepository.save(product);

    }
}
