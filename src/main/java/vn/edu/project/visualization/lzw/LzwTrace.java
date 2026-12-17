package vn.edu.project.visualization.lzw;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Records the steps of the fixed-width 12-bit LZW encoder.
 * This class is independent of the Swing user interface.
 */
public final class LzwTrace {

    private static final int EOI = 256;
    private static final int FIRST_DYNAMIC_CODE = 257;
    private static final int MAX_CODE = 4095;
    private static final int CODE_WIDTH = 12;

    private final List<Step> steps;
    private final List<DictionaryEntry> dictionaryEntries;
    private final List<Integer> emittedCodes;
    private final int originalSize;

    private LzwTrace(List<Step> steps,
                     List<DictionaryEntry> dictionaryEntries,
                     List<Integer> emittedCodes,
                     int originalSize) {
        this.steps = List.copyOf(steps);
        this.dictionaryEntries = List.copyOf(dictionaryEntries);
        this.emittedCodes = List.copyOf(emittedCodes);
        this.originalSize = originalSize;
    }

    public static LzwTrace create(byte[] input) {
        if (input == null) {
            throw new NullPointerException("input");
        }

        Map<Long, Integer> dictionary = new HashMap<>();
        List<Step> steps = new ArrayList<>();
        List<DictionaryEntry> dictionaryEntries = new ArrayList<>();
        List<Integer> emittedCodes = new ArrayList<>();

        int nextCode = FIRST_DYNAMIC_CODE;

        if (input.length == 0) {
            emittedCodes.add(EOI);
            steps.add(new Step(
                    0,
                    Action.EMIT_EOI,
                    -1,
                    -1,
                    EOI,
                    null,
                    nextCode,
                    0
            ));

            return new LzwTrace(
                    steps, dictionaryEntries, emittedCodes, 0);
        }

        int prefixCode = input[0] & 0xFF;

        for (int i = 1; i < input.length; i++) {
            int nextByte = input[i] & 0xFF;

            long key = (((long) prefixCode) << 8) | nextByte;
            Integer combinedCode = dictionary.get(key);

            if (combinedCode != null) {
                steps.add(new Step(
                        i,
                        Action.EXTEND_PREFIX,
                        prefixCode,
                        nextByte,
                        null,
                        null,
                        nextCode,
                        dictionary.size()
                ));

                prefixCode = combinedCode;
            } else {
                emittedCodes.add(prefixCode);

                Integer addedCode = null;

                if (nextCode <= MAX_CODE) {
                    addedCode = nextCode;

                    dictionary.put(key, nextCode);

                    dictionaryEntries.add(new DictionaryEntry(
                            nextCode,
                            prefixCode,
                            nextByte
                    ));

                    nextCode++;
                }

                steps.add(new Step(
                        i,
                        addedCode == null
                                ? Action.EMIT_DICTIONARY_FULL
                                : Action.EMIT_AND_ADD,
                        prefixCode,
                        nextByte,
                        prefixCode,
                        addedCode,
                        nextCode,
                        dictionary.size()
                ));

                prefixCode = nextByte;
            }
        }

        emittedCodes.add(prefixCode);
        steps.add(new Step(
                input.length,
                Action.EMIT_FINAL_PREFIX,
                prefixCode,
                -1,
                prefixCode,
                null,
                nextCode,
                dictionary.size()
        ));

        emittedCodes.add(EOI);
        steps.add(new Step(
                input.length + 1,
                Action.EMIT_EOI,
                -1,
                -1,
                EOI,
                null,
                nextCode,
                dictionary.size()
        ));

        return new LzwTrace(
                steps, dictionaryEntries, emittedCodes, input.length);
    }

    public List<Step> getSteps() {
        return steps;
    }

    public List<DictionaryEntry> getDictionaryEntries() {
        return dictionaryEntries;
    }

    public List<Integer> getEmittedCodes() {
        return emittedCodes;
    }

    public int getOriginalSize() {
        return originalSize;
    }

    public long getPayloadBitLength() {
        return (long) emittedCodes.size() * CODE_WIDTH;
    }

    public boolean isDictionaryFull() {
        return dictionaryEntries.size()
                == MAX_CODE - FIRST_DYNAMIC_CODE + 1;
    }

    public enum Action {
        EXTEND_PREFIX,
        EMIT_AND_ADD,
        EMIT_DICTIONARY_FULL,
        EMIT_FINAL_PREFIX,
        EMIT_EOI
    }

    public record Step(
            int inputIndex,
            Action action,
            int prefixCode,
            int nextByte,
            Integer emittedCode,
            Integer addedCode,
            int nextCode,
            int dictionarySize
    ) {
    }

    public record DictionaryEntry(
            int code,
            int prefixCode,
            int suffixByte
    ) {
    }
}
