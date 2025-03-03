package com.projet.DropN.GoSpringAPI;

import com.projet.DropN.GoSpringAPI.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, String> {
}
