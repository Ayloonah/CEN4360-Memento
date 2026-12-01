package com.luanya.memento;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Locale;

public class HomeZoneSetup extends Fragment {

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private String mParam1;
    private String mParam2;
    private TextView home;
    private TextView exclude;
    private TextView skip;
    private Button start;


    public HomeZoneSetup() {
    }

    public static HomeZoneSetup newInstance(String param1, String param2) {
        HomeZoneSetup fragment = new HomeZoneSetup();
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
        prefs.edit().putBoolean(getString(R.string.prefs_home_zone), false).apply();
        prefs.edit().putBoolean(getString(R.string.prefs_radius), false).apply();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the view
        View inflatedView = inflater.inflate(R.layout.fragment_home_zone_setup, container, false);

        // Grab resources
        home = inflatedView.findViewById(R.id.field_Home);
        exclude = inflatedView.findViewById(R.id.field_Exclude);
        skip = inflatedView.findViewById(R.id.textView_Skip);
        start = inflatedView.findViewById(R.id.button_home);

        home.setOnClickListener(view -> {
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment, new MapPicker())
                    .addToBackStack(null)
                    .commit();
        });

        exclude.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                if (!exclude.getText().isEmpty()) {
                    try {
                        int radius = Integer.parseInt(exclude.getText().toString());
                        SharedPreferences prefs = requireActivity().getSharedPreferences(getString(R.string.app_shared_prefs), Context.MODE_PRIVATE);
                        prefs.edit().putBoolean(getString(R.string.prefs_radius), true).apply();
                        prefs.edit().putInt(getString(R.string.prefs_radius_value), radius).apply();
                    } catch (NumberFormatException e) {}
                }
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
        });

        skip.setOnClickListener(view -> {
            SharedPreferences prefs = requireActivity().getSharedPreferences(getString(R.string.app_shared_prefs), Context.MODE_PRIVATE);
            prefs.edit().putBoolean(getString(R.string.prefs_setUpComplete), true).apply();
            prefs.edit().putBoolean(getString(R.string.prefs_home_zone), false).apply();
            prefs.edit().putBoolean(getString(R.string.prefs_radius), false).apply();

            FragmentManager fm = getParentFragmentManager();
            fm.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
            fm.beginTransaction().replace(R.id.fragment, MainPage.class, null).commit();
        });

        start.setOnClickListener(view -> {
            SharedPreferences prefs = requireActivity().getSharedPreferences(getString(R.string.app_shared_prefs), Context.MODE_PRIVATE);
            prefs.edit().putBoolean(getString(R.string.prefs_setUpComplete), true).apply();

            FragmentManager fm = getParentFragmentManager();
            fm.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
            fm.beginTransaction().replace(R.id.fragment, MainPage.class, null).commit();
        });

        return inflatedView;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        getParentFragmentManager().setFragmentResultListener(
                "locationResult",
                getViewLifecycleOwner(),
                (requestKey, result) -> {

                    double latitude = result.getDouble("latitude");
                    double longitude = result.getDouble("longitude");

                    SharedPreferences prefs = requireActivity().getSharedPreferences(getString(R.string.app_shared_prefs), Context.MODE_PRIVATE);
                    prefs.edit().putBoolean(getString(R.string.prefs_home_zone), true).apply();
                    prefs.edit().putFloat(getString(R.string.prefs_home_lat), (float)latitude).apply();
                    prefs.edit().putFloat(getString(R.string.prefs_home_long), (float)longitude).apply();

                    home.setText(
                            String.format(Locale.US, "%.6f, %.6f", latitude, longitude)
                    );
                }
        );
    }
}