import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * A web server for the Deck Creator app. It serves the frontend files from
 * src/ and gives the frontend access to a single FlashDeck through these
 * HTTP requests:
 *
 *   GET  /api/list                          all cards as JSON, in the order they were added
 *   GET  /api/answer?question=Q             the answer to Q as plain text; 400 if Q is
 *                                           blank, 404 if Q is not in the deck
 *   GET  /api/draw                          a random question as plain text; 404 if the
 *                                           deck is empty
 *   POST /api/add     question=Q&answer=A   adds or updates a card and returns all cards
 *                                           as JSON; 400 if Q or A is blank
 *   POST /api/remove  question=Q            removes a card and returns {"removed": true|false};
 *                                           400 if Q is blank
 *
 * POST parameters may be sent as a form-encoded body (e.g. fetch with
 * URLSearchParams) or in the query string. The deck is kept in memory, so it
 * starts empty each time the server starts.
 */
public class FlashCardWebApp {

  private final FlashDeck deck = new FlashDeck();

  public static void main(String[] args) throws IOException {
    FlashCardWebApp app = new FlashCardWebApp();
    HttpServer server = HttpServer.create(new InetSocketAddress(7070), 0);
    server.createContext("/", app::handle);
    server.start();
    System.out.println("FlashCardWebApp running at http://localhost:7070/");
  }

  /**
   * Handles one HTTP request by sending it to the right handler for its path
   * and method, then closes the exchange.
   * @param exchange the request to handle and its response; not null
   * @throws IOException if reading the request or writing the response fails
   * @modifies exchange, this.deck
   * @effects sends the frontend file for "/", "/index.html", "/index.js", or "/style.css";
   *          handles GET /api/list, /api/answer, /api/draw and POST /api/add, /api/remove;
   *          sends 405 for a known API path with the wrong method, and 404 for any other path
   */
  private void handle(HttpExchange exchange) throws IOException {
    try {
      String method = exchange.getRequestMethod();
      String path = exchange.getRequestURI().getPath();

      if (path.equals("/") || path.equals("/index.html")) {
        serveFile(exchange, method, "src/index.html", "text/html");
      } else if (path.equals("/index.js")) {
        serveFile(exchange, method, "src/index.js", "text/javascript");
      } else if (path.equals("/style.css")) {
        serveFile(exchange, method, "src/style.css", "text/css");
      } else if (path.equals("/api/list") || path.equals("/api/answer")
          || path.equals("/api/draw")) {
        if (method.equals("GET")) {
          handleView(exchange, path);
        } else {
          sendText(exchange, 405, "text/plain", "Method Not Allowed");
        }
      } else if (path.equals("/api/add") || path.equals("/api/remove")) {
        if (method.equals("POST")) {
          handleUpdate(exchange, path);
        } else {
          sendText(exchange, 405, "text/plain", "Method Not Allowed");
        }
      } else {
        sendText(exchange, 404, "text/plain", "Not Found");
      }
    } finally {
      exchange.close();
    }
  }

  /**
   * Handles the GET requests that read the deck without changing it.
   * @param exchange the request to handle and its response; not null
   * @param path the request's path; one of "/api/list", "/api/answer", or "/api/draw"
   * @throws IOException if reading the request or writing the response fails
   * @modifies exchange
   * @effects for /api/list, sends all cards as JSON; for /api/answer, sends the answer to
   *          the "question" parameter; for /api/draw, sends a random question. Sends 400 if
   *          the question is null or blank, and 404 if it is not in the deck or the deck is empty
   */
  private void handleView(HttpExchange exchange, String path) throws IOException {
    Map<String, String> params = readParams(exchange);
    try {
      if (path.equals("/api/list")) {
        sendText(exchange, 200, "application/json", cardsJson());
      } else if (path.equals("/api/answer")) {
        sendText(exchange, 200, "text/plain", deck.getAnswer(params.get("question")));
      } else { // /api/draw
        sendText(exchange, 200, "text/plain", deck.getRandomCard());
      }
    } catch (IllegalArgumentException e) {
      sendText(exchange, 400, "text/plain", e.getMessage());
    } catch (NoSuchElementException e) {
      sendText(exchange, 404, "text/plain", e.getMessage());
    }
  }

  /**
   * Handles the POST requests that change the deck.
   * @param exchange the request to handle and its response; not null
   * @param path the request's path; either "/api/add" or "/api/remove"
   * @throws IOException if reading the request or writing the response fails
   * @modifies exchange, this.deck
   * @effects for /api/add, adds the card given by the "question" and "answer" parameters
   *          (replacing the answer if the question is already in the deck) and sends all
   *          cards as JSON; for /api/remove, removes the card with the "question" parameter
   *          and sends whether one was removed. Sends 400 and leaves the deck unchanged if a
   *          parameter is null or blank
   */
  private void handleUpdate(HttpExchange exchange, String path) throws IOException {
    Map<String, String> params = readParams(exchange);
    try {
      if (path.equals("/api/add")) {
        deck.addCard(params.get("question"), params.get("answer"));
        sendText(exchange, 200, "application/json", cardsJson());
      } else { // /api/remove
        boolean removed = deck.removeCard(params.get("question"));
        sendText(exchange, 200, "application/json", "{\"removed\": " + removed + "}");
      }
    } catch (IllegalArgumentException e) {
      sendText(exchange, 400, "text/plain", e.getMessage());
    }
  }

  /**
   * Returns every card in the deck as a JSON array.
   * @return a JSON array of {"question": q, "answer": a} objects, one per card,
   *         in the order the cards were added; never null
   */
  private String cardsJson() {
    List<String> questions = deck.getQuestions();
    StringBuilder sb = new StringBuilder("[");
    for (int i = 0; i < questions.size(); i++) {
      String q = questions.get(i);
      if (i > 0) {
        sb.append(", ");
      }
      sb.append("{\"question\": ").append(jsonString(q))
        .append(", \"answer\": ").append(jsonString(deck.getAnswer(q))).append("}");
    }
    return sb.append("]").toString();
  }

    /**
   * Returns the given text as a quoted JSON string.
   * @param value the text to quote; not null
   * @return value in double quotes, with backslashes, quotes, and newlines escaped
   */
  private static String jsonString(String value) {
    return "\"" + value.replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\n", "\\n") + "\"";
  }

  /**
   * Reads the parameters of a request from its query string and, for a POST
   * request, its form-encoded body.
   * @param exchange the request to read; not null
   * @return a new map from each parameter name to its decoded value; never null.
   *         If a name appears in both the query string and the body, the body's value is used
   * @throws IOException if reading the request body fails
   */
  private static Map<String, String> readParams(HttpExchange exchange) throws IOException {
    Map<String, String> params = new HashMap<>();
    parseInto(exchange.getRequestURI().getRawQuery(), params);
    if (exchange.getRequestMethod().equals("POST")) {
      String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
      parseInto(body, params);
    }
    return params;
  }
  /**
   * Decodes URL-encoded parameters into plain text and adds them to a map
   * @param encoded the encoded parameters; may be null or empty, in which case nothing is added
   * @param params the map to add the parameters to; not null
   * @modifies params
   * @effects for each name=value pair in encoded, puts the decoded name and value into params,
   *          replacing any earlier value for that name. A pair with no "=" gets the value ""
   */
  private static void parseInto(String encoded, Map<String, String> params) {
    if (encoded == null || encoded.isEmpty()) {
      return;
    }
    for (String pair : encoded.split("&")) {
      int eq = pair.indexOf('=');
      String key;
      String value;
      if (eq < 0) {
        key = pair;
        value = "";
      } else {
        key = pair.substring(0, eq);
        value = pair.substring(eq + 1);
      }
      params.put(URLDecoder.decode(key, StandardCharsets.UTF_8),
          URLDecoder.decode(value, StandardCharsets.UTF_8));
    }
  }

  /**
   * Sends a file from disk as the response.
   * @param exchange the request to respond to; not null
   * @param method the request's HTTP method; not null
   * @param file the path of the file to send, relative to where the server was started; not null
   * @param contentType the MIME type of the file, e.g. "text/html"; not null
   * @throws IOException if reading the file or writing the response fails
   * @modifies exchange
   * @effects sends the file with status 200 if method is GET and the file exists;
   *          otherwise sends 405 if method is not GET, or 404 if the file is missing
   */
  private static void serveFile(HttpExchange exchange, String method, String file,
      String contentType) throws IOException {
    if (!method.equals("GET")) {
      sendText(exchange, 405, "text/plain", "Method Not Allowed");
      return;
    }
    Path p = Path.of(file);
    if (!Files.exists(p)) {
      sendText(exchange, 404, "text/plain", "Missing file: " + file);
      return;
    }
    send(exchange, 200, contentType, Files.readAllBytes(p));
  }

  /**
   * Sends text as the response, encoded as UTF-8.
   * @param exchange the request to respond to; not null
   * @param status the HTTP status code to send, e.g. 200 or 404
   * @param contentType the MIME type of the text, e.g. "text/plain"; not null
   * @param text the response body; not null
   * @throws IOException if writing the response fails
   * @modifies exchange
   * @effects sends status, contentType, and text as the response
   */
  private static void sendText(HttpExchange exchange, int status, String contentType,
      String text) throws IOException {
    send(exchange, status, contentType, text.getBytes(StandardCharsets.UTF_8));
  }

  /**
   * Sends bytes as the response.
   * @param exchange the request to respond to; not null
   * @param status the HTTP status code to send, e.g. 200 or 404
   * @param contentType the MIME type of the body, e.g. "text/html"; not null
   * @param body the response body; not null
   * @throws IOException if writing the response fails
   * @modifies exchange
   * @effects sets the Content-Type header, then sends status and body as the response
   */
  private static void send(HttpExchange exchange, int status, String contentType,
      byte[] body) throws IOException {
    exchange.getResponseHeaders().set("Content-Type", contentType + "; charset=utf-8");
    exchange.sendResponseHeaders(status, body.length);
    try (OutputStream out = exchange.getResponseBody()) {
      out.write(body);
    }
  }
}
