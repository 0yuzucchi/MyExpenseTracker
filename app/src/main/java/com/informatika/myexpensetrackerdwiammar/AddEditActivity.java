package com.informatika.myexpensetrackerdwiammar;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import android.app.DatePickerDialog;
import java.util.Calendar;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class AddEditActivity extends AppCompatActivity {

    public static final String EXTRA_TRANSACTION = "EXTRA_TRANSACTION";

    // PERUBAHAN 1: Ganti tipe EditText menjadi AutoCompleteTextView untuk kategori
    private EditText etName, etNominal, etDate;
    private AutoCompleteTextView etCategory;

    private Button btnSave;
    private Transaction existingTransaction;
    private Calendar myCalendar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);

        // Inisialisasi Views
        etName = findViewById(R.id.et_transaction_name);
        etNominal = findViewById(R.id.et_nominal);
        etCategory = findViewById(R.id.et_category); // ID tetap sama
        etDate = findViewById(R.id.et_date);
        btnSave = findViewById(R.id.btn_save);
        myCalendar = Calendar.getInstance();

        // --- PERUBAHAN 2: Setup untuk Dropdown Kategori ---
        // 1. Siapkan data kategori
        String[] categories = {"Makanan", "Transportasi", "Hiburan", "Belanja", "Kesehatan", "Pendidikan", "Lainnya"};
        // 2. Buat Adapter
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, categories);
        // 3. Set Adapter ke AutoCompleteTextView
        etCategory.setAdapter(categoryAdapter);
        // --- Akhir dari setup dropdown ---


        // Setup untuk DatePicker (tidak ada perubahan)
        DatePickerDialog.OnDateSetListener dateSetListener = (view, year, month, dayOfMonth) -> {
            myCalendar.set(Calendar.YEAR, year);
            myCalendar.set(Calendar.MONTH, month);
            myCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateLabel();
        };

        etDate.setOnClickListener(v -> {
            new DatePickerDialog(AddEditActivity.this, dateSetListener,
                    myCalendar.get(Calendar.YEAR),
                    myCalendar.get(Calendar.MONTH),
                    myCalendar.get(Calendar.DAY_OF_MONTH)).show();
        });

        // Cek mode edit atau tambah (tidak ada perubahan)
        if (getIntent().hasExtra(EXTRA_TRANSACTION)) {
            existingTransaction = (Transaction) getIntent().getSerializableExtra(EXTRA_TRANSACTION);
            setTitle("Edit Transaksi");
            populateFields();
        } else {
            setTitle("Tambah Transaksi");
        }

        btnSave.setOnClickListener(v -> saveTransaction());
    }

    private void updateLabel() {
        String myFormat = "dd-MM-yyyy";
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
        etDate.setText(sdf.format(myCalendar.getTime()));
    }

    private void populateFields() {
        etName.setText(existingTransaction.getName());
        etNominal.setText(String.valueOf(existingTransaction.getNominal()));
        etCategory.setText(existingTransaction.getCategory());
        etDate.setText(existingTransaction.getDate());
    }

    private void saveTransaction() {
        String name = etName.getText().toString().trim();
        String nominalStr = etNominal.getText().toString().trim();
        String category = etCategory.getText().toString().trim(); // Cara mengambil data tetap sama
        String date = etDate.getText().toString().trim();

        if (name.isEmpty() || nominalStr.isEmpty() || category.isEmpty() || date.isEmpty()) {
            Toast.makeText(this, "Semua field harus diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        double nominal;
        try {
            nominal = Double.parseDouble(nominalStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Nominal harus berupa angka yang valid", Toast.LENGTH_SHORT).show();
            return;
        }

        Transaction transaction;
        if (existingTransaction != null) {
            existingTransaction.setName(name);
            existingTransaction.setNominal(nominal);
            existingTransaction.setCategory(category);
            existingTransaction.setDate(date);
            transaction = existingTransaction;
        } else {
            transaction = new Transaction(name, nominal, category, date);
        }

        Intent resultIntent = new Intent();
        resultIntent.putExtra(EXTRA_TRANSACTION, transaction);
        setResult(RESULT_OK, resultIntent);
        finish();
    }
}