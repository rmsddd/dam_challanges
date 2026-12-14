package com.example.lab06challange;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

public class Fragment2 extends Fragment {

    public Fragment2() {
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_2, container, false);

        TextView tvText = view.findViewById(R.id.tvText);

        // citesc textul pus de MainActivity cu setArguments
        if (getArguments() != null) {
            String text = getArguments().getString("TEXT");
            if (text != null && !text.isEmpty()) {
                tvText.setText(text);
            }
        }

        return view;
    }
}