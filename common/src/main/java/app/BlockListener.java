package app;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class BlockListener {

    private final Blocks blocks;

    BlockListener(Blocks b) {
        blocks = b;
    }

    @KafkaListener(topics = "blocks")
    void on(String event) {
        var p = event.split(">");
        var b = new Block();
        b.id = p[0] + ">" + p[1];
        b.blocker = p[0];
        b.blocked = p[1];
        if (Boolean.parseBoolean(p[2]))
            blocks.save(b);
        else
            blocks.deleteById(b.id);
    }
    
}