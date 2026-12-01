package com.luanya.memento;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.luanya.memento.ui.components.MementoToolbar;

import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Locale;

public class Settings extends Fragment {
    private MementoToolbar tb;
    private TextView home;
    private TextView exclude;
    private SwitchCompat notifications;
    private TextView reminder;
    private TextView frequency;
    private TextView theme;
    private SwitchCompat location;
    private SwitchCompat weather;
    private SwitchCompat mood;
    private SwitchCompat activity;

    public Settings() {
    }

    public static Settings newInstance() {
        Settings fragment = new Settings();
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View inflatedView = inflater.inflate(R.layout.fragment_settings, container, false);

        tb = inflatedView.findViewById(R.id.settingsToolbar);
        location = inflatedView.findViewById(R.id.switch_settings_location);
        weather = inflatedView.findViewById(R.id.switch_settings_weather);
        mood = inflatedView.findViewById(R.id.switch_settings_mood);
        activity = inflatedView.findViewById(R.id.switch_settings_activity);
        home = inflatedView.findViewById(R.id.field_settings_home);
        exclude = inflatedView.findViewById(R.id.field_settings_exclude);
        notifications = inflatedView.findViewById(R.id.switch_settings_notifications);
        reminder = inflatedView.findViewById(R.id.field_settings_reminder);
        // frequency = inflatedView.findViewById(R.id.field_settings_frequency);
        // theme = inflatedView.findViewById(R.id.field_settings_theme);

        // Pre-Populate Fields with previously saved settings
        SharedPreferences prefs = requireContext().getSharedPreferences(getString(R.string.app_shared_prefs), Context.MODE_PRIVATE);
        location.setChecked(prefs.getBoolean(getString(R.string.prefs_location), false));
        weather.setChecked(prefs.getBoolean(getString(R.string.prefs_weather), false));
        mood.setChecked(prefs.getBoolean(getString(R.string.prefs_mood), false));
        activity.setChecked(prefs.getBoolean(getString(R.string.prefs_activity), false));

        if(prefs.getBoolean(getString(R.string.prefs_home_zone), false)) {
            double latitude = prefs.getFloat(getString(R.string.prefs_home_lat), 0);
            double longitude = prefs.getFloat(getString(R.string.prefs_home_long), 0);

            home.setText(String.format(Locale.US, "%.6f, %.6f", latitude, longitude));
        }

        if(prefs.getBoolean(getString(R.string.prefs_radius), false)) {
            int miles = prefs.getInt(getString(R.string.prefs_radius_value), 0);

            if(miles != 0)
                exclude.setText(Integer.toString(miles));
        }

        notifications.setChecked(prefs.getBoolean(getString(R.string.prefs_notifs), false));

        long time = prefs.getLong(getString(R.string.prefs_reminder), 0);
        Date date = new Date(time);
        reminder.setText((new SimpleDateFormat("hh:mm a")).format(date));

        // Interactivity for each field/button
        tb.setToolbarLeftButtonOnClick(view -> getParentFragmentManager()
                .popBackStack());

        location.setOnClickListener(view -> {
            //SharedPreferences prefs = requireActivity().getSharedPreferences(getString(R.string.app_shared_prefs), Context.MODE_PRIVATE);
            prefs.edit().putBoolean(getString(R.string.prefs_location), location.isChecked()).apply();
        });

        weather.setOnClickListener(view -> {
            //SharedPreferences prefs = requireActivity().getSharedPreferences(getString(R.string.app_shared_prefs), Context.MODE_PRIVATE);
            prefs.edit().putBoolean(getString(R.string.prefs_weather), weather.isChecked()).apply();
        });

        mood.setOnClickListener(view -> {
            //SharedPreferences prefs = requireActivity().getSharedPreferences(getString(R.string.app_shared_prefs), Context.MODE_PRIVATE);
            prefs.edit().putBoolean(getString(R.string.prefs_mood), mood.isChecked()).apply();
        });

        activity.setOnClickListener(view -> {
            //SharedPreferences prefs = requireActivity().getSharedPreferences(getString(R.string.app_shared_prefs), Context.MODE_PRIVATE);
            prefs.edit().putBoolean(getString(R.string.prefs_activity), activity.isChecked()).apply();
        });

        notifications.setOnClickListener(view -> {
            prefs.edit().putBoolean(getString(R.string.prefs_notifs), notifications.isChecked()).apply();
        });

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

        reminder.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                if (!exclude.getText().isEmpty()) {
                    try {
                        long millis = Long.parseLong(reminder.getText().toString());
                        SharedPreferences prefs = requireActivity().getSharedPreferences(getString(R.string.app_shared_prefs), Context.MODE_PRIVATE);
                        prefs.edit().putLong(getString(R.string.prefs_reminder), millis).apply();
                    } catch (NumberFormatException e) {}
                }
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
        });

        /*frequency.setOnClickListener(view -> {

        });*/

        return inflatedView;
    }
}