package ltd.tgwgroup.ansit;

import java.util.ArrayList;
import java.util.List;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class LlmConversationTest {
    private static final String KEY = "test-only-credential";
    private static List<JSONObject> history() throws Exception {
        List<JSONObject> history = new ArrayList<>();
        history.add(LlmCall.imageMessage("previous-image", "soal sebelumnya"));
        history.add(LlmCall.assistantMessage("jawaban soal sebelumnya"));
        return history;
    }
    @Test public void continuousTurnCarriesPriorScreenshotsAndAnswers() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.enqueue(new MockResponse().setBody("{\"choices\":[{\"message\":{\"content\":\"jawaban soal berikutnya\"}}]}"));
            server.start();
            ApiConfig config = new ApiConfig(server.url("/v1").toString(), KEY, "vision");
            assertEquals("jawaban soal berikutnya", new LlmCall().answerImage(config, "current-image", null, history()));
            JSONObject request = new JSONObject(server.takeRequest().getBody().readUtf8());
            JSONArray messages = request.getJSONArray("messages");
            assertEquals(4, messages.length());
            assertEquals("system", messages.getJSONObject(0).getString("role"));
            assertTrue(messages.getJSONObject(0).getString("content").contains("sesi menjawab berkelanjutan"));
            assertEquals("user", messages.getJSONObject(1).getString("role"));
            assertEquals("jawaban soal sebelumnya", messages.getJSONObject(2).getString("content"));
            assertEquals("user", messages.getJSONObject(3).getString("role"));
            String image = messages.getJSONObject(3).getJSONArray("content").getJSONObject(1)
                .getJSONObject("image_url").getString("url");
            assertEquals("data:image/png;base64,current-image", image);
            assertTrue(messages.getJSONObject(3).getJSONArray("content").getJSONObject(0)
                .getString("text").contains("soal berikutnya"));
        }
    }
    @Test public void emptyHistoryKeepsTheIndependentConversationShape() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.enqueue(new MockResponse().setBody("{\"choices\":[{\"message\":{\"content\":\"jawaban baru\"}}]}"));
            server.start();
            ApiConfig config = new ApiConfig(server.url("/v1").toString(), KEY, "vision");
            assertEquals("jawaban baru", new LlmCall().answerImage(config, "frame", null, java.util.Collections.emptyList()));
            JSONArray messages = new JSONObject(server.takeRequest().getBody().readUtf8()).getJSONArray("messages");
            assertEquals(2, messages.length());
            String system = messages.getJSONObject(0).getString("content");
            assertFalse(system.contains("sesi menjawab berkelanjutan"));
            assertTrue(system.contains("daftarkan semua jawaban terlebih dahulu, baru tambahkan penjelasan"));
            assertTrue(system.contains("Jawaban pendek diutamakan sebaris"));
            assertTrue(system.contains("lewati penjelasan"));
            assertTrue(system.contains("sekitar 120 kata"));
            assertEquals(LlmCall.FRESH_QUESTION, messages.getJSONObject(1).getJSONArray("content")
                .getJSONObject(0).getString("text"));
        }
    }
    @Test public void customPreferencesAreSentOnlyWithTheCurrentScreenshotInBothModes() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.start();
            ApiConfig config = new ApiConfig(server.url("/v1").toString(), KEY, "vision");
            AnswerPromptConfig prompt = new AnswerPromptConfig("English answers\nInclude one equation");
            for (List<JSONObject> previous : List.of(List.<JSONObject>of(), history())) {
                server.enqueue(new MockResponse().setBody("{\"choices\":[{\"message\":{\"content\":\"18\"}}]}"));
                assertEquals("18", new LlmCall().answer(config, SearchConfig.disabled(), "frame", previous, prompt));
                JSONArray messages = new JSONObject(server.takeRequest().getBody().readUtf8()).getJSONArray("messages");
                assertEquals(previous.size() + 2, messages.length());
                for (int index = 0; index < messages.length() - 1; index++) {
                    assertFalse(messages.getJSONObject(index).toString().contains("English answers"));
                }
                JSONObject current = messages.getJSONObject(messages.length() - 1);
                assertEquals("user", current.getString("role"));
                JSONArray parts = current.getJSONArray("content");
                assertTrue(parts.getJSONObject(0).getString("text").endsWith("Preferensi menjawab yang disimpan pengguna\n" + prompt.text()));
                assertEquals("data:image/png;base64,frame", parts.getJSONObject(1).getJSONObject("image_url").getString("url"));
            }
        }
    }
    @Test public void providerContextLimitBecomesContextFull() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.enqueue(new MockResponse().setResponseCode(400).setBody(
                "{\"error\":{\"message\":\"This model's maximum context length is 8192 tokens\"}}"));
            server.start();
            ApiConfig config = new ApiConfig(server.url("/v1").toString(), KEY, "vision");
            LlmCall.ContextFull full = assertThrows(LlmCall.ContextFull.class,
                () -> new LlmCall().answerImage(config, "current", null, history()));
            assertEquals("Konteks sudah penuh", full.getMessage());
        }
    }
    @Test public void payloadTooLargeAlsoBecomesContextFull() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.enqueue(new MockResponse().setResponseCode(413).setBody("payload too large"));
            server.start();
            ApiConfig config = new ApiConfig(server.url("/v1").toString(), KEY, "vision");
            assertThrows(LlmCall.ContextFull.class,
                () -> new LlmCall().answerImage(config, "current", null, history()));
        }
    }
    @Test public void unrelatedModelErrorStaysAGenericFailure() throws Exception {
        try (MockWebServer server = new MockWebServer()) {
            server.enqueue(new MockResponse().setResponseCode(400)
                .setBody("{\"error\":{\"message\":\"invalid image format\"}}"));
            server.start();
            ApiConfig config = new ApiConfig(server.url("/v1").toString(), KEY, "vision");
            LlmCall.Failure failure = assertThrows(LlmCall.Failure.class,
                () -> new LlmCall().answerImage(config, "current", null, history()));
            assertFalse(failure instanceof LlmCall.ContextFull);
        }
    }
}
