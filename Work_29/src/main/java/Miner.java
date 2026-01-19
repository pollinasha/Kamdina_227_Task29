import info.schnatterer.mobynamesgenerator.MobyNamesGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Miner {

    private static final Logger log = LoggerFactory.getLogger(Miner.class);

    private static final int CANDIDATES_COUNT = 345;
    private static final int MINING_CYCLES_COUNT = 54321;

    public static void main(String[] args) {
        log.info("Starting a new JRE coin mining session!");
        Blockchain blockchain = new Blockchain();
        log.info("Created a blockchain");

        List<Candidate> candidateList = initCandidateList(blockchain, CANDIDATES_COUNT);
        log.info("Created list of {} candidates", candidateList.size());

        log.info("Running {} mining cycles", MINING_CYCLES_COUNT);
        Map<String, Integer> rewards = new HashMap<>();

        for (int cycle = 0; cycle < MINING_CYCLES_COUNT; cycle++) {
            if (log.isTraceEnabled()) {
                log.trace("Starting mining cycle {}", cycle);
            }

            for (Candidate candidate : candidateList) {
                log.debug("Candidate '{}' is attempting to mine", candidate.getName());
                int[] header = candidate.getHeader();
                Optional<Blockchain.Block> maybeBlock = blockchain.checkHeader(candidate.getName(), header);

                if (maybeBlock.isPresent()) {
                    Blockchain.Block block = maybeBlock.get();
                    rewards.merge(candidate.getName(), block.getReward(), Integer::sum);
                    log.info("Candidate '{}' won a reward!", candidate.getName());
                } else {
                    log.debug("Candidate '{}' did not win this round", candidate.getName());
                }
            }
        }

        // Вывод победителей
        rewards.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .forEach(entry ->
                    log.info("🏆 Winner: {} with total reward {}", entry.getKey(), entry.getValue())
                );
    }

    private static List<Candidate> initCandidateList(Blockchain blockchain, int count) {
        return IntStream.range(0, count)
                .mapToObj(i -> new Candidate(blockchain))
                .collect(Collectors.toList());
    }
}