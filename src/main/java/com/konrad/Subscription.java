package com.konrad;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Subscription {

    private int id;
    private String name;
    private BigDecimal amount;
    private String currency;
    private String billingCycle;
    private LocalDate nextPaymentDate;
    private String category;
    private boolean is_active;

    public Subscription(String name, BigDecimal amount, String currency, String billingCycle, LocalDate nextPaymentDate, String category, boolean is_active) {
        this.name = name;
        this.amount = amount;
        this.currency = currency;
        this.billingCycle = billingCycle;
        this.nextPaymentDate = nextPaymentDate;
        this.category = category;
        this.is_active = is_active;
    }

    public Subscription(int id, String name, BigDecimal amount, String currency, String billingCycle, LocalDate nextPaymentDate, String category, boolean is_active) {
        this.id = id;
        this.name = name;
        this.amount = amount;
        this.billingCycle = billingCycle;
        this.currency = currency;
        this.nextPaymentDate = nextPaymentDate;
        this.category = category;
        this.is_active = is_active;
    }

    public Subscription(){
        
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public String getBillingCycle() {
        return billingCycle;
    }

    public LocalDate getNextPaymentDate() {
        return nextPaymentDate;
    }

    public String getCategory() {
        return category;
    }

    public boolean isIs_active() {
        return is_active;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public void setBillingCycle(String billingCycle) {
        this.billingCycle = billingCycle;
    }

    public void setNextPaymentDate(LocalDate nextPaymentDate) {
        this.nextPaymentDate = nextPaymentDate;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setIs_active(boolean is_active) {
        this.is_active = is_active;
    }

    @Override
    public String toString() {
        return "konrad_Subscriptions {" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", amount=" + amount +
                ", currency='" + currency + '\'' +
                ", billingCycle='" + billingCycle + '\'' +
                ", nextPaymentDate=" + nextPaymentDate +
                ", category='" + category + '\'' +
                ", is_active=" + is_active +
                '}';
    }
}
