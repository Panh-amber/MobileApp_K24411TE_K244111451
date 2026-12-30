package com.hoangphuonganh.talent_K24411TE;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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
    private TextView txtResult;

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
        addEvents();
    }

    private void addViews() {
        txtFormula=findViewById(R.id.txtFormula);
        txtResult=findViewById(R.id.txtResult);
    }

    private void addEvents() {
        // Mỗi khi phép tính thay đổi thì cập nhật lại số lớn
        txtFormula.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                showResult();
            }
        });
    }

    // Số lớn hiện kết quả sau dấu =, hoặc số đang nhập
    private void showResult() {
        StringBuilder builder=getCurrentFormula();
        // Mới có một số thì chưa cần hiện dòng phép tính nhỏ
        if(getLastNumberIndex(builder)==0 && !txtFormula.getText().toString().contains("=")){
            txtFormula.setVisibility(View.INVISIBLE);
        }else{
            txtFormula.setVisibility(View.VISIBLE);
        }
        // Đang dừng ở phép tính, ví dụ 12+ thì lấy số đứng trước là 12
        while(builder.length()>0 && getLastNumberIndex(builder)==builder.length()){
            builder.deleteCharAt(builder.length()-1);
        }
        if(builder.length()==0){
            txtResult.setText("0");
        }else{
            txtResult.setText(builder.substring(getLastNumberIndex(builder)));
        }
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

    // Nút CE: chỉ xóa số đang nhập, giữ lại phần phía trước
    public void clearEntry(View view) {
        if(txtFormula.getText().toString().contains("=")){
            txtFormula.setText("");
            return;
        }
        StringBuilder builder=getCurrentFormula();
        int start=getLastNumberIndex(builder);
        if(start==builder.length()){
            Toast.makeText(CalculatorActivity.this,R.string.str_nothing_to_delete,Toast.LENGTH_SHORT).show();
            return;
        }
        builder.delete(start,builder.length());
        txtFormula.setText(builder.toString());
    }

    // Các nút %, 1/X, X^2, SQRT, +/-: tính trên số cuối cùng đang hiện
    public void doFunction(View view) {
        try{
            StringBuilder builder=getCurrentFormula();
            int start=getLastNumberIndex(builder);
            double value=Double.parseDouble(builder.substring(start));
            double result=value;
            if(view.getId()==R.id.percentButton){
                result=value/100;
            }else if(view.getId()==R.id.reciprocalButton){
                if(value==0){
                    throw new ArithmeticException("Divide by zero");
                }
                result=1/value;
            }else if(view.getId()==R.id.squareButton){
                result=value*value;
            }else if(view.getId()==R.id.squareRootButton){
                if(value<0){
                    throw new NumberFormatException("Negative number");
                }
                result=Math.sqrt(value);
            }else if(view.getId()==R.id.toggleSignButton){
                result=-value;
            }
            builder.replace(start,builder.length(),formatNumber(result));
            txtFormula.setText(builder.toString());
        }catch (ArithmeticException ex){
            Toast.makeText(CalculatorActivity.this,R.string.str_divide_by_zero,Toast.LENGTH_SHORT).show();
        }catch (NumberFormatException ex){
            Toast.makeText(CalculatorActivity.this,R.string.str_invalid_formula,Toast.LENGTH_SHORT).show();
        }
    }

    // Các nút bộ nhớ: MC xóa, MR lấy ra, M+ cộng, M- trừ, MS lưu, M xem
    public void doMemory(View view) {
        try{
            StringBuilder builder=getCurrentFormula();
            int start=getLastNumberIndex(builder);
            double memory=getMemory();
            if(view.getId()==R.id.txtMR){ // MR
                builder.replace(start,builder.length(),formatNumber(memory));
                txtFormula.setText(builder.toString());
                return;
            }
            if(view.getId()==R.id.txtMC){ // MC
                memory=0;
            }else if(view.getId()==R.id.txtMPlus){ // M+
                memory=memory+Double.parseDouble(builder.substring(start));
            }else if(view.getId()==R.id.txtMMinus){ // M-
                memory=memory-Double.parseDouble(builder.substring(start));
            }else if(view.getId()==R.id.txtMS){ // MS
                memory=Double.parseDouble(builder.substring(start));
            }
            saveMemory(memory);
            Toast.makeText(CalculatorActivity.this,getString(R.string.str_memory,formatNumber(memory)),Toast.LENGTH_SHORT).show();
        }catch (NumberFormatException ex){
            Toast.makeText(CalculatorActivity.this,R.string.str_invalid_formula,Toast.LENGTH_SHORT).show();
        }
    }

    // Lưu bộ nhớ bằng SharedPreferences để xoay màn hình không bị mất
    private void saveMemory(double memory) {
        SharedPreferences preferences=getSharedPreferences("calculator",MODE_PRIVATE);
        SharedPreferences.Editor editor=preferences.edit();
        editor.putString("memory",String.valueOf(memory));
        editor.apply();
    }

    private double getMemory() {
        SharedPreferences preferences=getSharedPreferences("calculator",MODE_PRIVATE);
        return Double.parseDouble(preferences.getString("memory","0"));
    }

    // Lấy phép tính đang hiện; nếu đã bấm = thì chỉ lấy kết quả
    private StringBuilder getCurrentFormula() {
        StringBuilder builder=new StringBuilder();
        builder.append(txtFormula.getText());
        int equalIndex=builder.indexOf("=");
        if(equalIndex>=0){
            builder.delete(0,equalIndex+1);
        }
        return builder;
    }

    // Vị trí bắt đầu của số cuối cùng, ví dụ 12+34 trả về 3
    private int getLastNumberIndex(StringBuilder builder) {
        int index=builder.length();
        while(index>0 && (Character.isDigit(builder.charAt(index-1)) || builder.charAt(index-1)=='.')){
            index--;
        }
        // Dấu trừ ở đầu hoặc đứng sau một phép tính là dấu âm của số
        if(index<builder.length() && index>0 && builder.charAt(index-1)=='-'
                && (index==1 || !Character.isDigit(builder.charAt(index-2)) && builder.charAt(index-2)!='.')){
            index--;
        }
        return index;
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

    // Kết quả sau dấu =: tối đa 6 chữ số thập phân, bỏ số 0 thừa: 13.0 thành 13
    private String formatResult(double result) {
        return formatDecimal(result,"0.######");
    }

    // Số còn dùng để tính tiếp: giữ 10 chữ số thập phân cho đỡ sai số
    private String formatNumber(double number) {
        return formatDecimal(number,"0.##########");
    }

    private String formatDecimal(double number, String pattern) {
        // Số quá lớn, không hiển thị được
        if(Double.isInfinite(number) || Double.isNaN(number)){
            throw new NumberFormatException("Number is too large");
        }
        DecimalFormat format=new DecimalFormat(pattern,new DecimalFormatSymbols(Locale.US));
        String text=format.format(number);
        return text.equals("-0") ? "0" : text;
    }
}