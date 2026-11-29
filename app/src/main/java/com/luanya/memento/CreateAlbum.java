package com.luanya.memento;

import android.content.Context;
import android.graphics.Paint;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.*;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.luanya.memento.data.MementoDatabase;
import com.luanya.memento.ui.components.MementoToolbar;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

// create an album screen (design page 11)
// saves the album to room plus a link for each picked vignette
public class CreateAlbum extends Fragment {

    // how many vignettes show before browse all
    private static final int PREVIEW_COUNT = 5;

    // new albums cycle through the same colors as the sample albums
    private static final String[] ALBUM_COLORS = {"#5BC8AF", "#6C91BF", "#A14EBF",
            "#E8A23D", "#D9645A", "#7FB069", "#B08968", "#F2C14E"};

    // keys for keeping the unsaved form when the screen rotates
    // (the name box keeps its own text so only the other bits go here)
    private static final String STATE_SELECTED = "stateSelected";
    private static final String STATE_SHOWING_ALL = "stateShowingAll";
    private static final String STATE_NAME_ERROR = "stateNameError";

    private MementoToolbar tb;
    private EditText nameInput;
    private TextView nameError;
    private TextView browseAll;
    private RecyclerView rv;
    private ChooseVignetteAdapter adapter;
    private boolean showingAll = false; // true once browse all is tapped
    private int nameErrorMessage = 0; // which name error is showing (0 for none)

    public CreateAlbum() {
        // android needs an empty constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // inflate the view
        View inflatedView = inflater.inflate(R.layout.fragment_create_album, container, false);

        // grab all the pieces
        tb = inflatedView.findViewById(R.id.createAlbumToolbar);
        nameInput = inflatedView.findViewById(R.id.albumNameInput);
        nameError = inflatedView.findViewById(R.id.albumNameError);
        browseAll = inflatedView.findViewById(R.id.browseAllLink);
        rv = inflatedView.findViewById(R.id.chooseVignettesRecycler);
        rv.setLayoutManager(new LinearLayoutManager(inflatedView.getContext()));

        // back arrow goes back
        tb.setToolbarLeftButtonOnClick(view -> goBack());

        // load the vignettes and show the first few
        List<Vignette> all = MementoDatabase.getInstance(inflatedView.getContext()).vignetteDAO().getAll();
        List<Vignette> preview = new ArrayList<>(all.subList(0, Math.min(PREVIEW_COUNT, all.size())));
        adapter = new ChooseVignetteAdapter(preview);
        rv.setAdapter(adapter);

        // underline the browse all link like the design
        browseAll.setPaintFlags(browseAll.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

        // browse all shows every vignette and then hides itself
        browseAll.setOnClickListener(view -> {
            showingAll = true;
            adapter.setVignettes(all);
            browseAll.setVisibility(View.GONE);
        });

        // hide the link if there's nothing more to show
        if (all.size() <= PREVIEW_COUNT) {
            browseAll.setVisibility(View.GONE);
        }

        // get rid of the name error once they start typing
        nameInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (!s.toString().trim().isEmpty()) {
                    hideNameError();
                }
            }
        });

        // create button
        inflatedView.findViewById(R.id.createButton)
                .setOnClickListener(view -> create(view.getContext()));

        // put the unsaved bits back if the screen just rotated
        if (savedInstanceState != null) {
            ArrayList<Integer> picked = savedInstanceState.getIntegerArrayList(STATE_SELECTED);
            if (picked != null) {
                adapter.setSelectedIds(picked);
            }

            if (savedInstanceState.getBoolean(STATE_SHOWING_ALL, false)) {
                showingAll = true;
                adapter.setVignettes(all);
                browseAll.setVisibility(View.GONE);
            }

            int message = savedInstanceState.getInt(STATE_NAME_ERROR, 0);
            if (message != 0) {
                showNameError(message);
            }
        }

        return inflatedView;
    }

    // remember the unsaved bits before the screen rotates
    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (adapter != null) {
            outState.putIntegerArrayList(STATE_SELECTED, new ArrayList<>(adapter.getSelectedIds()));
        }
        outState.putBoolean(STATE_SHOWING_ALL, showingAll);
        outState.putInt(STATE_NAME_ERROR, nameErrorMessage);
    }

    // check the name and then save the album and its vignettes to room
    private void create(Context context) {
        String name = nameInput.getText().toString().trim();
        if (name.isEmpty()) {
            showNameError(R.string.error_album_name_required);
            return;
        }

        try {
            MementoDatabase db = MementoDatabase.getInstance(context);

            // no two albums with the same name (ignores upper/lower case)
            if (db.albumDAO().countByName(name) > 0) {
                showNameError(R.string.error_album_name_taken);
                return;
            }

            // id is 0 so room makes a new one
            String color = ALBUM_COLORS[db.albumDAO().getAll().size() % ALBUM_COLORS.length];
            String createdAt = LocalDateTime.now().withNano(0).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            Album album = new Album(0, name, createdAt, false, color);

            // save the album and link the picked vignettes all at once
            db.runInTransaction(() -> {
                int newId = (int) db.albumDAO().insert(album);
                for (int vignetteId : adapter.getSelectedIds()) {
                    db.albumVignetteDAO().addToAlbum(newId, vignetteId);
                }
            });

            Toast.makeText(context, R.string.toast_album_created, Toast.LENGTH_SHORT).show();
            goBack();
        } catch (RuntimeException e) {
            Toast.makeText(context, R.string.toast_album_save_failed, Toast.LENGTH_LONG).show();
        }
    }

    // red outline and message under the name (empty or already used)
    private void showNameError(int message) {
        nameErrorMessage = message;
        nameError.setText(message);
        nameError.setVisibility(View.VISIBLE);
        setBackgroundKeepPadding(nameInput, R.drawable.input_background_error);
        nameInput.requestFocus();
    }

    private void hideNameError() {
        if (nameError.getVisibility() != View.VISIBLE) {
            return;
        }
        nameErrorMessage = 0;
        nameError.setVisibility(View.GONE);
        setBackgroundKeepPadding(nameInput, R.drawable.input_background);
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