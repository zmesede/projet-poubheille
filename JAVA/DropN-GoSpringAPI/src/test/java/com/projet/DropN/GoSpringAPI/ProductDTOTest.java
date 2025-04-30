package com.projet.DropN.GoSpringAPI;

import com.projet.DropN.GoSpringAPI.controller.ProductDTO;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ProductDTOTest {

    @Test
    void testDTOConstructorAndGetters() {
        ProductDTO dto = new ProductDTO("nom", "img", "ing", "pack");
        assertEquals("nom", dto.getName());
        assertEquals("img", dto.getImageUrl());
        assertEquals("ing", dto.getIngredients());
        assertEquals("pack", dto.getPackaging());
    }
}