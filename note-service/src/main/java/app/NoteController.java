package app;

import java.time.Instant;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/notes")
public class NoteController {
    record Body(String text) {}
    record View(Long id, String author, String text, Instant created, long likes, long dislikes, int myVote) {}

    private final Notes notes;
    private final Reactions reactions;
    private final Blocks blocks;
    NoteController(Notes n, Reactions r, Blocks b) { notes = n; reactions = r; blocks = b; }

    @GetMapping
    List<View> list(@RequestHeader(value = "X-User", required = false) String me) {
        var hidden = blocks.hiddenFor(me);
        return notes.findTop100ByOrderByIdDesc().stream()
                .filter(n -> !hidden.contains(n.author)).map(n -> view(n, me)).toList();
    }

    @PostMapping
    View create(@RequestHeader("X-User") String me, @RequestBody Body body) {
        if (body.text() == null || body.text().isBlank() || body.text().length() > 2000)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        var n = new Note();
        n.author = me; n.text = body.text().strip(); n.created = Instant.now();
        return view(notes.save(n), me);
    }

    /** vote 1 = like, -1 = dislike; sending the same vote again removes it. */
    @PostMapping("/{id}/react")
    View react(@RequestHeader("X-User") String me, @PathVariable Long id, @RequestParam int vote) {
        var n = notes.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (vote != 1 && vote != -1) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        if (blocks.hiddenFor(me).contains(n.author)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        var key = id + ":" + me;
        var old = reactions.findById(key).orElse(null);
        if (old != null && old.vote == vote) reactions.delete(old);
        else {
            var r = new Reaction();
            r.id = key; r.noteId = id; r.vote = vote;
            reactions.save(r);
        }
        return view(n, me);
    }

    private View view(Note n, String me) {
        int mine = me == null ? 0 : reactions.findById(n.id + ":" + me).map(r -> r.vote).orElse(0);
        return new View(n.id, n.author, n.text, n.created,
                reactions.countByNoteIdAndVote(n.id, 1), reactions.countByNoteIdAndVote(n.id, -1), mine);
    }
}
