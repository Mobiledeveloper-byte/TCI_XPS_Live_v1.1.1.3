package com.tciexp.ba.gmaps;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.tciexp.ba.R;

public class GoogleMapsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.google_maps_opener);
    }

    /*    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.google_maps_opener);

*//*        Button mapLocation = new Button(this);
        mapLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                googleMapsLocations();
            }
        });*//*

*//*        Button mapDirections = new Button(this);
        mapDirections.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                googleMapsDirections();
            }
        });*//*
    }*/

    public void googleMapsDirections(View v) {
        Intent intent = new Intent(android.content.Intent.ACTION_VIEW,
                Uri.parse("http://maps.google.com/maps?saddr=20.344,34.34&daddr=77.0406,45.345"));
        startActivity(intent);
    }


    // https://www.google.co.in/maps/@28.6469655,77.0932634

    public void googleMapsLocations(View v) {
        String lat = "28.4472";
        String lng = "77.0406";
        String mTitle = "TCI EXPRESS (XCRP)";

        String geoUri = "http://maps.google.com/maps?q=loc:" + lat + "," + lng + " (" + mTitle + ")";
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(geoUri));
        startActivity(intent);
    }
}
