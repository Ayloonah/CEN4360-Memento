package com.luanya.memento;

import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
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

                // If album_edit
                if (menuItem.getItemId() == R.id.album_edit) {

                    View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_album_rename, null);
                    TextView nameCurr = dialogView.findViewById(R.id.labelCurrName);
                    String currName = getString(R.string.label_current_album_name) + " " + album.getName();
                    nameCurr.setText(currName);
                    EditText nameInput = dialogView.findViewById(R.id.albumRenameInput);
                    TextView nameError = dialogView.findViewById(R.id.albumRenameError);

                    // Update album name to new user defined name
                    AlertDialog dialog = new AlertDialog.Builder(requireContext())
                            .setTitle(R.string.dialog_album_rename_title)
                            .setView(dialogView)
                            .setPositiveButton(R.string.button_rename, null)
                            .setNegativeButton(R.string.button_cancel, null)
                            .create();

                    // Error handling keeps the dialog open
                    dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(dialogue -> {
                        MementoDatabase db = MementoDatabase.getInstance(requireContext());
                        String input = nameInput.getText().toString().trim();

                        // If field is blank
                        if (input.isBlank()) {
                            nameError.setText(R.string.error_album_rename_required);
                            nameError.setVisibility(View.VISIBLE);
                            return;
                        }

                        // If an album with the same name exists (ignores upper/lower case)
                        if (db.albumDAO().countByName(input) > 0 && !album.getName().equalsIgnoreCase(input)) {
                            nameError.setText(R.string.error_album_name_taken);
                            nameError.setVisibility(View.VISIBLE);
                            return;
                        }

                        // Otherwise, save name, update toolbar, and show toast
                        album.setName(input);
                        db.albumDAO().update(album);
                        tb.setToolbarTitle(input);
                        Toast.makeText(requireContext(), R.string.toast_album_renamed, Toast.LENGTH_LONG).show();
                        dialog.dismiss();
                    }));

                    dialog.show();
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
        loadVignettes();

        // Add button menu and listener
        add.setOnClickListener(view -> {
            PopupMenu menu = new PopupMenu(getContext(), view);
            menu.inflate(R.menu.menu_add_to_album);

            // Set the menu on item selected listener
            menu.setOnMenuItemClickListener(menuItem -> {
                // Dialog window with a list of Vignettes to choose from
                if (menuItem.getItemId() == R.id.existing_vignette_add) {
                    addExistingVignettes(album);
                } else { // If new_vignette_to_album, navigates to CreateVignette
                    getParentFragmentManager().beginTransaction()
                            .replace(R.id.fragment, CreateVignette.newInstance(true, albumID), null)
                            .addToBackStack(null).commit();
                }
                return true;
            });

            menu.show();
        });

        return inflatedView;
    }

    // Popup menu on long press
    private void showVignetteOnLongPress(Vignette v, Album a, View view) {
        PopupMenu menu = new PopupMenu(getContext(), view);
        menu.inflate(R.menu.menu_delete_from_album);

        // Set the menu on item selected listener
        menu.setOnMenuItemClickListener(menuItem -> {

            // Menu only has one item, so when it's selected, show dialog
            confirmRemove(v, a);
            return true;
        });

        menu.show();
    }

    // Dialog box to confirm Vignette removal from album
    private void confirmRemove(Vignette v, Album a) {
        String message = "Are you sure you wish to remove " + v.getTitle() + " from " + a.getName() + "?";

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.dialog_remove_from_album_title)
                .setMessage(message)
                .setPositiveButton(R.string.button_remove, (dialog, which) -> {
                    MementoDatabase.getInstance(requireContext()).albumVignetteDAO().removeFromAlbum(a.getId(), v.getId());
                    Toast.makeText(requireContext(), R.string.toast_vignette_removed_from_album, Toast.LENGTH_LONG).show();
                    loadVignettes();
                })

                // Cancel the deletion
                .setNegativeButton(R.string.button_cancel, null)
                .show();
    }

    // Load Vignettes list
    private void loadVignettes() {
        List<Vignette> vignettes = MementoDatabase.getInstance(requireContext()).albumVignetteDAO().getVignettesInAlbum(albumID);
        rv.setAdapter(new VignetteAdapter(vignettes, (vignette, view) -> showVignetteOnLongPress(vignette, album, view)));

        // If there are vignettes, hide the empty label
        if (!vignettes.isEmpty()) {
            empty.setVisibility(View.GONE);
        } else {
            empty.setVisibility(View.VISIBLE);
        }
    }

    // Add existing vignettes to album
    private void addExistingVignettes(Album a) {
        // Grab list of all vignettes and list of vignettes in this album
        List<Vignette> vignettes = MementoDatabase.getInstance(requireContext()).vignetteDAO().getAll();
        List<Vignette> vignettesInAlbum = MementoDatabase.getInstance(requireContext()).albumVignetteDAO().getVignettesInAlbum(albumID);

        // Remove vignettesInAlbum from vignettes
        for (Vignette v : vignettesInAlbum) {
            int id = v.getId();
            vignettes.removeIf(vv -> id == vv.getId());
        }

        // If no Vignettes not in album, toast
        if (vignettes.isEmpty()) {
            Toast.makeText(requireContext(), R.string.toast_all_vignettes_in_album, Toast.LENGTH_LONG).show();
            return;
        }

        // Otherwise, multi choice dialog to let user choose which vignettes to add
        String[] titles = new String[vignettes.size()];
        for (int i = 0; i< vignettes.size(); i++) {
            titles[i] = vignettes.get(i).getTitle();
        }
        boolean[] choices = new boolean[vignettes.size()];
        new AlertDialog.Builder(requireContext())
                .setMultiChoiceItems(titles, choices, (dialog, which, isChecked) -> {
                    choices[which] = isChecked;
                })
                .setTitle(R.string.dialog_album_add_existing)
                .setPositiveButton(R.string.button_add, (dialog, which) -> {
                    int count = 0;
                    for (int i = 0; i < choices.length; i++) {
                        if (choices[i]) {
                            MementoDatabase.getInstance(requireContext()).albumVignetteDAO().addToAlbum(a.getId(), vignettes.get(i).getId());
                            count++;
                        }
                    }
                    if (count > 0) Toast.makeText(requireContext(), R.string.toast_vignette_added_to_album, Toast.LENGTH_LONG).show();
                    loadVignettes();
                })
                .setNegativeButton(R.string.button_cancel, null)
                .show();
    }
}