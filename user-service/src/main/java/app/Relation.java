package app;
import jakarta.persistence.*;
@Entity 
@Table(name="relations") 
public class Relation {

    @Id 
    public String id;
    public String type; 
    public String source;
    public String target;
    public Relation() {}
    public Relation(String type, String source, String target) {
        this.id = type + ">" + source + ">" + target; this.type = type; this.source = source; this.target = target;
    }
}