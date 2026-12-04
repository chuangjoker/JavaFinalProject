package com.example.ledger.personal;

import jakarta.validation.constraints.NotBlank;

public class CategoryForm {

    @NotBlank(message = "請輸入分類名稱")
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
