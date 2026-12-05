package zeev.fraiman.figurescanner;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class LanguageActivity extends AppCompatActivity {

    private static final long COUNTDOWN_DURATION_MS = 6000;
    private static final long COUNTDOWN_INTERVAL_MS = 1000;

    private TextView tvCountdown;
    private CountDownTimer countDownTimer;
    private boolean hasSelectedLanguage = false;

    @Override
    protected void attachBaseContext(Context newBase) {
        String lang = LocaleHelper.getSavedLanguage(newBase);
        super.attachBaseContext(LocaleHelper.updateResources(newBase, lang));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_language);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.language_main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupListeners();
        startCountdown();
    }

    private void initViews() {
        tvCountdown = findViewById(R.id.tvCountdown);
    }

    private void setupListeners() {
        Button btnLangEn = findViewById(R.id.btnLangEn);
        Button btnLangRu = findViewById(R.id.btnLangRu);
        Button btnLangUk = findViewById(R.id.btnLangUk);
        Button btnLangPl = findViewById(R.id.btnLangPl);
        Button btnLangCs = findViewById(R.id.btnLangCs);

        btnLangEn.setOnClickListener(v -> selectLanguage(LocaleHelper.LANG_ENGLISH));
        btnLangRu.setOnClickListener(v -> selectLanguage(LocaleHelper.LANG_RUSSIAN));
        btnLangUk.setOnClickListener(v -> selectLanguage(LocaleHelper.LANG_UKRAINIAN));
        btnLangPl.setOnClickListener(v -> selectLanguage(LocaleHelper.LANG_POLISH));
        btnLangCs.setOnClickListener(v -> selectLanguage(LocaleHelper.LANG_CZECH));
    }

    private void startCountdown() {
        countDownTimer = new CountDownTimer(COUNTDOWN_DURATION_MS, COUNTDOWN_INTERVAL_MS) {
            @Override
            public void onTick(long millisUntilFinished) {
                int secondsLeft = (int) Math.ceil(millisUntilFinished / 1000.0);
                if (tvCountdown != null) {
                    tvCountdown.setText(getString(R.string.countdown_format, secondsLeft));
                }
            }

            @Override
            public void onFinish() {
                if (!hasSelectedLanguage) {
                    selectLanguage(LocaleHelper.LANG_ENGLISH);
                }
            }
        }.start();
    }

    private void selectLanguage(String langCode) {
        if (hasSelectedLanguage) return;
        hasSelectedLanguage = true;

        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        LocaleHelper.setLocale(this, langCode);

        Intent intent = new Intent(LanguageActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}
