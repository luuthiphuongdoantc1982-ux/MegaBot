package vn.huy.trolythi;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private EditText apiKeyInput;
    private EditText questionInput;
    private TextView resultView;
    private TextView sourceStatus;
    private ProgressBar progress;
    private Button analyzeButton;
    private SharedPreferences preferences;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        preferences = getSharedPreferences("tro_ly_thi_settings", MODE_PRIVATE);
        buildScreen();
        receiveText(getIntent());
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(22), dp(20), dp(24));
        page.setBackgroundColor(Color.rgb(246, 244, 255));
        scroll.addView(page);

        TextView title = new TextView(this);
        title.setText("TRỢ LÝ THI");
        title.setTextSize(27);
        title.setTextColor(Color.rgb(69, 39, 160));
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        page.addView(title, matchWrap());

        TextView subtitle = new TextView(this);
        subtitle.setText("Trợ lý học tập AI • Nhận câu hỏi bằng văn bản, không cần chụp màn hình");
        subtitle.setTextSize(13);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setTextColor(Color.DKGRAY);
        LinearLayout.LayoutParams subParams = matchWrap();
        subParams.setMargins(0, dp(5), 0, dp(16));
        page.addView(subtitle, subParams);

        TextView keyLabel = label("Gemini API key");
        page.addView(keyLabel);
        apiKeyInput = new EditText(this);
        apiKeyInput.setSingleLine(true);
        apiKeyInput.setHint("Dán API key cá nhân");
        apiKeyInput.setText(preferences.getString("api_key", ""));
        page.addView(apiKeyInput, matchWrap());

        TextView questionLabel = label("Câu hỏi và các phương án");
        LinearLayout.LayoutParams qLabelParams = matchWrap();
        qLabelParams.setMargins(0, dp(12), 0, 0);
        page.addView(questionLabel, qLabelParams);

        questionInput = new EditText(this);
        questionInput.setHint("Bạn cũng có thể dán câu hỏi vào đây...");
        questionInput.setMinLines(5);
        questionInput.setGravity(Gravity.TOP | Gravity.START);
        page.addView(questionInput, matchWrap());

        sourceStatus = new TextView(this);
        sourceStatus.setText("Chưa nhận văn bản từ ứng dụng khác.");
        sourceStatus.setTextColor(Color.rgb(82, 76, 100));
        sourceStatus.setTextSize(12);
        LinearLayout.LayoutParams statusParams = matchWrap();
        statusParams.setMargins(0, dp(6), 0, dp(6));
        page.addView(sourceStatus, statusParams);

        analyzeButton = new Button(this);
        analyzeButton.setText("PHÂN TÍCH ĐÁP ÁN");
        page.addView(analyzeButton, matchWrap());

        Button startBubble = new Button(this);
        startBubble.setText("BẬT BONG BÓNG NỔI");
        page.addView(startBubble, matchWrap());

        Button stopBubble = new Button(this);
        stopBubble.setText("TẮT BONG BÓNG NỔI");
        page.addView(stopBubble, matchWrap());

        progress = new ProgressBar(this);
        progress.setVisibility(View.GONE);
        LinearLayout.LayoutParams progressParams = new LinearLayout.LayoutParams(
                dp(42), dp(42));
        progressParams.gravity = Gravity.CENTER_HORIZONTAL;
        page.addView(progress, progressParams);

        resultView = new TextView(this);
        resultView.setText("Đáp án AI sẽ hiển thị tại đây.");
        resultView.setTextSize(16);
        resultView.setTextColor(Color.rgb(35, 31, 48));
        resultView.setPadding(dp(12), dp(14), dp(12), dp(14));
        GradientDrawable resultBg = new GradientDrawable();
        resultBg.setColor(Color.WHITE);
        resultBg.setCornerRadius(dp(14));
        resultBg.setStroke(dp(1), Color.rgb(220, 214, 242));
        resultView.setBackground(resultBg);
        LinearLayout.LayoutParams resultParams = matchWrap();
        resultParams.setMargins(0, dp(8), 0, dp(12));
        page.addView(resultView, resultParams);

        TextView howTo = new TextView(this);
        howTo.setText(
                "CÁCH GỬI CÂU HỎI KHÔNG CẦN ẢNH\\n" +
                "1. Trong ứng dụng có cho chọn chữ, bôi đen cả câu hỏi và các lựa chọn.\\n" +
                "2. Chọn “Trợ Lý Thi” trong menu Xử lý văn bản/Chia sẻ.\\n" +
                "3. Trợ Lý Thi nhận phần chữ được gửi và phân tích đáp án.\\n\\n" +
                "Lưu ý: Cách này chỉ nhận văn bản mà ứng dụng kia cho phép chọn hoặc chia sẻ. " +
                "Bong bóng nổi là lối tắt mở Trợ Lý Thi, không tự đọc/quét màn hình ứng dụng khác."
        );
        howTo.setTextSize(13);
        howTo.setTextColor(Color.rgb(76, 70, 92));
        howTo.setPadding(dp(4), dp(8), dp(4), dp(8));
        page.addView(howTo, matchWrap());

        setContentView(scroll);

        analyzeButton.setOnClickListener(v -> analyze());
        startBubble.setOnClickListener(v -> enableBubble());
        stopBubble.setOnClickListener(v -> {
            stopService(new Intent(this, BubbleService.class));
            Toast.makeText(this, "Đã yêu cầu tắt bong bóng.", Toast.LENGTH_SHORT).show();
        });
    }

    private void receiveText(Intent intent) {
        if (intent == null) return;
        CharSequence incoming = null;
        String action = intent.getAction();

        if (Intent.ACTION_PROCESS_TEXT.equals(action)) {
            incoming = intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT);
        } else if (Intent.ACTION_SEND.equals(action)) {
            Object shared = intent.getCharSequenceExtra(Intent.EXTRA_TEXT);
            if (shared instanceof CharSequence) incoming = (CharSequence) shared;
        }

        if (incoming != null && incoming.length() > 0) {
            questionInput.setText(incoming.toString().trim());
            questionInput.setSelection(questionInput.length());
            sourceStatus.setText("Đã nhận văn bản được chia sẻ. Kiểm tra đủ câu hỏi và phương án rồi nhấn Phân tích.");
            resultView.setText("Đã nhận nội dung. Sẵn sàng phân tích.");
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        receiveText(intent);
    }

    private void analyze() {
        String key = apiKeyInput.getText().toString().trim();
        String question = questionInput.getText().toString().trim();

        if (key.isEmpty()) {
            resultView.setText("Bạn hãy nhập Gemini API key trước.");
            return;
        }
        if (question.isEmpty()) {
            resultView.setText("Chưa có câu hỏi. Hãy chia sẻ văn bản sang Trợ Lý Thi hoặc nhập câu hỏi.");
            return;
        }

        preferences.edit().putString("api_key", key).apply();
        analyzeButton.setEnabled(false);
        progress.setVisibility(View.VISIBLE);
        resultView.setText("Đang phân tích câu hỏi...");

        executor.execute(() -> {
            String response = askGemini(key, question);
            runOnUiThread(() -> {
                resultView.setText(response);
                analyzeButton.setEnabled(true);
                progress.setVisibility(View.GONE);
            });
        });
    }

    private String askGemini(String key, String question) {
        HttpURLConnection connection = null;
        try {
            String prompt =
                    "Bạn là trợ lý học tập bằng tiếng Việt. Hãy đọc nội dung câu hỏi và toàn bộ phương án. " +
                    "Chỉ chọn đáp án khi có đủ dữ kiện. Trình bày theo mẫu: " +
                    "ĐÁP ÁN: [chữ cái] – [nội dung đáp án]. " +
                    "GIẢI THÍCH: tối đa 3 câu ngắn. " +
                    "Nếu không thấy đủ câu hỏi hoặc phương án, hãy nói rõ phần còn thiếu, không đoán.\\n\\n" +
                    "NỘI DUNG ĐƯỢC NGƯỜI DÙNG GỬI:\\n" + question;

            JSONObject body = new JSONObject()
                    .put("contents", new JSONArray().put(
                            new JSONObject().put("parts",
                                    new JSONArray().put(new JSONObject().put("text", prompt))
                            )
                    ));

            URL url = new URL(
                    "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.8-flash:generateContent"
            );
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(12000);
            connection.setReadTimeout(25000);
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            connection.setRequestProperty("x-goog-api-key", key);

            try (OutputStream output = connection.getOutputStream()) {
                output.write(body.toString().getBytes(StandardCharsets.UTF_8));
            }

            int status = connection.getResponseCode();
            InputStream stream = status >= 200 && status < 300
                    ? connection.getInputStream() : connection.getErrorStream();

            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] chunk = new byte[4096];
            int count;
            while ((count = stream.read(chunk)) != -1) buffer.write(chunk, 0, count);

            JSONObject json = new JSONObject(buffer.toString("UTF-8"));
            if (status >= 400) {
                JSONObject error = json.optJSONObject("error");
                String message = error == null ? "Không rõ nguyên nhân" : error.optString("message");
                return "Gemini HTTP " + status + ": " + message;
            }

            JSONArray candidates = json.optJSONArray("candidates");
            if (candidates == null || candidates.length() == 0) {
                return "AI chưa trả về đáp án. Thử gửi lại nội dung rõ và đầy đủ hơn.";
            }

            JSONObject content = candidates.getJSONObject(0).optJSONObject("content");
            JSONArray parts = content == null ? null : content.optJSONArray("parts");
            if (parts == null) return "Phản hồi từ AI không có nội dung văn bản.";

            StringBuilder answer = new StringBuilder();
            for (int i = 0; i < parts.length(); i++) {
                String piece = parts.getJSONObject(i).optString("text", "");
                if (!piece.isEmpty()) {
                    if (answer.length() > 0) answer.append("\\n");
                    answer.append(piece);
                }
            }
            return answer.length() == 0 ? "AI chưa trả lời bằng văn bản." : answer.toString();

        } catch (Exception error) {
            return "Lỗi kết nối Gemini: " + error.getMessage();
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    private void enableBubble() {
        if (BuildVersion.sdkInt() >= 23 && !Settings.canDrawOverlays(this)) {
            Intent permission = new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())
            );
            startActivity(permission);
            Toast.makeText(this, "Hãy cho phép Trợ Lý Thi hiển thị trên ứng dụng khác, rồi quay lại bấm Bật bong bóng nổi.", Toast.LENGTH_LONG).show();
            return;
        }
        startService(new Intent(this, BubbleService.class));
        Toast.makeText(this, "Đã bật bong bóng nổi.", Toast.LENGTH_SHORT).show();
    }

    private TextView label(String text) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(14);
        view.setTextColor(Color.rgb(62, 52, 92));
        view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private static class BuildVersion {
        static int sdkInt() { return android.os.Build.VERSION.SDK_INT; }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Executor is app-local; do not interrupt a request during a normal rotation.
    }
}
