package com.example.Assignment.Model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@DiscriminatorValue("BOT")
public class Bot extends Account{

    @Column(columnDefinition = "Text")
    private String personal_description;

    @Override
    public String accountType() {
        return "BOT";
    }

    public String getPersonal_description() {
        return personal_description;
    }

    public void setPersonal_description(String personal_description) {
        this.personal_description = personal_description;
    }

    @Override
    public String toString() {
        return "Bot{" +
                "personal_description='" + personal_description + '\'' +
                '}';
    }


}
