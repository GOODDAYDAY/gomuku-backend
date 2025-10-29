package com.goody.nus.se.gomoku.gomoku.ai;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.goody.nus.se.gomoku.web.base.response.ApiResult;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lightweight GPT-powered AI move suggester for Practice mode.
 * Not used for ranked games.
 */
@Slf4j
@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class GptAiController {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    // API key fallback for test environment only. Prefer OPENAI_API_KEY env when present.
    private static final String OPENAI_API_KEY_FALLBACK = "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";
    private static final String OPENAI_BASE = System.getenv().getOrDefault("OPENAI_BASE", "https://api.openai.com");
    private static final String OPENAI_MODEL = System.getenv().getOrDefault("OPENAI_MODEL", "gpt-4o-mini");

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .build();

    @PostMapping("/gpt-move")
    public ApiResult<AiMove> suggestMove(@RequestBody AiRequest req) {
        try {
            int[][] board = req.getBoard();
            String next = req.getNext();
            if (board == null || board.length == 0 || next == null) {
                return ApiResult.failed(400, "Invalid request");
            }
            // Build compact prompt
            Map<String, Object> payload = new HashMap<>();
            payload.put("model", OPENAI_MODEL);
            payload.put("temperature", 0.1);
            payload.put("response_format", Map.of("type", "json_object"));

            String sys = "You are a Gomoku AI. The board is 15x15. 0=empty, 1=black, 2=white. " +
                    "Return a legal move as JSON: {\\\"x\\\":row,\\\"y\\\":col}. Only return JSON.";
            String user = "next=" + next + "; board=" + compressBoard(board);
            payload.put("messages", List.of(
                    Map.of("role", "system", "content", sys),
                    Map.of("role", "user", "content", user)
            ));

            String apiKey = System.getenv("OPENAI_API_KEY");
            if (apiKey == null || apiKey.isBlank()) {
                apiKey = OPENAI_API_KEY_FALLBACK;
            }
            String body = MAPPER.writeValueAsString(payload);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(OPENAI_BASE + "/v1/chat/completions"))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .timeout(Duration.ofSeconds(20))
                    .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> resp = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() / 100 != 2) {
                log.warn("OpenAI error (attempt1): status={}, body={}", resp.statusCode(), truncate(resp.body()));
                // Fallback: retry without response_format in case of 400 from older route
                payload.remove("response_format");
                String body2 = MAPPER.writeValueAsString(payload);
                HttpRequest request2 = HttpRequest.newBuilder()
                        .uri(URI.create(OPENAI_BASE + "/v1/chat/completions"))
                        .header("Content-Type", "application/json")
                        .header("Authorization", "Bearer " + apiKey)
                        .timeout(Duration.ofSeconds(20))
                        .POST(HttpRequest.BodyPublishers.ofString(body2, StandardCharsets.UTF_8))
                        .build();
                resp = http.send(request2, HttpResponse.BodyHandlers.ofString());
                if (resp.statusCode() / 100 != 2) {
                    log.warn("OpenAI error (attempt2): status={}, body={}", resp.statusCode(), truncate(resp.body()));
                    return ApiResult.failed(502, "AI service error (" + resp.statusCode() + ")");
                }
            }
            Map<String, Object> json = MAPPER.readValue(resp.body(), new TypeReference<>(){});
            String content = extractMessageContent(json);
            AiMove move = MAPPER.readValue(content, AiMove.class);
            if (!isLegalMove(board, move)) {
                // naive fallback: first empty near center
                move = fallbackMove(board);
            }
            return ApiResult.success(move);
        } catch (Exception e) {
            log.warn("AI move error", e);
            return ApiResult.failed(500, "Failed to get AI move");
        }
    }

    private static String truncate(String s) {
        if (s == null) return null;
        return s.length() > 500 ? s.substring(0, 500) + "..." : s;
    }

    private static boolean isLegalMove(int[][] b, AiMove m) {
        if (m == null) return false;
        int n = b.length;
        return m.x >= 0 && m.x < n && m.y >= 0 && m.y < n && b[m.x][m.y] == 0;
    }

    private static AiMove fallbackMove(int[][] b) {
        int n = b.length;
        int mid = n / 2;
        for (int r = Math.max(0, mid - 2); r < Math.min(n, mid + 3); r++) {
            for (int c = Math.max(0, mid - 2); c < Math.min(n, mid + 3); c++) {
                if (b[r][c] == 0) { AiMove m = new AiMove(); m.x = r; m.y = c; return m; }
            }
        }
        // absolute fallback
        for (int r = 0; r < n; r++) for (int c = 0; c < n; c++) if (b[r][c] == 0) { AiMove m = new AiMove(); m.x = r; m.y = c; return m; }
        AiMove m = new AiMove(); m.x = 0; m.y = 0; return m;
    }

    private static String compressBoard(int[][] board) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[i].length; j++) {
                sb.append(board[i][j]);
            }
            if (i < board.length - 1) sb.append('/');
        }
        return sb.toString();
    }

    private static String extractMessageContent(Map<String, Object> json) {
        try {
            List<Map<String, Object>> choices = (List<Map<String, Object>>) json.get("choices");
            if (choices == null || choices.isEmpty()) return "{}";
            Map<String, Object> msg = (Map<String, Object>) choices.get(0).get("message");
            Object content = msg.get("content");
            return content == null ? "{}" : content.toString();
        } catch (Exception e) {
            return "{}";
        }
    }

    @Data
    public static class AiRequest {
        private int[][] board; // [row][col]
        private String next;   // BLACK|WHITE
    }

    @Data
    public static class AiMove {
        public int x;
        public int y;
    }
}
