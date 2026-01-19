import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.Objects;
import java.util.Optional;

public class Blockchain {

    private static final Logger log = LoggerFactory.getLogger(Blockchain.class);

    public static final int HEADER_LENGTH = 6;

    private int nextShift = HEADER_LENGTH;
    private final int[] nextHeader = new int[HEADER_LENGTH];
    private final LinkedList<Block> blocks = new LinkedList<>();

    public Blockchain() {
        log.info("Creating blockchain structure");
        Block initialBlock = new Block();
        initialBlock.header = new int[HEADER_LENGTH];
        initialBlock.previousHashCode = 0;
        initialBlock.reward = 0;
        initialBlock.winner = "practicum";

        blocks.add(initialBlock);
        log.debug("Initial block added (hash: {})", initialBlock.hashCode());

        prepareNextHeader();
    }

    public void prepareNextHeader() {
        nextShift += (int) Math.round(Math.random() * 10) + 1;
        if (log.isTraceEnabled()) {
            log.trace("Next shift set to: {}", nextShift);
        }

        for (int n = nextShift; n < nextShift + HEADER_LENGTH; n++) {
            nextHeader[n - nextShift] = calculatePhiNthDigit(n);
        }

        log.debug("Prepared next header: {}", Arrays.toString(nextHeader));
    }

    public Optional<Block> checkHeader(String nameCandidate, int[] headerCandidate) {
        log.debug("Candidate '{}' submitted header: {}", nameCandidate, Arrays.toString(headerCandidate));

        if (Arrays.equals(headerCandidate, nextHeader)) {
            log.info("✅ Candidate '{}' successfully mined a block!", nameCandidate);

            Block nextBlock = new Block();
            nextBlock.reward = 1;
            nextBlock.winner = nameCandidate;
            nextBlock.previousHashCode = blocks.getLast().hashCode();
            nextBlock.header = Arrays.copyOf(nextHeader, nextHeader.length); // защита от изменений

            blocks.add(nextBlock);
            log.debug("New block created (hash: {})", nextBlock.hashCode());

            prepareNextHeader();
            return Optional.of(nextBlock);
        } else {
            log.debug("Candidate '{}' failed: submitted {} ≠ expected {}",
                    nameCandidate,
                    Arrays.toString(headerCandidate),
                    Arrays.toString(nextHeader));
            return Optional.empty();
        }
    }

    public static class Block {
        private int[] header;
        private int previousHashCode;
        private int reward;
        private String winner;

        public int getReward() { return reward; }
        public String getWinner() { return winner; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            Block block = (Block) o;
            return previousHashCode == block.previousHashCode &&
                   reward == block.reward &&
                   Arrays.equals(header, block.header) &&
                   Objects.equals(winner, block.winner);
        }

        @Override
        public int hashCode() {
            int result = Objects.hash(previousHashCode, reward, winner);
            result = 31 * result + Arrays.hashCode(header);
            return result;
        }
    }

    private static int calculatePhiNthDigit(int n) {
        MathContext mc = new MathContext(n + 2);
        BigDecimal a = BigDecimal.ZERO;
        BigDecimal b = BigDecimal.ONE;

        for (int i = 0; i < n * n; i++) {
            BigDecimal next = a.add(b);
            a = b;
            b = next;
        }

        BigDecimal phi = b.divide(a, mc);
        BigDecimal scaled = phi.multiply(BigDecimal.TEN.pow(n));
        String s = scaled.toPlainString();

        int dotIndex = s.indexOf('.');
        int targetIndex = dotIndex - 1; // как в оригинале (возможно, ошибка, но сохраняем)

        if (targetIndex < 0 || targetIndex >= s.length()) {
            log.warn("Unexpected phi string at n={}: '{}'", n, s);
            return 0;
        }

        return Character.getNumericValue(s.charAt(targetIndex));
    }
}