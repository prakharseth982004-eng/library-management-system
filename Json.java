import java.util.LinkedHashMap;
import java.util.Map;

/** A very small JSON helper (no external library): writing text and reading flat objects. */
public class Json {

    /** Turns text into a JSON string with quotes, for example: He said "hi" becomes "He said \"hi\"". */
    public static String quote(String text) {
        StringBuilder sb = new StringBuilder("\"");
        for (char c : text.toCharArray()) {
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.append('"').toString();
    }

    /** Reads a flat JSON object such as {"title":"A","id":3}. All values are returned as text. */
    public static Map<String, String> parseObject(String text) {
        Map<String, String> result = new LinkedHashMap<>();
        int[] pos = {0};
        skipSpaces(text, pos);
        expect(text, pos, '{');
        skipSpaces(text, pos);
        if (peek(text, pos) == '}') {
            pos[0]++;
            finish(text, pos);
            return result;
        }
        while (true) {
            skipSpaces(text, pos);
            String key = readString(text, pos);
            skipSpaces(text, pos);
            expect(text, pos, ':');
            skipSpaces(text, pos);
            String value = peek(text, pos) == '"' ? readString(text, pos) : readBare(text, pos);
            result.put(key, value);
            skipSpaces(text, pos);
            char next = peek(text, pos);
            pos[0]++;
            if (next == '}') {
                break;
            }
            if (next != ',') {
                throw new IllegalArgumentException("Invalid JSON");
            }
        }
        finish(text, pos);
        return result;
    }

    private static char peek(String text, int[] pos) {
        if (pos[0] >= text.length()) {
            throw new IllegalArgumentException("Invalid JSON");
        }
        return text.charAt(pos[0]);
    }

    private static void expect(String text, int[] pos, char c) {
        if (peek(text, pos) != c) {
            throw new IllegalArgumentException("Invalid JSON");
        }
        pos[0]++;
    }

    private static void skipSpaces(String text, int[] pos) {
        while (pos[0] < text.length() && Character.isWhitespace(text.charAt(pos[0]))) {
            pos[0]++;
        }
    }

    private static void finish(String text, int[] pos) {
        skipSpaces(text, pos);
        if (pos[0] != text.length()) {
            throw new IllegalArgumentException("Invalid JSON");
        }
    }

    /** Reads numbers, true, false or null. */
    private static String readBare(String text, int[] pos) {
        int start = pos[0];
        while (pos[0] < text.length() && (Character.isLetterOrDigit(text.charAt(pos[0]))
                || "+-.".indexOf(text.charAt(pos[0])) >= 0)) {
            pos[0]++;
        }
        if (pos[0] == start) {
            throw new IllegalArgumentException("Invalid JSON");
        }
        String value = text.substring(start, pos[0]);
        return value.equals("null") ? "" : value;
    }

    private static String readString(String text, int[] pos) {
        expect(text, pos, '"');
        StringBuilder sb = new StringBuilder();
        while (true) {
            char c = peek(text, pos);
            pos[0]++;
            if (c == '"') {
                return sb.toString();
            }
            if (c != '\\') {
                sb.append(c);
                continue;
            }
            char e = peek(text, pos);
            pos[0]++;
            switch (e) {
                case 'n': sb.append('\n'); break;
                case 't': sb.append('\t'); break;
                case 'r': sb.append('\r'); break;
                case 'b': sb.append('\b'); break;
                case 'f': sb.append('\f'); break;
                case '"': sb.append('"'); break;
                case '\\': sb.append('\\'); break;
                case '/': sb.append('/'); break;
                case 'u':
                    if (pos[0] + 4 > text.length()) {
                        throw new IllegalArgumentException("Invalid JSON");
                    }
                    sb.append((char) Integer.parseInt(text.substring(pos[0], pos[0] + 4), 16));
                    pos[0] += 4;
                    break;
                default:
                    throw new IllegalArgumentException("Invalid JSON");
            }
        }
    }
}
