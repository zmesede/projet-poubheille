package com.projet.DropN.GoSpringAPI;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OpenFoodFactsServiceTest {

    @Test
    void testSaveProductDoesNotThrow() {
        ProductRepository mockRepo = mock(ProductRepository.class);
        OpenFoodFactsService service = new OpenFoodFactsService(mockRepo);
        ProductDTO dto = new ProductDTO("name", "image", "ingredients", "packaging");
        assertDoesNotThrow(() -> service.saveProduct(dto, "123"));
    }
}