
package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import enums.TransactionStatus;
import enums.TransactionType;
import model.bank.BankAccount;

public class Transaction {

    private final String transactionId;
    private final TransactionType transactionType;
    private final BigDecimal amount;
    private TransactionStatus status;
    private final LocalDateTime dateTime;
    private final BankAccount bankAccount;
    private String description;

    public Transaction(
            TransactionType transactionType,
            BigDecimal amount,
            BankAccount bankAccount) {

        if (transactionType == null || bankAccount == null) {
            throw new IllegalArgumentException("Transaction type and account are required");
        }

        if (transactionType != TransactionType.BALANCE_INQUIRY &&
                (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0)) {
            throw new IllegalArgumentException("Valid transaction amount is required");
        }

        this.transactionId = UUID.randomUUID().toString();
        this.transactionType = transactionType;
        this.amount = amount != null ? amount : BigDecimal.ZERO;
        this.bankAccount = bankAccount;
        this.status = TransactionStatus.INITIATED;
        this.dateTime = LocalDateTime.now();
    }

    public void updateStatus(TransactionStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Transaction status cannot be null");
        }

        this.status = status;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public BankAccount getBankAccount() {
        return bankAccount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
