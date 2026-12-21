package app;

import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/comments")
public class CommentController {
    record Body(Long noteId, String text) {
    }

    private final Comments comments;
    private final Blocks blocks;

    CommentController(Comments c, Blocks b) {
        comments = c;
        blocks = b;
    }

    @GetMapping
    List<Comment> list(@RequestHeader(value = "X-User", required = false) String me, @RequestParam Long noteId) {
        var hidden = blocks.hiddenFor(me);
        return comments.findByNoteIdOrderById(noteId).stream().filter(c -> !hidden.contains(c.author)).toList();
    }

    @PostMapping
    Comment add(@RequestHeader("X-User") String me, @RequestBody Body b) {
        if (b.noteId() == null || b.text() == null || b.text().isBlank() || b.text().length() > 1000)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        var c = new Comment();
        c.noteId = b.noteId();
        c.author = me;
        c.text = b.text().strip();
        c.created = Instant.now();
        return comments.save(c);
    }
}
