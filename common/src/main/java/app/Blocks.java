package app;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface Blocks extends JpaRepository<Block, String> {
    List<Block> findByBlockerOrBlocked(String blocker, String blocked);

    /** Everyone hidden from this viewer, in both directions. */
    default Set<String> hiddenFor(String viewer) {
        var out = new HashSet<String>();
        if (viewer != null)
            for (var b : findByBlockerOrBlocked(viewer, viewer))
                out.add(b.blocker.equals(viewer) ? b.blocked : b.blocker);
        return out;
    }
}