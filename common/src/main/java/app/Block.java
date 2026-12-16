package app;

import jakarta.persistence.*;

@Entity @Table(name="blocked_pairs") 
public class Block { 

    @Id 
    public String id; 
    public String blocker;
    public String blocked;
    
}