package com.informatika.myexpensetrackerdwiammar;

import java.io.Serializable;
import java.util.UUID;

// Implementasi Serializable agar objek bisa dikirim via Intent
public class Transaction implements Serializable {
    private String id;
    private String name;
    private double nominal;
    private String category;
    private String date;

    // Konstruktor untuk transaksi baru
    public Transaction(String name, double nominal, String category, String date) {
        this.id = UUID.randomUUID().toString(); // ID unik untuk setiap transaksi
        this.name = name;
        this.nominal = nominal;
        this.category = category;
        this.date = date;
    }

    // Getter dan Setter
    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getNominal() { return nominal; }
    public void setNominal(double nominal) { this.nominal = nominal; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
}
