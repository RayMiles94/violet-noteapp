package app;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "comments")
public class Comment {
     @Id
     @GeneratedValue(strategy = GenerationType.IDENTITY)
     public Long id;
     public Long noteId;
     public String author;
     @Column(length = 1000)
     public String text;
     public Instant created;
}