package com.hoangphuonganh.talent_K24411TE

import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContentView(R.layout.activity_main)

        val root = findViewById<View>(R.id.main)
        val initialPadding = intArrayOf(
            root.paddingLeft, root.paddingTop, root.paddingRight, root.paddingBottom
        )
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(
                initialPadding[0] + bars.left,
                initialPadding[1] + bars.top,
                initialPadding[2] + bars.right,
                initialPadding[3] + bars.bottom
            )
            insets
        }

        val heightInput = findViewById<EditText>(R.id.heightInput)
        val weightInput = findViewById<EditText>(R.id.weightInput)
        val resultCard = findViewById<View>(R.id.resultCard)
        val bmiValue = findViewById<TextView>(R.id.bmiValue)
        val bmiCategory = findViewById<TextView>(R.id.bmiCategory)

        findViewById<Button>(R.id.calculateButton).setOnClickListener {
            val heightCm = heightInput.text.toString().trim().toDoubleOrNull()
            val weightKg = weightInput.text.toString().trim().toDoubleOrNull()

            if (heightCm == null || weightKg == null || heightCm <= 0 || weightKg <= 0) {
                Toast.makeText(this, "Enter a valid height and weight.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val heightMeters = heightCm / 100.0
            val bmi = weightKg / (heightMeters * heightMeters)
            bmiValue.text = String.format(java.util.Locale.getDefault(), "%.1f", bmi)
            bmiCategory.text = when {
                bmi < 18.5 -> "Below healthy range"
                bmi < 25.0 -> "Healthy range"
                bmi < 30.0 -> "Above healthy range"
                else -> "High BMI range"
            }
            resultCard.visibility = View.VISIBLE

            val keyboard = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            keyboard.hideSoftInputFromWindow(weightInput.windowToken, 0)
        }
    }
}