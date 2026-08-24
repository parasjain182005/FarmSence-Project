package com.farmsense.dto;

/** ProduceRequest — for adding a new produce listing. */
public class ProduceRequest {
    private String name;
    private Double quantity;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Double getQuantity() { return quantity; }
    public void setQuantity(Double quantity) { this.quantity = quantity; }
}
