package com.hoangphuonganh.talent_K24411TE;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.hoangphuonganh.utils.MyUtils;

import java.util.Locale;

public class SimpleMainActivity extends AppCompatActivity {

    EditText edtA, edtB;

    Button btnPlus, btnMinus, btnMultiple, btnDevide;

    TextView txtResult;

    // Variable as Listener: một biến listener dùng chung cho cả 4 nút
    View.OnClickListener myClickListener=new View.OnClickListener() {
        @Override
        public void onClick(View view) {
            if(view.getId()==R.id.btnPlus){
                processMath("+");
            }else if(view.getId()==R.id.btnMinus){
                processMath("-");
            }else if(view.getId()==R.id.btnMultiplication){
                processMath("*");
            }else if(view.getId()==R.id.btnDevide){
                processMath("/");
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_simple_main);
        addViews();
        addEvents();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void addViews() {
        edtA=findViewById(R.id.edtA);
        edtB=findViewById(R.id.edtB);
        btnPlus=findViewById(R.id.btnPlus);
        btnMinus=findViewById(R.id.btnMinus);
        btnMultiple=findViewById(R.id.btnMultiplication);
        btnDevide=findViewById(R.id.btnDevide);
        txtResult=findViewById(R.id.txtResult);
    }

    private void addEvents() {
        btnPlus.setOnClickListener(myClickListener);
        btnMinus.setOnClickListener(myClickListener);
        btnMultiple.setOnClickListener(myClickListener);
        btnDevide.setOnClickListener(myClickListener);
    }

    private void processMath(String op) {
        txtResult.setText(""); // xóa kết quả cũ
        try{
            double a=Double.parseDouble(edtA.getText().toString());
            double b=Double.parseDouble(edtB.getText().toString());
            if(op.equals("/") && b==0){
                Toast.makeText(SimpleMainActivity.this,R.string.str_divide_by_zero,Toast.LENGTH_SHORT).show();
                return;
            }
            MyUtils myUtils=new MyUtils();
            double result=myUtils.doSimpleMath(a,b,op);
            txtResult.setText(String.format(Locale.US,"%.2f",result));
        }catch (NumberFormatException ex){
            // Ô A hoặc B đang trống
            Toast.makeText(SimpleMainActivity.this,R.string.str_invalid_formula,Toast.LENGTH_SHORT).show();
        }
    }
}