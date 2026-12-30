package com.hoangphuonganh.talent_K24411TE;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_about);

        View root = findViewById(R.id.main);
        int left = root.getPaddingLeft();
        int top = root.getPaddingTop();
        int right = root.getPaddingRight();
        int bottom = root.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(
                    left + bars.left,
                    top + bars.top,
                    right + bars.right,
                    bottom + bars.bottom
            );
            return insets;
        });

        ImageView profileImage = findViewById(R.id.profileImage);
        profileImage.setClipToOutline(true);

        findViewById(R.id.backButton).setOnClickListener(view -> finish());

        findViewById(R.id.shareButton).setOnClickListener(view -> shareAboutPage());

        TextView versionText = findViewById(R.id.versionText);
        try {
            String version = getPackageManager()
                    .getPackageInfo(getPackageName(), 0)
                    .versionName;
            if (version != null && !version.isEmpty()) {
                versionText.setText(version);
            }
        } catch (Exception exception) {
            versionText.setText("1.0");
        }
    }

    private void shareAboutPage() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(
                Intent.EXTRA_TEXT,
                "Mình đang dùng BMI Calculator để tham khảo chỉ số BMI của mình."
        );
        startActivity(Intent.createChooser(shareIntent, "Chia sẻ ứng dụng"));
    }
}