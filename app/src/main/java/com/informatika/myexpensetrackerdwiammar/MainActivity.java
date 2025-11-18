package com.informatika.myexpensetrackerdwiammar;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.github.mikephil.charting.animation.Easing;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    // --- Konstanta ---
    private static final int ADD_REQUEST_CODE = 1;
    private static final int EDIT_REQUEST_CODE = 2;
    private static final String PREFS_NAME = "ExpensePrefs";
    private static final String TRANSACTIONS_KEY = "Transactions";

    // --- Variabel UI ---
    private RecyclerView recyclerView;
    private TextView tvTotalExpense;
    private FloatingActionButton fab;
    private PieChart pieChart;

    // --- Variabel Data ---
    private List<Transaction> originalTransactionList = new ArrayList<>(); // Daftar asli untuk menyimpan semua data
    private List<Transaction> displayedTransactionList = new ArrayList<>(); // Daftar untuk ditampilkan di RecyclerView (bisa disortir)
    private TransactionAdapter adapter;
    private Gson gson = new Gson();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // --- Inisialisasi Toolbar ---
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // --- Inisialisasi View Lainnya ---
        tvTotalExpense = findViewById(R.id.tv_total_expense);
        recyclerView = findViewById(R.id.recycler_view_transactions);
        fab = findViewById(R.id.fab_add_transaction);
        pieChart = findViewById(R.id.pie_chart);

        // --- Muat data dan setup UI ---
        loadData();
        setupRecyclerView();
        refreshUI(); // Method baru untuk update semua komponen UI

        // --- Event Listener ---
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditActivity.class);
            startActivityForResult(intent, ADD_REQUEST_CODE);
        });
    }

    /**
     * Mengatur RecyclerView dengan adapter.
     * Adapter sekarang menggunakan displayedTransactionList.
     */
    private void setupRecyclerView() {
        adapter = new TransactionAdapter(displayedTransactionList, transaction -> showEditDeleteDialog(transaction));
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    /**
     * Menampilkan dialog untuk opsi Edit atau Hapus.
     */
    private void showEditDeleteDialog(final Transaction transaction) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Pilih Aksi")
                .setItems(new CharSequence[]{"Edit", "Hapus"}, (dialog, which) -> {
                    switch (which) {
                        case 0: // Edit
                            Intent intent = new Intent(MainActivity.this, AddEditActivity.class);
                            intent.putExtra(AddEditActivity.EXTRA_TRANSACTION, transaction);
                            startActivityForResult(intent, EDIT_REQUEST_CODE);
                            break;
                        case 1: // Hapus
                            deleteTransaction(transaction);
                            break;
                    }
                });
        builder.create().show();
    }

    /**
     * Menangani hasil dari AddEditActivity.
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && data != null) {
            Transaction returnedTransaction = (Transaction) data.getSerializableExtra(AddEditActivity.EXTRA_TRANSACTION);

            if (requestCode == ADD_REQUEST_CODE) {
                originalTransactionList.add(returnedTransaction);
                Toast.makeText(this, "Transaksi berhasil ditambah", Toast.LENGTH_SHORT).show();
            } else if (requestCode == EDIT_REQUEST_CODE) {
                updateTransactionInList(returnedTransaction);
                Toast.makeText(this, "Transaksi berhasil diupdate", Toast.LENGTH_SHORT).show();
            }

            saveData();
            refreshUI(); // Refresh semua UI
        }
    }

    /**
     * Menghapus transaksi dari daftar utama.
     */
    private void deleteTransaction(Transaction transaction) {
        originalTransactionList.removeIf(t -> t.getId().equals(transaction.getId()));
        saveData();
        refreshUI(); // Refresh semua UI
        Toast.makeText(this, "Transaksi berhasil dihapus", Toast.LENGTH_SHORT).show();
    }

    /**
     * Memperbarui transaksi yang ada di dalam daftar utama.
     */
    private void updateTransactionInList(Transaction updatedTransaction) {
        for (int i = 0; i < originalTransactionList.size(); i++) {
            if (originalTransactionList.get(i).getId().equals(updatedTransaction.getId())) {
                originalTransactionList.set(i, updatedTransaction);
                break;
            }
        }
    }

    /**
     * Menghitung dan menampilkan total pengeluaran dari daftar utama.
     */
    private void updateTotalExpense() {
        double total = 0;
        for (Transaction t : originalTransactionList) { // Selalu hitung dari data asli
            total += t.getNominal();
        }

        Locale localeID = new Locale("in", "ID");
        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(localeID);
        tvTotalExpense.setText(formatRupiah.format(total));
    }

    /**
     * Method baru untuk mengatur dan menampilkan Pie Chart.
     */
    private void setupPieChart() {
        // 1. Agregasi data berdasarkan kategori dari daftar utama
        Map<String, Float> categoryMap = new HashMap<>();
        for (Transaction transaction : originalTransactionList) {
            String category = transaction.getCategory();
            float amount = (float) transaction.getNominal();
            categoryMap.put(category, categoryMap.getOrDefault(category, 0f) + amount);
        }

        // 2. Buat PieEntries dari data yang sudah diagregasi
        ArrayList<PieEntry> entries = new ArrayList<>();
        if (categoryMap.isEmpty()) {
            pieChart.clear(); // Bersihkan chart jika tidak ada data
            pieChart.invalidate();
            return;
        }
        for (Map.Entry<String, Float> entry : categoryMap.entrySet()) {
            entries.add(new PieEntry(entry.getValue(), entry.getKey()));
        }

        // 3. Buat DataSet untuk Pie Chart
        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS); // Gunakan palet warna Material
        dataSet.setValueTextColor(android.graphics.Color.BLACK);
        dataSet.setValueTextSize(12f);
        dataSet.setSliceSpace(2f); // Beri jarak antar irisan

        // 4. Buat PieData
        PieData pieData = new PieData(dataSet);
        pieData.setDrawValues(true); // Tampilkan nilai pada chart

        // 5. Konfigurasi tampilan Pie Chart
        pieChart.setData(pieData);
        pieChart.getDescription().setEnabled(false); // Sembunyikan deskripsi default
        pieChart.getLegend().setEnabled(false); // Sembunyikan legenda
        pieChart.setUsePercentValues(true); // Tampilkan dalam persen
        pieChart.setEntryLabelTextSize(10f);
        pieChart.setEntryLabelColor(android.graphics.Color.BLACK);
        pieChart.setCenterText("Pengeluaran\nper Kategori");
        pieChart.setCenterTextSize(14f);
        pieChart.animateY(1200, Easing.EaseInOutQuad); // Tambahkan animasi
        pieChart.invalidate(); // Refresh chart
    }

    /**
     * Method terpusat untuk me-refresh semua komponen UI setelah ada perubahan data.
     */
    private void refreshUI() {
        // 1. Sinkronkan displayed list dengan original list
        displayedTransactionList.clear();
        displayedTransactionList.addAll(originalTransactionList);
        // 2. Update RecyclerView
        adapter.notifyDataSetChanged();
        // 3. Update Total Pengeluaran
        updateTotalExpense();
        // 4. Update Pie Chart
        setupPieChart();
    }


    // --- Manajemen Data (Save & Load) ---

    /**
     * Menyimpan daftar transaksi utama ke SharedPreferences.
     */
    private void saveData() {
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        String json = gson.toJson(originalTransactionList); // Selalu simpan list asli
        editor.putString(TRANSACTIONS_KEY, json);
        editor.apply();
    }

    /**
     * Memuat data dari SharedPreferences ke daftar utama.
     */
    private void loadData() {
        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String json = sharedPreferences.getString(TRANSACTIONS_KEY, null);
        Type type = new TypeToken<ArrayList<Transaction>>() {}.getType();

        if (json != null) {
            originalTransactionList = gson.fromJson(json, type);
        } else {
            originalTransactionList = new ArrayList<>();
        }
        // Salin data ke daftar yang akan ditampilkan
        displayedTransactionList.clear();
        displayedTransactionList.addAll(originalTransactionList);
    }


    // --- Logika Menu di Toolbar ---

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.sort_az) {
            // Urutkan berdasarkan Nama Transaksi A-Z
            Collections.sort(displayedTransactionList, (t1, t2) -> t1.getName().compareToIgnoreCase(t2.getName()));
            adapter.notifyDataSetChanged();
            Toast.makeText(this, "Diurutkan berdasarkan nama (A-Z)", Toast.LENGTH_SHORT).show();
            return true;

        } else if (id == R.id.sort_amount_desc) {
            // Urutkan berdasarkan Jumlah Terbesar
            Collections.sort(displayedTransactionList, (t1, t2) -> Double.compare(t2.getNominal(), t1.getNominal()));
            adapter.notifyDataSetChanged();
            Toast.makeText(this, "Diurutkan berdasarkan jumlah terbesar", Toast.LENGTH_SHORT).show();
            return true;

        } else if (id == R.id.sort_amount_asc) {
            // Urutkan berdasarkan Jumlah Terkecil
            Collections.sort(displayedTransactionList, (t1, t2) -> Double.compare(t1.getNominal(), t2.getNominal()));
            adapter.notifyDataSetChanged();
            Toast.makeText(this, "Diurutkan berdasarkan jumlah terkecil", Toast.LENGTH_SHORT).show();
            return true;

        } else if (id == R.id.sort_reset) {
            // Reset urutan kembali ke data asli
            refreshUI(); // Cukup panggil refreshUI untuk reset
            Toast.makeText(this, "Urutan direset", Toast.LENGTH_SHORT).show();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}