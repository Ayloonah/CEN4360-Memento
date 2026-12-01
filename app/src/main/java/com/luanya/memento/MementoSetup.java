package com.luanya.memento;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Switch;

public class MementoSetup extends Fragment {
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private String mParam1;
    private String mParam2;

    public MementoSetup() {
    }

    public static MementoSetup newInstance(String param1, String param2) {
        MementoSetup fragment = new MementoSetup();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }

        SharedPreferences prefs = requireActivity().getSharedPreferences(getString(R.string.app_shared_prefs), Context.MODE_PRIVATE);
        prefs.edit().putBoolean(getString(R.string.prefs_location), false).apply();
        prefs.edit().putBoolean(getString(R.string.prefs_weather), false).apply();
        prefs.edit().putBoolean(getString(R.string.prefs_mood), false).apply();
        prefs.edit().putBoolean(getString(R.string.prefs_activity), false).apply();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View inflatedView = inflater.inflate(R.layout.fragment_memento_setup, container, false);

        Button next = inflatedView.findViewById(R.id.button_notice);
        SwitchCompat location = inflatedView.findViewById(R.id.switch_location);
        SwitchCompat weather = inflatedView.findViewById(R.id.switch_weather);
        SwitchCompat mood = inflatedView.findViewById(R.id.switch_mood);
        SwitchCompat activity = inflatedView.findViewById(R.id.switch_activity);

        next.setOnClickListener(view -> getParentFragmentManager()
                .beginTransaction().replace(R.id.fragment, HomeZoneSetup.class, null)
                .addToBackStack(null).commit());

        location.setOnClickListener(view -> {
            SharedPreferences prefs = requireActivity().getSharedPreferences(getString(R.string.app_shared_prefs), Context.MODE_PRIVATE);
            prefs.edit().putBoolean(getString(R.string.prefs_location), location.isChecked()).apply();
        });

        weather.setOnClickListener(view -> {
            SharedPreferences prefs = requireActivity().getSharedPreferences(getString(R.string.app_shared_prefs), Context.MODE_PRIVATE);
            prefs.edit().putBoolean(getString(R.string.prefs_weather), weather.isChecked()).apply();
        });

        mood.setOnClickListener(view -> {
            SharedPreferences prefs = requireActivity().getSharedPreferences(getString(R.string.app_shared_prefs), Context.MODE_PRIVATE);
            prefs.edit().putBoolean(getString(R.string.prefs_mood), mood.isChecked()).apply();
        });

        activity.setOnClickListener(view -> {
            SharedPreferences prefs = requireActivity().getSharedPreferences(getString(R.string.app_shared_prefs), Context.MODE_PRIVATE);
            prefs.edit().putBoolean(getString(R.string.prefs_activity), activity.isChecked()).apply();
        });

        return inflatedView;
    }
}