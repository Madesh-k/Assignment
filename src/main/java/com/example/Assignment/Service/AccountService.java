package com.example.Assignment.Service;

import com.example.Assignment.Model.Account;
import com.example.Assignment.Model.Bot;
import com.example.Assignment.Model.User;
import com.example.Assignment.Repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;

    public ResponseEntity<String> createAccount(String type, String name, String personal_details, boolean isPremium) {

            if ("USER".equalsIgnoreCase(type)) {
                User user = new User();
                user.setUsername(name);
                user.setIs_premium(isPremium);
                accountRepository.save(user);

                return new ResponseEntity<>("User Account Created Successfully", HttpStatus.CREATED);

            } else if ("BOT".equalsIgnoreCase(type)) {
                Bot bot = new Bot();
                bot.setUsername(name);
                bot.setPersonal_description(personal_details);
                accountRepository.save(bot);
                return new ResponseEntity<>("Bot Account Created Successfully", HttpStatus.CREATED);

            } else {
                throw new IllegalArgumentException("Invalid account type provided: " + type);
            }
    }

    public ResponseEntity<String> deleteAccount(Long id) {
        if (accountRepository.existsById(id)) {
            accountRepository.deleteById(id);
            return ResponseEntity.ok("Account with ID " + id + " deleted successfully.");
        }
        else {
            return new ResponseEntity<>("Account with ID " + id + " not found.", HttpStatus.NOT_FOUND);
        }

    }

    public ResponseEntity<List<Account>> getAllAccounts() {
        accountRepository.findAll();
        return ResponseEntity.ok().body(accountRepository.findAll());
    }
}
