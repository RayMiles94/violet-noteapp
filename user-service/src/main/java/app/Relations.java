package app;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface Relations extends JpaRepository<Relation,String> {
     List<Relation> findByTypeAndSource(String type, String source);
}