package com.hapihyper.delivery.activities;

import android.Manifest;
import android.annotation.TargetApi;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.androidquery.AQuery;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.LocationSource;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.hapihyper.delivery.BaseActivity;
import com.hapihyper.delivery.R;
import com.hapihyper.delivery.config.Constant;
import com.hapihyper.delivery.config.GlobalValue;
import com.hapihyper.delivery.googledirections.Route;
import com.hapihyper.delivery.googledirections.Routing;
import com.hapihyper.delivery.googledirections.RoutingListener;
import com.hapihyper.delivery.modelmanager.ModelManager;
import com.hapihyper.delivery.modelmanager.ModelManagerListener;
import com.hapihyper.delivery.modelmanager.ParseJsonUtil;
import com.hapihyper.delivery.service.GPSTracker;
import com.hapihyper.delivery.widget.TextViewFontAwesome;
import com.hapihyper.delivery.widget.TextViewRaleway;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/***
 * todo //
 */
public class ShowPassengerActivity extends BaseActivity implements
        OnClickListener, LocationListener, RoutingListener, LocationSource.OnLocationChangedListener {
    RelativeLayout btnLoginFacebook, btnLoginGoogle;
    private LocationManager locationManager;
    private String provider;
    private LinearLayout btnProfile;
    private TextViewFontAwesome icProfile;
    private TextViewRaleway tvSeat;
    private TextView lblName;
    private TextView lblPhone;
    private RatingBar ratingBar;
    private TextViewRaleway lblStart;
    private TextViewRaleway lblEnd;
    private TextViewRaleway lblDistance, lblTimes;
    TextView txtStar;
    private ImageView imgPassenger;
    private TextView btnArrived;
    private TextView btnCancelTrip;
    static AQuery aq;

    private GoogleMap mMap;
    private GPSTracker gps;
    private double lat;
    private double lnt;
    Handler handler;
    private ScrollView scrollView;
    LatLng startLocation, endLocation;
    Bitmap iconMarker;

    // For timer
    private int mInterval = 1; // 5 seconds by default, can be changed later
    private Timer mTimer;
    private Routing routing;
    private Marker mMarkerStartLocation, mMarkerDriverLocation;
    List<LatLng> polyz;
    Runnable runnable;
    private CardView imgBack;
    private ImageView imgCall, imgSms;
    private DatabaseReference ref = FirebaseDatabase.getInstance().getReference();

    public ShowPassengerActivity() {
    }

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

    @Override
    public void onStop() {
        super.onStop();
        if (mTimer != null) {
            mTimer.cancel();
            mTimer = null;
        }
    }

    @Override
    public void onRoutingFailure() {
        showDirection();
    }

    @Override
    public void onRoutingStart() {
    }

    @Override
    public void onRoutingSuccess(PolylineOptions mPolyOptions, Route route) {
        if (startLocation != null || endLocation != null) {
//            mMap.clear();
//            setLocationLatLong(startLocation);
//            setStartMarker();
            PolylineOptions polyOptions = new PolylineOptions();
            polyOptions.color(R.color.second_primary);
            polyOptions.width(10);
            polyOptions.addAll(mPolyOptions.getPoints());
            mMap.addPolyline(polyOptions);
            lblTimes.setText(route.getDurationText());
        }
    }


    protected void showDirection() {
        if (startLocation != null && endLocation != null) {
            routing = new Routing(Routing.TravelMode.DRIVING);
            routing.registerListener(this);
            routing.execute(startLocation, endLocation);
        }
    }

//    public void setDriverMarker() {
//        if (startLocation != null) {
//            if (mMarkerDriverLocation != null) {
//                mMarkerDriverLocation.remove();
//            }
//            iconMarker = BitmapFactory.decodeResource(
//                    getResources(), R.drawable.ic_driver);
//            iconMarker = Bitmap.createScaledBitmap(iconMarker,
//                    iconMarker.getWidth(), iconMarker.getHeight(),
//                    false);
//            mMarkerDriverLocation = mMap.addMarker(new MarkerOptions().position(
//                    startLocation).icon(
//                    BitmapDescriptorFactory.fromBitmap(iconMarker)));
//            showDirection();
//        }
//    }

//    public void setDriverMarkerNoUpdateDirection() {
//        if (startLocation != null) {
//            if (mMarkerDriverLocation != null) {
//                mMarkerDriverLocation.remove();
//            }
//            iconMarker = BitmapFactory.decodeResource(
//                    getResources(), R.drawable.ic_driver);
//            iconMarker = Bitmap.createScaledBitmap(iconMarker,
//                    iconMarker.getWidth(), iconMarker.getHeight(),
//                    false);
//            mMarkerDriverLocation = mMap.addMarker(new MarkerOptions().position(
//                    startLocation).icon(
//                    BitmapDescriptorFactory.fromBitmap(iconMarker)));
//        }
//    }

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

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_show_passenger);
        aq = new AQuery(this);
        gps = new GPSTracker(this);
//        ref = new Firebase(LinkApi.FIREBASE_URL);
        initUI();
        initView();
        Maps();

        initControl();
        initLocationService();
        initLocalBroadcastManager();
        autoRefreshEvents();
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        updateData();
    }

    private void Maps() {
        //initData();
        setUpMap();
    }

    private void setUpMap() {
        // TODO Auto-generated method stub

        if (mMap == null) {
            SupportMapFragment fm = (SupportMapFragment) getSupportFragmentManager()
                    .findFragmentById(R.id.fragMaps);
            fm.getMapAsync(new OnMapReadyCallback() {
                @Override
                public void onMapReady(GoogleMap googleMap) {
                    mMap = googleMap;
                    if (ActivityCompat.checkSelfPermission(ShowPassengerActivity.this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                        // TODO: Consider calling
                        //    ActivityCompat#requestPermissions
                        // here to request the missing permissions, and then overriding
                        //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                        //                                          int[] grantResults)
                        // to handle the case where the user grants the permission. See the documentation
                        // for ActivityCompat#requestPermissions for more details.
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            requestPermissions(new String[]{Manifest.permission.CALL_PHONE}, 100);
                        }
                    }
                    mMap.setMyLocationEnabled(true);
                    mMap.getUiSettings().setMyLocationButtonEnabled(true);
                    initData();

                }
            });

        }
        if (gps.canGetLocation()) {
            startLocation = new LatLng(gps.getLatitude(), gps.getLongitude());
        } else {
            gps.showSettingsAlert();
        }

    }

    @Override
    public void onBackPressed() {
        showCancelTripDialog();
    }

    ;

    private void initData() {
        if (getPreviousActivityName().equals(
                SplashActivity.class.getSimpleName())) {

            ModelManager.showTripDetail(preferencesManager.getToken(),
                    preferencesManager.getCurrentOrderId(), context, true,
                    new ModelManagerListener() {
                        @Override
                        public void onSuccess(String json) {
                            Log.e("tripId", "tripId:" + json);
                            if (ParseJsonUtil.isSuccess(json)) {
                                globalValue.setCurrentOrder(ParseJsonUtil
                                        .parseCurrentOrder(json));
                                Log.e("phone", "phone:" + globalValue.getCurrentOrder()
                                        .getPassenger_phone(true));
                                endLocation = new LatLng(Double.parseDouble(ParseJsonUtil
                                        .parseCurrentOrder(json).getStartLat()), Double.parseDouble(ParseJsonUtil
                                        .parseCurrentOrder(json).getStartLong()));
                                lblName.setText(globalValue.getCurrentOrder()
                                        .getPassengerName());
                                tvSeat.setText(GlobalValue.convertLinkToString(ShowPassengerActivity.this, globalValue.getCurrentOrder().getLink() + ""));
                                lblPhone.setText(globalValue.getCurrentOrder()
                                        .getPassenger_phone(true));
                                lblStart.setText(globalValue.getCurrentOrder()
                                        .getStartLocation());
                                lblEnd.setText(globalValue.getCurrentOrder()
                                        .getEndLocation());
                                if (globalValue.getCurrentOrder()
                                        .getPassenger_rate() == null || globalValue.getCurrentOrder()
                                        .getPassenger_rate().isEmpty()) {
                                    txtStar.setText("0");
//                                    ratingBar.setRating(0);
                                } else {
                                    txtStar.setText("" + Float
                                            .parseFloat(globalValue
                                                    .getCurrentOrder()
                                                    .getPassenger_rate()) / 2);
//                                    ratingBar.setRating(Float
//                                            .parseFloat(globalValue
//                                                    .getCurrentOrder()
//                                                    .getPassenger_rate()) / 2);
                                }
                                Log.e("image", "image:" + globalValue.getCurrentOrder()
                                        .getImagePassenger());
                                aq.id(R.id.imgPassenger).image(
                                        globalValue.getCurrentOrder()
                                                .getImagePassenger());
                                getDistance();
                                setLocationLatLong(startLocation);
                                setStartMarker();
//                                setDriverMarker();
                                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(startLocation, 14.0f));
//                                mMap.moveCamera(CameraUpdateFactory.newLatLng(startLocation));
//                                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(start;Location, 16));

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
            lblName.setText(globalValue.getCurrentOrder().getPassengerName());
            tvSeat.setText(GlobalValue.convertLinkToString(ShowPassengerActivity.this, globalValue.convertToInt(globalValue.getCurrentOrder().getLink()) + ""));
            lblPhone.setText(globalValue.getCurrentOrder().getPassenger_phone(true));
            lblStart.setText(globalValue.getCurrentOrder().getStartLocation());
            lblEnd.setText(globalValue.getCurrentOrder().getEndLocation());
            if (globalValue.getCurrentOrder()
                    .getPassenger_rate() == null || globalValue.getCurrentOrder()
                    .getPassenger_rate().isEmpty()) {
                txtStar.setText("0");
//                                    ratingBar.setRating(0);
            } else {
                txtStar.setText("" + Float
                        .parseFloat(globalValue
                                .getCurrentOrder()
                                .getPassenger_rate()) / 2);
//                                    ratingBar.setRating(Float
//                                            .parseFloat(globalValue
//                                                    .getCurrentOrder()
//                                                    .getPassenger_rate()) / 2);
            }
            Log.e("image", "image:" + globalValue.getCurrentOrder()
                    .getImagePassenger());
            aq.id(R.id.imgPassenger).image(
                    globalValue.getCurrentOrder().getImagePassenger());
            getDistance();
            endLocation = new LatLng(Double.parseDouble(globalValue.getCurrentOrder().getStartLat()), Double.parseDouble(globalValue.getCurrentOrder().getStartLong()));
            setLocationLatLong(startLocation);
            setStartMarker();
//            setDriverMarker();
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(startLocation, 14.0f));
//            mMap.animateCamera(CameraUpdateFactory.newCameraPosition(cameraPosition));
        }

    }

    private void showCancelTripDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.app_name)
                .setMessage(R.string.msg_do_you_cancel)
                .setPositiveButton(getString(R.string.yes),
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface arg0, int arg1) {
                                cancelTrip();
                            }
                        }).setNegativeButton(getString(R.string.no), null)
                .create().show();
    }

    private void initView() {
//		setHeaderTitle(R.string.lbl_order_confirm);
        btnProfile = (LinearLayout) findViewById(R.id.btn_profile);
        icProfile = (TextViewFontAwesome) findViewById(R.id.ic_profile);
        lblName = (TextView) findViewById(R.id.lblName);
        tvSeat = (TextViewRaleway) findViewById(R.id.tvSeat);
        lblPhone = (TextView) findViewById(R.id.lblPhone);
        ratingBar = (RatingBar) findViewById(R.id.ratingBar);

        lblStart = (TextViewRaleway) findViewById(R.id.lblStart);
        lblStart.setSelected(true);
        lblEnd = (TextViewRaleway) findViewById(R.id.lblEnd);
        lblDistance = (TextViewRaleway) findViewById(R.id.lblDistance);
        lblTimes = (TextViewRaleway) findViewById(R.id.lblTimes);
        imgPassenger = (ImageView) findViewById(R.id.imgPassenger);
        btnArrived = (TextView) findViewById(R.id.btnArrived);
        btnCancelTrip = (TextView) findViewById(R.id.btnCancelTrip);
        txtStar = (TextView) findViewById(R.id.txtStar);
        imgBack = (CardView) findViewById(R.id.cv_back);
        imgCall = (ImageView) findViewById(R.id.imgCall);
        imgSms = (ImageView) findViewById(R.id.imgSms);
        imgBack.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });
    }

    private void initControl() {
        btnArrived.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.e("param", "param:" + preferencesManager.getToken() + "-" + globalValue
                        .getCurrentOrder().getId());
                ModelManager.changeStatus(preferencesManager.getToken(), globalValue
                        .getCurrentOrder().getId(), Constant.STATUS_ARRIVED_A, context, true, new ModelManagerListener() {
                    @Override
                    public void onError() {

                    }

                    @Override
                    public void onSuccess(String json) {
                        gotoActivity(StartTripForDriverActivity.class);
                        preferencesManager
                                .setDriverCurrentScreen(StartTripForDriverActivity.class
                                        .getSimpleName());
                        finish();
                    }
                });

            }
        });

        btnCancelTrip.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                showCancelTripDialog();
            }
        });

        lblPhone.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (globalValue.getCurrentOrder().getPassenger_phone(false).length() > 0) {
                    Intent callIntent = new Intent(Intent.ACTION_DIAL);
                    callIntent.setData(Uri.parse("tel:"
                            + globalValue.getCurrentOrder()
                            .getPassenger_phone(false)));
                    startActivity(callIntent);
                } else {
                    showToastMessage(R.string.msg_call_phone);
                }
            }
        });
        imgCall.setOnClickListener(new OnClickListener() {
            @TargetApi(Build.VERSION_CODES.M)
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + globalValue.getCurrentOrder()
                        .getPassenger_phone(false)));
                if (ActivityCompat.checkSelfPermission(ShowPassengerActivity.this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
                    // TODO: Consider calling
                    //    ActivityCompat#requestPermissions
                    // here to request the missing permissions, and then overriding
                    //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                    //                                          int[] grantResults)
                    // to handle the case where the user grants the permission. See the documentation
                    // for ActivityCompat#requestPermissions for more details.
                    requestPermissions(new String[]{Manifest.permission.CALL_PHONE}, 1001);
                    return;
                }
                startActivity(intent);
            }
        });
        imgSms.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent smsIntent = new Intent(android.content.Intent.ACTION_SENDTO);
                smsIntent.setData(Uri.parse("smsto:" + Uri.encode(globalValue.getCurrentOrder()
                        .getPassenger_phone(false))));
                smsIntent.putExtra("sms_body", "message");
                startActivity(smsIntent);
            }
        });
    }

    private void initLocationService() {
        // Get the location manager
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        // Define the criteria how to select the location provider -> use
        // default
        Criteria criteria = new Criteria();
        provider = locationManager.getBestProvider(criteria, false);
    }

    private void setLocationLatLong(LatLng location) {
        // set filter
        lat = location.latitude;
        lnt = location.longitude;
        LatLng latLng = new LatLng(location.latitude, location.longitude);
//        mMap.moveCamera(CameraUpdateFactory.newLatLng(latLng));
//        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 12));
        // 2-21
    }

    private void cancelTrip() {
        ModelManager.cancelTrip(preferencesManager.getToken(), globalValue
                        .getCurrentOrder().getId(), context, true,
                new ModelManagerListener() {

                    @Override
                    public void onSuccess(String json) {
                        if (ParseJsonUtil.isSuccess(json)) {
//                            gotoActivity(OnlineActivity.class);
                            preferencesManager.setDriverStatus("1");
                            ref.child("user").child(preferencesManager.getUserID()).child("status").setValue("1");
                            finish();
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

    private void getDistance() {
        if (globalValue
                .getCurrentOrder() != null && globalValue
                .getCurrentOrder().getId() != null) {
            ModelManager.showDistance(preferencesManager.getToken(), globalValue
                            .getCurrentOrder().getId(), context, false,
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

    private void initLocalBroadcastManager() {
        LocalBroadcastManager.getInstance(this)
                .registerReceiver(mMessageReceiver,
                        new IntentFilter(Constant.ACTION_CANCEL_TRIP));
    }

    private BroadcastReceiver mMessageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getStringExtra(Constant.KEY_ACTION);
            if (action.equals(Constant.ACTION_CANCEL_TRIP)) {
                showToastMessage(R.string.message_you_trip_cancel_by_passenger);
                preferencesManager.setDriverStatus("1");
                ref.child("user").child(preferencesManager.getUserID()).child("status").setValue("1");
//                gotoActivity(OnlineActivity.class);
                finish();
            }
        }
    };

    /* Request updates at startup */
    @TargetApi(Build.VERSION_CODES.M)
    @Override
    public void onResume() {
        super.onResume();
        if (preferencesManager.getDriverCurrentScreen().equals("")) {
            showToastMessage(R.string.message_you_trip_cancel_by_passenger);
            gotoActivity(OnlineActivity.class);
            finish();
        }
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 100);
            return;
        }
        locationManager.requestLocationUpdates(provider, 400, 1, this);
    }

    @Override
    public void onClick(View v) {

    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(runnable);
        if (gps != null) {
            gps.stopUsingGPS();
        }
        super.onDestroy();
    }

    @Override
    public void onLocationChanged(Location location) {
        updateCoordinate(location.getLatitude() + "", location.getLongitude()
                + "");
        getDistance();
        startLocation = new LatLng(location.getLatitude(), location.getLongitude());
//        setStartMarker();
//        setDriverMarker();
    }

    public void updateData() {
        handler = new Handler();

        runnable = new Runnable() {

            @Override
            public void run() {
                Log.e("update location", "update location:");
                if (globalValue.getCurrentOrder() != null) {
                    updatePositionForPassenger(globalValue.getCurrentUser().getId());
                }
                handler.postDelayed(runnable, 5000);
            }
        };
        handler.postDelayed(runnable, 5000);
    }

    public void updatePositionForPassenger(String driverId) {
        ModelManager.getLocationDriver(this, driverId, false, new ModelManagerListener() {
            @Override
            public void onError() {

            }

            @Override
            public void onSuccess(String json) {
                try {
                    JSONObject jsonObject = new JSONObject(json);
                    JSONObject jsonObject1 = jsonObject.getJSONObject("data");
                    String latitude = jsonObject1.getString("driverLat");
                    String longitude = jsonObject1.getString("driverLon");
                    startLocation = new LatLng(Double.parseDouble(latitude), Double.parseDouble(longitude))
                    ;
//                    setDriverMarkerNoUpdateDirection();
                } catch (JSONException e) {
                    e.printStackTrace();
                }

            }
        });
    }

    public void updatePositionForPassengerNoUpdate(String driverId) {
        ModelManager.getLocationDriver(this, driverId, false, new ModelManagerListener() {
            @Override
            public void onError() {

            }

            @Override
            public void onSuccess(String json) {
                try {
                    JSONObject jsonObject = new JSONObject(json);
                    JSONObject jsonObject1 = jsonObject.getJSONObject("data");
                    String latitude = jsonObject1.getString("driverLat");
                    String longitude = jsonObject1.getString("driverLon");
                    startLocation = new LatLng(Double.parseDouble(latitude), Double.parseDouble(longitude))
                    ;
//                    setDriverMarkerNoUpdateDirection();
                } catch (JSONException e) {
                    e.printStackTrace();
                }

            }
        });
    }

    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) {

    }

    @Override
    public void onProviderEnabled(String provider) {

    }

    @Override
    public void onProviderDisabled(String provider) {

    }
}
