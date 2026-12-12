package com.kanika.wallet;

import org.springframework.http.HttpStatus;                              // NEW
import org.springframework.transaction.annotation.Transactional;         // NEW
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;           // NEW

import java.math.BigDecimal;
import java.util.List;

@RestController
public class WalletController {

    private final WalletRepository walletRepository;
    private final TransferRepository transferRepository;                // NEW

    public WalletController(WalletRepository walletRepository,
                            TransferRepository transferRepository) {    // NEW
        this.walletRepository = walletRepository;
        this.transferRepository = transferRepository;                   // NEW
    }

    // 1. Create a wallet:  /wallets/create?name=Kanika
    @GetMapping("/wallets/create")
    public Wallet createWallet(@RequestParam("name") String name) {
        Wallet wallet = new Wallet(name);
        return walletRepository.save(wallet);
    }

    // 2. See all wallets:  /wallets
    @GetMapping("/wallets")
    public List<Wallet> getAllWallets() {
        return walletRepository.findAll();
    }

    // 3. See one wallet:  /wallets/1
    @GetMapping("/wallets/{id}")
    public Wallet getWallet(@PathVariable("id") Long id) {
        return walletRepository.findById(id).orElseThrow();
    }

    // 4. Add money:  /wallets/1/add?amount=500
    @GetMapping("/wallets/{id}/add")
    public Wallet addMoney(@PathVariable("id") Long id,
                           @RequestParam("amount") BigDecimal amount) {
        Wallet wallet = walletRepository.findById(id).orElseThrow();
        wallet.setBalance(wallet.getBalance().add(amount));
        return walletRepository.save(wallet);
    }

    // ===================== NEW: everything below =====================

    // 5. Send money:  /transfer?from=1&to=2&amount=100
    @Transactional
    @GetMapping("/transfer")
    public Transfer transfer(@RequestParam("from") Long fromId,
                             @RequestParam("to") Long toId,
                             @RequestParam("amount") BigDecimal amount) {

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Amount must be more than 0");
        }

        if (fromId.equals(toId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot send money to the same wallet");
        }

        Wallet from = walletRepository.findById(fromId).orElseThrow();
        Wallet to = walletRepository.findById(toId).orElseThrow();

        if (from.getBalance().compareTo(amount) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Not enough money");
        }

        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));

        walletRepository.save(from);
        walletRepository.save(to);

        return transferRepository.save(new Transfer(fromId, toId, amount));
    }

    // 6. See transfer history:  /transfers
    @GetMapping("/transfers")
    public List<Transfer> getAllTransfers() {
        return transferRepository.findAll();
    }
}