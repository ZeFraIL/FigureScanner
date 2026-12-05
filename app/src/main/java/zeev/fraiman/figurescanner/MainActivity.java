package zeev.fraiman.figurescanner;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Html;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.io.File;
import java.io.InputStream;

public class MainActivity extends AppCompatActivity {

    private static final int MODE_DRAW = 0;
    private static final int MODE_CAMERA = 1;
    private static final int MODE_GALLERY = 2;

    private int currentMode = MODE_DRAW;

    private MaterialButton btnModeDraw;
    private MaterialButton btnModeCamera;
    private MaterialButton btnModeGallery;

    private DrawingView drawingView;
    private ImageView ivPhoto;
    private TextView tvImagePlaceholder;
    private MaterialButton btnClearCanvas;

    private CardView cardAreaStats;
    private TextView tvFullCount;
    private TextView tvPartialCount;
    private TextView tvTotalArea;

    private TextView tvSettingsToggle;
    private LinearLayout layoutSettings;
    private EditText etApiKey;
    private EditText etModelName;

    private Bitmap cameraBitmap;
    private Bitmap galleryBitmap;
    private Uri photoUri;

    private BottomSheetDialog resultBottomSheetDialog;
    private ProgressBar pbBottomSheet;
    private TextView tvBottomSheetResult;
    private Button btnBottomSheetClose;

    private final Handler animationHandler = new Handler(Looper.getMainLooper());
    private Runnable animationRunnable;

    private final ActivityResultLauncher<Uri> takePictureLauncher = registerForActivityResult(
            new ActivityResultContracts.TakePicture(),
            isSuccess -> {
                if (isSuccess && photoUri != null) {
                    try (InputStream inputStream = getContentResolver().openInputStream(photoUri)) {
                        Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                        if (bitmap != null) {
                            cameraBitmap = bitmap;
                            displayOriginalPhoto(bitmap);
                            Toast.makeText(this, "Photo captured!", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(this, "Error reading photo: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    private final ActivityResultLauncher<String> requestPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    launchCamera();
                } else {
                    Toast.makeText(this, "Camera permission is required", Toast.LENGTH_SHORT).show();
                }
            }
    );

    private final ActivityResultLauncher<String> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    try (InputStream inputStream = getContentResolver().openInputStream(uri)) {
                        Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                        if (bitmap != null) {
                            galleryBitmap = bitmap;
                            displayOriginalPhoto(bitmap);
                            Toast.makeText(this, "Image selected!", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(this, "Error loading from gallery: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    @Override
    protected void attachBaseContext(Context newBase) {
        String lang = LocaleHelper.getSavedLanguage(newBase);
        super.attachBaseContext(LocaleHelper.updateResources(newBase, lang));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupListeners();
        setMode(MODE_DRAW);
    }

    private void initViews() {
        btnModeDraw = findViewById(R.id.btnModeDraw);
        btnModeCamera = findViewById(R.id.btnModeCamera);
        btnModeGallery = findViewById(R.id.btnModeGallery);

        drawingView = findViewById(R.id.drawingView);
        ivPhoto = findViewById(R.id.ivPhoto);
        tvImagePlaceholder = findViewById(R.id.tvImagePlaceholder);
        btnClearCanvas = findViewById(R.id.btnClearCanvas);

        cardAreaStats = findViewById(R.id.cardAreaStats);
        tvFullCount = findViewById(R.id.tvFullCount);
        tvPartialCount = findViewById(R.id.tvPartialCount);
        tvTotalArea = findViewById(R.id.tvTotalArea);

        MaterialButton btnCalculateArea = findViewById(R.id.btnCalculateArea);
        Button btnRecognize = findViewById(R.id.btnRecognize);

        tvSettingsToggle = findViewById(R.id.tvSettingsToggle);
        layoutSettings = findViewById(R.id.layoutSettings);
        etApiKey = findViewById(R.id.etApiKey);
        etModelName = findViewById(R.id.etModelName);

        etApiKey.setText(GeminiService.DEFAULT_API_KEY);
        etModelName.setText(GeminiService.DEFAULT_MODEL);

        initBottomSheetDialog();

        btnCalculateArea.setOnClickListener(v -> startAreaCalculation());
        btnRecognize.setOnClickListener(v -> recognizeFigure());
    }

    private void initBottomSheetDialog() {
        View sheetView = getLayoutInflater().inflate(
                R.layout.dialog_result_bottom_sheet,
                findViewById(android.R.id.content),
                false
        );
        resultBottomSheetDialog = new BottomSheetDialog(this);
        resultBottomSheetDialog.setContentView(sheetView);

        pbBottomSheet = sheetView.findViewById(R.id.pbLoadingBottomSheet);
        tvBottomSheetResult = sheetView.findViewById(R.id.tvResultBottomSheet);
        btnBottomSheetClose = sheetView.findViewById(R.id.btnCloseBottomSheet);

        btnBottomSheetClose.setOnClickListener(v -> resultBottomSheetDialog.dismiss());
    }

    private void setupListeners() {
        btnModeDraw.setOnClickListener(v -> setMode(MODE_DRAW));

        btnModeCamera.setOnClickListener(v -> {
            setMode(MODE_CAMERA);
            if (cameraBitmap == null) {
                checkPermissionAndLaunchCamera();
            } else {
                displayOriginalPhoto(cameraBitmap);
            }
        });

        btnModeGallery.setOnClickListener(v -> {
            setMode(MODE_GALLERY);
            if (galleryBitmap == null) {
                galleryLauncher.launch("image/*");
            } else {
                displayOriginalPhoto(galleryBitmap);
            }
        });

        btnClearCanvas.setOnClickListener(v -> {
            stopAreaAnimation();
            drawingView.clearCanvas();
            resetAreaCounters();
            if (currentMode == MODE_CAMERA) {
                cameraBitmap = null;
                ivPhoto.setImageDrawable(null);
                ivPhoto.setVisibility(View.GONE);
                tvImagePlaceholder.setText(R.string.placeholder_image);
                tvImagePlaceholder.setVisibility(View.VISIBLE);
            } else if (currentMode == MODE_GALLERY) {
                galleryBitmap = null;
                ivPhoto.setImageDrawable(null);
                ivPhoto.setVisibility(View.GONE);
                tvImagePlaceholder.setText(R.string.placeholder_image);
                tvImagePlaceholder.setVisibility(View.VISIBLE);
            }
        });

        tvSettingsToggle.setOnClickListener(v -> {
            if (layoutSettings.getVisibility() == View.VISIBLE) {
                layoutSettings.setVisibility(View.GONE);
            } else {
                layoutSettings.setVisibility(View.VISIBLE);
            }
        });
    }

    private void displayOriginalPhoto(Bitmap rawBitmap) {
        if (rawBitmap == null) return;
        stopAreaAnimation();
        drawingView.setVisibility(View.GONE);
        btnClearCanvas.setVisibility(View.GONE);
        tvImagePlaceholder.setVisibility(View.GONE);
        ivPhoto.setVisibility(View.VISIBLE);
        ivPhoto.setImageBitmap(rawBitmap);
    }

    private void setMode(int mode) {
        stopAreaAnimation();
        this.currentMode = mode;

        updateModeButtonStyles();

        cardAreaStats.setVisibility(View.VISIBLE);

        if (mode == MODE_DRAW) {
            drawingView.setVisibility(View.VISIBLE);
            btnClearCanvas.setVisibility(View.VISIBLE);
            ivPhoto.setVisibility(View.GONE);
            tvImagePlaceholder.setVisibility(drawingView.hasDrawn() ? View.GONE : View.VISIBLE);
            tvImagePlaceholder.setText(R.string.placeholder_drawing);
        } else if (mode == MODE_CAMERA) {
            if (cameraBitmap != null) {
                displayOriginalPhoto(cameraBitmap);
            } else {
                drawingView.setVisibility(View.GONE);
                btnClearCanvas.setVisibility(View.GONE);
                ivPhoto.setVisibility(View.GONE);
                tvImagePlaceholder.setText(R.string.placeholder_image);
                tvImagePlaceholder.setVisibility(View.VISIBLE);
            }
        } else if (mode == MODE_GALLERY) {
            if (galleryBitmap != null) {
                displayOriginalPhoto(galleryBitmap);
            } else {
                drawingView.setVisibility(View.GONE);
                btnClearCanvas.setVisibility(View.GONE);
                ivPhoto.setVisibility(View.GONE);
                tvImagePlaceholder.setText(R.string.placeholder_image);
                tvImagePlaceholder.setVisibility(View.VISIBLE);
            }
        }
    }

    private void updateModeButtonStyles() {
        setButtonStyle(btnModeDraw, currentMode == MODE_DRAW);
        setButtonStyle(btnModeCamera, currentMode == MODE_CAMERA);
        setButtonStyle(btnModeGallery, currentMode == MODE_GALLERY);
    }

    private void setButtonStyle(MaterialButton button, boolean isActive) {
        if (isActive) {
            button.setBackgroundTintList(ContextCompat.getColorStateList(this, android.R.color.holo_blue_dark));
            button.setTextColor(ContextCompat.getColor(this, android.R.color.white));
        } else {
            button.setBackgroundTintList(ContextCompat.getColorStateList(this, android.R.color.transparent));
            button.setTextColor(ContextCompat.getColor(this, android.R.color.black));
        }
    }

    private void resetAreaCounters() {
        tvFullCount.setText(getString(R.string.full_cells_format, 0));
        tvPartialCount.setText(getString(R.string.partial_cells_format, 0));
        tvTotalArea.setText(getString(R.string.total_area_format, 0.0f));
    }

    private void stopAreaAnimation() {
        if (animationRunnable != null) {
            animationHandler.removeCallbacks(animationRunnable);
            animationRunnable = null;
        }
    }

    private void startAreaCalculation() {
        if (currentMode == MODE_DRAW) {
            if (!drawingView.hasDrawn()) {
                Toast.makeText(this, R.string.error_no_drawing, Toast.LENGTH_SHORT).show();
                return;
            }
            runAreaCalculationAnimation();
        } else {
            Bitmap rawPhoto = (currentMode == MODE_CAMERA) ? cameraBitmap : galleryBitmap;
            if (rawPhoto == null) {
                Toast.makeText(this, R.string.error_no_image, Toast.LENGTH_SHORT).show();
                return;
            }

            drawingView.post(() -> {
                int targetW = drawingView.getWidth();
                int targetH = drawingView.getHeight();
                if (targetW > 0 && targetH > 0) {
                    Bitmap processed = ImageProcessor.binarizeAdaptive(rawPhoto, targetW, targetH);
                    if (processed != null) {
                        ivPhoto.setVisibility(View.GONE);
                        drawingView.setVisibility(View.VISIBLE);
                        btnClearCanvas.setVisibility(View.VISIBLE);
                        tvImagePlaceholder.setVisibility(View.GONE);
                        drawingView.loadProcessedPhoto(processed);

                        runAreaCalculationAnimation();
                    }
                }
            });
        }
    }

    private void runAreaCalculationAnimation() {
        stopAreaAnimation();
        drawingView.resetAreaHighlights();
        resetAreaCounters();

        DrawingView.AreaAnalysisResult result = drawingView.analyzeGridArea();

        if (result.fullCells.isEmpty() && result.partialCells.isEmpty()) {
            Toast.makeText(this, "Please draw or capture a closed shape!", Toast.LENGTH_SHORT).show();
            return;
        }

        animationRunnable = new Runnable() {
            private int fullIndex = 0;
            private int partialIndex = 0;

            @Override
            public void run() {
                if (fullIndex < result.fullCells.size()) {
                    DrawingView.CellPos cell = result.fullCells.get(fullIndex);
                    drawingView.addFullCell(cell);
                    fullIndex++;
                    tvFullCount.setText(getString(R.string.full_cells_format, fullIndex));
                    animationHandler.postDelayed(this, 500);
                } else if (partialIndex < result.partialCells.size()) {
                    DrawingView.CellPos cell = result.partialCells.get(partialIndex);
                    drawingView.addPartialCell(cell);
                    partialIndex++;
                    tvPartialCount.setText(getString(R.string.partial_cells_format, partialIndex));
                    animationHandler.postDelayed(this, 500);
                } else {
                    double totalArea = result.fullCells.size() + (result.partialCells.size() * 0.5);
                    tvTotalArea.setText(getString(R.string.total_area_format, totalArea));
                    Toast.makeText(MainActivity.this, "Area calculation complete!", Toast.LENGTH_SHORT).show();
                }
            }
        };

        animationHandler.post(animationRunnable);
    }

    private void checkPermissionAndLaunchCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            launchCamera();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void launchCamera() {
        try {
            File photoFile = File.createTempFile("figure_", ".jpg", getCacheDir());
            photoUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", photoFile);
            takePictureLauncher.launch(photoUri);
        } catch (Exception e) {
            Toast.makeText(this, "Error creating photo file: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void recognizeFigure() {
        if (!drawingView.hasDrawn()) {
            Toast.makeText(this, R.string.error_no_drawing, Toast.LENGTH_SHORT).show();
            return;
        }

        Bitmap bitmapToAnalyze = drawingView.getBitmap();

        if (bitmapToAnalyze == null) {
            Toast.makeText(this, R.string.error_no_image, Toast.LENGTH_SHORT).show();
            return;
        }

        pbBottomSheet.setVisibility(View.VISIBLE);
        tvBottomSheetResult.setText(R.string.analyzing_text);
        btnBottomSheetClose.setVisibility(View.GONE);
        resultBottomSheetDialog.show();

        String apiKey = etApiKey.getText().toString();
        String modelName = etModelName.getText().toString();
        String savedLang = LocaleHelper.getSavedLanguage(this);
        String targetLangName = LocaleHelper.getLanguageDisplayName(savedLang);

        GeminiService.analyzeFigureImage(bitmapToAnalyze, apiKey, modelName, targetLangName, new GeminiService.GeminiCallback() {
            @Override
            public void onSuccess(String responseText) {
                pbBottomSheet.setVisibility(View.GONE);
                btnBottomSheetClose.setVisibility(View.VISIBLE);
                displayFormattedResult(responseText);
            }

            @Override
            public void onError(String errorMessage) {
                pbBottomSheet.setVisibility(View.GONE);
                btnBottomSheetClose.setVisibility(View.VISIBLE);
                tvBottomSheetResult.setText(String.format("❌ %s", errorMessage));
            }
        });
    }

    private void displayFormattedResult(String text) {
        if (text == null) return;
        String html = text.replaceAll("\\*\\*(.*?)\\*\\*", "<b>$1</b>")
                .replace("\n", "<br/>");
        tvBottomSheetResult.setText(Html.fromHtml(html, Html.FROM_HTML_MODE_LEGACY));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopAreaAnimation();
    }
}
