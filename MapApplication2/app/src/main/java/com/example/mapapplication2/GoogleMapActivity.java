package com.example.mapapplication2;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

public class GoogleMapActivity extends AppCompatActivity {

    private MapView map;
    private RequestQueue requestQueue;

    // Émulateur Android
    private final String showUrl = "http://192.168.8.27/map_project/getPosition.php";

    // Téléphone réel : remplacer par l'IP de ton PC
    // private final String showUrl = "http://192.168.1.10/map_project/getPosition.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Configuration.getInstance().setUserAgentValue(getPackageName());

        Configuration.getInstance().load(
                getApplicationContext(),
                getSharedPreferences("osmdroid", MODE_PRIVATE)
        );

        setContentView(R.layout.activity_google_map);

        map = findViewById(R.id.map);
        requestQueue = Volley.newRequestQueue(this);

        map.setTileSource(TileSourceFactory.MAPNIK);
        map.setBuiltInZoomControls(true);
        map.setMultiTouchControls(true);

        map.getController().setZoom(15.0);
        map.getController().setCenter(new GeoPoint(31.6295, -7.9811));

        loadPositions();
    }

    private void loadPositions() {
        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                showUrl,
                null,
                response -> {
                    try {
                        JSONArray positions = response.getJSONArray("positions");

                        for (int i = 0; i < positions.length(); i++) {
                            JSONObject obj = positions.getJSONObject(i);

                            double lat = obj.getDouble("latitude");
                            double lng = obj.getDouble("longitude");

                            GeoPoint point = new GeoPoint(lat, lng);

                            Marker marker = new Marker(map);
                            marker.setPosition(point);
                            marker.setTitle("Position " + (i + 1));
                            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);

                            map.getOverlays().add(marker);

                            if (i == 0) {
                                map.getController().setCenter(point);
                            }
                        }

                        map.invalidate();

                    } catch (Exception e) {
                        Toast.makeText(this, "Erreur JSON : " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                },
                error -> Toast.makeText(this, "Erreur chargement carte : " + error.getMessage(), Toast.LENGTH_LONG).show()
        );

        requestQueue.add(request);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (map != null) {
            map.onResume();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (map != null) {
            map.onPause();
        }
    }
}