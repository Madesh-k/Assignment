package com.example.Assignment.Model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@DiscriminatorValue("USER")
public class User extends Account{

    private boolean is_premium ;

    public boolean getIs_premium() {
        return is_premium;
    }

    public void setIs_premium(boolean is_premium) {
        this.is_premium = is_premium;
    }

    @Override
    public String accountType() {
        return "USER";
    }

    @Override
    public String toString() {
        return "User{" +
                "is_premium=" + is_premium +
                '}';
    }
}
