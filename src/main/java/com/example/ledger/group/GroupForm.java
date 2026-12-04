package com.example.ledger.group;

import jakarta.validation.constraints.NotBlank;

public class GroupForm {

    @NotBlank(message = "請輸入群組名稱")
    private String name;

    private boolean household;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isHousehold() {
        return household;
    }

    public void setHousehold(boolean household) {
        this.household = household;
    }
}
