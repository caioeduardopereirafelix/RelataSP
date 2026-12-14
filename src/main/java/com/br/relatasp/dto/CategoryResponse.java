package com.br.relatasp.dto;

import com.br.relatasp.model.Category;

public record CategoryResponse(String code, String name) {

    public static CategoryResponse from(Category category) {
        return new CategoryResponse(category.getCode(), category.getName());
    }
}
