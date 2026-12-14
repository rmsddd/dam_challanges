package com.example.lab09challange;

import androidx.annotation.NonNull;

public class Ceas {
    private String marca;
    private int pret;
    private boolean esteSmart;
    private String tip;
    private String dataCumpararii;

    public Ceas() {
    }

    public Ceas(String marca, int pret, boolean esteSmart, String tip, String dataCumpararii) {
        this.marca = marca;
        this.pret = pret;
        this.esteSmart = esteSmart;
        this.tip = tip;
        this.dataCumpararii = dataCumpararii;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public int getPret() {
        return pret;
    }

    public void setPret(int pret) {
        this.pret = pret;
    }

    public boolean isEsteSmart() {
        return esteSmart;
    }

    public void setEsteSmart(boolean esteSmart) {
        this.esteSmart = esteSmart;
    }

    public String getTip() {
        return tip;
    }

    public void setTip(String tip) {
        this.tip = tip;
    }

    public String getDataCumpararii() {
        return dataCumpararii;
    }

    public void setDataCumpararii(String dataCumpararii) {
        this.dataCumpararii = dataCumpararii;
    }

    // ArrayAdapter afiseaza in lista exact ce returneaza toString()
    @NonNull
    @Override
    public String toString() {
        return marca + " - " + pret + " lei\n" +
                tip + (esteSmart ? ", smart" : "") + ", cumpărat la " + dataCumpararii;
    }
}
