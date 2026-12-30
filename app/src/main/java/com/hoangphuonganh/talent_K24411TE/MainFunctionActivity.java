package com.hoangphuonganh.talent_K24411TE;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import android.view.View;

public class MainFunctionActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main_function);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
    public void openCalculatorApp(View view) {
        Intent intent=new Intent(MainFunctionActivity.this,CalculatorActivity.class);
        startActivity(intent);
    }

    public void openAmountTax(View view) {
        Intent intent=new Intent(MainFunctionActivity.this,AmountTaxActivity.class);
        startActivity(intent);
    }

    public void openBmiApp(View view) {
        Intent intent=new Intent(MainFunctionActivity.this,MainActivity.class);
        startActivity(intent);
    }

    public void openLogin(View view) {
        Intent intent=new Intent(MainFunctionActivity.this,LoginActivity.class);
        startActivity(intent);
    }

    public void openAbout(View view) {
        Intent intent=new Intent(MainFunctionActivity.this,AboutActivity.class);
        startActivity(intent);
    }

    public void openSimpleMainApplication(View view) {
        Intent intent=new Intent(MainFunctionActivity.this,SimpleMainActivity.class);
        startActivity(intent);
    }
}