package dev.nebula.client.music.net;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Dependency-free contract tests for the isolated music HTTP transport.
 * Run with ./gradlew httpTransportContractTest.
 */
public final class HttpTransportContractTest {
    private HttpTransportContractTest() {
    }

    public static void main(String[] args) throws Exception {
        sameOriginRedirectKeepsAuthorization();
        crossOriginRedirectStripsCredentials();
        post307PreservesMethodAndBody();
        post308PreservesMethodAndBody();
        post301SwitchesPostToGet();
        post302SwitchesToGet();
        post303SwitchesToGet();
        errorStatusAndBodyArePreserved();
        jsonContentTypeAndBodyArePreserved();
        oversizedTextResponseIsRejected();
        expiredGetDeadlineIsRejected();
        responseBodyAccessorIsDefensive();
        System.out.println("HttpTransport contract tests passed");
    }

    private static void sameOriginRedirectKeepsAuthorization() throws Exception {
        AtomicReference<String> authorization = new AtomicReference<>();
        withServer(server -> {
            server.createContext("/start", exchange -> redirect(exchange, 302, "/target"));
            server.createContext("/target", exchange -> {
                authorization.set(exchange.getRequestHeaders().getFirst("Authorization"));
                respond(exchange, 200, "ok");
            });
            HttpTransport.Response response = HttpTransport.get(url(server, "/start"),
                    Map.of("Authorization", "Bearer same-origin"));
            check(response.code() == 200, "same-origin redirect status");
        });
        check("Bearer same-origin".equals(authorization.get()),
                "same-origin redirect must retain Authorization");
    }

    private static void crossOriginRedirectStripsCredentials() throws Exception {
        AtomicReference<String> authorization = new AtomicReference<>();
        AtomicReference<String> cookie = new AtomicReference<>();
        withServer(target -> {
            target.createContext("/target", exchange -> {
                authorization.set(exchange.getRequestHeaders().getFirst("Authorization"));
                cookie.set(exchange.getRequestHeaders().getFirst("Cookie"));
                respond(exchange, 200, "ok");
            });
            withServer(source -> {
                source.createContext("/start", exchange ->
                        redirect(exchange, 302, url(target, "/target")));
                HttpTransport.Response response = HttpTransport.get(url(source, "/start"),
                        Map.of("Authorization", "Bearer secret", "Cookie", "sid=secret",
                                "X-Trace", "kept"));
                check(response.code() == 200, "cross-origin redirect status");
            });
        });
        check(authorization.get() == null, "cross-origin redirect leaked Authorization");
        check(cookie.get() == null, "cross-origin redirect leaked Cookie");
    }

    private static void post307PreservesMethodAndBody() throws Exception {
        AtomicReference<String> method = new AtomicReference<>();
        AtomicReference<String> body = new AtomicReference<>();
        withServer(server -> {
            server.createContext("/start", exchange -> redirect(exchange, 307, "/target"));
            server.createContext("/target", exchange -> {
                method.set(exchange.getRequestMethod());
                body.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
                respond(exchange, 200, "ok");
            });
            HttpTransport.Response response = HttpTransport.send("POST", url(server, "/start"),
                    Map.of("Content-Type", "application/x-www-form-urlencoded"), "a=1");
            check(response.code() == 200, "307 response status");
        });
        check("POST".equals(method.get()), "307 must preserve POST");
        check("a=1".equals(body.get()), "307 must preserve request body");
    }

    private static void post308PreservesMethodAndBody() throws Exception {
        AtomicReference<String> method = new AtomicReference<>();
        AtomicReference<String> body = new AtomicReference<>();
        withServer(server -> {
            server.createContext("/start", exchange -> redirect(exchange, 308, "/target"));
            server.createContext("/target", exchange -> {
                method.set(exchange.getRequestMethod());
                body.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
                respond(exchange, 200, "ok");
            });
            HttpTransport.Response response = HttpTransport.send("POST", url(server, "/start"),
                    Map.of("Content-Type", "application/x-www-form-urlencoded"), "a=308");
            check(response.code() == 200, "308 response status");
        });
        check("POST".equals(method.get()), "308 must preserve POST");
        check("a=308".equals(body.get()), "308 must preserve request body");
    }

    private static void post301SwitchesPostToGet() throws Exception {
        assertPostRedirectSwitchesToGet(301);
    }

    private static void post303SwitchesToGet() throws Exception {
        assertPostRedirectSwitchesToGet(303);
    }

    private static void assertPostRedirectSwitchesToGet(int status) throws Exception {
        AtomicReference<String> method = new AtomicReference<>();
        withServer(server -> {
            server.createContext("/start", exchange -> redirect(exchange, status, "/target"));
            server.createContext("/target", exchange -> {
                method.set(exchange.getRequestMethod());
                respond(exchange, 200, "ok");
            });
            HttpTransport.Response response = HttpTransport.send("POST", url(server, "/start"),
                    Map.of("Content-Type", "application/x-www-form-urlencoded"), "a=1");
            check(response.code() == 200, status + " response status");
        });
        check("GET".equals(method.get()), status + " POST must switch to GET");
    }

    private static void post302SwitchesToGet() throws Exception {
        AtomicReference<String> method = new AtomicReference<>();
        withServer(server -> {
            server.createContext("/start", exchange -> redirect(exchange, 302, "/target"));
            server.createContext("/target", exchange -> {
                method.set(exchange.getRequestMethod());
                respond(exchange, 200, "ok");
            });
            HttpTransport.Response response = HttpTransport.send("POST", url(server, "/start"),
                    Map.of("Content-Type", "application/x-www-form-urlencoded"), "a=1");
            check(response.code() == 200, "302 response status");
        });
        check("GET".equals(method.get()), "302 POST must switch to GET");
    }

    private static void errorStatusAndBodyArePreserved() throws Exception {
        AtomicReference<String> contentType = new AtomicReference<>();
        withServer(server -> {
            server.createContext("/form", exchange -> {
                contentType.set(exchange.getRequestHeaders().getFirst("Content-Type"));
                respond(exchange, 422, "provider-error");
            });
            HttpTransport.Response response = HttpTransport.send("POST", url(server, "/form"),
                    Map.of(), "a=1");
            check(response.code() == 422, "non-2xx status must be preserved");
            check("provider-error".equals(response.body()), "error response body must be preserved");
        });
        check(contentType.get() != null
                        && contentType.get().toLowerCase(java.util.Locale.ROOT)
                        .startsWith("application/x-www-form-urlencoded"),
                "form body must receive the default form content type");
    }

    private static void jsonContentTypeAndBodyArePreserved() throws Exception {
        AtomicReference<String> contentType = new AtomicReference<>();
        AtomicReference<String> body = new AtomicReference<>();
        withServer(server -> {
            server.createContext("/json", exchange -> {
                contentType.set(exchange.getRequestHeaders().getFirst("Content-Type"));
                body.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
                respond(exchange, 200, "{\\"ok\\":true}");
            });
            HttpTransport.Response response = HttpTransport.send("POST", url(server, "/json"),
                    Map.of("Content-Type", "application/json", "Authorization", "Bearer test"),
                    "{\\"query\\":\\"nebula\\"}");
            check(response.code() == 200, "JSON response status");
        });
        check("application/json".equals(contentType.get()), "JSON content type must be preserved");
        check("{\\"query\\":\\"nebula\\"}".equals(body.get()), "JSON request body must be preserved");
    }

    private static void oversizedTextResponseIsRejected() throws Exception {
        withServer(server -> {
            server.createContext("/large", exchange -> {
                byte[] bytes = new byte[(2 * 1024 * 1024) + 1];
                exchange.sendResponseHeaders(200, bytes.length);
                try (var output = exchange.getResponseBody()) {
                    output.write(bytes);
                }
            });
            boolean rejected = false;
            try {
                HttpTransport.get(url(server, "/large"), Map.of());
            } catch (IOException expected) {
                rejected = expected.getMessage() != null
                        && expected.getMessage().contains("exceeds");
            }
            check(rejected, "text response above 2 MiB must be rejected");
        });
    }

    private static void expiredGetDeadlineIsRejected() throws Exception {
        HttpTransport.DEADLINE.set(System.currentTimeMillis() + 100);
        try {
            boolean timedOut = false;
            try {
                HttpTransport.get("http://127.0.0.1:1/unused", Map.of());
            } catch (java.util.concurrent.TimeoutException expected) {
                timedOut = true;
            }
            check(timedOut, "expired GET deadline must throw TimeoutException");
        } finally {
            HttpTransport.DEADLINE.remove();
        }
    }

    private static void responseBodyAccessorIsDefensive() {
        byte[] original = new byte[]{1, 2, 3};
        HttpTransport.Response response = new HttpTransport.Response(200, original);
        original[0] = 9;
        byte[] exposed = response.rawBody();
        exposed[1] = 9;
        check(response.bodyBytes()[0] == 1 && response.bodyBytes()[1] == 2,
                "response bytes must be defensively copied");
    }

    private static void withServer(ServerAction action) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.start();
        try {
            action.run(server);
        } finally {
            server.stop(0);
        }
    }

    private static String url(HttpServer server, String path) {
        return "http://127.0.0.1:" + server.getAddress().getPort() + path;
    }

    private static void redirect(HttpExchange exchange, int status, String location) throws IOException {
        exchange.getResponseHeaders().set("Location", location);
        exchange.sendResponseHeaders(status, -1);
        exchange.close();
    }

    private static void respond(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        try (var output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    @FunctionalInterface
    private interface ServerAction {
        void run(HttpServer server) throws Exception;
    }
}
