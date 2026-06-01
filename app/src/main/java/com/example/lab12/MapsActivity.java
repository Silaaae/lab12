package com.example.lab12;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.fragment.app.FragmentActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback {

    private static final String TAG = "MapsActivity";
    private static final String URL_POSITIONS = "http://192.168.43.228/localisation/getPositions.php";

    private GoogleMap googleMap;
    private RequestQueue volleyQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);

        volleyQueue = Volley.newRequestQueue(getApplicationContext());

        SupportMapFragment mapFragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(GoogleMap map) {
        googleMap = map;
        chargerPositions();
    }

    private void chargerPositions() {
        JsonObjectRequest requete = new JsonObjectRequest(
                Request.Method.POST,
                URL_POSITIONS,
                null,
                reponse -> {
                    try {
                        JSONArray positions = reponse.getJSONArray("positions");
                        LatLngBounds.Builder bounds = new LatLngBounds.Builder();

                        for (int i = 0; i < positions.length(); i++) {
                            JSONObject pos = positions.getJSONObject(i);
                            double lat = pos.getDouble("latitude");
                            double lon = pos.getDouble("longitude");

                            LatLng point = new LatLng(lat, lon);
                            googleMap.addMarker(new MarkerOptions()
                                    .position(point)
                                    .title("Position n°" + (i + 1)));
                            bounds.include(point);
                        }

                        // Centrer la carte sur tous les marqueurs
                        if (positions.length() > 0) {
                            googleMap.animateCamera(
                                    CameraUpdateFactory.newLatLngBounds(bounds.build(), 100));
                        }

                    } catch (JSONException e) {
                        Log.e(TAG, "Erreur JSON : " + e.getMessage());
                        Toast.makeText(this, "Erreur de lecture des positions", Toast.LENGTH_SHORT).show();
                    }
                },
                erreur -> {
                    Log.e(TAG, "Erreur réseau : " + erreur.toString());
                    Toast.makeText(this, "Impossible de contacter le serveur", Toast.LENGTH_LONG).show();
                }
        );

        volleyQueue.add(requete);
    }
}
