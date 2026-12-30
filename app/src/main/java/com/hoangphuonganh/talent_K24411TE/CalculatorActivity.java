package com.hoangphuonganh.talent_K24411TE;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class CalculatorActivity extends AppCompatActivity {

    private TextView txtFormula;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_calculator);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        addViews();
    }
     private void addViews() {
        txtFormula=findViewById(R.id.txtFormula);
    }

    public void inputData(View view) {
        Button btnClicked=(Button) view;
        StringBuilder builder=new StringBuilder();
        builder.append(txtFormula.getText());
        int equalIndex=builder.indexOf("=");
        if(equalIndex>=0){
            String key=btnClicked.getText().toString();
            if(key.equals("+") || key.equals("-") || key.equals("X") || key.equals("/")){
                // Bấm phép tính: giữ lại kết quả để tính tiếp
                builder.delete(0,equalIndex+1);
            }else{
                // Bấm số: bắt đầu phép tính mới
                builder.setLength(0);
            }
        }
        builder.append(btnClicked.getText());
        txtFormula.setText(builder.toString());
    }

    public void ClearData(View view) {
        txtFormula.setText("");
    }

    public void backDel(View view) {
        StringBuilder builder=new StringBuilder();
        builder.append(txtFormula.getText());
        // Ô trống thì không còn ký tự để xóa
        if(builder.length()==0){
            Toast.makeText(CalculatorActivity.this,R.string.str_nothing_to_delete,Toast.LENGTH_SHORT).show();
            return;
        }
        int equalIndex=builder.indexOf("=");
        if(equalIndex>=0){
            // Đang hiện kết quả: bỏ phần "=kết quả", giữ lại phép tính
            builder.delete(equalIndex,builder.length());
        }else{
            builder.deleteCharAt(builder.length()-1);
        }
        txtFormula.setText(builder.toString());
    }

    public void doEqual(View view) {
        String formula=txtFormula.getText().toString();
        if(formula.contains("=")){
            return; // Đã có kết quả rồi
        }
        try{
            double result=calculate(formula);
            txtFormula.setText(formula+"="+formatResult(result));
        }catch (ArithmeticException ex){
            Toast.makeText(CalculatorActivity.this,R.string.str_divide_by_zero,Toast.LENGTH_SHORT).show();
        }catch (NumberFormatException ex){
            Toast.makeText(CalculatorActivity.this,R.string.str_invalid_formula,Toast.LENGTH_SHORT).show();
        }
    }

    // Tính từ trái sang phải, nhân chia trước, cộng trừ sau
    private double calculate(String formula) {
        double sum=0;       // tổng các phần đã cộng trừ xong
        double term=0;      // phần đang nhân chia dở
        char operator='+';  // phép tính đứng trước số đang đọc
        StringBuilder number=new StringBuilder();

        for(int i=0; i<=formula.length(); i++){
            boolean isEnd=(i==formula.length());
            char c=isEnd ? ' ' : formula.charAt(i);

            // Dấu trừ đứng trước một số là dấu âm, ví dụ -5+2
            boolean isNegativeSign=(c=='-' && number.length()==0);
            if(Character.isDigit(c) || c=='.' || isNegativeSign){
                number.append(c);
                continue;
            }

            // Gặp phép tính hoặc hết chuỗi: số vừa đọc đã đủ
            double value=Double.parseDouble(number.toString());
            switch (operator){
                case '+':
                    sum=sum+term;
                    term=value;
                    break;
                case '-':
                    sum=sum+term;
                    term=-value;
                    break;
                case 'X':
                    term=term*value;
                    break;
                case '/':
                    if(value==0){
                        throw new ArithmeticException("Divide by zero");
                    }
                    term=term/value;
                    break;
            }
            operator=c;
            number=new StringBuilder();
        }
        return sum+term;
    }

    // Tối đa 6 chữ số thập phân, bỏ số 0 thừa: 13.0 thành 13
    private String formatResult(double result) {
        DecimalFormat format=new DecimalFormat("0.######",new DecimalFormatSymbols(Locale.US));
        String text=format.format(result);
        return text.equals("-0") ? "0" : text;
    }
}