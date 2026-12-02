package com.luanya.memento;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import android.app.TimePickerDialog;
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
import android.widget.TextView;

import com.luanya.memento.ui.components.MementoToolbar;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Settings extends Fragment {
    private MementoToolbar tb;
    private TextView home;
    private TextView exclude;
    private SwitchCompat notifications;
    private TextView reminder;
    private TextView frequency;
    private SwitchCompat location;
    private SwitchCompat weather;
    private SwitchCompat mood;
    private SwitchCompat activity;

    public Settings() {
    }

    public static Settings newInstance() {
        return new Settings();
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
        frequency = inflatedView.findViewById(R.id.field_settings_frequency);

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
                exclude.setText(String.valueOf(miles));
        }

        notifications.setChecked(prefs.getBoolean(getString(R.string.prefs_notifs), false));

        int hour = prefs.getInt(getString(R.string.prefs_reminder_hour), 20);
        int min = prefs.getInt(getString(R.string.prefs_reminder_minute), 0);
        reminder.setText(LocalTime.of(hour, min).format(DateTimeFormatter.ofPattern("h:mm a", Locale.US)));

        int frq = prefs.getInt(getString(R.string.prefs_freq), 0);
        if (frq == 3) {
            String[] days = getResources().getStringArray(R.array.days_of_week);
            int day = prefs.getInt(getString(R.string.prefs_freq_day), 0);
            frequency.setText(getString(R.string.fields_frequency_weekly, days[day].substring(0, 3)));
        }  else {
            String[] f = getResources().getStringArray(R.array.frequencies);
            frequency.setText(f[frq]);
        }
        setNotifsFields(notifications.isChecked());

        // Interactivity for each field/button
        tb.setToolbarLeftButtonOnClick(view -> getParentFragmentManager()
                .popBackStack());

        location.setOnClickListener(view -> {
            prefs.edit().putBoolean(getString(R.string.prefs_location), location.isChecked()).apply();
        });

        weather.setOnClickListener(view -> {
            prefs.edit().putBoolean(getString(R.string.prefs_weather), weather.isChecked()).apply();
        });

        mood.setOnClickListener(view -> {
            prefs.edit().putBoolean(getString(R.string.prefs_mood), mood.isChecked()).apply();
        });

        activity.setOnClickListener(view -> {
            prefs.edit().putBoolean(getString(R.string.prefs_activity), activity.isChecked()).apply();
        });

        notifications.setOnClickListener(view -> {
            prefs.edit().putBoolean(getString(R.string.prefs_notifs), notifications.isChecked()).apply();
            setNotifsFields(notifications.isChecked());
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
                        prefs.edit().putBoolean(getString(R.string.prefs_radius), true).apply();
                        prefs.edit().putInt(getString(R.string.prefs_radius_value), radius).apply();
                    } catch (NumberFormatException ignored) {}
                }
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
        });

        reminder.setOnClickListener(view -> {
            int currHour = prefs.getInt(getString(R.string.prefs_reminder_hour), 20);
            int currMin = prefs.getInt(getString(R.string.prefs_reminder_minute), 0);
            new TimePickerDialog(requireContext(), (picker, hours, minutes) -> {
                prefs.edit().putInt(getString(R.string.prefs_reminder_hour), hours).apply();
                prefs.edit().putInt(getString(R.string.prefs_reminder_minute), minutes).apply();
                reminder.setText(LocalTime.of(hours, minutes).format(DateTimeFormatter.ofPattern("h:mm a", Locale.US)));
            }, currHour, currMin, false).show();
        });

        frequency.setOnClickListener(view -> {
            int checkedIndex = prefs.getInt(getString(R.string.prefs_freq), 0);
            String[] freqs = getResources().getStringArray(R.array.frequencies);
            new AlertDialog.Builder(requireContext())
                    .setTitle(R.string.dialog_select_frequency)
                    .setSingleChoiceItems(freqs, checkedIndex, (dialog, which) -> {
                        if (which == 3) {
                            dialog.dismiss();
                            String[] days = getResources().getStringArray(R.array.days_of_week);
                            int index = prefs.getInt(getString(R.string.prefs_freq_day), 0);
                            new AlertDialog.Builder(requireContext())
                                    .setTitle(R.string.dialog_frequency_day)
                                    .setSingleChoiceItems(days, index, (d, w) -> {
                                        prefs.edit().putInt(getString(R.string.prefs_freq_day), w).apply();
                                        prefs.edit().putInt(getString(R.string.prefs_freq), which).apply();
                                        frequency.setText(getString(R.string.fields_frequency_weekly, days[w].substring(0, 3)));
                                        d.dismiss();
                                    })
                                    .setNegativeButton(R.string.button_cancel, null)
                                    .show();
                        } else {
                            prefs.edit().putInt(getString(R.string.prefs_freq), which).apply();
                            frequency.setText(freqs[which]);
                            dialog.dismiss();
                        }
                    })
                    .setNegativeButton(R.string.button_cancel, null)
                    .show();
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

    private void setNotifsFields(boolean active) {
        reminder.setEnabled(active);
        reminder.setAlpha(active ? 1f : 0.4f);
        frequency.setEnabled(active);
        frequency.setAlpha(active ? 1f : 0.4f);
    }
}