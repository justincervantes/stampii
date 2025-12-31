package io.stampii.www.stampii;

import android.app.Activity;
import android.content.Intent;
import android.support.annotation.NonNull;
import android.support.v4.app.FragmentActivity;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.Toast;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MapStyleOptions;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.maps.android.clustering.ClusterManager;

import java.util.ArrayList;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private DatabaseReference myRef;
    private ClusterManager<ClusterMarker> mClusterManager;
    private MyClusterManagerRenderer mClusterManagerRenderer;
    private ArrayList<ClusterMarker> mClusterMarkers = new ArrayList<>();
    private static final String TAG = "MainActivity";
    private FirebaseUser user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);

        // Obtain the SupportMapFragment and get notified when the map is ready to be used.
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);
        // Sets  up a key in the root, users
        user = FirebaseAuth.getInstance().getCurrentUser();
        myRef = FirebaseDatabase.getInstance().getReference("users").child(user.getUid());



        myRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
//                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
//                    MapConfigureActivity marker = snapshot.getValue(MapConfigureActivity.class);
                    //
    //            }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }}
        );
    }

    private void addMapMarkers(){

        if(mMap != null){

            if(mClusterManager == null){
                mClusterManager = new ClusterManager<ClusterMarker>(this.getApplicationContext(), mMap);
            }
            if(mClusterManagerRenderer == null){
                mClusterManagerRenderer = new MyClusterManagerRenderer(
                        this,
                        mMap,
                        mClusterManager
                );
                mClusterManager.setRenderer(mClusterManagerRenderer);
            }

            final LatLng phnomPenh = new LatLng(49.278512, -123.098199);
            final LatLng freeGarden = new LatLng(49.279849, -123.103405);
            final LatLng paidGarden = new LatLng(49.2797754, -123.1042247);
            final LatLng newTown = new LatLng(49.280196, -123.1013357);
            final LatLng museum = new LatLng(49.279774, -123.102467);
            final LatLng bestie = new LatLng(49.280539, -123.102008);
            final LatLng askForLuigi = new LatLng(49.284143, -123.097759);
            final LatLng shanghaiAlley = new LatLng(49.280021, -123.105214);
            final LatLng baoBei = new LatLng(49.279649, -123.100606);

            final LatLng startZoom = new LatLng(49.282000, -123.1013357);


            myRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {

                    // 1
                    if (dataSnapshot.hasChild("0")) {
                        ClusterMarker phnomPenhMarker = new ClusterMarker(
                                phnomPenh,
                                "The best chicken wings in Canada",
                                "Discover why!",
                                R.drawable.wings);
                        mClusterManager.addItem(phnomPenhMarker);
                        mClusterMarkers.add(phnomPenhMarker);

                        mClusterManager.cluster();

                    } else {
                        ClusterMarker phnomPenhMarker = new ClusterMarker(
                                phnomPenh,
                                "The best chicken wings in Canada",
                                "Discover why!",
                                R.drawable.wings_bw);
                        mClusterManager.addItem(phnomPenhMarker);
                        mClusterMarkers.add(phnomPenhMarker);

                        mClusterManager.cluster();

                    }

                    if (dataSnapshot.hasChild("1")) {
                        // 2
                        ClusterMarker freeGardenMarker = new ClusterMarker(
                                freeGarden,
                                "Where did the koi fish go?",
                                "A murder mystery...",
                                R.drawable.koi);

                        mClusterManager.addItem(freeGardenMarker);
                        mClusterMarkers.add(freeGardenMarker);
                        mClusterManager.cluster();

                    } else {
                        ClusterMarker freeGardenMarker = new ClusterMarker(
                                freeGarden,
                                "Where did the koi fish go?",
                                "A murder mystery...",
                                R.drawable.koi_bw);

                        mClusterManager.addItem(freeGardenMarker);
                        mClusterMarkers.add(freeGardenMarker);
                        mClusterManager.cluster();
                    }

                    if (dataSnapshot.hasChild("2")) {
                        // 3
                        ClusterMarker paidGardenMarker = new ClusterMarker(
                                paidGarden,
                                "Made in China",
                                "Even the rocks!",
                                R.drawable.bonsai);

                        mClusterManager.addItem(paidGardenMarker);
                        mClusterMarkers.add(paidGardenMarker);
                        mClusterManager.cluster();

                    } else {
                        ClusterMarker paidGardenMarker = new ClusterMarker(
                                paidGarden,
                                "Made in China",
                                "Even the rocks!",
                                R.drawable.bonsai_bw);

                        mClusterManager.addItem(paidGardenMarker);
                        mClusterMarkers.add(paidGardenMarker);
                        mClusterManager.cluster();
                    }

                    if (dataSnapshot.hasChild("3")) {
                        // 4
                        ClusterMarker newTownMarker = new ClusterMarker(
                                newTown,
                                "We've sold enough of these to cover the Sea Wall..",
                                "It would make for an interesting bike ride!",
                                R.drawable.bun);

                        mClusterManager.addItem(newTownMarker);
                        mClusterMarkers.add(newTownMarker);
                        mClusterManager.cluster();

                    } else {
                        ClusterMarker newTownMarker = new ClusterMarker(
                                newTown,
                                "We've sold enough of these to cover the Sea Wall..",
                                "It would make for an interesting bike ride!",
                                R.drawable.bun_bw);

                        mClusterManager.addItem(newTownMarker);
                        mClusterMarkers.add(newTownMarker);
                        mClusterManager.cluster();
                    }

                    if (dataSnapshot.hasChild("4")) {
                        // 5
                        ClusterMarker museumMarker = new ClusterMarker(
                                museum,
                                "Fighting to fight in the war",
                                "A story often untold",
                                R.drawable.poppy);

                        mClusterManager.addItem(museumMarker);
                        mClusterMarkers.add(museumMarker);

                        mClusterManager.cluster();

                    } else {
                        ClusterMarker museumMarker = new ClusterMarker(
                                museum,
                                "Fighting to fight in the war",
                                "A story often untold",
                                R.drawable.poppy_bw);

                        mClusterManager.addItem(museumMarker);
                        mClusterMarkers.add(museumMarker);
                        mClusterManager.cluster();
                    }

                    if (dataSnapshot.hasChild("5")) {
                        // 6
                        ClusterMarker bestieMarker = new ClusterMarker(
                                bestie,
                                "This restaurant opened by a crowd funding campaign",
                                "Take that, bank!",
                                R.drawable.sausage);

                        mClusterManager.addItem(bestieMarker);
                        mClusterMarkers.add(bestieMarker);
                        mClusterManager.cluster();

                    } else {
                        ClusterMarker bestieMarker = new ClusterMarker(
                                bestie,
                                "This restaurant opened by a crowd funding campaign",
                                "Take that, bank!",
                                R.drawable.sausage_bw);

                        mClusterManager.addItem(bestieMarker);
                        mClusterMarkers.add(bestieMarker);
                        mClusterManager.cluster();
                    }

                    if (dataSnapshot.hasChild("6")) {
                        // 7
                        ClusterMarker askForLuigiMarker = new ClusterMarker(
                                askForLuigi,
                                "Top 3 Italian joints in YVR",
                                "Also has the best brunch in the neighbourhood",
                                R.drawable.spaghetti);

                        mClusterManager.addItem(askForLuigiMarker);
                        mClusterMarkers.add(askForLuigiMarker);
                        mClusterManager.cluster();

                    } else {
                        ClusterMarker askForLuigiMarker = new ClusterMarker(
                                askForLuigi,
                                "Top 3 Italian joints in YVR",
                                "Also has the best brunch in the neighbourhood",
                                R.drawable.spaghetti_bw);

                        mClusterManager.addItem(askForLuigiMarker);
                        mClusterMarkers.add(askForLuigiMarker);
                        mClusterManager.cluster();
                    }

                    if (dataSnapshot.hasChild("7")) {
                        // 8
                        ClusterMarker shanghaiAlleyMarker = new ClusterMarker(
                                shanghaiAlley,
                                "How many wives do you have?",
                                "3, you?",
                                R.drawable.alarm);

                        mClusterManager.addItem(shanghaiAlleyMarker);
                        mClusterMarkers.add(shanghaiAlleyMarker);
                        mClusterManager.cluster();

                    } else {
                        ClusterMarker shanghaiAlleyMarker = new ClusterMarker(
                                shanghaiAlley,
                                "How many wives do you have?",
                                "3, you?",
                                R.drawable.alarm_bw);

                        mClusterManager.addItem(shanghaiAlleyMarker);
                        mClusterMarkers.add(shanghaiAlleyMarker);
                        mClusterManager.cluster();
                    }

                    if (dataSnapshot.hasChild("8")) {
                        // 9
                        ClusterMarker baobeiMarker = new ClusterMarker(
                                baoBei,
                                "Google restaurants right now",
                                "We're the first result #seomasters",
                                R.drawable.tray);

                        mClusterManager.addItem(baobeiMarker);
                        mClusterMarkers.add(baobeiMarker);
                        mClusterManager.cluster();

                    } else {
                        ClusterMarker baobeiMarker = new ClusterMarker(
                                baoBei,
                                "Google restaurants right now",
                                "We're the first result #seomasters",
                                R.drawable.tray_bw);

                        mClusterManager.addItem(baobeiMarker);
                        mClusterMarkers.add(baobeiMarker);
                        mClusterManager.cluster();
                    }


                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {

                }
            });

            mMap.moveCamera(CameraUpdateFactory.newLatLng(startZoom));
            mMap.animateCamera( CameraUpdateFactory.zoomTo( 15.8f ) );

        }
    }


    /**
     * Manipulates the map once available.
     * This callback is triggered when the map is ready to be used.
     * This is where we can add markers or lines, add listeners or move the camera. In this case,
     * we just add a marker near Sydney, Australia.
     * If Google Play services is not installed on the device, the user will be prompted to install
     * it inside the SupportMapFragment. This method will only be triggered once the user has
     * installed Google Play services and returned to the app.
     */
    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        googleMap.setMapStyle(
                MapStyleOptions.loadRawResourceStyle(
                        this, R.raw.style_json));
        addMapMarkers();
    }
}
