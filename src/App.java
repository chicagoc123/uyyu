import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.Executors;

public class App {
	public static void main(String[] args) {
		int port = 8080;
		if (args.length > 0) {
			try {
				port = Integer.parseInt(args[0]);
			} catch (NumberFormatException ignored) {
			}
		}

		Path root = Paths.get("public").toAbsolutePath().normalize();

		try {
			HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
			server.createContext("/", new StaticHandler(root));
			server.setExecutor(Executors.newFixedThreadPool(4));
			System.out.println("Serving " + root + " on http://localhost:" + port);
			System.out.println("Press Ctrl+C to stop.");
			server.start();
		} catch (IOException e) {
			System.err.println("Failed to start server: " + e.getMessage());
			e.printStackTrace();
			System.exit(1);
		}
	}

	static class StaticHandler implements HttpHandler {
		private final Path root;

		StaticHandler(Path root) {
			this.root = root;
		}

		@Override
		public void handle(HttpExchange exchange) throws IOException {
			String requestPath = exchange.getRequestURI().getPath();
			if (requestPath.equals("/")) requestPath = "/index.html";

			Path file = root.resolve(requestPath.substring(1)).normalize();

			if (!file.startsWith(root) || !Files.exists(file) || Files.isDirectory(file)) {
				byte[] notFound = "404 Not Found".getBytes();
				exchange.sendResponseHeaders(404, notFound.length);
				exchange.getResponseBody().write(notFound);
				exchange.close();
				return;
			}

			String contentType = Files.probeContentType(file);
			if (contentType == null) contentType = guessContentTypeByName(file.getFileName().toString());
			exchange.getResponseHeaders().set("Content-Type", contentType);

			byte[] data = Files.readAllBytes(file);
			exchange.sendResponseHeaders(200, data.length);
			exchange.getResponseBody().write(data);
			exchange.close();
		}

		private String guessContentTypeByName(String name) {
			String lower = name.toLowerCase();
			if (lower.endsWith(".html") || lower.endsWith(".htm")) return "text/html; charset=utf-8";
			if (lower.endsWith(".js")) return "application/javascript; charset=utf-8";
			if (lower.endsWith(".css")) return "text/css; charset=utf-8";
			if (lower.endsWith(".png")) return "image/png";
			if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
			if (lower.endsWith(".svg")) return "image/svg+xml";
			if (lower.endsWith(".json")) return "application/json; charset=utf-8";
			return "application/octet-stream";
		}
	}
}