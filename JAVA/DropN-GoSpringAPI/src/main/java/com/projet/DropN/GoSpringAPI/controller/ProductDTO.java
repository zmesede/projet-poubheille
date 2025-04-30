    package com.projet.DropN.GoSpringAPI.controller;

    import lombok.AllArgsConstructor;
    import lombok.Data;

    @Data
    @AllArgsConstructor
    public class ProductDTO {
        private String name;
        private String imageUrl;
        private String ingredients;
        private String packaging;
    }
