import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Web edition: a REST API and a web page, built only with the Java standard library.
 * The server handles one request at a time, so the library data is never changed by two requests together.
 */
public class WebServer {
    private static final Logger LOG = Logger.getLogger("library");
    private static final int MAX_BODY_BYTES = 10_000;
    private static final String JSON = "application/json; charset=utf-8";

    private final LibraryService library;
    private final String version;

    public WebServer(LibraryService library, String version) {
        this.library = library;
        this.version = version;
    }

    public HttpServer start(String host, int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(host, port), 0);
        server.createContext("/", this::handle);
        server.start();
        return server;
    }

    /** A problem that is sent back to the client with a status code. */
    private static class HttpError extends RuntimeException {
        final int status;

        HttpError(int status, String message) {
            super(message);
            this.status = status;
        }
    }

    private static class Reply {
        final int status;
        final String type;
        final String body;

        Reply(int status, String type, String body) {
            this.status = status;
            this.type = type;
            this.body = body;
        }
    }

    private static Reply json(int status, String body) {
        return new Reply(status, JSON, body);
    }

    private static Reply error(int status, String message) {
        return json(status, "{\"error\":" + Json.quote(message) + "}");
    }

    private void handle(HttpExchange ex) throws IOException {
        String method = ex.getRequestMethod();
        String path = ex.getRequestURI().getPath();
        Reply reply;
        try {
            reply = route(ex, method, path);
        } catch (HttpError e) {
            reply = error(e.status, e.getMessage());
        } catch (LibraryException e) {
            reply = error(400, e.getMessage());
        } catch (IllegalArgumentException e) {
            reply = error(400, "Invalid request data");
        } catch (Exception e) {
            LOG.severe("Unexpected error: " + e);
            reply = error(500, "Internal server error");
        }
        LOG.info(method + " " + path + " -> " + reply.status);
        send(ex, reply);
    }

    private void send(HttpExchange ex, Reply reply) throws IOException {
        byte[] bytes = reply.body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", reply.type);
        ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        ex.getResponseHeaders().set("Content-Security-Policy",
                "default-src 'self' 'unsafe-inline'; frame-ancestors 'none'");
        ex.sendResponseHeaders(reply.status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private Reply route(HttpExchange ex, String method, String path) throws IOException, LibraryException {
        boolean get = method.equals("GET");
        boolean post = method.equals("POST");
        switch (path) {
            case "/":
                if (!get) throw new HttpError(405, "Method not allowed");
                return new Reply(200, "text/html; charset=utf-8", WebPage.HTML);
            case "/api/health":
                if (!get) throw new HttpError(405, "Method not allowed");
                return health();
            case "/api/books":
                if (get) return listBooks(queryParam(ex, "q"));
                if (post) return addBook(readBody(ex));
                throw new HttpError(405, "Method not allowed");
            case "/api/members":
                if (get) return listMembers();
                if (post) return addMember(readBody(ex));
                throw new HttpError(405, "Method not allowed");
            case "/api/issue":
                if (!post) throw new HttpError(405, "Method not allowed");
                return issue(readBody(ex));
            case "/api/return":
                if (!post) throw new HttpError(405, "Method not allowed");
                return giveBack(readBody(ex));
            case "/api/issued":
                if (!get) throw new HttpError(405, "Method not allowed");
                return listIssued();
            case "/api/backup":
                if (!post) throw new HttpError(405, "Method not allowed");
                return json(200, "{\"message\":\"Backup created\",\"folder\":"
                        + Json.quote(library.backupData()) + "}");
            default:
                throw new HttpError(404, "Not found");
        }
    }

    private String readBody(HttpExchange ex) throws IOException {
        try (InputStream in = ex.getRequestBody()) {
            byte[] data = in.readNBytes(MAX_BODY_BYTES + 1);
            if (data.length > MAX_BODY_BYTES) {
                throw new HttpError(413, "Request body is too large");
            }
            return new String(data, StandardCharsets.UTF_8);
        }
    }

    private String queryParam(HttpExchange ex, String name) {
        String query = ex.getRequestURI().getRawQuery();
        if (query == null) {
            return "";
        }
        for (String pair : query.split("&")) {
            int eq = pair.indexOf('=');
            if (eq > 0 && pair.substring(0, eq).equals(name)) {
                return URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8);
            }
        }
        return "";
    }

    private static String bookJson(Book b) {
        return "{\"id\":" + b.getId() + ",\"title\":" + Json.quote(b.getTitle())
                + ",\"author\":" + Json.quote(b.getAuthor()) + ",\"available\":" + b.isAvailable() + "}";
    }

    private static String memberJson(Member m) {
        return "{\"id\":" + m.getId() + ",\"name\":" + Json.quote(m.getName()) + "}";
    }

    private Reply health() {
        int books = library.getBooks().size();
        int issued = library.getActiveRecords().size();
        return json(200, "{\"status\":\"ok\",\"version\":" + Json.quote(version) + ",\"books\":" + books
                + ",\"members\":" + library.getMembers().size() + ",\"issued\":" + issued + "}");
    }

    private Reply listBooks(String keyword) {
        List<Book> books = keyword.isBlank() ? library.getBooks() : library.searchBooks(keyword);
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < books.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(bookJson(books.get(i)));
        }
        return json(200, sb.append(']').toString());
    }

    private Reply addBook(String body) throws LibraryException {
        Map<String, String> data = Json.parseObject(body);
        Book book = library.addBook(data.get("title"), data.get("author"));
        return json(201, bookJson(book));
    }

    private Reply listMembers() {
        StringBuilder sb = new StringBuilder("[");
        List<Member> members = library.getMembers();
        for (int i = 0; i < members.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(memberJson(members.get(i)));
        }
        return json(200, sb.append(']').toString());
    }

    private Reply addMember(String body) throws LibraryException {
        Map<String, String> data = Json.parseObject(body);
        Member member = library.addMember(data.get("name"));
        return json(201, memberJson(member));
    }

    private Reply issue(String body) throws LibraryException {
        Map<String, String> data = Json.parseObject(body);
        int bookId = Integer.parseInt(data.getOrDefault("bookId", ""));
        int memberId = Integer.parseInt(data.getOrDefault("memberId", ""));
        library.issueBook(bookId, memberId, LocalDate.now());
        return json(200, "{\"message\":\"Book issued\"}");
    }

    private Reply giveBack(String body) throws LibraryException {
        Map<String, String> data = Json.parseObject(body);
        int bookId = Integer.parseInt(data.getOrDefault("bookId", ""));
        int fine = library.returnBook(bookId, LocalDate.now());
        return json(200, "{\"message\":\"Book returned\",\"fine\":" + fine + "}");
    }

    private Reply listIssued() throws LibraryException {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (IssueRecord r : library.getActiveRecords()) {
            if (!first) sb.append(',');
            first = false;
            sb.append("{\"bookId\":").append(r.getBookId())
                    .append(",\"bookTitle\":").append(Json.quote(library.findBook(r.getBookId()).getTitle()))
                    .append(",\"memberId\":").append(r.getMemberId())
                    .append(",\"memberName\":").append(Json.quote(library.findMember(r.getMemberId()).getName()))
                    .append(",\"issueDate\":").append(Json.quote(r.getIssueDate().toString()))
                    .append('}');
        }
        return json(200, sb.append(']').toString());
    }
}
