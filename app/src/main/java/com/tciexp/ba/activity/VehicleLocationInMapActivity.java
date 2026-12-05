package com.tciexp.ba.activity;

import androidx.fragment.app.FragmentActivity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.tciexp.ba.R;
import com.tciexp.ba.model.VendorVehicleLastLocationModel;
import com.tciexp.ba.soap_sync_data.getVendorVehicleLastLocationTrackAsync;
import com.tciexp.ba.util.StringResponseAsync;
import com.tciexp.ba.util.Util;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class VehicleLocationInMapActivity extends FragmentActivity implements OnMapReadyCallback {
    GoogleMap gMap;
    ArrayList<VendorVehicleLastLocationModel> vehicleLocationData =new ArrayList<>();
    private Spinner spin_vehicle,spin_branch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vendar_vehicle_location_in_map);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        spin_branch = findViewById(R.id.spin_branch);
        spin_vehicle = findViewById(R.id.spin_vehicle);

        spin_branch.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                String selectedData = adapterView.getItemAtPosition(i).toString();
                if(selectedData.equalsIgnoreCase("Select Branch")){
                    gMap.clear();
                }else {
                    setVehicleNoAdapter(selectedData);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        spin_vehicle.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                String selectedData = adapterView.getItemAtPosition(i).toString();
                if(selectedData.equalsIgnoreCase("Select Vehicle")){
                    gMap.clear();
                }else {
                    setVehicleMarkerInMap(selectedData);
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        gMap = googleMap;
        getCustomerLocationForTracking();

    }

    private void getCustomerLocationForTracking(){
        new getVendorVehicleLastLocationTrackAsync(VehicleLocationInMapActivity.this,  new StringResponseAsync() {
            @Override
            public void onApiResult(String result) {
                Log.d("onApiResult", "API Response: " + result);
                try {
                    // Convert result to JSONArray directly
                    JSONArray jsonArray = new JSONArray(result);

                    vehicleLocationData.clear(); // Clear previous data

                    for (int i = 0; i < jsonArray.length(); i++) {
                        VendorVehicleLastLocationModel vehicleLocation = new VendorVehicleLastLocationModel();
                        JSONObject json = jsonArray.getJSONObject(i);

                        vehicleLocation.setBranch_code(json.getString("branch_code"));
                        vehicleLocation.setRegis_no(json.getString("regis_no"));
                        vehicleLocation.setLatitude(json.getString("latitude"));
                        vehicleLocation.setLongitude(json.getString("longitude"));
                        vehicleLocation.setLast_location_date(json.getString("last_location_date"));

                        vehicleLocationData.add(vehicleLocation);
                    }

                    Log.d("UI Update", "Updating branch spinner adapter with data: " + vehicleLocationData.size());
                    setBranchSpinAdapter(); // Call adapter update method

                } catch (Exception e) {
                    Log.e("JSON Parsing Error", e.getMessage(), e);
                }
            }

        }).execute();
    }
    private void setBranchSpinAdapter(){
        Log.d("setBranchSpinAdapter", "Method called, vehicleLocationData size: " + vehicleLocationData.size());
        ArrayList<String> branchName = new ArrayList<>();
        ArrayList<String> branchName1 = new ArrayList<>();
        if(Util.getStringPreferences(VehicleLocationInMapActivity.this, Util.PREFS_SESSION_USER_TYPE, "").equals("V")){
            branchName.add("Select Branch");
            branchName.add("All Branch");
        }
        try{
            for (VendorVehicleLastLocationModel data :  vehicleLocationData) {
                branchName1.add(data.getBranch_code());
            }
            List<String> UniqueBranch = branchName1.stream().distinct().collect(Collectors.toList());

            for (int i = 0; i < UniqueBranch.size(); ++i) {
                branchName.add(UniqueBranch.get(i));
            }

            ArrayAdapter<String> spin_adapter_ba = new ArrayAdapter<String>(this,android.R.layout.simple_spinner_item, (List<String>) branchName);
            spin_adapter_ba.setDropDownViewResource( android.R.layout.simple_spinner_dropdown_item);
            spin_branch.setAdapter(spin_adapter_ba);
        }catch (Exception e){

        }
    }

    private void setVehicleNoAdapter(String selectionWise){
        ArrayList<String> vehicleNo = new ArrayList<>();
        vehicleNo.add("Select Vehicle");
        vehicleNo.add("All Vehicle");
        for (VendorVehicleLastLocationModel data :  vehicleLocationData) {
            if(selectionWise.equals("All Branch")){
                vehicleNo.add(data.getRegis_no());
            }else if(data.getBranch_code().equals(selectionWise)){
                vehicleNo.add(data.getRegis_no());
            }
        }
        ArrayAdapter<String> spin_adapter_vehicle = new ArrayAdapter<String>(this,android.R.layout.simple_spinner_item, vehicleNo);
        spin_adapter_vehicle.setDropDownViewResource( android.R.layout.simple_spinner_dropdown_item);
        spin_vehicle.setAdapter(spin_adapter_vehicle);
    }

    private void setVehicleMarkerInMap(String showType){
        gMap.clear();
        if(vehicleLocationData.size()>0){
            if(!spin_branch.getSelectedItem().toString().equals("Select Branch") && !spin_vehicle.getSelectedItem().toString().equals("Select Vehicle")){
                for(int i=0;i<vehicleLocationData.size();i++){
                    VendorVehicleLastLocationModel latLongData = vehicleLocationData.get(i);
                    if(!latLongData.getLatitude().equals("0.0") && !latLongData.getLongitude().equals("0.0")){
                        LatLng point  = new LatLng(Double.parseDouble(latLongData.getLatitude()),Double.parseDouble(latLongData.getLongitude()));
                        if(showType.equals("All Vehicle")) {
                            gMap.animateCamera(CameraUpdateFactory.newLatLngZoom(point,12));
                            gMap.addMarker(new MarkerOptions().position(point).title(latLongData.getRegis_no())
                                    .anchor(.5f, .5f)
                                    .snippet(latLongData.getLast_location_date())
                                    .icon(BitmapDescriptorFactory.fromResource(R.drawable.vehicle_location_blue)));
                        }else if(latLongData.getRegis_no().equals(showType)){
                            gMap.animateCamera(CameraUpdateFactory.newLatLngZoom(point,12));
                            gMap.addMarker(new MarkerOptions().position(point).title(latLongData.getRegis_no())
                                    .anchor(.5f, .5f)
                                    .snippet(latLongData.getLast_location_date())
                                    .icon(BitmapDescriptorFactory.fromResource(R.drawable.vehicle_location_blue)));
                        }
                    }
                }
            }
        }
    }

}