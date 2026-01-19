import info.schnatterer.mobynamesgenerator.MobyNamesGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;

public class Candidate {

    private static final Logger log = LoggerFactory.getLogger(Candidate.class);

    private final Blockchain blockchain;
    private final String name;

    public Candidate(Blockchain blockchain) {
        this.name = MobyNamesGenerator.getRandomName();
        this.blockchain = blockchain;
    }

    public int[] getHeader() {
        int[] header = new int[Blockchain.HEADER_LENGTH];
        for (int i = 0; i < header.length; i++) {
            int next = (int) Math.min(Math.max(0, Math.round(Math.random() * 10)), 9);
            header[i] = next;
        }

        if (log.isTraceEnabled()) {
            log.trace("Generated header for '{}': {}", name, Arrays.toString(header));
        }

        return header;
    }

    public String getName() {
        return name;
    }
}