package com.luanya.memento;

import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import com.luanya.memento.data.MementoDatabase;
import com.luanya.memento.ui.components.MementoToolbar;

import java.util.List;

public class AlbumFragment extends Fragment {
    private static final String ARG_ALBUM_ID = "albumID";
    private int albumID;
    private Album album;
    private MementoToolbar tb;
    private TextView empty;
    private RecyclerView rv;
    private ImageButton add;

    public AlbumFragment() {
        // Required empty public constructor
    }

    public static AlbumFragment newInstance(int albumID) {
        AlbumFragment fragment = new AlbumFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_ALBUM_ID, albumID);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            albumID = getArguments().getInt(ARG_ALBUM_ID);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the view
        View inflatedView = inflater.inflate(R.layout.fragment_album, container, false);

        // Grab album
        album = MementoDatabase.getInstance(inflatedView.getContext()).albumDAO().getById(albumID);

        // Grab resources
        tb = inflatedView.findViewById(R.id.albumDetailToolbar);
        empty = inflatedView.findViewById(R.id.albumDetailEmpty);
        rv = inflatedView.findViewById(R.id.albumDetailRecycler);
        rv.setLayoutManager(new LinearLayoutManager(inflatedView.getContext()));
        add = inflatedView.findViewById(R.id.albumDetailAdd);

        // Update the toolbar
        tb.setToolbarLeftButton(R.drawable.icon_back_arrow);
        tb.setToolbarLeftButtonDesc(R.string.icon_back);
        tb.setToolbarRightButton(R.drawable.icon_menu);
        tb.setToolbarRightButtonDesc(R.string.icon_menu);

        // Set the toolbar's left button listener
        tb.setToolbarLeftButtonOnClick(view -> getParentFragmentManager()
                .popBackStack());

        // If the album isn't null, set toolbar title
        if (album == null) {
            return inflatedView;
        }
        tb.setToolbarTitle(album.getName());

        // Set the toolbar's right button listener
        tb.setToolbarRightButtonOnClick(view -> {
            PopupMenu menu = new PopupMenu(getContext(), view);
            menu.inflate(R.menu.menu_album_options);

            // Set the menu on item selected listener
            menu.setOnMenuItemClickListener(menuItem -> {
                Toast toast = new Toast(requireContext());

                // If album_edit
                if (menuItem.getItemId() == R.id.album_edit) {

                    // Update album name to new user defined name
                    toast.setText("Implement edit album name!");
                    toast.setDuration(Toast.LENGTH_LONG);
                    toast.show();
                } else { // If album_delete
                    new AlertDialog.Builder(requireContext())
                            .setTitle(R.string.dialog_album_delete_title)
                            .setMessage(R.string.dialog_album_delete)
                            // Delete the album
                            .setPositiveButton(R.string.button_delete, (dialog, which) -> {
                                MementoDatabase.getInstance(requireContext()).albumDAO().delete(album);
                                Toast.makeText(requireContext(), R.string.toast_album_deleted, Toast.LENGTH_LONG).show();
                                getParentFragmentManager().popBackStack();
                            })

                            // Cancel the deletion
                            .setNegativeButton(R.string.button_cancel, null)
                            .show();
                }

                return true;
            });

            menu.show();
        });

        // Load the album's vignettes into the recycler view
        List<Vignette> vignettes = MementoDatabase.getInstance(inflatedView.getContext()).albumVignetteDAO().getVignettesInAlbum(albumID);
        rv.setAdapter(new VignetteAdapter(vignettes));

        // Add button menu and listener
        add.setOnClickListener(view -> {
            PopupMenu menu = new PopupMenu(getContext(), view);
            menu.inflate(R.menu.menu_add_to_album);

            // Set the menu on item selected listener
            menu.setOnMenuItemClickListener(menuItem -> {
                // Will eventually have an alert dialog window with a list of Vignettes to choose from
                // Toast for now
                if (menuItem.getItemId() == R.id.existing_vignette_add) {
                    Toast toast = new Toast(requireContext());
                    toast.setText("Implement choose from existing Vignettes!");
                    toast.setDuration(Toast.LENGTH_LONG);
                    toast.show();
                } else { // If new_vignette_to_album, navigates to CreateVignette
                    getParentFragmentManager().beginTransaction()
                            .replace(R.id.fragment, CreateVignette.newInstance(true, albumID), null)
                            .addToBackStack(null).commit();
                }

                return true;
            });

            menu.show();
        });

        // If there are vignettes, hide the empty label
        if (!vignettes.isEmpty()) {
            empty.setVisibility(View.GONE);
        } else {
            empty.setVisibility(View.VISIBLE);
        }

        return inflatedView;
    }
}