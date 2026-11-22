package edu.simats.persistence.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Domain entity representing a digital campus wallet for ACID transaction testing.
 */
public class Wallet implements Serializable {
    private static final long serialVersionUID = 3001L;

    private String walletId;
    private String walletName;
    private double balance;

    public Wallet() {
    }

    public Wallet(String walletId, String walletName, double balance) {
        this.walletId = walletId;
        this.walletName = walletName;
        this.balance = balance;
    }

    public String getWalletId() {
        return walletId;
    }

    public void setWalletId(String walletId) {
        this.walletId = walletId;
    }

    public String getWalletName() {
        return walletName;
    }

    public void setWalletName(String walletName) {
        this.walletName = walletName;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Wallet wallet = (Wallet) o;
        return Objects.equals(walletId, wallet.walletId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(walletId);
    }

    @Override
    public String toString() {
        return String.format("Wallet[ID=%s, Name='%s', Balance=₹%.2f]", walletId, walletName, balance);
    }
}
