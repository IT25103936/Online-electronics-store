package com.sliit.ecommerce.config;

import org.modelmapper.ModelMapper;

public class ModelMapperConfig {

    private static ModelMapper instance;

    private ModelMapperConfig() {}

    public static ModelMapper getInstance() {

        if (instance == null) {
            instance = new ModelMapper();
        }

        return instance;
    }
}