package com.projet.DropN.GoSpringAPI.controller;

import com.projet.DropN.GoSpringAPI.entity.Product;
import com.projet.DropN.GoSpringAPI.repository.ProductRepository;
import com.projet.DropN.GoSpringAPI.service.MQTTService;
import com.projet.DropN.GoSpringAPI.service.OpenFoodFactsService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Optional;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductRepository productRepository;
    private final OpenFoodFactsService openFoodFactsService;
    private final MQTTService mqttService;

    public ProductController(ProductRepository productRepository, OpenFoodFactsService openFoodFactsService, MQTTService mqttService) {
        this.productRepository = productRepository;
        this.openFoodFactsService = openFoodFactsService;
        this.mqttService= mqttService;
    }

    // Récupérer un produit par code-barres depuis la base ou Open Food Facts
    @GetMapping("/{barcode}")
    public Mono<ProductDTO> getProduct(@PathVariable String barcode) {
        Optional<Product> product = productRepository.findById(barcode);
        if (product.isPresent()) {
            Product p = product.get();
            mqttService.publish(barcode, new ProductDTO(p.getName(), p.getImageUrl(), p.getIngredients(), p.getPackaging()));
            return Mono.just(new ProductDTO(p.getName(), p.getImageUrl(), p.getIngredients(), p.getPackaging()));
        } else {
            return openFoodFactsService.getProductByBarcode(barcode)
                    .doOnNext(dto -> openFoodFactsService.saveProduct(dto, barcode));
        }
    }
    @RestController
    @RequestMapping("")
    public class BaseController {
        @GetMapping(value = "")
        @ResponseBody
        public String ping() {
            return "pong";
        }
    }
    @GetMapping("/status")
    public Mono<String> getBinStatus() {
        return Mono.just(mqttService.getLastMessage());
    }

}
