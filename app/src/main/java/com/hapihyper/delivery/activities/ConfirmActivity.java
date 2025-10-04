package com.hapihyper.delivery.activities;

import android.Manifest;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.Location;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.androidquery.AQuery;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.hapihyper.delivery.BaseActivity;
import com.hapihyper.delivery.R;
import com.hapihyper.delivery.config.Constant;
import com.hapihyper.delivery.googledirections.Route;
import com.hapihyper.delivery.googledirections.Routing;
import com.hapihyper.delivery.googledirections.RoutingListener;
import com.hapihyper.delivery.modelmanager.ModelManager;
import com.hapihyper.delivery.modelmanager.ModelManagerListener;
import com.hapihyper.delivery.modelmanager.ParseJsonUtil;
import com.hapihyper.delivery.object.UserUpdate;
import com.hapihyper.delivery.service.GPSTracker;
import com.hapihyper.delivery.widget.TextViewRaleway;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class ConfirmActivity extends BaseActivity implements RoutingListener, GoogleMap.OnMyLocationChangeListener {
    private TextViewRaleway lblCarPlate;
    private TextViewRaleway lblName, tvSeat;
    private TextView lblPhone;
    private RatingBar ratingBar;
    private ImageView imgPassenger, imgDriver;
    private ImageView imgCar;
    private TextView btnCancel;
    private TextViewRaleway lblDistance;
    private TextViewRaleway lblStartLocation;
    private TextViewRaleway lblEndlocation, lblTimes, lblDistanceTime;
    TextView txtStar;
    AQuery aq;

    // For timer
    private int mInterval = 1; // 5 seconds by default, can be changed later
    private Timer mTimer;
    private GoogleMap mMap;
    private GPSTracker gps;
    private double lat;
    private double lnt;
    private ScrollView scrollView;
    LatLng startLocation, endLocation;
    Bitmap iconMarker;
    Runnable runnable;

    private LatLngBounds latlngBounds;
    private Polyline newPolyline;

    private CardView imgBack;
    // For timer
    private Routing routing;
    private Marker mMarkerStartLocation, mMarkerEndLocation;
    List<LatLng> polyz;
    private TextViewRaleway lblTitlePassenger, lblTitleDriver, txtStatus;
    private int width, height;
    private boolean checkZoom = true;
    private ImageView imgCall, imgSms;
    private boolean checkFake = true;
    private boolean checkDataDistance = true;
    private DatabaseReference ref;
    private boolean checkFirst = true, checkPath = true;
    private String dataPath = "";
    private int dem = 0;
    Handler handler = new Handler();
    Runnable updateMarker;

    private void autoRefreshEvents() {
        if (mTimer == null) {
            mTimer = new Timer();
            RefreshEvents refresh = new RefreshEvents();
            try {
                mTimer.scheduleAtFixedRate(refresh, mInterval * 10 * 1000,
                        mInterval * 10 * 1000);
            } catch (IllegalArgumentException ex) {
                ex.printStackTrace();
            }
        }
    }

//    Handler handler;

    @Override
    public void onRoutingFailure() {

    }

    @Override
    public void onRoutingStart() {
        lblDistanceTime.setText(dataPath);
    }

    @Override
    public void onRoutingSuccess(PolylineOptions mPolyOptions, Route route) {
        if (startLocation != null || endLocation != null) {
            if (checkDataDistance) {
                mMap.clear();
                setStartMarkerAgain();
                setLocationLatLong(startLocation);
                PolylineOptions polyOptions = new PolylineOptions();
                polyOptions.color(R.color.second_primary);
                polyOptions.width(10);
                polyOptions.addAll(mPolyOptions.getPoints());
                mMap.addPolyline(polyOptions);
                String msg = getString(R.string.msgDrivingComingDistance);
                msg = msg.replace("[a]", route.getDistanceText());
                msg = msg.replace("[b]", route.getDurationText());
                lblDistanceTime.setText(msg);
                checkPath = false;
                dataPath = msg;
            } else {
                String msg = getString(R.string.msgDrivingComingDistance);
                msg = msg.replace("[a]", route.getDistanceText());
                msg = msg.replace("[b]", route.getDurationText());
                lblDistanceTime.setText(msg);
                dataPath = msg;
            }


        }
    }

    @Override
    public void onMyLocationChange(Location location) {

    }

    private class RefreshEvents extends TimerTask {
        @Override
        public void run() {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    // Do some thing here
                    getDistance();
                }
            });
        }

    }

    protected void showDirection() {
        if (startLocation != null && endLocation != null) {
            checkDataDistance = true;
//            findDirections(startLocation.latitude, startLocation.longitude, endLocation.latitude, endLocation.longitude, GMapV2Direction.MODE_DRIVING);
            routing = new Routing(Routing.TravelMode.DRIVING);
            routing.registerListener(this);
            routing.execute(startLocation, endLocation);

        }
    }

    protected void showDistanceAndTime() {
        if (startLocation != null && endLocation != null) {
            checkDataDistance = false;
//            findDirections(startLocation.latitude, startLocation.longitude, endLocation.latitude, endLocation.longitude, GMapV2Direction.MODE_DRIVING);
            routing = new Routing(Routing.TravelMode.DRIVING);
            routing.registerListener(this);
            routing.execute(startLocation, endLocation);

        }

    }

    public void setStartMarker() {
        if (endLocation != null) {
            if (mMarkerStartLocation != null) {
                mMarkerStartLocation.remove();
            }
            iconMarker = BitmapFactory.decodeResource(
                    getResources(), R.drawable.ic_position_a);
            iconMarker = Bitmap.createScaledBitmap(iconMarker,
                    iconMarker.getWidth(), iconMarker.getHeight(),
                    false);
            mMarkerStartLocation = mMap.addMarker(new MarkerOptions().position(
                    endLocation).icon(
                    BitmapDescriptorFactory.fromBitmap(iconMarker)));
            showDirection();
        }
    }

    public void setStartMarkerAgain() {
        if (endLocation != null) {
            if (mMarkerStartLocation != null) {
                mMarkerStartLocation.remove();
            }
            iconMarker = BitmapFactory.decodeResource(
                    getResources(), R.drawable.ic_position_a);
            iconMarker = Bitmap.createScaledBitmap(iconMarker,
                    iconMarker.getWidth(), iconMarker.getHeight(),
                    false);
            mMarkerStartLocation = mMap.addMarker(new MarkerOptions().position(
                    endLocation).icon(
                    BitmapDescriptorFactory.fromBitmap(iconMarker)));
        }
    }

    private void getDistance() {
        if (globalValue.getCurrentOrder() != null) {
            ModelManager.showDistance(preferencesManager.getToken(),
                    globalValue.getCurrentOrder().getId(), context, false,
                    new ModelManagerListener() {

                        @Override
                        public void onSuccess(String json) {
                            if (ParseJsonUtil.isSuccess(json)) {
                                try {
                                    Float temp = Float.parseFloat(ParseJsonUtil
                                            .getDistance(json));
                                    if (temp.toString().length() > 6) {
                                        lblDistance.setText(temp.toString().substring(
                                                0, 6)
                                                + " " + getString(R.string.unit_measure));
                                    } else {
                                        lblDistance.setText(temp.toString()
                                                + " " + getString(R.string.unit_measure));
                                    }
                                } catch (NumberFormatException e) {
                                    lblDistance.setText("0"
                                            + " " + getString(R.string.unit_measure));
                                }


                            }
                        }

                        @Override
                        public void onError() {

                        }
                    });
        }

    }

    /* OVERRIDE */
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_confirm);
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        ref = database.getReference();
        aq = new AQuery(self);
//        getSreenDimanstions();
        initUI();
        initView();
        Maps();
        initData();
        initControl();
        initLocalBroadcastManager(this);
        autoRefreshEvents();
        preferencesManager.setPassengerWaitConfirm(false);
        preferencesManager.putStringValue("countDriver", "0");
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        if (getIntent().getStringExtra(Constant.KEY_ACTION)!=null){
            txtStatus.setText(getString(R.string.lbl_driver_arrived));
            preferencesManager.getPassengerCurrentScreen().equals(
                    "ConfirmActivity");
        }
    }


    @Override
    protected void onDestroy() {
        // Unregister since the activity is about to be closed.
        LocalBroadcastManager.getInstance(this).unregisterReceiver(
                mMessageReceiver);
        if (gps != null) {
            gps.stopUsingGPS();
        }
        handler.removeCallbacks(updateMarker);
        super.onDestroy();
    }

    @Override
    public void onStop() {
        super.onStop();
        if (mTimer != null) {
            mTimer.cancel();
            mTimer = null;
        }
    }

    @Override
    public void onResume() {
        if (preferencesManager.getPassengerCurrentScreen().equals(
                "StartTripForPassengerActivity")) {
            Log.e("arrived", "onResume");
            gotoActivity(StartTripForPassengerActivity.class);
            finish();
        } else if (preferencesManager.getPassengerCurrentScreen().equals("")) {
            gotoActivity(MainActivity.class);
            finish();
        } else {
            Log.e("arrived", "onResume 1");
            preferencesManager.setPassengerWaitConfirm(false);
            preferencesManager.setPassengerCurrentScreen(ConfirmActivity.class
                    .getSimpleName());
            preferencesManager.setPassengerIsInTrip(true);
            initData();
        }
        super.onResume();
    }

    ;

    private void Maps() {
        //initData();
        setUpMap();
    }

    private void setLocationLatLong(LatLng location) {
        // set filter
        lat = location.latitude;
        lnt = location.longitude;
        LatLng latLng = new LatLng(location.latitude, location.longitude);
        if (mMarkerEndLocation != null) {
            mMarkerEndLocation.remove();
        }
        iconMarker = BitmapFactory.decodeResource(
                getResources(), R.drawable.ic_driver);
        iconMarker = Bitmap.createScaledBitmap(iconMarker,
                iconMarker.getWidth(), iconMarker.getHeight(),
                false);
        mMarkerEndLocation = mMap.addMarker(new MarkerOptions().position(
                latLng).icon(
                BitmapDescriptorFactory.fromBitmap(iconMarker)));
//        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 14.0f));
//        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 16));b
        // 2-21
    }

    private void setUpMap() {
        // TODO Auto-generated method stub

        if (mMap == null) {
            SupportMapFragment fm = (SupportMapFragment) getSupportFragmentManager()
                    .findFragmentById(R.id.fragMaps);
            fm.getMapAsync(new OnMapReadyCallback() {
                @RequiresApi(api = Build.VERSION_CODES.M)
                @Override
                public void onMapReady(GoogleMap googleMap) {
                    mMap = googleMap;
                    if (ActivityCompat.checkSelfPermission(ConfirmActivity.this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                        // TODO: Consider calling
                        //    ActivityCompat#requestPermissions
                        // here to request the missing permissions, and then overriding
                        //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                        //                                          int[] grantResults)
                        // to handle the case where the user grants the permission. See the documentation
                        // for ActivityCompat#requestPermissions for more details.
                        requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 100);
                    }
                    mMap.setMyLocationEnabled(true);
                    mMap.getUiSettings().setMyLocationButtonEnabled(true);
                }
            });
        }
//        if (gps.canGetLocation()) {
//            startLocation = new LatLng(gps.getLatitude(), gps.getLongitude());
//        } else {
//            gps.showSettingsAlert();
//        }

    }

    @Override
    public void onBackPressed() {
        cancelTrip();
    }

    /* FUNCTION */
    private void initView() {
        //setHeaderTitle(R.string.lbl_order_confirm);
        tvSeat = (TextViewRaleway) findViewById(R.id.tvSeat);
        lblName = (TextViewRaleway) findViewById(R.id.lblName);
        lblCarPlate = (TextViewRaleway) findViewById(R.id.lblCarPlate);
        lblPhone = (TextView) findViewById(R.id.lblPhone);
        ratingBar = (RatingBar) findViewById(R.id.ratingBar);
        imgPassenger = (ImageView) findViewById(R.id.imgPassenger);
        imgCar = (ImageView) findViewById(R.id.imgCar);
        btnCancel = (TextView) findViewById(R.id.btnCancel);
        lblDistance = (TextViewRaleway) findViewById(R.id.lblDistance);
        lblStartLocation = (TextViewRaleway) findViewById(R.id.lblStartLocation);
        lblEndlocation = (TextViewRaleway) findViewById(R.id.lblEndlocation);
        imgDriver = (ImageView) findViewById(R.id.imgDriver);
        lblTimes = (TextViewRaleway) findViewById(R.id.lblTimes);
        lblTitleDriver = (TextViewRaleway) findViewById(R.id.lblTitleDriver);
        txtStatus = (TextViewRaleway) findViewById(R.id.txtStatus);
        lblTitlePassenger = (TextViewRaleway) findViewById(R.id.lblTitlePassenger);
        txtStar = (TextView) findViewById(R.id.txtStar);
        imgBack = (CardView) findViewById(R.id.cv_back);
        lblDistanceTime = (TextViewRaleway) findViewById(R.id.lblDistanceTime);
        findViewById(R.id.btnBack).setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
        imgBack.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });
        imgCall = (ImageView) findViewById(R.id.imgCall);
        imgSms = (ImageView) findViewById(R.id.imgSms);

    }

    private void initData() {
        if (!getPreviousActivityName().equals(
                WaitDriverConfirmActivity.class.getName())) {
            ModelManager.showTripDetail(preferencesManager.getToken(),
                    preferencesManager.getCurrentOrderId(), context, true,
                    new ModelManagerListener() {

                        @Override
                        public void onSuccess(String json) {
                            if (ParseJsonUtil.isSuccess(json)) {
                                globalValue.setCurrentOrder(ParseJsonUtil
                                        .parseCurrentOrder(json));

                                if (globalValue.getCurrentOrder().getPickUpAtA() != null && globalValue.getCurrentOrder().getPickUpAtA().equals("0")) {
                                    endLocation = new LatLng(Double.parseDouble(ParseJsonUtil
                                            .parseCurrentOrder(json).getEndLat()), Double.parseDouble(ParseJsonUtil
                                            .parseCurrentOrder(json).getEndLong()));
                                } else {
                                    endLocation = new LatLng(Double.parseDouble(ParseJsonUtil
                                            .parseCurrentOrder(json).getStartLat()), Double.parseDouble(ParseJsonUtil
                                            .parseCurrentOrder(json).getStartLong()));
                                }

                                lblName.setText(globalValue.getCurrentOrder()
                                        .getDriverName());
                                lblCarPlate.setText(globalValue
                                        .getCurrentOrder().getCarPlate());
                                lblPhone.setText(globalValue.getCurrentOrder()
                                        .getDriver_phone(true));
                                lblStartLocation.setText(globalValue
                                        .getCurrentOrder().getStartLocation());
                                lblEndlocation.setText(globalValue
                                        .getCurrentOrder().getEndLocation());
                                lblTitlePassenger.setText(globalValue
                                        .getCurrentOrder().getDriverName());
                                lblTitleDriver.setText(globalValue
                                        .getCurrentOrder().getPassengerName());
                                if (globalValue.getCurrentOrder()
                                        .getDriverRate().isEmpty()) {
                                    txtStar.setText("0");
//                                    ratingBar.setRating(0);
                                } else {
                                    txtStar.setText("" + Float
                                            .parseFloat(globalValue
                                                    .getCurrentOrder()
                                                    .getDriverRate()) / 2);
//                                    ratingBar.setRating(Float
//                                            .parseFloat(globalValue
//                                                    .getCurrentOrder()
//                                                    .getPassenger_rate()) / 2);
                                }
                                tvSeat.setText(convertLinkToString(globalValue.convertToInt(globalValue.getCurrentOrder().getLink()) + ""));
                                aq.id(imgCar).image(
                                        globalValue.getCurrentOrder()
                                                .getCarImage());
                                Log.e("eeeeeeeeee", "image: " + globalValue.getCurrentOrder()
                                        .getActualFare());
                                aq.id(imgPassenger).image(
                                        globalValue.getCurrentOrder()
                                                .getImageDriver());
                                aq.id(imgDriver).image(
                                        globalValue.getCurrentOrder()
                                                .getCarImage());
                                if (globalValue.getCurrentOrder().getStatus().equals(Constant.STATUS_ARRIVED_A)) {
                                    txtStatus.setText(getString(R.string.lbl_driver_arrived));
                                }
                                getDistance();
                                updatePositionForPassenger(globalValue.getCurrentOrder().getDriverId());
                                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(endLocation, 14.0f));


                            } else {
                                showToastMessage(ParseJsonUtil.getMessage(json));
                            }
                        }

                        @Override
                        public void onError() {
                            showToastMessage(R.string.message_have_some_error);
                        }
                    });
        } else {

            tvSeat.setText(convertLinkToString(globalValue.convertToInt(globalValue.getCurrentOrder().getLink()) + ""));
            lblName.setText(globalValue.getCurrentOrder().getDriverName());
            lblCarPlate.setText(globalValue.getCurrentOrder().getCarPlate());
            lblPhone.setText(globalValue.getCurrentOrder().getDriver_phone(true));
            lblStartLocation.setText(globalValue
                    .getCurrentOrder().getStartLocation());
            lblEndlocation.setText(globalValue
                    .getCurrentOrder().getEndLocation());
            if (globalValue.getCurrentOrder()
                    .getDriverRate().isEmpty()) {
                txtStar.setText("0");
//                                    ratingBar.setRating(0);
            } else {
                txtStar.setText("" + Float
                        .parseFloat(globalValue
                                .getCurrentOrder()
                                .getDriver_rate()) / 2);
//                                    ratingBar.setRating(Float
//                                            .parseFloat(globalValue
//                                                    .getCurrentOrder()
//                                                    .getPassenger_rate()) / 2);
            }
            aq.id(imgCar).image(globalValue.getCurrentOrder().getCarImage());
            // TODO: 12/12/2015 need to update image for car. currently url image die
            Log.e("eeeeeeeeee", "image: " + globalValue.getCurrentOrder()
                    .getCarImage());
            aq.id(imgPassenger).image(
                    globalValue.getCurrentOrder().getImageDriver());
            if (globalValue.getCurrentOrder().getStatus().equals(Constant.STATUS_ARRIVED_A)) {
                txtStatus.setText(getString(R.string.lbl_driver_arrived));
            }
            getDistance();
            if (globalValue.getCurrentOrder().getPickUpAtA() != null && globalValue.getCurrentOrder().getPickUpAtA().equals("0")) {
                endLocation = new LatLng(Double.parseDouble(globalValue.getCurrentOrder().getEndLat()), Double.parseDouble(globalValue.getCurrentOrder().getEndLong()));
            } else {
                endLocation = new LatLng(Double.parseDouble(globalValue.getCurrentOrder().getStartLat()), Double.parseDouble(globalValue.getCurrentOrder().getStartLong()));
            }
            updatePositionForPassenger(globalValue.getCurrentOrder().getDriverId());
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(endLocation, 14.0f));
        }
    }

    public String convertLinkToString(String link) {
        switch (link) {
            case "I":
                return getString(R.string.sedan4);

            case "II":
                return getString(R.string.suv6);

            case "III":
                return getString(R.string.lux);
        }
        return link;
    }

    private void initControl() {
        btnCancel.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                cancelTrip();
            }
        });
        lblPhone.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (globalValue.getCurrentOrder().getDriver_phone(false).length() > 0) {
                    Intent callIntent = new Intent(Intent.ACTION_DIAL);
                    callIntent.setData(Uri.parse("tel:"
                            + globalValue.getCurrentOrder().getDriver_phone(false)));
                    startActivity(callIntent);
                } else {
                    showToastMessage(R.string.msg_call_phone);
                }
            }
        });
        imgCall.setOnClickListener(new OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.M)
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + globalValue.getCurrentOrder()
                        .getDriver_phone(false)));
                if (ActivityCompat.checkSelfPermission(ConfirmActivity.this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
                    // TODO: Consider calling
                    //    ActivityCompat#requestPermissions
                    // here to request the missing permissions, and then overriding
                    //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                    //                                          int[] grantResults)
                    // to handle the case where the user grants the permission. See the documentation
                    // for ActivityCompat#requestPermissions for more details.
                    requestPermissions(new String[]{Manifest.permission.CALL_PHONE}, 1001);
                }
                startActivity(intent);
            }
        });
        imgSms.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent smsIntent = new Intent(android.content.Intent.ACTION_SENDTO);
                smsIntent.setData(Uri.parse("smsto:" + Uri.encode(globalValue.getCurrentOrder()
                        .getDriver_phone(false))));
                smsIntent.putExtra("sms_body", "message");
                startActivity(smsIntent);
            }
        });
    }

    private void cancelTrip() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.app_name)
                .setMessage(R.string.msg_do_you_cancel)
                .setPositiveButton(getString(R.string.yes),
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface arg0, int arg1) {
                                cancelTripAPI();
                            }
                        }).setNegativeButton(getString(R.string.no), null)
                .create().show();
    }

    private void cancelTripAPI() {
        ModelManager.cancelTrip(preferencesManager.getToken(), globalValue.getCurrentOrder().getId(), context, true,
                new ModelManagerListener() {
                    @Override
                    public void onSuccess(String json) {
                        if (ParseJsonUtil.isSuccess(json)) {
                            preferencesManager
                                    .setPassengerCurrentScreen("MainActivity");
                            if (preferencesManager.IsStartWithOutMain()) {
                                finish();
                                gotoActivity(MainActivity.class);
                                overridePendingTransition(
                                        R.anim.slide_in_right,
                                        R.anim.slide_out_right);
                            } else {
                                gotoActivity(WaitDriverConfirmActivity.class);
                                finish();
                                overridePendingTransition(
                                        R.anim.slide_in_right,
                                        R.anim.slide_out_right);
                            }
                        } else {
                            showToastMessage(ParseJsonUtil.getMessage(json));
                        }
                    }

                    @Override
                    public void onError() {
                        showToastMessage(getResources().getString(
                                R.string.message_have_some_error));
                    }
                });
    }

    public void initLocalBroadcastManager(Context context) {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(Constant.ACTION_DRIVER_START_TRIP);
        intentFilter.addAction(Constant.ACTION_CANCEL_TRIP);
        intentFilter.addAction(Constant.ACTION_DRIVER_ARRIVED);
        LocalBroadcastManager.getInstance(context).registerReceiver(
                mMessageReceiver,
                intentFilter);
    }

    private BroadcastReceiver mMessageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getStringExtra(Constant.KEY_ACTION);
            if (action.equals(Constant.ACTION_CANCEL_TRIP)) {
                showToastMessage(R.string.message_you_trip_cancel_by_driver);
                preferencesManager.setPassengerCurrentScreen("");
                preferencesManager.setPassengerIsInTrip(false);
                preferencesManager.setPassengerHavePush(false);
                if (preferencesManager.IsStartWithOutMain()) {
                    gotoActivity(MainActivity.class);
                    finish();
                } else {
                    finish();
                }
            } else {
                if (action.equals(Constant.ACTION_DRIVER_START_TRIP)) {
                    gotoActivity(StartTripForPassengerActivity.class);
                    Log.e("arrived", "mMessageReceiver");
                    finish();
                } else if (action.equals(Constant.ACTION_DRIVER_ARRIVED)) {
                  //  open(context,getString(R.string.lbl_driver_arrived));
//                    checkFake = false;
//                    setLocationLatLong(endLocation);
                }
            }
        }
    };


    private int convertToInt(String s) {
        switch (s) {
            case "I":
                return 1;

            case "II":
                return 2;

            case "III":
                return 3;
            case "IV":
                return 4;
            case "V":
                return 5;


        }
        return 0;
    }


    public void updatePositionForPassenger(final String driverId) {
        updateMarker = new Runnable() {
            @Override
            public void run() {
                ref.child("user").child(driverId).addValueEventListener(new ValueEventListener() {

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {

                    }

                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        Log.e("chay vao day", "chay vao day");
                        try {
                            JSONObject object = new JSONObject(snapshot.getValue().toString());
                            String latitude = object.getString("lat");
                            String longitude = object.getString("lng");
                            startLocation = new LatLng(Double.parseDouble(latitude), Double.parseDouble(longitude));
                            setLocationLatLong(startLocation);
                            if (checkFirst) {
                                setStartMarker();
                                checkFirst = false;
                            } else {
                                if (!checkPath) {
                                    showDistanceAndTime();
                                }
                            }
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                        //Getting the data from snapshot
//                for (DataSnapshot child : snapshot.getChildren()) {
//                    UserUpdate person = (UserUpdate) child.getValue(UserUpdate.class);
//                    Log.e("data", "data lat:" + person.getLat());
//                }
                    }
//                String latitude = person.getLat();
//                String longitude = person.getLng();
//                extraLocation = new LatLng(Double.parseDouble(latitude), Double.parseDouble(longitude));
//                showDistanceAndTime();
//                setLocationLatLong(extraLocation);

//            }

                });
            }
        };
        handler.postDelayed(updateMarker, 2000);
//        ModelManager.getLocationDriver(this, driverId, false, new ModelManagerListener() {
//            @Override
//            public void onError() {
//
//            }
//
//            @Override
//            public void onSuccess(String json) {
//                try {
//                    JSONObject jsonObject = new JSONObject(json);
//                    JSONObject jsonObject1 = jsonObject.getJSONObject("data");
//                    String latitude = jsonObject1.getString("driverLat");
//                    String longitude = jsonObject1.getString("driverLon");
//                    Log.e("startLocation", "startLocation:" + Double.parseDouble(latitude));
//                    startLocation = new LatLng(Double.parseDouble(latitude), Double.parseDouble(longitude))
//                    ;
//                    setLocationLatLong(startLocation);
//                    setStartMarker();
//                } catch (JSONException e) {
//                    e.printStackTrace();
//                }
//
//            }
//        });
    }

    public void updatePositionForPassengeNoUpdate(String driverId) {
        ref.child("user").child(driverId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {

                //Getting the data from snapshot
                UserUpdate person = snapshot.getValue(UserUpdate.class);
                Log.e("data", "data lat:" + person.getLat() + "-" + person.getLng());
                String latitude = person.getLat();
                String longitude = person.getLng();
                startLocation = new LatLng(Double.parseDouble(latitude), Double.parseDouble(longitude));
                showDistanceAndTime();
                setLocationLatLong(startLocation);

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {

            }
        });
//        ModelManager.getLocationDriver(this, driverId, false, new ModelManagerListener() {
//            @Override
//            public void onError() {
//
//            }
//
//            @Override
//            public void onSuccess(String json) {
//                try {
//                    JSONObject jsonObject = new JSONObject(json);
//                    JSONObject jsonObject1 = jsonObject.getJSONObject("data");
//                    String latitude = jsonObject1.getString("driverLat");
//                    String longitude = jsonObject1.getString("driverLon");
//                    extraLocation = new LatLng(Double.parseDouble(latitude), Double.parseDouble(longitude))
//                    ;
//                    showDistanceAndTime();
////                    if (!checkFake) {
////                        setLocationLatLong(endLocation);
////                    } else {
//                    setLocationLatLong(extraLocation);
//
////                    }
//
//                } catch (JSONException e) {
//                    e.printStackTrace();
//                }
//
//            }
//        });
    }

    public void open(Context context, String string) {
        Intent intent = new Intent(context, ConfirmActivity.class);
        intent.putExtra("driver_arrived",string);
        context.startActivity(intent);
    }
}
