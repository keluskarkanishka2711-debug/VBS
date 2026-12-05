package com.vbs.demo.controllers;

import com.vbs.demo.dto.TransactionDto;
import com.vbs.demo.dto.TransferDto;
import com.vbs.demo.models.Transactions;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.TransactionRepo;
import com.vbs.demo.repositories.UserRepo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins="*")


public class TransactionsController {
    @Autowired
    UserRepo userRepo;
    @Autowired
    TransactionRepo transactionRepo;

    @PostMapping("/deposit")
    public String deposit(@RequestBody TransactionDto obj) {
        User user = userRepo.findById(obj.getId()).orElseThrow(() -> new RuntimeException("User not found"));
        double newBalance = user.getBalance() + obj.getAmount();
        user.setBalance(newBalance);
        userRepo.save(user);
        Transactions t = new Transactions();
        t.setAmount(obj.getAmount());
        t.setCurrBalance(newBalance);
        t.setDescription("Rs " + newBalance + " deposited succesfully");
        t.setUserId(user.getId());
        transactionRepo.save(t);

        return "Deposited Successfully";
    }

    @PostMapping("/withdraw")
    public String withdraw(@RequestBody TransactionDto obj) {
        User user = userRepo.findById(obj.getId()).orElseThrow(() -> new RuntimeException("User not found"));
        double newBalance = user.getBalance() - obj.getAmount();
        if (newBalance < 0) {
            return "Insufficient balance";
        }
        user.setBalance(newBalance);
        userRepo.save(user);
        Transactions t = new Transactions();
        t.setAmount(obj.getAmount());
        t.setCurrBalance(newBalance);
        t.setDescription("Rs " + newBalance + " Withdrawal Succesfully");
        t.setUserId(user.getId());
        transactionRepo.save(t);

        return "Withdrawal Successfully";
    }

    @PostMapping("/transfer")
    public String transfer(@RequestBody TransferDto obj) {
        User sender = userRepo.findById(obj.getId()).orElseThrow(() -> new RuntimeException("User not found"));
        User rec = userRepo.findByUsername(obj.getUsername());
        if (rec == null) {
            return "User not found";
        }
        if (obj.getAmount() < 1) {
            return "Invalid Amount";
        }
        if (rec.getId() == sender.getId()) {
            return "Self transfer not allowed";
        }
        double sbalance = sender.getBalance() - obj.getAmount();
        if (sbalance < 0) {
            return "Insufficient balance";
        }
        sender.setBalance(sbalance);
        rec.setBalance(rec.getBalance() + obj.getAmount());
        userRepo.save(sender);
        userRepo.save(rec);
        Transactions t1 = new Transactions();
        Transactions t2 = new Transactions();
        t1.setAmount(obj.getAmount());
        t1.setCurrBalance(sbalance);
        t1.setDescription("Rs " + obj.getAmount() + " sent to " + obj.getUsername());
        t1.setUserId(sender.getId());

        t2.setAmount(obj.getAmount());
        t2.setUserId(rec.getId());
        t2.setDescription("Rs " + obj.getAmount() + " received from " + sender.getUsername());
        t2.setCurrBalance(rec.getBalance());

        transactionRepo.save(t1);
        transactionRepo.save(t2);

        return "Amount transferred succesfully";

    }
    @GetMapping("/passbook/{id}")
    public List<Transactions> getpassbook(@PathVariable int id)
    {
        return transactionRepo.findAllByUserId(id);
    }
}