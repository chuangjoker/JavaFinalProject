package com.example.ledger.group;

import jakarta.validation.constraints.NotBlank;

public class GroupForm {

    @NotBlank(message = "{validation.groupName.required}")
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
