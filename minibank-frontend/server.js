import { createServer, request as httpRequest } from "node:http";
import { readFile } from "node:fs/promises";
import { extname, join, normalize } from "node:path";
import { fileURLToPath } from "node:url";

const root = fileURLToPath(new URL(".", import.meta.url));
const port = Number(process.env.PORT || 5173);
const host = process.env.HOST || "127.0.0.1";
const backendOrigin = process.env.MINIBANK_API || "http://localhost:8080";

const mimeTypes = {
  ".html": "text/html; charset=utf-8",
  ".css": "text/css; charset=utf-8",
  ".js": "text/javascript; charset=utf-8",
  ".json": "application/json; charset=utf-8",
  ".svg": "image/svg+xml",
  ".ico": "image/x-icon"
};

function sendJson(response, status, payload) {
  const body = JSON.stringify(payload);
  response.writeHead(status, {
    "Content-Type": "application/json; charset=utf-8",
    "Content-Length": Buffer.byteLength(body)
  });
  response.end(body);
}

function proxyToBackend(clientRequest, clientResponse) {
  const targetUrl = new URL(clientRequest.url.replace(/^\/api/, "") || "/", backendOrigin);
  const headers = { ...clientRequest.headers };
  delete headers.host;

  const backendRequest = httpRequest(
    targetUrl,
    {
      method: clientRequest.method,
      headers,
      timeout: 15000
    },
    (backendResponse) => {
      const responseHeaders = {
        ...backendResponse.headers,
        "Access-Control-Allow-Origin": "*"
      };
      clientResponse.writeHead(backendResponse.statusCode || 502, responseHeaders);
      backendResponse.pipe(clientResponse);
    }
  );

  backendRequest.on("timeout", () => {
    backendRequest.destroy(new Error("Backend request timed out"));
  });

  backendRequest.on("error", (error) => {
    sendJson(clientResponse, 502, {
      error: "Backend is not reachable",
      detail: error.message,
      backend: backendOrigin
    });
  });

  clientRequest.pipe(backendRequest);
}

async function serveStatic(request, response) {
  const url = new URL(request.url, `http://${request.headers.host}`);
  const cleanPath = normalize(decodeURIComponent(url.pathname)).replace(/^(\.\.[/\\])+/, "");
  const filePath = join(root, cleanPath === "/" ? "index.html" : cleanPath);

  if (!filePath.startsWith(root)) {
    response.writeHead(403);
    response.end("Forbidden");
    return;
  }

  try {
    const content = await readFile(filePath);
    response.writeHead(200, {
      "Content-Type": mimeTypes[extname(filePath)] || "application/octet-stream",
      "Cache-Control": "no-store"
    });
    response.end(content);
  } catch {
    const fallback = await readFile(join(root, "index.html"));
    response.writeHead(200, {
      "Content-Type": mimeTypes[".html"],
      "Cache-Control": "no-store"
    });
    response.end(fallback);
  }
}

function handleRequest(request, response) {
  if (request.url?.startsWith("/api/") || request.url === "/api") {
    proxyToBackend(request, response);
    return;
  }

  serveStatic(request, response);
}

function listen(candidatePort, attemptsLeft = 8) {
  const staticServer = createServer(handleRequest);

  staticServer.once("error", (error) => {
    if (error.code === "EADDRINUSE" && attemptsLeft > 0) {
      listen(candidatePort + 1, attemptsLeft - 1);
      return;
    }

    throw error;
  });

  staticServer.listen(candidatePort, host, () => {
    console.log(`MiniBank frontend: http://${host}:${candidatePort}`);
    console.log(`Proxy target: ${backendOrigin}`);
  });
}

listen(port);
