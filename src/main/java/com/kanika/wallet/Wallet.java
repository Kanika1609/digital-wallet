//Wallet: what a wallet looks like ✅
package com.kanika.wallet;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.math.BigDecimal;

@Entity
public class Wallet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String ownerName;
    private BigDecimal balance = BigDecimal.ZERO;

    public Wallet() {}
    public Wallet(String ownerName){
        this.ownerName = ownerName;
    }

    public Long getId(){return id;}
    public String getOwnerName(){return ownerName;}
    public BigDecimal getBalance(){return balance;}
    public void setBalance(BigDecimal balance){this.balance = balance;}
}
