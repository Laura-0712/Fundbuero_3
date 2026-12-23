import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executors;

public class SWE1LocalHttpServer {
    private static final int MAX_REQUEST_BYTES = 65536;
    private final HttpServer server;
    private final IRueckgabeAPI rueckgabeAPI;

    public SWE1LocalHttpServer(IRueckgabeAPI rueckgabeAPI) throws IOException {
        if (rueckgabeAPI == null) {
            throw new IllegalArgumentException("RueckgabeAPI darf nicht null sein.");
        }
        this.rueckgabeAPI = rueckgabeAPI;
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 8080), 0);
        server.setExecutor(Executors.newSingleThreadExecutor());
        server.createContext("/", this::handlePage);
        server.createContext("/api/eigentumsnachweis", this::handleEigentumsnachweis);
    }

    public void start() {
        server.start();
    }

    private void handlePage(HttpExchange exchange) throws IOException {
        if (!"GET".equals(exchange.getRequestMethod())
                || !("/".equals(exchange.getRequestURI().getPath())
                || "/index.html".equals(exchange.getRequestURI().getPath()))) {
            sendError(exchange, 404, "Seite nicht gefunden.");
            return;
        }

        byte[] page = Files.readAllBytes(Paths.get("prototype", "index.html"));
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(200, page.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(page);
        }
    }

    private void handleEigentumsnachweis(HttpExchange exchange) throws IOException {
        if (!"/api/eigentumsnachweis".equals(exchange.getRequestURI().getPath())) {
            sendError(exchange, 404, "Endpunkt nicht gefunden.");
            return;
        }
        if (!"POST".equals(exchange.getRequestMethod())) {
            exchange.getResponseHeaders().set("Allow", "POST");
            sendError(exchange, 405, "Nur POST ist erlaubt.");
            return;
        }
        String contentType = exchange.getRequestHeaders().getFirst("Content-Type");
        String mediaType = contentType == null ? "" : contentType.toLowerCase(Locale.ROOT).trim();
        if (!mediaType.equals("application/json") && !mediaType.startsWith("application/json;")) {
            sendError(exchange, 400, "Content-Type muss application/json sein.");
            return;
        }

        Map<String, String> request;
        try (InputStream input = exchange.getRequestBody()) {
            request = parseJsonObject(readRequestBody(input));
        } catch (IllegalArgumentException exception) {
            sendError(exchange, 400, exception.getMessage());
            return;
        }
        if (!request.containsKey("anfrageId") || !request.containsKey("antwort")) {
            sendError(exchange, 400, "anfrageId und antwort werden benoetigt.");
            return;
        }

        PruefErgebnis result;
        try {
            result = rueckgabeAPI.pruefeEigentumsnachweis(
                    request.get("anfrageId"), request.get("antwort"));
        } catch (IllegalArgumentException exception) {
            String message = exception.getMessage();
            int status = message != null && message.startsWith("Rueckgabeanfrage nicht gefunden:")
                    ? 404 : 400;
            sendError(exchange, status, message);
            return;
        }

        String json = "{"
                + "\"erfolgreich\":" + result.isErfolgreich() + ","
                + "\"gesperrt\":" + result.isGesperrt() + ","
                + "\"verbleibendeVersuche\":" + result.getVerbleibendeVersuche() + ","
                + "\"anfrageStatus\":" + jsonString(result.getAnfrageStatus()) + ","
                + "\"fundStatus\":" + jsonString(result.getFundStatus()) + ","
                + "\"meldung\":" + jsonString(result.getMeldung())
                + "}";
        sendJson(exchange, 200, json);
    }

    private static byte[] readRequestBody(InputStream input) throws IOException {
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int total = 0;
        int count;
        while ((count = input.read(buffer)) != -1) {
            total += count;
            if (total > MAX_REQUEST_BYTES) {
                throw new IllegalArgumentException("Die Anfrage ist zu gross.");
            }
            body.write(buffer, 0, count);
        }
        return body.toByteArray();
    }

    private static Map<String, String> parseJsonObject(byte[] body) {
        return new JsonObjectParser(new String(body, StandardCharsets.UTF_8)).parse();
    }

    private static void sendError(HttpExchange exchange, int status, String message)
            throws IOException {
        sendJson(exchange, status, "{\"fehler\":" + jsonString(message) + "}");
    }

    private static void sendJson(HttpExchange exchange, int status, String json)
            throws IOException {
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(status, body.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(body);
        }
    }

    private static String jsonString(String value) {
        if (value == null) {
            return "null";
        }
        StringBuilder escaped = new StringBuilder("\"");
        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);
            switch (character) {
                case '"':
                    escaped.append("\\\"");
                    break;
                case '\\':
                    escaped.append("\\\\");
                    break;
                case '\b':
                    escaped.append("\\b");
                    break;
                case '\f':
                    escaped.append("\\f");
                    break;
                case '\n':
                    escaped.append("\\n");
                    break;
                case '\r':
                    escaped.append("\\r");
                    break;
                case '\t':
                    escaped.append("\\t");
                    break;
                default:
                    if (character < 0x20) {
                        escaped.append(String.format("\\u%04x", (int) character));
                    } else {
                        escaped.append(character);
                    }
            }
        }
        return escaped.append('"').toString();
    }

    private static final class JsonObjectParser {
        private final String source;
        private int index;

        private JsonObjectParser(String source) {
            this.source = source;
        }

        private Map<String, String> parse() {
            Map<String, String> values = new HashMap<>();
            skipWhitespace();
            expect('{');
            skipWhitespace();
            if (take('}')) {
                ensureEnd();
                return values;
            }
            while (true) {
                skipWhitespace();
                String key = parseString();
                skipWhitespace();
                expect(':');
                skipWhitespace();
                String value = parseValue();
                if (values.containsKey(key)) {
                    throw invalidJson();
                }
                values.put(key, value);
                skipWhitespace();
                if (take('}')) {
                    ensureEnd();
                    return values;
                }
                expect(',');
            }
        }

        private String parseValue() {
            if (source.startsWith("null", index)) {
                index += 4;
                return null;
            }
            return parseString();
        }

        private String parseString() {
            expect('"');
            StringBuilder value = new StringBuilder();
            while (index < source.length()) {
                char character = source.charAt(index++);
                if (character == '"') {
                    return value.toString();
                }
                if (character == '\\') {
                    if (index >= source.length()) {
                        throw invalidJson();
                    }
                    char escape = source.charAt(index++);
                    switch (escape) {
                        case '"':
                        case '\\':
                        case '/':
                            value.append(escape);
                            break;
                        case 'b':
                            value.append('\b');
                            break;
                        case 'f':
                            value.append('\f');
                            break;
                        case 'n':
                            value.append('\n');
                            break;
                        case 'r':
                            value.append('\r');
                            break;
                        case 't':
                            value.append('\t');
                            break;
                        case 'u':
                            value.append(parseUnicodeEscape());
                            break;
                        default:
                            throw invalidJson();
                    }
                } else {
                    if (character < 0x20) {
                        throw invalidJson();
                    }
                    value.append(character);
                }
            }
            throw invalidJson();
        }

        private char parseUnicodeEscape() {
            if (index + 4 > source.length()) {
                throw invalidJson();
            }
            try {
                char value = (char) Integer.parseInt(source.substring(index, index + 4), 16);
                index += 4;
                return value;
            } catch (NumberFormatException exception) {
                throw invalidJson();
            }
        }

        private void skipWhitespace() {
            while (index < source.length() && Character.isWhitespace(source.charAt(index))) {
                index++;
            }
        }

        private boolean take(char expected) {
            if (index < source.length() && source.charAt(index) == expected) {
                index++;
                return true;
            }
            return false;
        }

        private void expect(char expected) {
            if (!take(expected)) {
                throw invalidJson();
            }
        }

        private void ensureEnd() {
            skipWhitespace();
            if (index != source.length()) {
                throw invalidJson();
            }
        }

        private IllegalArgumentException invalidJson() {
            return new IllegalArgumentException("Ungueltiges JSON-Format.");
        }
    }
}
