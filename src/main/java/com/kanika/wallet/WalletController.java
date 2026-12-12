package com.kanika.wallet;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;     // NEW
import org.springframework.web.bind.annotation.RequestBody;     // NEW
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@RestController
public class WalletController {

    private final WalletRepository walletRepository;
    private final TransferRepository transferRepository;

    public WalletController(WalletRepository walletRepository,
                            TransferRepository transferRepository) {
        this.walletRepository = walletRepository;
        this.transferRepository = transferRepository;
    }

    // 1. Create a wallet:  POST /wallets   body: {"ownerName": "Kanika"}      // CHANGED
    @PostMapping("/wallets")
    public Wallet createWallet(@RequestBody CreateWalletRequest request) {
        Wallet wallet = new Wallet(request.ownerName());
        return walletRepository.save(wallet);
    }

    // 2. See all wallets:  GET /wallets
    @GetMapping("/wallets")
    public List<Wallet> getAllWallets() {
        return walletRepository.findAll();
    }

    // 3. See one wallet:  GET /wallets/1
    @GetMapping("/wallets/{id}")
    public Wallet getWallet(@PathVariable("id") Long id) {
        return walletRepository.findById(id).orElseThrow();
    }

    // 4. Add money:  POST /wallets/1/add   body: {"amount": 500}             // CHANGED
    @PostMapping("/wallets/{id}/add")
    public Wallet addMoney(@PathVariable("id") Long id,
                           @RequestBody AddMoneyRequest request) {
        BigDecimal amount = request.amount();

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {                           // NEW
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Amount must be more than 0");
        }

        Wallet wallet = walletRepository.findById(id).orElseThrow();
        wallet.setBalance(wallet.getBalance().add(amount));
        return walletRepository.save(wallet);
    }

    // 5. Send money:  POST /transfers   body: {"fromId": 1, "toId": 2, "amount": 100}   // CHANGED
    @Transactional
    @PostMapping("/transfers")
    public Transfer transfer(@RequestBody TransferRequest request) {
        Long fromId = request.fromId();
        Long toId = request.toId();
        BigDecimal amount = request.amount();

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

    // 6. See transfer history:  GET /transfers
    @GetMapping("/transfers")
    public List<Transfer> getAllTransfers() {
        return transferRepository.findAll();
    }
}