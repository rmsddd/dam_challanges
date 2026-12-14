package com.example.lab05challange;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

public class Ceas implements Parcelable {
    private String marca;
    private int pret;
    private boolean esteSmart;
    private String tip;
    private String dataCumpararii;

    public Ceas(String marca, int pret, boolean esteSmart, String tip, String dataCumpararii) {
        this.marca = marca;
        this.pret = pret;
        this.esteSmart = esteSmart;
        this.tip = tip;
        this.dataCumpararii = dataCumpararii;
    }

    public Ceas() {
    }

    protected Ceas(Parcel in) {
        marca = in.readString();
        pret = in.readInt();
        esteSmart = in.readByte() != 0;
        tip = in.readString();
        dataCumpararii = in.readString();
    }

    public static final Creator<Ceas> CREATOR = new Creator<Ceas>() {
        @Override
        public Ceas createFromParcel(Parcel in) {
            return new Ceas(in);
        }

        @Override
        public Ceas[] newArray(int size) {
            return new Ceas[size];
        }
    };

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

    @NonNull
    @Override
    public String toString() {
        return "Ceas{" +
                "marca='" + marca + '\'' +
                ", pret=" + pret +
                ", esteSmart=" + esteSmart +
                ", tip='" + tip + '\'' +
                ", dataCumpararii='" + dataCumpararii + '\'' +
                '}';
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(marca);
        dest.writeInt(pret);
        dest.writeByte((byte) (esteSmart ? 1 : 0));
        dest.writeString(tip);
        dest.writeString(dataCumpararii);
    }
}

