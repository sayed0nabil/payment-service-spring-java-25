package edu.sayed.payment_service.model;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public class Payment {
    private UUID id;
    private String productName;
    private int quantity;
    private BigDecimal amount;
    private PaymentStatus status;

    public Payment() {
    }

    public Payment(UUID id, String productName, int quantity, BigDecimal amount, PaymentStatus status) {
        this.id = id;
        this.productName = productName;
        this.quantity = quantity;
        this.amount = amount;
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getPrice() {
        return amount;
    }

    public void setPrice(BigDecimal amount) {
        this.amount = amount;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Payment payment = (Payment) o;
        return quantity == payment.quantity && Objects.equals(id, payment.id) && Objects.equals(productName, payment.productName) && Objects.equals(amount, payment.amount) && status == payment.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, productName, quantity, amount, status);
    }

    @Override
    public String toString() {
        return "Payment{" +
                "id=" + id +
                ", productName='" + productName + '\'' +
                ", quantity=" + quantity +
                ", amount=" + amount +
                ", status=" + status +
                '}';
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private UUID id;
        private String productName;
        private int quantity;
        private BigDecimal amount;
        private PaymentStatus status;

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder productName(String productName) {
            this.productName = productName;
            return this;
        }

        public Builder quantity(int quantity) {
            this.quantity = quantity;
            return this;
        }

        public Builder amount(BigDecimal amount) {
            this.amount = amount;
            return this;
        }

        public Builder status(PaymentStatus status) {
            this.status = status;
            return this;
        }

        public Payment build() {
            return new Payment(id, productName, quantity, amount, status);
        }
    }
}
