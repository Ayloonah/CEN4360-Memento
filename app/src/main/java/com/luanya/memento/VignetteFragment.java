package com.luanya.memento;

import android.graphics.Bitmap;
import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import com.luanya.memento.data.MementoDatabase;
import com.luanya.memento.ui.components.MementoToolbar;

import java.util.*;

// vignette details screen (mem-67 / design page 7)
// shows everything about one vignette
public class VignetteFragment extends Fragment {
    private static final String ARG_VIGNETTE_ID = "vignetteID";
    private int vignetteID;

    private MementoToolbar tb;
    private ImageView image;
    private ImageView favorite;
    private ImageView mood;
    private TextView date;
    private TextView location;
    private TextView weather;
    private TextView journal;
    private TextView albums;

    public VignetteFragment() {
        // android needs an empty constructor
    }

    // open the details for one vignette
    public static VignetteFragment newInstance(int vignetteID) {
        VignetteFragment fragment = new VignetteFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_VIGNETTE_ID, vignetteID);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            vignetteID = getArguments().getInt(ARG_VIGNETTE_ID);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // inflate the view
        View inflatedView = inflater.inflate(R.layout.fragment_vignette, container, false);

        // grab resources
        tb = inflatedView.findViewById(R.id.vignetteDetailToolbar);
        image = inflatedView.findViewById(R.id.vignetteDetailImage);
        favorite = inflatedView.findViewById(R.id.vignetteDetailFavorite);
        mood = inflatedView.findViewById(R.id.vignetteDetailMood);
        date = inflatedView.findViewById(R.id.vignetteDetailDate);
        location = inflatedView.findViewById(R.id.vignetteDetailLocation);
        weather = inflatedView.findViewById(R.id.vignetteDetailWeather);
        journal = inflatedView.findViewById(R.id.vignetteDetailJournal);
        albums = inflatedView.findViewById(R.id.vignetteDetailAlbums);

        // update the toolbar
        tb.setToolbarLeftButton(R.drawable.icon_back_arrow);
        tb.setToolbarLeftButtonDesc(R.string.icon_back);
        tb.setToolbarRightButton(R.drawable.icon_menu);
        tb.setToolbarRightButtonDesc(R.string.icon_menu);

        // back arrow goes back
        tb.setToolbarLeftButtonOnClick(view -> getParentFragmentManager().popBackStack());

        // menu button
        tb.setToolbarRightButtonOnClick(view -> {
            PopupMenu menu = new PopupMenu(getContext(), view);
            menu.inflate(R.menu.menu_vignette_options);

            menu.setOnMenuItemClickListener(menuItem -> {

                if (menuItem.getItemId() == R.id.vignette_edit) {
                    if (menuItem.getItemId() == R.id.vignette_edit) {
                        getParentFragmentManager().beginTransaction()
                                .replace(R.id.fragment, CreateVignette.editInstance(vignetteID), null)
                                .addToBackStack(null)
                                .commit();
                    }
                } else { // if vignette_delete
                    new AlertDialog.Builder(requireContext())
                            .setTitle(R.string.dialog_vignette_delete_title)
                            .setMessage(R.string.dialog_vignette_delete)
                            .setPositiveButton(R.string.button_delete, (dialog, which) -> {
                                MementoDatabase db = MementoDatabase.getInstance(requireContext());
                                Vignette toDelete = db.vignetteDAO().getById(vignetteID);
                                if (toDelete != null) {
                                    db.vignetteDAO().delete(toDelete);
                                }
                                Toast.makeText(requireContext(), R.string.toast_vignette_deleted, Toast.LENGTH_LONG).show();
                                getParentFragmentManager().popBackStack();
                            })
                            .setNegativeButton(android.R.string.cancel, null)
                            .show();
                }

                return true;
            });

            menu.show();
        });

        // find the vignette
        Vignette v = MementoDatabase.getInstance(inflatedView.getContext()).vignetteDAO().getById(vignetteID);
        if (v == null) {
            return inflatedView;
        }

        // title in the toolbar
        tb.setToolbarTitle(v.getTitle());

        // photo (picture icon if there isn't one)
        Bitmap photo = ReadSampleData.loadImage(inflatedView.getContext(), v.getImagePath());
        if (photo != null) {
            image.setImageBitmap(photo);
        } else {
            image.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            image.setImageResource(R.drawable.placeholder_picture);
        }

        // date and location
        date.setText(v.getFormattedDate());
        location.setText(v.getLocation());

        // weather (hidden by default)
        if (v.getWeather() != null && !v.getWeather().isEmpty()) {
            String w = v.getWeather() + " · " + v.getTemp() + "°F";
            weather.setText(w);
        }

        // star
        showFavorite(v.getIsFavorite());

        // tapping the star switches it between filled and empty and saves it
        favorite.setOnClickListener(view -> {
            v.setIsFavorite(!v.getIsFavorite());
            showFavorite(v.getIsFavorite());
            MementoDatabase.getInstance(view.getContext()).vignetteDAO().update(v);
        });

        // mood face in the same 1-5 order as the adapter
        switch (v.getMood()) {
            case 1:
                mood.setImageResource(R.drawable.mood_super_unhappy);
                break;
            case 2:
                mood.setImageResource(R.drawable.mood_unhappy);
                break;
            case 3:
                mood.setImageResource(R.drawable.mood_neutral);
                break;
            case 4:
                mood.setImageResource(R.drawable.mood_happy);
                break;
            case 5:
                mood.setImageResource(R.drawable.mood_super_happy);
                break;
            default:
                break;
        }
        if (v.getMood() >= 1 && v.getMood() <= 5) {
            mood.setVisibility(View.VISIBLE);
        }

        // journal (fallback text if it's empty)
        if (v.getJournalEntry().isEmpty()) {
            journal.setText(R.string.label_no_journal);
        } else {
            journal.setText(v.getJournalEntry());
        }

        // albums it's in, separated by commas (fallback text if none)
        List<String> names = new ArrayList<>();
        for (Album a : MementoDatabase.getInstance(inflatedView.getContext()).albumVignetteDAO().getAlbumsForVignette(vignetteID)) {
            names.add(a.getName());
        }
        if (names.isEmpty()) {
            albums.setText(R.string.label_no_albums);
        } else {
            albums.setText(String.join(", ", names));
        }

        return inflatedView;
    }

    // show the filled or empty star
    private void showFavorite(boolean isFavorite) {
        if (isFavorite) {
            favorite.setImageResource(R.drawable.icon_favorite_filled);
        } else {
            favorite.setImageResource(R.drawable.icon_favorite_empty);
        }
    }
}