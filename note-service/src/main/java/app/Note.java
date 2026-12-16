package app;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="notes") 
public class Note { 

    @Id 
    @GeneratedValue(strategy=GenerationType.IDENTITY) 
    public Long id; 
    
    public String author; @Column(length=2000) 
    
    public String text; public Instant created; 
}