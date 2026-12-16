package app;

import jakarta.persistence.*;

@Entity @Table(name="reactions") 
public class Reaction { 
    @Id 
    public String id;
     public Long noteId; 
     public int vote;
}