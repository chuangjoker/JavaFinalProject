package com.example.ledger.expense;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.format.annotation.DateTimeFormat;

/** The fields every shared expense (and every recurring expense) needs to describe how it is split. */
public class SplitForm {

    @NotBlank(message = "{validation.description.required}")
    private String description;

    @NotNull(message = "{validation.date.required}")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate date = LocalDate.now();

    @NotNull(message = "{validation.amount.positive}")
    @Positive(message = "{validation.amount.positive}")
    private Long amount;

    @NotNull(message = "{validation.payer.required}")
    private Long payerId;

    @NotNull
    private SplitType splitType = SplitType.EQUAL;

    private List<Long> participantIds = new ArrayList<>();

    /** Per-member input: the amount for EXACT, the percentage for PERCENTAGE; unused for EQUAL. */
    private Map<Long, BigDecimal> values = new LinkedHashMap<>();

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Long getAmount() {
        return amount;
    }

    public void setAmount(Long amount) {
        this.amount = amount;
    }

    public Long getPayerId() {
        return payerId;
    }

    public void setPayerId(Long payerId) {
        this.payerId = payerId;
    }

    public SplitType getSplitType() {
        return splitType;
    }

    public void setSplitType(SplitType splitType) {
        this.splitType = splitType;
    }

    public List<Long> getParticipantIds() {
        return participantIds;
    }

    public void setParticipantIds(List<Long> participantIds) {
        this.participantIds = participantIds;
    }

    public Map<Long, BigDecimal> getValues() {
        return values;
    }

    public void setValues(Map<Long, BigDecimal> values) {
        this.values = values;
    }
}
