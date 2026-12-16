package app;

import java.util.*;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class UserController {
    record Credentials(String username, String password) {
    }

    record Session(String username, String token) {
    }

    record Me(String username, List<String> following, List<String> blocked) {
    }

    private final Accounts accounts;
    private final Relations relations;
    private final KafkaTemplate<String, String> kafka;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    @Value("${app.secret}")
    String secret;

    UserController(Accounts a, Relations r, KafkaTemplate<String, String> k) {
        accounts = a;
        relations = r;
        kafka = k;
    }

    @PostMapping("/auth/register")
    Session register(@RequestBody Credentials c) throws Exception {
        if (c.username() == null || !c.username().matches("[A-Za-z0-9_]{3,30}")
                || c.password() == null || c.password().length() < 8 || c.password().getBytes().length > 72)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid username or password");
        var name = c.username().toLowerCase();
        if (accounts.existsById(name))
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        var a = new Account();
        a.username = name;
        a.passwordHash = encoder.encode(c.password());
        accounts.save(a);
        return session(name);
    }

    @PostMapping("/auth/login")
    Session login(@RequestBody Credentials c) throws Exception {
        var a = accounts.findById(String.valueOf(c.username()).toLowerCase()).orElse(null);
        if (a == null || c.password() == null || !encoder.matches(c.password(), a.passwordHash))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        return session(a.username);
    }

    @GetMapping("/users/me")
    Me me(@RequestHeader("X-User") String me) {
        return new Me(me, targets("follow", me), targets("block", me));
    }

    /** type is follow or block; on=false undoes it. */
    @PutMapping("/users/{target}/{type}")
    Me relate(@RequestHeader("X-User") String me, @PathVariable String target,
            @PathVariable String type, @RequestParam boolean on) {
        if (!List.of("follow", "block").contains(type) || target.equals(me) || !accounts.existsById(target))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        var r = new Relation(type, me, target);
        if (on)
            relations.save(r);
        else
            relations.deleteById(r.id);
        if (type.equals("block")) {
            if (on)
                relations.deleteById(new Relation("follow", me, target).id);
            kafka.send("blocks", me + ">" + target, me + ">" + target + ">" + on);
        }
        return me(me);
    }

    private List<String> targets(String type, String me) {
        return relations.findByTypeAndSource(type, me).stream().map(r -> r.target).toList();
    }

    private Session session(String name) throws Exception {
        var enc = Base64.getUrlEncoder().withoutPadding();
        var body = enc.encodeToString((name + ":" + (System.currentTimeMillis() + 86_400_000)).getBytes());
        var mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(), "HmacSHA256"));
        return new Session(name, body + "." + enc.encodeToString(mac.doFinal(body.getBytes())));
    }
}
