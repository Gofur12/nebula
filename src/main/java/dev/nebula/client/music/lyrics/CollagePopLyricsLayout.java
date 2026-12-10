package dev.nebula.client.music.lyrics;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Render-independent adaptation of LyricsZymu CollagePopLyrics.
 * Preserves editorial keyword emphasis, paired connector blocks, tier packing,
 * alternating cluster balance, and per-word pop/exit animation timing.
 */
public final class CollagePopLyricsLayout {
    private static final int[] PALETTE = {0xFFFFFFFF, 0xFFFFA6D9, 0xFF9EBFFF, 0xFFFFD18E};
    private static final Set<String> CONNECTORS = Set.of(
            "to","the","my","a","an","in","on","of","at","by","for","is","am","be","it",
            "or","so","we","he","she","me","you","and","but","are","was","were","had",
            "has","have","can","all","not","our","her","his","out","up","no","if","as",
            "i","im","oh","ah","ya","us","do","go","let","too","now","see","way","one",
            "two","dan","di","ke","ku","mu","ini","itu","tak","kau","aku","dia","dari",
            "yang","untuk"
    );
    private static final long POP_IN_MS = 180L;
    private static final long EXIT_MS = 180L;
    private static final float MAX_WIDTH_RATIO = 0.60f;

    private CollagePopLyricsLayout() {}

    public static Frame sample(LyricsTimeline timeline, float availableWidth,
                               float textScale, long exitElapsedMs, boolean exiting) {
        return sample(timeline, availableWidth, textScale, exitElapsedMs, exiting, 1f);
    }

    public static Frame sample(LyricsTimeline timeline, float availableWidth,
                               float textScale, long exitElapsedMs, boolean exiting,
                               float transitionSpeed) {
        if (timeline == null || timeline.active() == null) return Frame.empty();
        LyricsLine line = timeline.active();
        List<Word> words = makeWords(line);
        if (words.isEmpty()) return Frame.empty();

        float speed = clamp(transitionSpeed, 0.1f, 4f);
        boolean[] keywords = classifyKeywords(words);
        float scale = clamp(textScale, 0.65f, 1.65f);
        float safeWidth = Float.isFinite(availableWidth)
                ? Math.max(120f, Math.min(16384f, availableWidth)) : 640f;
        float maxWidth = Math.max(60f, safeWidth * MAX_WIDTH_RATIO);
        ArrayList<MutableWord> placed = new ArrayList<>();
        for (int i = 0; i < words.size(); i++) {
            Word word = words.get(i);
            boolean emphasized = keywords[i];
            float width = Math.max(4f, word.text().codePointCount(0, word.text().length()) * 5.2f);
            float wordScale = (emphasized
                    ? 1.45f + clamp((word.text().length() - 4) / 6f, 0f, 1f) * 0.25f
                    : 0.85f + hash01(line.index(), i) * 0.15f) * scale;
            placed.add(new MutableWord(word, emphasized, width, wordScale,
                    PALETTE[Math.floorMod(line.index() + i + (emphasized ? 1 : 0), PALETTE.length)]));
        }

        ArrayList<Block> blocks = new ArrayList<>();
        for (int i = 0; i < placed.size();) {
            MutableWord first = placed.get(i);
            if (!first.keyword && i + 1 < placed.size() && !placed.get(i + 1).keyword && placed.size() >= 3) {
                MutableWord second = placed.get(i + 1);
                blocks.add(new Block(i, i + 1,
                        Math.max(first.width * first.scale, second.width * second.scale)));
                i += 2;
            } else {
                blocks.add(new Block(i, -1, first.width * first.scale));
                i++;
            }
        }

        int tierCount = blocks.size() == 1 ? 1 : (placed.size() <= 6 ? 2 : 3);
        List<List<Integer>> tiers = pack(blocks, tierCount, maxWidth, scale);
        ArrayList<WordFrame> frames = new ArrayList<>();
        float tierHeight = 0f;
        for (int tier = 0; tier < tiers.size(); tier++) {
            List<Integer> tierBlocks = tiers.get(tier);
            float total = 0f;
            for (int index : tierBlocks) total += blocks.get(index).width + 6f * scale;
            float x = -total * 0.5f;
            for (int blockIndex : tierBlocks) {
                Block block = blocks.get(blockIndex);
                float centerX = x + block.width * 0.5f;
                MutableWord top = placed.get(block.first);
                addFrame(frames, top, centerX, tierHeight, line.index(), timeline.positionMs(), exitElapsedMs, exiting, speed);
                if (block.second >= 0) {
                    MutableWord bottom = placed.get(block.second);
                    addFrame(frames, bottom, centerX,
                            tierHeight + 9f * top.scale + 2.5f * scale, line.index(),
                            timeline.positionMs(), exitElapsedMs, exiting, speed);
                }
                x += block.width + 6f * scale;
            }
            tierHeight += 17f * scale;
        }
        return new Frame(frames, line.index(), exiting, clamp(1f - (exiting ? exitElapsedMs * speed / (float) EXIT_MS : 0f), 0f, 1f));
    }

    private static void addFrame(List<WordFrame> out, MutableWord word, float x, float y,
                                 int lineIndex, long position, long exitElapsed, boolean exiting,
                                 float transitionSpeed) {
        long revealAt = word.source.startMs();
        float pop = clamp((position - revealAt) * transitionSpeed / (float) POP_IN_MS, 0f, 1f);
        pop = 1f - (float) Math.pow(1f - pop, 3);
        float exit = exiting ? clamp(exitElapsed * transitionSpeed / (float) EXIT_MS, 0f, 1f) : 0f;
        float opacity = pop * (1f - exit);
        float shrink = exiting ? 1f - 0.25f * exit : 1f;
        float direction = ((lineIndex & 1) == 0 ? -1f : 1f);
        float stagger = word.source.index() * 0.035f;
        out.add(new WordFrame(word.source.text(), word.source.index(), word.keyword,
                word.color, x + direction * stagger, y, word.scale * shrink, opacity));
    }

    private static List<Word> makeWords(LyricsLine line) {
        ArrayList<Word> result = new ArrayList<>();
        if (!line.words().isEmpty()) {
            for (int i = 0; i < line.words().size(); i++) {
                LyricsLine.WordTiming w = line.words().get(i);
                String text = w.text() == null ? "" : w.text().trim();
                if (!text.isEmpty()) result.add(new Word(text, i, w.startMs(), w.endMs()));
            }
        } else {
            String[] tokens = line.text().trim().split("\\s+");
            if (tokens.length == 0 || tokens[0].isEmpty()) return List.of();
            long span = Math.max(tokens.length * 120L, line.endMs() - line.startMs());
            for (int i = 0; i < tokens.length; i++) {
                long start = safeAdd(line.startMs(), proportionalOffset(span, i, tokens.length));
                long end = safeAdd(line.startMs(), proportionalOffset(span, i + 1, tokens.length));
                result.add(new Word(tokens[i], i, start, end));
            }
        }
        return List.copyOf(result);
    }

    /**
     * Matches the source renderer: every meaningful word longer than four
     * characters receives editorial emphasis; if a line has only connectors,
     * emphasize its strongest available word instead.
     */
    private static boolean[] classifyKeywords(List<Word> words) {
        boolean[] result = new boolean[words.size()];
        int meaningful = 0;
        int fallbackIndex = -1;
        int fallbackScore = -1;
        for (int i = 0; i < words.size(); i++) {
            String token = cleanToken(words.get(i).text());
            boolean connector = token.isEmpty() || CONNECTORS.contains(token);
            if (!connector && token.length() > 4) {
                result[i] = true;
                meaningful++;
            }
            int score = token.length() + (connector ? 0 : 3);
            if (score > fallbackScore) {
                fallbackScore = score;
                fallbackIndex = i;
            }
        }
        if (meaningful == 0 && fallbackIndex >= 0) result[fallbackIndex] = true;
        return result;
    }

    private static String cleanToken(String value) {
        StringBuilder cleaned = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (Character.isLetterOrDigit(c)) cleaned.append(c);
        }
        return cleaned.toString().toLowerCase(java.util.Locale.ROOT);
    }

    /**
     * Source-style tier packing: cap the number of rows, reserve enough blocks
     * for remaining rows, and split long clusters before they overflow the
     * available width. Compute the target width once rather than per block.
     */
    private static List<List<Integer>> pack(List<Block> blocks, int desiredTiers,
                                             float maxWidth, float scale) {
        int tiers = Math.min(Math.max(1, desiredTiers), blocks.size());
        float totalWidth = 0f;
        for (Block block : blocks) totalWidth += block.width + 6f * scale;
        float targetWidth = Math.min(maxWidth * 0.88f,
                Math.max(60f, totalWidth / tiers));

        ArrayList<List<Integer>> result = new ArrayList<>(tiers);
        ArrayList<Integer> current = new ArrayList<>();
        float width = 0f;
        for (int i = 0; i < blocks.size(); i++) {
            Block block = blocks.get(i);
            int remaining = blocks.size() - i;
            int tiersAfterCurrent = tiers - result.size() - 1;
            boolean overflow = width + block.width > maxWidth
                    || width + block.width * 0.55f > targetWidth;
            boolean reserveTier = !current.isEmpty()
                    && tiersAfterCurrent > 0 && remaining <= tiersAfterCurrent;
            if ((overflow || reserveTier) && !current.isEmpty()
                    && result.size() < tiers - 1) {
                result.add(List.copyOf(current));
                current.clear();
                width = 0f;
            }
            current.add(i);
            width += block.width + 6f * scale;
        }
        if (!current.isEmpty()) result.add(List.copyOf(current));
        return List.copyOf(result);
    }

    private static long proportionalOffset(long span, int numerator, int denominator) {
        if (span <= 0L || numerator <= 0 || denominator <= 0) return 0L;
        return (long) Math.min(Long.MAX_VALUE, (double) span * numerator / denominator);
    }

    private static long safeAdd(long left, long right) {
        if (right > 0L && left > Long.MAX_VALUE - right) return Long.MAX_VALUE;
        return left + right;
    }

    private static float hash01(int line, int word) {
        int v = line * 1103515245 + word * 265443576;
        v ^= v >>> 16;
        return (v & 0x7fffffff) / (float) Integer.MAX_VALUE;
    }
    private static float clamp(float v, float min, float max) {
        return Float.isFinite(v) ? Math.max(min, Math.min(max, v)) : min;
    }

    private record Word(String text, int index, long startMs, long endMs) {}
    private record Block(int first, int second, float width) {}
    private static final class MutableWord {
        final Word source; final boolean keyword; final float width; final float scale; final int color;
        MutableWord(Word source, boolean keyword, float width, float scale, int color) {
            this.source = source; this.keyword = keyword; this.width = width; this.scale = scale; this.color = color;
        }
    }
    public record WordFrame(String text, int wordIndex, boolean keyword, int color,
                            float x, float y, float scale, float opacity) {}
    public record Frame(List<WordFrame> words, int lineIndex, boolean exiting, float opacity) {
        public Frame { words = words == null ? List.of() : List.copyOf(words); }
        public static Frame empty() { return new Frame(List.of(), -1, false, 0f); }
        public boolean isEmpty() { return words.isEmpty(); }
    }
}
