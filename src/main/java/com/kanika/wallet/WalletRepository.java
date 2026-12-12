// WalletRepository, the worker that saves and loads wallets
package com.kanika.wallet;

import org.springframework.data.jpa.repository.JpaRepository;
public interface WalletRepository extends JpaRepository<Wallet, Long>{

}
