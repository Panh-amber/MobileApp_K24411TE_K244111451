package com.hoangphuonganh.talent_K24411TE;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.NumberFormat;
import java.util.Locale;
import android.widget.Button;

public class AmountTaxActivity extends AppCompatActivity {

    EditText edtSalary;

    EditText edtDependents;

    TextView txtNetSalary;

    TextView txtAmountTax;

    TextView txtInsurance;

    Button btnClose;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_amount_tax);
        // phải thêm ở đây
        addViews();
        addEvents();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void addEvents() {
        btnClose.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View view){
                processCloseActivity();
            }
        });
    }

    private void processCloseActivity() {
        AlertDialog.Builder builder=new MaterialAlertDialogBuilder(this);
        builder.setTitle(R.string.str_close_title);
        builder.setMessage(getResources().getText(R.string.str_ask_for_close));
        builder.setPositiveButton(R.string.str_say_yes, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int i) {
                finish();
            }
        });
        builder.setNegativeButton(R.string.str_say_no, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int i) {
                dialog.cancel();
            }
        });
        builder.setIcon(R.drawable.ic_warning);
        AlertDialog dialog=builder.create();
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
    }

    private void addViews() {
        edtSalary=findViewById(R.id.edtSalary);
        edtDependents=findViewById(R.id.edtDependents);
        txtNetSalary=findViewById(R.id.txtNetsalary);
        txtAmountTax=findViewById(R.id.txttaxamount);
        txtInsurance=findViewById(R.id.txtInsurance);
        btnClose=findViewById(R.id.btnClose);
    }

    public void doTaxSimple(View view) {
        Integer salary = parseNonNegativeInt(edtSalary, getString(R.string.str_salary_empty), getString(R.string.str_salary_invalid), false);
        if (salary == null) {
            return;
        }

        int amountTax = getAmountTaxSimple(salary);
        int netSalary = salary - amountTax;
        displayTaxResult(amountTax, netSalary, 0); // cách đơn giản không trừ bảo hiểm
    }

    int getAmountTaxSimple(int salary) {
        if (salary <= 0) {
            return 0;
        }
        // Biểu thuế lũy tiến từng phần 5 bậc theo Luật Thuế TNCN áp dụng từ năm 2026 (đơn vị: VNĐ/tháng)
        int[] brackets = {10_000_000, 30_000_000, 60_000_000, 100_000_000};
        double[] rates = {0.05, 0.10, 0.20, 0.30, 0.35};

        double tax = 0;
        int prevLimit = 0;
        for (int i = 0; i < brackets.length; i++) {
            if (salary <= brackets[i]) {
                tax += (salary - prevLimit) * rates[i];
                return (int) Math.round(tax);
            }
            tax += (brackets[i] - prevLimit) * rates[i];
            prevLimit = brackets[i];
        }
        tax += (salary - prevLimit) * rates[rates.length - 1];
        return (int) Math.round(tax);
    }

    public void doTaxFull(View view) {
        Integer salary = parseNonNegativeInt(edtSalary, getString(R.string.str_salary_empty), getString(R.string.str_salary_invalid), false);
        Integer dependents = parseNonNegativeInt(edtDependents, null, getString(R.string.str_dependents_invalid), true);
        if (salary == null || dependents == null) {
            return;
        }

        int insurance = getMandatoryInsurance(salary);
        int amountTax = getAmountTaxFull(salary, dependents, insurance);
        int netSalary = Math.max(0, salary - insurance - amountTax);
        displayTaxResult(amountTax, netSalary, insurance);
    }

    int getMandatoryInsurance(int salary) {
        if (salary <= 0) {
            return 0;
        }
        // Luật cuối 2026 (Vùng I, từ 01/07/2026):
        // BHXH (8%) + BHYT (1.5%) = 9.5%, trần 20 lần lương cơ sở (20 * 2,530,000 = 50,600,000)
        // BHTN (1%), trần 20 lần lương tối thiểu vùng I (20 * 5,310,000 = 106,200,000)
        double bhxhBhyt = Math.min(salary, 50_600_000) * 0.095;
        double bhtn = Math.min(salary, 106_200_000) * 0.01;
        return (int) Math.round(bhxhBhyt + bhtn);
    }

    int getAmountTaxFull(int salary, int dependents, int insurance) {
        if (salary <= 0) {
            return 0;
        }
        // Giảm trừ gia cảnh năm 2026: bản thân 15,500,000 VNĐ + 6,200,000 VNĐ / người phụ thuộc
        long taxableIncomeLong = (long) salary - insurance - 15_500_000L - (long) dependents * 6_200_000L;
        if (taxableIncomeLong <= 0) {
            return 0;
        }
        return getAmountTaxSimple((int) taxableIncomeLong);
    }

    private Integer parseNonNegativeInt(EditText input, String emptyError, String invalidError, boolean defaultZeroWhenEmpty) {
        String text = input.getText().toString().trim();
        if (text.isEmpty()) {
            if (defaultZeroWhenEmpty) {
                return 0;
            }
            input.setError(emptyError);
            return null;
        }
        try {
            int value = Integer.parseInt(text);
            if (value < 0) {
                input.setError(invalidError);
                return null;
            }
            return value;
        } catch (NumberFormatException e) {
            input.setError(invalidError);
            return null;
        }
    }

    private void displayTaxResult(int amountTax, int netSalary, int insurance) {
        NumberFormat formatter = NumberFormat.getIntegerInstance(Locale.US);
        txtAmountTax.setText(getString(R.string.str_money,formatter.format(amountTax)));
        txtNetSalary.setText(getString(R.string.str_money,formatter.format(netSalary)));
        txtInsurance.setText(getString(R.string.str_money,formatter.format(insurance)));
    }
}