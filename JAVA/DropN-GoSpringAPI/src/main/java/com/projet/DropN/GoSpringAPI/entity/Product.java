package com.projet.DropN.GoSpringAPI.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Product {

    @Id
    private String barcode; // Code-barres (clé primaire)

    private String name; // Nom du produit
    private String imageUrl; // URL de l'image
    @Column(length = 1000) // Pour éviter les problèmes de taille
    private String ingredients; // Ingrédients
    private String packaging; // Type de packaging
}
