package com.example.ledger.personal;

import jakarta.validation.constraints.NotBlank;

public class CategoryForm {

    @NotBlank(message = "{validation.categoryName.required}")
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
