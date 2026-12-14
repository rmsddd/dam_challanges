package com.example.lab06challange;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

public class Fragment1 extends Fragment {

    public Fragment1() {
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_1, container, false);

        EditText etText = view.findViewById(R.id.etText);
        Button btnTrimite = view.findViewById(R.id.btnTrimite);

        btnTrimite.setOnClickListener(v -> {
            String text = etText.getText().toString();
            Toast.makeText(requireContext(), "Ați scris: " + text, Toast.LENGTH_SHORT).show();

            Bundle rezultat = new Bundle();
            rezultat.putString("TEXT", text);
            getParentFragmentManager().setFragmentResult("cheieText", rezultat);
            getParentFragmentManager().popBackStack();
        });

        return view;
    }
}