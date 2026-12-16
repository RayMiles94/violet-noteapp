package app;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface Comments extends JpaRepository<Comment, Long> {
    List<Comment> findByNoteIdOrderById(Long noteId);
}