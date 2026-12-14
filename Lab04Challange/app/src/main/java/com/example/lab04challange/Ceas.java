package com.example.lab04challange;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

import java.util.Arrays;

public class Ceas implements Parcelable {
    private String marca;
    private int pret;
    private String tip;
    private String material;
    private boolean esteSmart;
    private String[] optiuniExtra;
    private float rating;

    public Ceas() {
    }

    public Ceas(String marca, int pret, String tip, String material,
                boolean esteSmart, String[] optiuniExtra, float rating) {
        this.marca = marca;
        this.pret = pret;
        this.tip = tip;
        this.material = material;
        this.esteSmart = esteSmart;
        this.optiuniExtra = optiuniExtra;
        this.rating = rating;
    }

    // CITESTE din Parcel: aceeasi ordine ca in writeToParcel
    protected Ceas(Parcel in) {
        marca = in.readString();
        pret = in.readInt();
        tip = in.readString();
        material = in.readString();
        esteSmart = in.readByte() != 0;   // readBoolean cere API 29
        optiuniExtra = in.createStringArray();
        rating = in.readFloat();
    }

    // SCRIE in Parcel
    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeString(marca);
        dest.writeInt(pret);
        dest.writeString(tip);
        dest.writeString(material);
        dest.writeByte((byte) (esteSmart ? 1 : 0));
        dest.writeStringArray(optiuniExtra);
        dest.writeFloat(rating);
    }

    @Override
    public int describeContents() {
        return 0;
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

    public String getTip() {
        return tip;
    }

    public void setTip(String tip) {
        this.tip = tip;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    public boolean isEsteSmart() {
        return esteSmart;
    }

    public void setEsteSmart(boolean esteSmart) {
        this.esteSmart = esteSmart;
    }

    public String[] getOptiuniExtra() {
        return optiuniExtra;
    }

    public void setOptiuniExtra(String[] optiuniExtra) {
        this.optiuniExtra = optiuniExtra;
    }

    public float getRating() {
        return rating;
    }

    public void setRating(float rating) {
        this.rating = rating;
    }

    @NonNull
    @Override
    public String toString() {
        return "Ceas{" +
                "marca='" + marca + '\'' +
                ", pret=" + pret +
                ", tip='" + tip + '\'' +
                ", material='" + material + '\'' +
                ", esteSmart=" + esteSmart +
                ", optiuniExtra=" + Arrays.toString(optiuniExtra) +
                ", rating=" + rating +
                '}';
    }
}
