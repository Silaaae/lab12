package com.example.lab12;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "Lab12";
    private static final int CODE_PERMISSION_GPS = 100;
    private static final String URL_SERVEUR = "http://192.168.43.228/localisation/savePosition.php";

    private TextView tvLatitude;
    private TextView tvLongitude;
    private TextView tvStatut;

    private RequestQueue volleyQueue;
    private LocationManager locationManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initialiserVues();
        initialiserServices();
        verifierPermissions();
    }

    private void initialiserVues() {
        tvLatitude  = findViewById(R.id.text_latitude);
        tvLongitude = findViewById(R.id.text_longitude);
        tvStatut    = findViewById(R.id.text_statut);

        Button btnCarte = findViewById(R.id.button_show_map);
        btnCarte.setOnClickListener(v -> {
            startActivity(new Intent(this, MapsActivity.class));
        });
    }

    private void initialiserServices() {
        volleyQueue   = Volley.newRequestQueue(this);
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
    }

    private void verifierPermissions() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    },
                    CODE_PERMISSION_GPS);
        } else {
            demarrerGPS();
        }
    }

    @SuppressLint("MissingPermission")
    private void demarrerGPS() {
        tvStatut.setText("⏳ GPS actif — en attente de position...");
        locationManager.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                60_000,
                150f,
                ecouteurGPS
        );
    }

    private final LocationListener ecouteurGPS = new LocationListener() {
        @Override
        public void onLocationChanged(@NonNull Location location) {
            mettreAJourAffichage(location);
            envoyerAuServeur(location);
        }

        @Override
        public void onProviderEnabled(@NonNull String provider) {
            tvStatut.setText("✅ GPS activé");
        }

        @Override
        public void onProviderDisabled(@NonNull String provider) {
            tvStatut.setText("⚠️ GPS désactivé — activez-le dans les paramètres");
        }
    };

    private void mettreAJourAffichage(Location loc) {
        tvLatitude.setText(String.format(Locale.FRENCH, "Latitude : %.6f°", loc.getLatitude()));
        tvLongitude.setText(String.format(Locale.FRENCH, "Longitude : %.6f°", loc.getLongitude()));
        tvStatut.setText(String.format(Locale.FRENCH,
                "✅ Alt : %.1f m | Précision : %.1f m", loc.getAltitude(), loc.getAccuracy()));
    }

    private void envoyerAuServeur(final Location loc) {
        StringRequest requete = new StringRequest(
                Request.Method.POST,
                URL_SERVEUR,
                reponse -> {
                    Log.d(TAG, "Serveur : " + reponse);
                    Toast.makeText(this, "Position envoyée", Toast.LENGTH_SHORT).show();
                },
                erreur -> Log.e(TAG, "Erreur réseau : " + erreur.getMessage())
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                String horodatage = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                        .format(new Date());
                String idAppareil = obtenirIdAppareil();

                params.put("latitude",      String.valueOf(loc.getLatitude()));
                params.put("longitude",     String.valueOf(loc.getLongitude()));
                params.put("date_position", horodatage);
                params.put("imei",          idAppareil);
                return params;
            }
        };

        volleyQueue.add(requete);
    }

    @SuppressLint("HardwareIds")
    private String obtenirIdAppareil() {
        String id = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
        return (id != null) ? id : "INCONNU";
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CODE_PERMISSION_GPS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                demarrerGPS();
            } else {
                Toast.makeText(this, "Permission GPS refusée", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (locationManager != null) locationManager.removeUpdates(ecouteurGPS);
    }
}
