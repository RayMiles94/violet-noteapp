package app;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface Reactions extends JpaRepository<Reaction,String> { 
    long countByNoteIdAndVote(Long noteId, int vote);
}