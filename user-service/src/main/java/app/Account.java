package app;

import jakarta.persistence.*;

@Entity @Table(name="accounts") 
public class Account { 
    @Id 
    public String username;
     public String passwordHash;
}