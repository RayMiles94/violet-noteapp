package app;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface Notes extends JpaRepository<Note,Long> { 
    List<Note> findTop100ByOrderByIdDesc(); 
}