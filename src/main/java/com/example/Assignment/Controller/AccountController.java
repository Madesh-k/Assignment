package com.example.Assignment.Controller;

import com.example.Assignment.Model.Account;
import com.example.Assignment.Service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    @Autowired
    private AccountService accountService;


    @GetMapping
    public ResponseEntity<List<Account>> getAllAccounts() {
       return accountService.getAllAccounts();
    }
    /**
     * Endpoint to create a new account.
     * type: "USER" or "BOT"
     * name: username for humans, name for bots
     * extra: personal description for bots (optional for users)
     * isPremium: true/false for humans (default false)
     */
    @PostMapping("/create")
    public ResponseEntity<String> createAccount(
            @RequestParam String type,
            @RequestParam String name,
            @RequestParam(required = false) String personal_details,
            @RequestParam(defaultValue = "false") boolean isPremium) {

        return  accountService.createAccount(type, name, personal_details, isPremium);

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAccount(@PathVariable Long id) {

       return  accountService.deleteAccount(id);

    }

}
