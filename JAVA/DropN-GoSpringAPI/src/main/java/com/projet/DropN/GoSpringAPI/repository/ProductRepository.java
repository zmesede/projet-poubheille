package com.projet.DropN.GoSpringAPI.repository;

import com.projet.DropN.GoSpringAPI.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, String> {
}
