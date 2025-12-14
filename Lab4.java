import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Лабораторна робота №4. Композиція класів.
 *
 * Завдання (за методичкою):
 * - Модифікувати ЛР №2: створити окремі класи для літер, слів, речень, розділових знаків та тексту.
 * - Слово складається з масиву літер; речення — з масиву слів та розділових знаків; текст — з масиву речень.
 * - Замінити послідовність табуляцій та пробілів одним пробілом.
 * - Виконати дію з ЛР2 відповідно до варіанта (C17): замінити слова заданої довжини визначеним рядком.
 *
 * Номер залікової книжки: 14309476
 */
public class Main {

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);

        final int n = 14309476;
        final int c3 = mod(n, 3);
        final int c17 = mod(n, 17);

        // Параметри завдання (задані у main)
        final int k = 4;
        final String replacement = "JAVA";
        final String input = "Java\t\tis  cool.   This\tlab has some words: code, test, data, task!\nWill  you pass it? Make sure your\twork is neat.";

        System.out.printf("n=%d -> C3=%d, C17=%d%n", n, c3, c17);
        System.out.println("Task: replace words of length k with the given string, using composition classes.");
        System.out.printf("k=%d, replacement='%s'%n%n", k, replacement);

        try {
            if (k <= 0) throw new IllegalArgumentException("k must be positive");
            if (replacement == null) throw new IllegalArgumentException("replacement must not be null");
            if (input == null) throw new IllegalArgumentException("input must not be null");

            // 1) Нормалізація пробілів/табуляцій
            String normalized = normalizeSpaces(input);

            // 2) Побудова моделі Text (композиція класів)
            Text text = TextParser.parse(normalized);

            System.out.println("Original text (normalized):");
            System.out.println(text.toPlainString());

            // 3) Дія з ЛР2 (C17=15): заміна слів довжини k
            text.replaceWordsByLength(k, new Word(replacement));

            System.out.println("\nModified text:");
            System.out.println(text.toPlainString());

        } catch (IllegalArgumentException ex) {
            System.err.println("Input error: " + ex.getMessage());
        } catch (Exception ex) {
            System.err.println("Unexpected error: " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }
    }

    /**
     * Safe modulo for non-negative result.
     */
    private static int mod(int a, int m) {
        if (m == 0) throw new ArithmeticException("Modulo by zero");
        int r = a % m;
        return (r < 0) ? (r + m) : r;
    }

    /**
     * Replaces any sequence of spaces and tabulations with a single space.
     * Also converts new lines to spaces to keep text in one line representation.
     */
    private static String normalizeSpaces(String s) {
        // replace newlines with spaces, then collapse spaces/tabs
        String t = s.replace('\n', ' ');
        return t.replaceAll("[\t ]+", " ").trim();
    }
}

/**
 * Letter represents a single character (a letter).
 */
final class Letter {
    private final char ch;

    public Letter(char ch) {
        if (!Character.isLetter(ch)) {
            throw new IllegalArgumentException("Letter must be an alphabetic character");
        }
        this.ch = ch;
    }

    public char getChar() {
        return ch;
    }
}

/**
 * Word is composed of an array of letters.
 */
final class Word implements SentencePart {
    private final Letter[] letters;

    public Word(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Word value must not be null/blank");
        }
        // Allow only letters in word; validation is done here
        for (int i = 0; i < value.length(); i++) {
            if (!Character.isLetter(value.charAt(i))) {
                throw new IllegalArgumentException("Word must contain only letters: " + value);
            }
        }
        this.letters = new Letter[value.length()];
        for (int i = 0; i < value.length(); i++) {
            this.letters[i] = new Letter(value.charAt(i));
        }
    }

    public int length() {
        return letters.length;
    }

    public String toPlainString() {
        StringBuilder sb = new StringBuilder();
        for (Letter l : letters) {
            sb.append(l.getChar());
        }
        return sb.toString();
    }

    @Override
    public String asString() {
        return toPlainString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Word word = (Word) o;
        return this.toPlainString().equals(word.toPlainString());
    }

    @Override
    public int hashCode() {
        return Objects.hash(toPlainString());
    }
}

/**
 * Punctuation is a separate part of a sentence.
 */
final class Punctuation implements SentencePart {
    private final char symbol;

    public Punctuation(char symbol) {
        if (!isPunctuation(symbol)) {
            throw new IllegalArgumentException("Unsupported punctuation: " + symbol);
        }
        this.symbol = symbol;
    }

    public char getSymbol() {
        return symbol;
    }

    public static boolean isPunctuation(char c) {
        return c == '.' || c == ',' || c == '!' || c == '?' || c == ':' || c == ';';
    }

    @Override
    public String asString() {
        return String.valueOf(symbol);
    }
}

/**
 * Common interface for sentence parts (word or punctuation).
 */
interface SentencePart {
    /**
     * @return string representation of this part
     */
    String asString();
}

/**
 * Sentence is composed of an array of parts (words and punctuation).
 */
final class Sentence {
    private final SentencePart[] parts;

    public Sentence(SentencePart[] parts) {
        if (parts == null || parts.length == 0) {
            throw new IllegalArgumentException("Sentence parts must not be null/empty");
        }
        this.parts = parts;
    }

    public SentencePart[] getParts() {
        return parts;
    }

    public void replaceWordsByLength(int k, Word replacement) {
        for (int i = 0; i < parts.length; i++) {
            if (parts[i] instanceof Word w) {
                if (w.length() == k) {
                    parts[i] = replacement;
                }
            }
        }
    }

    public String toPlainString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            SentencePart part = parts[i];
            if (part instanceof Punctuation) {
                // punctuation sticks to previous token, no leading space
                sb.append(part.asString());
            } else {
                // word: add space if needed
                if (sb.length() > 0 && sb.charAt(sb.length() - 1) != ' ') {
                    sb.append(' ');
                }
                sb.append(part.asString());
            }
        }
        return sb.toString().trim();
    }
}

/**
 * Text is composed of an array of sentences.
 */
final class Text {
    private final Sentence[] sentences;

    public Text(Sentence[] sentences) {
        if (sentences == null || sentences.length == 0) {
            throw new IllegalArgumentException("Text sentences must not be null/empty");
        }
        this.sentences = sentences;
    }

    public void replaceWordsByLength(int k, Word replacement) {
        for (Sentence s : sentences) {
            s.replaceWordsByLength(k, replacement);
        }
    }

    public String toPlainString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < sentences.length; i++) {
            if (i > 0) sb.append(' ');
            sb.append(sentences[i].toPlainString());
        }
        return sb.toString();
    }
}

/**
 * Utility parser that converts a normalized string into Text (composition structure).
 * Assumes that whitespace is already normalized to single spaces.
 */
final class TextParser {
    private TextParser() { }

    public static Text parse(String normalized) {
        if (normalized == null || normalized.isBlank()) {
            throw new IllegalArgumentException("normalized text must not be null/blank");
        }

        List<Sentence> sentences = new ArrayList<>();

        // Split to sentences by . ! ? keeping delimiters (punctuation)
        Pattern sentencePattern = Pattern.compile("[^.!?]+[.!?]?");
        Matcher m = sentencePattern.matcher(normalized);

        while (m.find()) {
            String s = m.group().trim();
            if (s.isEmpty()) continue;

            Sentence sentence = parseSentence(s);
            sentences.add(sentence);
        }

        if (sentences.isEmpty()) {
            throw new IllegalArgumentException("No sentences parsed");
        }

        return new Text(sentences.toArray(new Sentence[0]));
    }

    private static Sentence parseSentence(String s) {
        List<SentencePart> parts = new ArrayList<>();

        int i = 0;
        while (i < s.length()) {
            char c = s.charAt(i);

            if (c == ' ') {
                i++;
                continue;
            }

            if (Punctuation.isPunctuation(c)) {
                parts.add(new Punctuation(c));
                i++;
                continue;
            }

            if (Character.isLetter(c)) {
                int j = i;
                while (j < s.length() && Character.isLetter(s.charAt(j))) {
                    j++;
                }
                String word = s.substring(i, j);
                parts.add(new Word(word));
                i = j;
                continue;
            }

            // Any other character is treated as separator (skip)
            i++;
        }

        if (parts.isEmpty()) {
            throw new IllegalArgumentException("Empty sentence after parsing: " + s);
        }

        return new Sentence(parts.toArray(new SentencePart[0]));
    }
}
