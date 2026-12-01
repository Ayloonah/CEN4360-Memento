package com.luanya.memento;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.*;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.luanya.memento.data.MementoDatabase;
import com.luanya.memento.data.PhotoStorage;
import com.luanya.memento.ui.components.MementoToolbar;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

// create a vignette screen (design page 9)
// saves to room as a new vignette
// also edits an existing vignette when opened with editInstance(id)
// Also allows user to add vignette to albums
public class CreateVignette extends Fragment {

    // keys for prefilling from a candidate
    private static final String ARG_PREFILLED = "prefilled";
    private static final String ARG_LOCATION = "location";
    private static final String ARG_DATE_TIME = "dateTime";
    private static final String ARG_WEATHER = "weather";
    private static final String ARG_TEMP = "temp";

    // keys for when this gets opened from an album page
    private static final String ARG_IS_IN_ALBUM = "isInAlbum";
    private static final String ARG_ALBUM_ID = "albumID";

    // key for when this gets opened to edit a vignette
    private static final String ARG_EDIT_ID = "editID";

    // keys for keeping the unsaved form when the screen rotates
    // (the text boxes keep their own text so only the other bits go here)
    private static final String STATE_DATE_TIME = "stateDateTime";
    private static final String STATE_WEATHER = "stateWeather";
    private static final String STATE_TEMP = "stateTemp";
    private static final String STATE_MOOD = "stateMood";
    private static final String STATE_PHOTO = "statePhoto";
    private static final String STATE_ALBUM = "stateAlbum";
    private static final String STATE_TITLE_ERROR = "stateTitleError";

    private static final DateTimeFormatter FIELD_FORMAT =
            DateTimeFormatter.ofPattern("MM/dd/yyyy h:mm a", Locale.US);

    // allowed temperature range in °F
    private static final int MIN_TEMP = -60;
    private static final int MAX_TEMP = 140;

    private MementoToolbar tb;
    private EditText titleInput;
    private EditText locationInput;
    private EditText journalInput;
    private TextView titleError;
    private TextView dateTimeField;
    private TextView weatherField;
    private TextView photoLabel;
    private ImageView photoIcon;
    private final ImageView[] moodViews = new ImageView[5];

    private LocalDateTime selectedDateTime = LocalDateTime.now().withSecond(0).withNano(0);
    private String selectedWeather = null;
    private int selectedTemp = 0;
    private int selectedMood = 0; // 0 means no mood picked and 1-5 matches the adapter
    private String photoPath = null; // null means no photo
    private boolean isInAlbum = false;
    private int albumID = -1; // -1 when it's not in an album
    private int editID = -1; // -1 when making a new vignette
    private Vignette editing = null; // the vignette being edited (null when making a new one)
    private HashSet<Integer> albumsCurr = new HashSet<>();
    private HashSet<Integer> albumsSelected = new HashSet<>();
    private Button albumsButton;

    // opens android's photo picker and copies the picked photo into app storage
    private final ActivityResultLauncher<PickVisualMediaRequest> photoPicker =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), this::onPhotoPicked);

    public CreateVignette() {
        // android needs an empty constructor
    }

    // opened from an album page so the new vignette goes in that album
    public static CreateVignette newInstance(boolean isInAlbum, int albumID) {
        CreateVignette fragment = new CreateVignette();
        Bundle args = new Bundle();
        args.putBoolean(ARG_IS_IN_ALBUM, isInAlbum);
        args.putInt(ARG_ALBUM_ID, albumID);
        fragment.setArguments(args);
        return fragment;
    }

    // opened to edit an existing vignette (fills the form in and saves with update)
    public static CreateVignette editInstance(int vignetteID) {
        CreateVignette fragment = new CreateVignette();
        Bundle args = new Bundle();
        args.putInt(ARG_EDIT_ID, vignetteID);
        fragment.setArguments(args);
        return fragment;
    }

    // extras for opening this screen already filled in from a candidate
    // use it like replace(R.id.fragment, CreateVignette.class, CreateVignette.candidateArgs(...))
    public static Bundle candidateArgs(String location, String isoDateTime,
                                       String weather, int temp) {
        Bundle args = new Bundle();
        args.putBoolean(ARG_PREFILLED, true);
        args.putString(ARG_LOCATION, location);
        args.putString(ARG_DATE_TIME, isoDateTime);
        args.putString(ARG_WEATHER, weather);
        args.putInt(ARG_TEMP, temp);
        return args;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            isInAlbum = getArguments().getBoolean(ARG_IS_IN_ALBUM);
            albumID = getArguments().getInt(ARG_ALBUM_ID, -1);
            editID = getArguments().getInt(ARG_EDIT_ID, -1);
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // inflate the view
        View inflatedView = inflater.inflate(R.layout.fragment_create_vignette, container, false);

        // grab all the pieces
        tb = inflatedView.findViewById(R.id.createVignetteToolbar);
        titleInput = inflatedView.findViewById(R.id.titleInput);
        titleError = inflatedView.findViewById(R.id.titleError);
        locationInput = inflatedView.findViewById(R.id.locationInput);
        journalInput = inflatedView.findViewById(R.id.journalInput);
        dateTimeField = inflatedView.findViewById(R.id.dateTimeField);
        weatherField = inflatedView.findViewById(R.id.weatherField);
        photoLabel = inflatedView.findViewById(R.id.photoLabel);
        photoIcon = inflatedView.findViewById(R.id.photoIcon);
        albumsButton = inflatedView.findViewById(R.id.addAlbumsButton);

        // back arrow goes back
        tb.setToolbarLeftButtonOnClick(view -> goBack());

        // mood faces (tap the picked one again to unpick it)
        int[] moodIds = {R.id.mood1, R.id.mood2, R.id.mood3, R.id.mood4, R.id.mood5};
        for (int i = 0; i < moodIds.length; i++) {
            final int value = i + 1;
            moodViews[i] = inflatedView.findViewById(moodIds[i]);
            moodViews[i].setOnClickListener(view -> {
                if (value == selectedMood) {
                    selectMood(0);
                } else {
                    selectMood(value);
                }
            });
        }

        // what happens when stuff gets tapped
        inflatedView.findViewById(R.id.photoBox)
                .setOnClickListener(view -> togglePhoto(view.getContext()));
        dateTimeField.setOnClickListener(view -> pickDateTime(view.getContext()));
        weatherField.setOnClickListener(view -> pickWeather(view.getContext()));
        albumsButton.setOnClickListener(view -> setAlbums(view.getContext()));
        inflatedView.findViewById(R.id.saveButton)
                .setOnClickListener(view -> save(view.getContext()));

        // get rid of the title error once they start typing
        titleInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!s.toString().trim().isEmpty()) {
                    hideTitleError();
                }
            }
        });

        // Check if Vignette is create from an album, and if so, adds album ID to set
        if (isInAlbum) {
            albumsSelected.add(albumID);
            updateAlbumsButton();
        }

        applyCandidateArguments();
        applyEditVignette(inflatedView.getContext());
        restoreState(inflatedView.getContext(), savedInstanceState);
        updateDateTimeField();

        return inflatedView;
    }

    // remember the unsaved bits before the screen rotates
    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_DATE_TIME, selectedDateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        outState.putString(STATE_WEATHER, selectedWeather);
        outState.putInt(STATE_TEMP, selectedTemp);
        outState.putInt(STATE_MOOD, selectedMood);
        outState.putString(STATE_PHOTO, photoPath);
        outState.putIntegerArrayList(STATE_ALBUM, new ArrayList<>(albumsSelected));
        outState.putBoolean(STATE_TITLE_ERROR,
                titleError != null && titleError.getVisibility() == View.VISIBLE);
    }

    // put the unsaved bits back after the screen rotates
    // (runs after the candidate and edit fill-ins so it wins over them)
    private void restoreState(Context context, Bundle saved) {
        if (saved == null) {
            return;
        }

        String iso = saved.getString(STATE_DATE_TIME);
        if (iso != null) {
            selectedDateTime = LocalDateTime.parse(iso, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        }

        setWeather(saved.getString(STATE_WEATHER), saved.getInt(STATE_TEMP, 0));
        selectMood(saved.getInt(STATE_MOOD, 0));
        setPhoto(context, saved.getString(STATE_PHOTO));

        List<Integer> albums = saved.getIntegerArrayList(STATE_ALBUM);
        albumsSelected.clear();
        if (albums != null)
            albumsSelected.addAll(albums);
        updateAlbumsButton();

        if (saved.getBoolean(STATE_TITLE_ERROR, false)) {
            showTitleError();
        }
    }

    // fill stuff in if we came from a candidate
    private void applyCandidateArguments() {
        Bundle args = getArguments();
        if (args == null || !args.getBoolean(ARG_PREFILLED, false)) {
            return;
        }

        String location = args.getString(ARG_LOCATION);
        if (location != null) {
            locationInput.setText(location);
        }

        String iso = args.getString(ARG_DATE_TIME);
        if (iso != null) {
            selectedDateTime = LocalDateTime.parse(iso, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        }

        String weather = args.getString(ARG_WEATHER);
        if (weather != null) {
            setWeather(weather, args.getInt(ARG_TEMP, 0));
        }

        // the rest is filled in so jump to the title
        titleInput.requestFocus();
    }

    // fill the form in from the vignette being edited
    private void applyEditVignette(Context context) {
        if (editID == -1) {
            return;
        }

        editing = MementoDatabase.getInstance(context).vignetteDAO().getById(editID);

        // it was deleted somewhere else so there's nothing to edit
        if (editing == null) {
            Toast.makeText(context, R.string.toast_vignette_missing, Toast.LENGTH_LONG).show();
            goBack();
            return;
        }

        tb.setToolbarTitle(getString(R.string.toolbar_edit_vignette));

        titleInput.setText(editing.getTitle());
        locationInput.setText(editing.getLocation());
        journalInput.setText(editing.getJournalEntry());
        selectedDateTime = LocalDateTime.parse(editing.getDate(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        List<Album> currAlbums = MementoDatabase.getInstance(context).albumVignetteDAO().getAlbumsForVignette(editID);
        if (!currAlbums.isEmpty()) {
            for (Album a : currAlbums) {
                albumsCurr.add(a.getId());
                albumsSelected.add(a.getId());
            }
            updateAlbumsButton();
        }

        if (!editing.getWeather().isEmpty()) {
            setWeather(editing.getWeather(), editing.getTemp());
        }

        selectMood(editing.getMood());
        setPhoto(context, editing.getImagePath());
    }

    // date picker first and then the time picker
    private void pickDateTime(Context context) {
        new DatePickerDialog(context, (datePicker, year, month, day) ->
                new TimePickerDialog(context, (timePicker, hour, minute) -> {
                    selectedDateTime = LocalDateTime.of(year, month + 1, day, hour, minute);
                    updateDateTimeField();
                }, selectedDateTime.getHour(), selectedDateTime.getMinute(), false).show(),
                selectedDateTime.getYear(),
                selectedDateTime.getMonthValue() - 1,
                selectedDateTime.getDayOfMonth()).show();
    }

    private void updateDateTimeField() {
        dateTimeField.setText(selectedDateTime.format(FIELD_FORMAT));
    }

    // weather dialog with a fixed list of types and a typed-in temperature
    private void pickWeather(Context context) {
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_weather, null);
        Spinner typeSpinner = dialogView.findViewById(R.id.weatherTypeSpinner);
        EditText tempInput = dialogView.findViewById(R.id.weatherTempInput);
        TextView tempError = dialogView.findViewById(R.id.weatherTempError);

        // the fixed list (plus the current weather at the top if it's an older one not in the list)
        List<String> types = new ArrayList<>(Arrays.asList(getResources().getStringArray(R.array.weather_types)));
        if (selectedWeather != null && !types.contains(selectedWeather)) {
            types.add(0, selectedWeather);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, types);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        typeSpinner.setAdapter(adapter);

        // start from whatever's already picked
        if (selectedWeather != null) {
            typeSpinner.setSelection(types.indexOf(selectedWeather));
            tempInput.setText(String.valueOf(selectedTemp));
        }

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle(R.string.fields_weather)
                .setView(dialogView)
                .setPositiveButton(R.string.button_ok, null)
                .setNeutralButton(R.string.button_cancel, null)
                .setNegativeButton(R.string.button_clear, (d, which) -> setWeather(null, 0))
                .create();

        // check the temperature before closing so a bad number keeps the dialog open
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            Integer temp = parseTemp(tempInput.getText().toString().trim());

            if (temp == null) {
                tempError.setText(R.string.error_temp_number);
                tempError.setVisibility(View.VISIBLE);
                return;
            }

            if (temp < MIN_TEMP || temp > MAX_TEMP) {
                tempError.setText(R.string.error_temp_range);
                tempError.setVisibility(View.VISIBLE);
                return;
            }

            setWeather((String) typeSpinner.getSelectedItem(), temp);
            dialog.dismiss();
        }));

        dialog.show();
    }

    // turns the typed temperature into a number (null if it's empty or not a number)
    private Integer parseTemp(String text) {
        if (text.isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void setWeather(String weather, int temp) {
        selectedWeather = weather;
        selectedTemp = temp;

        // same look as the vignette cards
        if (weather == null) {
            weatherField.setText("");
        } else {
            String w = weather + " · " + temp + "°F";
            weatherField.setText(w);
        }
    }

    // Select albums the Vignette belongs to
    private void setAlbums(Context context) {
        // Grab list of all albums
        List<Album> albums = MementoDatabase.getInstance(requireContext()).albumDAO().getAll();

        // If there are no albums yet, Toast and return
        if (albums.isEmpty()) {
            Toast.makeText(requireContext(), R.string.toast_no_albums, Toast.LENGTH_LONG).show();
            return;
        }

        // Mark the album IDs the Vignette is already in as checked
        boolean[] choices = new boolean[albums.size()];
        if (!albumsSelected.isEmpty()) {
            for (int i = 0; i < albums.size(); i++) {
                int id = albums.get(i).getId();
                if (albumsSelected.contains(id)) {
                    choices[i] = true;
                }
            }
        }

        // Multi choice dialog to let user choose which albums to add Vignette to
        String[] names = new String[albums.size()];
        for (int i = 0; i < albums.size(); i++) {
            names[i] = albums.get(i).getName();
        }
        new AlertDialog.Builder(requireContext())
                .setMultiChoiceItems(names, choices, (dialog, which, isChecked) -> {
                    choices[which] = isChecked;
                })
                .setTitle(R.string.dialog_vignette_add_to_album)
                .setPositiveButton(R.string.button_done, (dialog, which) -> {
                    for (int i = 0; i < choices.length; i++) {
                        if (choices[i]) {
                            albumsSelected.add(albums.get(i).getId());
                        } else albumsSelected.remove(albums.get(i).getId());
                    }
                    updateAlbumsButton();
                })
                .setNegativeButton(R.string.button_cancel, null)
                .show();
    }

    private void updateAlbumsButton() {
        if (!albumsSelected.isEmpty())
            albumsButton.setText(getString(R.string.button_add_albums_count, albumsSelected.size()));
        else
            albumsButton.setText(R.string.button_add_albums);
    }

    // make the picked face pop and fade out the rest
    private void selectMood(int mood) {
        selectedMood = mood;
        for (int i = 0; i < moodViews.length; i++) {
            boolean isSelected = (i + 1) == mood;
            float scale = isSelected ? 1.2f : 1f;
            moodViews[i].setAlpha(mood == 0 || isSelected ? 1f : 0.4f);
            moodViews[i].animate().scaleX(scale).scaleY(scale).setDuration(120).start();
            moodViews[i].setSelected(isSelected);
        }
    }

    // no photo yet opens the picker, otherwise ask to change or remove it
    private void togglePhoto(Context context) {
        if (photoPath == null) {
            openPhotoPicker();
            return;
        }

        String[] options = {getString(R.string.photo_change), getString(R.string.photo_remove)};
        new AlertDialog.Builder(context)
                .setTitle(R.string.fields_photo)
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        openPhotoPicker();
                    } else {
                        setPhoto(context, null);
                    }
                })
                .show();
    }

    // images only (no videos)
    private void openPhotoPicker() {
        photoPicker.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                .build());
    }

    // the picker came back (uri is null if they backed out without picking)
    private void onPhotoPicked(Uri uri) {
        if (uri == null || getContext() == null) {
            return;
        }

        String path = PhotoStorage.savePickedPhoto(requireContext(), uri);
        if (path == null) {
            Toast.makeText(requireContext(), R.string.toast_photo_failed, Toast.LENGTH_LONG).show();
            return;
        }

        setPhoto(requireContext(), path);
    }

    // show a photo in the photo box (null clears it)
    private void setPhoto(Context context, String path) {
        Bitmap photo = ReadSampleData.loadImage(context, path);
        photoPath = photo == null ? null : path;

        if (photo != null) {
            photoIcon.setScaleType(ImageView.ScaleType.CENTER_CROP);
            photoIcon.setImageBitmap(photo);
            photoLabel.setText(R.string.label_photo_added);
        } else {
            photoIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            photoIcon.setImageResource(R.drawable.icon_add_photo);
            photoLabel.setText(R.string.label_add_photo);
        }
    }

    // check the form and then save the vignette to room
    private void save(Context context) {
        String title = titleInput.getText().toString().trim();
        if (title.isEmpty()) {
            showTitleError();
            return;
        }

        // temperature has to be in a believable range
        if (selectedWeather != null && (selectedTemp < MIN_TEMP || selectedTemp > MAX_TEMP)) {
            Toast.makeText(context, R.string.error_temp_range, Toast.LENGTH_LONG).show();
            return;
        }

        // id is 0 for a new one so room makes it (or the same id when editing)
        Vignette vignette = new Vignette(
                editing == null ? 0 : editing.getId(),
                title,
                selectedDateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                locationInput.getText().toString().trim(),
                selectedWeather == null ? "" : selectedWeather,
                selectedWeather == null ? 0 : selectedTemp,
                journalInput.getText().toString().trim(),
                editing != null && editing.getIsFavorite(),
                selectedMood,
                photoPath);

        try {
            MementoDatabase db = MementoDatabase.getInstance(context);

            // editing just updates the existing vignette
            if (editing != null) {
                db.vignetteDAO().update(vignette);
                for (Integer albumId : albumsSelected)
                    if (!albumsCurr.contains(albumId)) db.albumVignetteDAO().addToAlbum(albumId, editing.getId());
                for (Integer albumId : albumsCurr)
                    if (!albumsSelected.contains(albumId)) db.albumVignetteDAO().removeFromAlbum(albumId, editing.getId());

                Toast.makeText(context, R.string.toast_vignette_updated, Toast.LENGTH_SHORT).show();
                goBack();
                return;
            }

            int newId = (int) db.vignetteDAO().insert(vignette);

            for (Integer albumId : albumsSelected)
                db.albumVignetteDAO().addToAlbum(albumId, newId);

            Toast.makeText(context, R.string.toast_vignette_saved, Toast.LENGTH_SHORT).show();
            goBack();
        } catch (RuntimeException e) {
            Toast.makeText(context, R.string.toast_vignette_save_failed, Toast.LENGTH_LONG).show();
        }
    }

    // red outline and message under the title
    private void showTitleError() {
        titleError.setVisibility(View.VISIBLE);
        setBackgroundKeepPadding(titleInput, R.drawable.input_background_error);
        titleInput.requestFocus();
    }

    private void hideTitleError() {
        if (titleError.getVisibility() != View.VISIBLE) {
            return;
        }
        titleError.setVisibility(View.GONE);
        setBackgroundKeepPadding(titleInput, R.drawable.input_background);
    }

    // swapping the background can wipe the padding so put it back after
    private void setBackgroundKeepPadding(View view, int drawableRes) {
        int start = view.getPaddingStart();
        int top = view.getPaddingTop();
        int end = view.getPaddingEnd();
        int bottom = view.getPaddingBottom();
        view.setBackground(ContextCompat.getDrawable(view.getContext(), drawableRes));
        view.setPaddingRelative(start, top, end, bottom);
    }

    // back to whatever screen opened this one
    private void goBack() {
        if (getParentFragmentManager().getBackStackEntryCount() > 0) {
            getParentFragmentManager().popBackStack();
        }
    }
}