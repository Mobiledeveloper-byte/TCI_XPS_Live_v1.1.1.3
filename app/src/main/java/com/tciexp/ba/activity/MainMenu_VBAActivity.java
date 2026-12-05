package com.tciexp.ba.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;

import com.tciexp.ba.R;
import com.tciexp.ba.adapter.MainMenuVBAAdapter;

public class MainMenu_VBAActivity extends AppCompatActivity {
    private RecyclerView main_menu_recyclerView;
    private MainMenuVBAAdapter menuVBAAdapter;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_menu_vba);

        main_menu_recyclerView = findViewById(R.id.main_menu_recyclerView);


        menuVBAAdapter = new MainMenuVBAAdapter();

        RecyclerView.LayoutManager mLayoutManager = new GridLayoutManager(this, 2);
        main_menu_recyclerView.setLayoutManager(mLayoutManager);
        //main_menu_recyclerView.addItemDecoration(new GridSpacingItemDecoration(2, dpToPx(10), true));
        main_menu_recyclerView.setItemAnimator(new DefaultItemAnimator());
        main_menu_recyclerView.setAdapter(menuVBAAdapter);
    }

    /*private void prepareAlbums() {
        int[] covers = new int[]{
                R.drawable.album1,
                R.drawable.album2,
                R.drawable.album3,
                R.drawable.album4,
                R.drawable.album5,
                R.drawable.album6,
                R.drawable.album7,
                R.drawable.album8,
                R.drawable.album9,
                R.drawable.album10,
                R.drawable.album11};

        Album a = new Album("True Romance", 13, covers[0]);
        albumList.add(a);

        a = new Album("Xscpae", 8, covers[1]);
        albumList.add(a);

        a = new Album("Maroon 5", 11, covers[2]);
        albumList.add(a);

        a = new Album("Born to Die", 12, covers[3]);
        albumList.add(a);

        a = new Album("Honeymoon", 14, covers[4]);
        albumList.add(a);

        a = new Album("I Need a Doctor", 1, covers[5]);
        albumList.add(a);

        a = new Album("Loud", 11, covers[6]);
        albumList.add(a);

        a = new Album("Legend", 14, covers[7]);
        albumList.add(a);

        a = new Album("Hello", 11, covers[8]);
        albumList.add(a);

        a = new Album("Greatest Hits", 17, covers[9]);
        albumList.add(a);

        adapter.notifyDataSetChanged();
    }*/
}