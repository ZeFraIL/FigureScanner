package zeev.fraiman.figurescanner;

import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class GeminiService {

    public static final String DEFAULT_API_KEY = BuildConfig.GEMINI_API_KEY;
    public static final String DEFAULT_MODEL = "gemini-3.5-flash";

    public interface GeminiCallback {
        void onSuccess(String responseText);
        void onError(String errorMessage);
    }

    public static void analyzeFigureImage(Bitmap bitmap, String apiKey, String modelName, String targetLanguage, GeminiCallback callback) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler mainHandler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                String keyToUse = (apiKey != null && !apiKey.trim().isEmpty()) ? apiKey.trim() : DEFAULT_API_KEY;
                String modelToUse = (modelName != null && !modelName.trim().isEmpty()) ? modelName.trim() : DEFAULT_MODEL;
                String langName = (targetLanguage != null && !targetLanguage.trim().isEmpty()) ? targetLanguage.trim() : "English";

                String base64Image = bitmapToBase64(bitmap);

                String prompt = "Analyze the image of the geometric shape drawn on paper and determine its geometric type.\n" +
                        "IMPORTANT: Provide your entire response in " + langName + " language.\n\n" +
                        "Classification rules:\n" +
                        "1. If the shape has 3 sides/vertices, specify: \"Triangle\" (you can clarify: equilateral, right-angled, isosceles, etc.).\n" +
                        "2. If the shape has 4 sides/vertices, specify: \"Quadrangle\" (or specific type: \"Square\", \"Rectangle\", \"Rhombus\", \"Parallelogram\", \"Trapezoid\").\n" +
                        "3. If the shape has 5 sides/vertices, specify: \"Pentagon\".\n" +
                        "4. If the shape has 6 sides/vertices, specify: \"Hexagon\".\n" +
                        "5. If the shape has 7 sides/vertices, specify: \"Heptagon\".\n" +
                        "6. If the shape has 8 or more sides/vertices, or if it is a circle, oval, non-convex or complex shape, specify: \"Polygon\".\n\n" +
                        "Response format:\n" +
                        "- Shape Name (in bold)\n" +
                        "- Number of sides and vertices\n" +
                        "- Brief description of geometric properties.";

                JSONObject inlineData = new JSONObject();
                inlineData.put("mime_type", "image/jpeg");
                inlineData.put("data", base64Image);

                JSONObject textPart = new JSONObject();
                textPart.put("text", prompt);

                JSONObject imagePart = new JSONObject();
                imagePart.put("inline_data", inlineData);

                JSONArray parts = new JSONArray();
                parts.put(textPart);
                parts.put(imagePart);

                JSONObject content = new JSONObject();
                content.put("parts", parts);

                JSONArray contents = new JSONArray();
                contents.put(content);

                JSONObject jsonPayload = new JSONObject();
                jsonPayload.put("contents", contents);

                OkHttpClient client = new OkHttpClient.Builder()
                        .connectTimeout(30, TimeUnit.SECONDS)
                        .readTimeout(30, TimeUnit.SECONDS)
                        .writeTimeout(30, TimeUnit.SECONDS)
                        .build();

                MediaType jsonMediaType = MediaType.parse("application/json; charset=utf-8");
                RequestBody body = RequestBody.create(jsonPayload.toString(), jsonMediaType);

                String url = "https://generativelanguage.googleapis.com/v1beta/models/" + modelToUse + ":generateContent?key=" + keyToUse;

                Request request = new Request.Builder()
                        .url(url)
                        .post(body)
                        .build();

                try (Response response = client.newCall(request).execute()) {
                    if (response.isSuccessful() && response.body() != null) {
                        String responseString = response.body().string();
                        JSONObject jsonResponse = new JSONObject(responseString);
                        JSONArray candidates = jsonResponse.optJSONArray("candidates");
                        if (candidates != null && candidates.length() > 0) {
                            JSONObject firstCandidate = candidates.getJSONObject(0);
                            JSONObject contentObj = firstCandidate.getJSONObject("content");
                            JSONArray responseParts = contentObj.getJSONArray("parts");

                            StringBuilder resultSb = new StringBuilder();
                            for (int i = 0; i < responseParts.length(); i++) {
                                resultSb.append(responseParts.getJSONObject(i).getString("text"));
                            }

                            String resultText = resultSb.toString();
                            mainHandler.post(() -> callback.onSuccess(resultText));
                        } else {
                            mainHandler.post(() -> callback.onError("Response received from AI, but shape text is empty."));
                        }
                    } else {
                        String errorBody = response.body() != null ? response.body().string() : "Unknown error";
                        mainHandler.post(() -> callback.onError("Gemini API Error (" + response.code() + "): " + parseErrorMessage(errorBody)));
                    }
                }
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Execution error: " + e.getLocalizedMessage()));
            } finally {
                executor.shutdown();
            }
        });
    }

    private static String bitmapToBase64(Bitmap bitmap) {
        Bitmap resized = resizeBitmap(bitmap, 1024);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        resized.compress(Bitmap.CompressFormat.JPEG, 85, outputStream);
        byte[] byteArray = outputStream.toByteArray();
        return Base64.encodeToString(byteArray, Base64.NO_WRAP);
    }

    private static Bitmap resizeBitmap(Bitmap original, int maxDimension) {
        int width = original.getWidth();
        int height = original.getHeight();
        if (width <= maxDimension && height <= maxDimension) {
            return original;
        }
        float ratio = (float) width / (float) height;
        int newWidth;
        int newHeight;
        if (width > height) {
            newWidth = maxDimension;
            newHeight = Math.round(maxDimension / ratio);
        } else {
            newHeight = maxDimension;
            newWidth = Math.round(maxDimension * ratio);
        }
        return Bitmap.createScaledBitmap(original, newWidth, newHeight, true);
    }

    private static String parseErrorMessage(String rawJson) {
        try {
            JSONObject obj = new JSONObject(rawJson);
            if (obj.has("error")) {
                JSONObject error = obj.getJSONObject("error");
                return error.optString("message", rawJson);
            }
        } catch (Exception ignored) {
        }
        return rawJson;
    }
}
