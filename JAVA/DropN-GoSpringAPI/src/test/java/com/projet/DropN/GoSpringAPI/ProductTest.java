package com.projet.DropN.GoSpringAPI;

import com.projet.DropN.GoSpringAPI.entity.Product;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ProductTest {

    @Test
    void testProductSettersAndGetters() {
        Product p = new Product();
        p.setBarcode("1234567890");
        p.setName("name");
        p.setImageUrl("url");
        p.setIngredients("ingredients");
        p.setPackaging("packaging");

        assertEquals("1234567890", p.getBarcode());
        assertEquals("name", p.getName());
        assertEquals("url", p.getImageUrl());
        assertEquals("ingredients", p.getIngredients());
        assertEquals("packaging", p.getPackaging());
    }
}