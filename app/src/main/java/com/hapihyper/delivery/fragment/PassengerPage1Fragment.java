package com.hapihyper.delivery.fragment;

import android.Manifest;
import android.animation.ValueAnimator;
import android.app.Dialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.View.OnFocusChangeListener;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.LinearInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.app.ActivityCompat.OnRequestPermissionsResultCallback;
import androidx.drawerlayout.widget.DrawerLayout.LayoutParams;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.GoogleMap.OnMapClickListener;
import com.google.android.gms.maps.GoogleMap.OnMyLocationChangeListener;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.Circle;
import com.google.android.gms.maps.model.CircleOptions;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.gms.maps.model.VisibleRegion;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.hapihyper.delivery.BaseFragment;
import com.hapihyper.delivery.R;
import com.hapihyper.delivery.RequestService;
import com.hapihyper.delivery.activities.PaymentPointActivity;
import com.hapihyper.delivery.activities.WaitDriverConfirmActivity;
import com.hapihyper.delivery.adapters.CarTypeAdapter;
import com.hapihyper.delivery.adapters.ItemAdapter;
import com.hapihyper.delivery.autocompleteaddress.PlacesAutoCompleteAdapter;
import com.hapihyper.delivery.config.Constant;
import com.hapihyper.delivery.config.GlobalValue;
import com.hapihyper.delivery.config.PreferencesManager;
import com.hapihyper.delivery.googledirections.Route;
import com.hapihyper.delivery.googledirections.Routing;
import com.hapihyper.delivery.googledirections.RoutingListener;
import com.hapihyper.delivery.modelmanager.ModelManager;
import com.hapihyper.delivery.modelmanager.ModelManagerListener;
import com.hapihyper.delivery.modelmanager.ParseJsonUtil;
import com.hapihyper.delivery.object.CarType;
import com.hapihyper.delivery.object.DriverOnlineObj;
import com.hapihyper.delivery.object.DriverUpdate;
import com.hapihyper.delivery.object.ItemObj;
import com.hapihyper.delivery.object.SettingObj;
import com.hapihyper.delivery.object.UserOnlineObj;
import com.hapihyper.delivery.service.GPSTracker;
import com.hapihyper.delivery.util.ImageUtil;
import com.hapihyper.delivery.utility.MapsUtil;
import com.hapihyper.delivery.utility.PermissionUtil;
import com.hapihyper.delivery.widget.LinearLayoutPagerManager;
import com.hapihyper.delivery.widget.PicassoMarker;
import com.hapihyper.delivery.widget.TextViewPixeden;
import com.hapihyper.delivery.widget.TextViewRaleway;
import com.hapihyper.delivery.widget.animateMarker.LatLngInterpolator;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.MultiplePermissionsReport;
import com.karumi.dexter.PermissionToken;
import com.karumi.dexter.listener.DexterError;
import com.karumi.dexter.listener.PermissionRequest;
import com.karumi.dexter.listener.PermissionRequestErrorListener;
import com.karumi.dexter.listener.multi.MultiplePermissionsListener;
import com.squareup.picasso.Picasso;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import me.drakeet.materialdialog.MaterialDialog;


public class PassengerPage1Fragment extends BaseFragment implements
        OnMyLocationChangeListener, RoutingListener, OnRequestPermissionsResultCallback/*, MainActivity.OnRequestPermissionListener*/ {

    Handler handler;
    protected Double lat_start, lat_end, lng_start, lng_end;
    boolean processClick = true;

    // ===================== VARIABLE FOR LOG =====================
    private final String TAG = BaseFragment.class.getSimpleName();

    // ===================== VARIABLE FOR UI =====================
    private TextViewPixeden btnIcGPS, btnRefresh;
    private GoogleMap mMap;
    private TextViewRaleway lblAvailableVehicle, lbl_From, lbl_To, tvItem;
    private ImageView btnBook;
    private Button btnBack;
    private AutoCompleteTextView txtFrom;
    private ImageView btnStart;
    private AutoCompleteTextView txtTo;
    private ImageView btnEnd;
    private TextViewRaleway btnLink1;
    private TextViewRaleway btnLink2;
    private TextViewRaleway btnLink3;


    // ======== VARIABLE FOR LOGIC START LOCATION AND END LOCATION ========
    private HandlerThread mHandlerThread;
    private Handler mThreadHandler;
    private PlacesAutoCompleteAdapter mAdapter;
    private boolean selectFromMap = false;
    LatLng startLocation, endLocation;
    Bitmap iconMarker;
    private boolean txtFromIsSelected = false, txtToIsSelected = false;
    private Marker mMarkerStartLocation, mMarkerEndLocation;

    // ======== VARIABLE FOR DRAW DIRECTION ========
    private Routing routing;
    public PreferencesManager preferencesManager;
    protected GlobalValue globalValue;
    private IntentFilter mIntentFilter;
    Marker markerName;
    LatLngBounds.Builder builder;
    Circle circle;
    private HashMap<Integer, Marker> visibleMarkers = new HashMap<Integer, Marker>();
    ArrayList<DriverUpdate> listMarkers = new ArrayList<>();
    private boolean checkData = true;
    String estimateDistance = "";
    double price = 0, itemPrice = 0;
    private View viewLink1, viewLink2, viewLink3;
    MaterialDialog dialog, dialogPayment;
    private DatabaseReference ref;
    private ArrayList<DriverOnlineObj> listDrivers;
    private ArrayList<CarType> labelerDates = new ArrayList<>();
    String carType = "";
    private RecyclerView rcvTypeCars;
    private CarTypeAdapter adapter;
    private PicassoMarker marker;
    private ArrayList<CarType> listCarTypes = new ArrayList<>();
    String link = "";
    BitmapDescriptor bitmapDescriptor = null;
    private BitmapDescriptor OldBitmapDescriptor = null;
    private String idMap = "";
    private View view;
    private boolean isAddMoney = false;
    private String itemJsonData = "";

    // ===================== @OVERRIDE =====================

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_passenger_page1,
                container, false);
        preferencesManager = PreferencesManager.getInstance(getActivity());
//        ((MainActivity)self).setOnRequestPermissionListener(this);
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        ref = database.getReference();
        if (GlobalValue.getInstance().getListCarTypes() != null) {
            Log.e("aaaaaa", "aaaaaa");
            listCarTypes.addAll(GlobalValue.getInstance().getListCarTypes());
            intiDataContent(view);
        } else {
            ModelManager.getGeneralSettings(preferencesManager.getToken(),
                    self, true, new ModelManagerListener() {
                        @Override
                        public void onSuccess(String json) {
                            Log.e("aaaaaa", "bbbbbbbbb");
                            if (ParseJsonUtil.isSuccess(json)) {
                                SettingObj settingObj = ParseJsonUtil.getGeneralSettings(json);
                                listCarTypes.addAll(ParseJsonUtil.parseListCarTypes(json));
                                GlobalValue.getInstance().setListCarTypes(listCarTypes);
                                preferencesManager.setDataSetting(settingObj);
                                intiDataContent(view);
                            }

                        }

                        @Override
                        public void onError() {

                        }
                    });
        }

//        mIntentFilter = new IntentFilter();
//        mIntentFilter.addAction(ServiceUpdateLocation.ACTION);
//        getActivity().registerReceiver(mReceiver, mIntentFilter);

        checkNotificationChannel();
        return view;
    }


    private void checkNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager notificationManager = (NotificationManager) requireActivity().getSystemService(Context.NOTIFICATION_SERVICE);
            NotificationChannel channel = notificationManager.getNotificationChannel("YOUR_CHANNEL_ID");
            if (channel != null && channel.getImportance() < NotificationManager.IMPORTANCE_HIGH) {
                // Notify the user that they need to change the notification settings
                showNotificationSettingsDialog();
            }
        }
    }

    private void openNotificationSettings() {
        Intent intent = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, requireActivity().getPackageName());
        startActivity(intent);
    }

    // Example of a dialog prompt
    private void showNotificationSettingsDialog() {
        new android.app.AlertDialog.Builder(requireActivity())
                .setTitle("Enable Notifications")
                .setMessage("Please enable notifications for this app to receive floating notifications.")
                .setPositiveButton("Go to Settings", (dialog, which) -> openNotificationSettings())
                .setNegativeButton("Cancel", null)
                .show();
    }

    public void intiDataContent(View view) {
        handler = new Handler();
        initUI(view);
        initView(view);
        initControl(view);
        initMenuButton(view);
        initCarTypes();
        setUpMap();
        globalValue = GlobalValue.getInstance();
    }
//    private Bitmap getMarkerBitmapFromView(Bitmap bitmap) {
//
//        View customMarkerView = ((LayoutInflater) getActivity().getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.view_custom_marker, null);
//        ImageView markerImageView = (ImageView) customMarkerView.findViewById(R.id.profile_image);
//        markerImageView.setImageBitmap(bitmap);
//        customMarkerView.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
//        customMarkerView.layout(0, 0, customMarkerView.getMeasuredWidth(), customMarkerView.getMeasuredHeight());
//        customMarkerView.buildDrawingCache();
//        Bitmap returnedBitmap = Bitmap.createBitmap(customMarkerView.getMeasuredWidth(), customMarkerView.getMeasuredHeight(),
//                Bitmap.Config.ARGB_8888);
//        Canvas canvas = new Canvas(returnedBitmap);
//        canvas.drawColor(Color.WHITE, PorterDuff.Mode.SRC_IN);
//        Drawable drawable = customMarkerView.getBackground();
//        if (drawable != null)
//            drawable.draw(canvas);
//        customMarkerView.draw(canvas);
//        return returnedBitmap;
//    }

    public GoogleMap.OnCameraChangeListener getCameraChangeListener() {
        return new GoogleMap.OnCameraChangeListener() {
            @Override
            public void onCameraChange(CameraPosition position) {
                link = listCarTypes.get(adapter.getPositionCheck()).getId();
                initDataMap(link);
            }
        };
    }

    public void initDataMap(final String carType) {
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                VisibleRegion vr = mMap.getProjection().getVisibleRegion();
                final Location center = new Location("center");
                center.setLatitude(vr.latLngBounds.getCenter().latitude);
                center.setLongitude(vr.latLngBounds.getCenter().longitude);
                Location MiddleLeftCornerLocation = new Location("midleft");
                MiddleLeftCornerLocation.setLatitude(center.getLatitude());
                MiddleLeftCornerLocation.setLongitude(vr.latLngBounds.southwest.longitude);
                float dis = center.distanceTo(MiddleLeftCornerLocation);
                ModelManager.getTotalDriversAroundLocation(self, center.getLatitude(), center.getLongitude(), dis / 1000, carType, false, new ModelManagerListener() {
                            @Override
                            public void onError() {
                                lblAvailableVehicle.setText(0 + "");
                            }

                            @Override
                            public void onSuccess(String json) {
                                listDrivers = new ArrayList<>();
                                UserOnlineObj userOnlineObj = ParseJsonUtil.parseDriver(json);
                                listDrivers.addAll(userOnlineObj.getDriverOnlineObj());

                                ValueEventListener valueEventListener = new ValueEventListener() {
                                    @Override
                                    public void onDataChange(DataSnapshot dataSnapshot) {
                                        for (int i = 0; i < listMarkers.size(); i++) {
                                            listMarkers.get(i).getMarker().remove();
                                            listMarkers.remove(i);
                                        }
                                        for (DataSnapshot dsp : dataSnapshot.getChildren()) {
                                            if (listDrivers.size() > 0) {
                                                for (int i = 0; i < listDrivers.size(); i++) {
                                                    boolean checkMarker = true;
                                                    if (dsp.getKey().equals(listDrivers.get(i).getDriverId())) {
                                                        JSONObject object = null;
                                                        try {
                                                            object = new JSONObject(dsp.getValue().toString());
                                                            String latitude = object.getString("lat");
                                                            String longitude = object.getString("lng");
                                                            String status = null;
                                                            if (!object.isNull("status")) {
                                                                status = object.getString("status");
                                                            }
                                                            if (status != null && status.equals("1")) {
//                                                                if (listMarkers.size() > 0) {
//                                                                    for (int j = 0; j < listMarkers.size(); j++) {
//                                                                        if (listMarkers.get(j).getId().equals(dsp.getKey())) {
//                                                                            if (link.equals(preferencesManager.getDataCarType().getId())) {
//                                                                                checkMarker = false;
//                                                                                Location targetLocation = new Location("");
//                                                                                targetLocation.setLatitude(Double.parseDouble(latitude));
//                                                                                targetLocation.setLongitude(Double.parseDouble(longitude));
//                                                                                animateMarker(targetLocation, listMarkers.get(j).getMarker());
//                                                                            } else {
//                                                                                listMarkers.get(j).getMarker().remove();
//                                                                            }
//                                                                        }
//                                                                    }
//                                                                }
//                                                                if (checkMarker) {
                                                                Marker marker = mMap.addMarker(new MarkerOptions().icon(bitmapDescriptor)
                                                                        .position(new LatLng(Double.parseDouble(latitude), Double.parseDouble(longitude))));
                                                                DriverUpdate driverUpdate = new DriverUpdate();
                                                                driverUpdate.setId(dsp.getKey());
                                                                driverUpdate.setMarker(marker);
                                                                listMarkers.add(driverUpdate);
//                                                                }
                                                            } else {
//                                                                for (int j = 0; j < listMarkers.size(); j++) {
//                                                                    if (listMarkers.get(j).getId().equals(listDrivers.get(i).getDriverId())) {
//                                                                        listMarkers.get(j).getMarker().remove();
////                                                                        listMarkers.get(j).getMarker().setVisible(false);
//                                                                    }
//                                                                }
//                                                                listDrivers.remove(listDrivers.get(i));
                                                            }

                                                        } catch (JSONException e) {
                                                            e.printStackTrace();
                                                        }
                                                    }
                                                }
                                            } else {
                                                //sile list diriver = 0
//                                                for (int i = 0; i < listMarkers.size(); i++) {
////                                                    listMarkers.get(i).getMarker().setVisible(false);
//                                                    listMarkers.get(i).getMarker().remove();
//                                                    listMarkers.remove(i);
//                                                }
                                            }

                                        }

                                    }

                                    @Override
                                    public void onCancelled(@NonNull DatabaseError databaseError) {

                                    }

                                };
                                if (valueEventListener != null) {
                                    ref.removeEventListener(valueEventListener);
                                }

                                ref.child("user").

                                        addValueEventListener(valueEventListener);
                            }
                        }

                );
            }
        };

        handler.post(runnable);

    }

    public void animateMarker(final Location destination, final Marker marker) {
        if (marker != null) {
            final LatLng startPosition = marker.getPosition();
            final LatLng endPosition = new LatLng(destination.getLatitude(), destination.getLongitude());

            final float startRotation = marker.getRotation();

            final LatLngInterpolator latLngInterpolator = new LatLngInterpolator.LinearFixed();
            ValueAnimator valueAnimator = ValueAnimator.ofFloat(0, 1);
            valueAnimator.setDuration(1000); // duration 1 second
            valueAnimator.setInterpolator(new LinearInterpolator());
            valueAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    try {
                        float v = animation.getAnimatedFraction();
                        LatLng newPosition = latLngInterpolator.interpolate(v, startPosition, endPosition);
                        marker.setPosition(newPosition);
                        marker.setRotation(computeRotation(v, startRotation, destination.getBearing()));
                    } catch (Exception ex) {
                        // I don't care atm..
                    }
                }
            });

            valueAnimator.start();
        }
    }

    private static float computeRotation(float fraction, float start, float end) {
        float normalizeEnd = end - start; // rotate start to 0
        float normalizedEndAbs = (normalizeEnd + 360) % 360;

        float direction = (normalizedEndAbs > 180) ? -1 : 1; // -1 = anticlockwise, 1 = clockwise
        float rotation;
        if (direction > 0) {
            rotation = normalizedEndAbs;
        } else {
            rotation = normalizedEndAbs - 360;
        }

        float result = fraction * rotation + start;
        return (result + 360) % 360;
    }

//    public void animateMarker(final Marker m, final LatLng toPosition, final boolean hideMarke) {
//        final Handler handler = new Handler();
//        final long start = SystemClock.uptimeMillis();
//        Projection proj = mMap.getProjection();
//        Point startPoint = proj.toScreenLocation(m.getPosition());
//        final LatLng startLatLng = proj.fromScreenLocation(startPoint);
//        final long duration = 2000;
//
//        final Interpolator interpolator = new LinearInterpolator();
//
//        handler.post(new Runnable() {
//            @Override
//            public void run() {
//                long elapsed = SystemClock.uptimeMillis() - start;
//                float t = interpolator.getInterpolation((float) elapsed
//                        / duration);
//                double lng = t * toPosition.longitude + (1 - t)
//                        * startLatLng.longitude;
//                double lat = t * toPosition.latitude + (1 - t)
//                        * startLatLng.latitude;
////                if (OldBitmapDescriptor == null || bitmapDescriptor != OldBitmapDescriptor) {
////                    if (bitmapDescriptor != null) {
////                        try {
////                            m.setIcon(bitmapDescriptor);
////                        } catch (Exception e) {
////                            Log.e("TAG", e.getMessage());
////                        }
////                        OldBitmapDescriptor = bitmapDescriptor;
////                    }
////                }
//                m.setPosition(new LatLng(lat, lng));
//
//                if (t < 1.0) {
//                    // Post again 16ms later.
//                    handler.postDelayed(this, 16);
//                } else {
//                    if (hideMarke) {
//                        m.setVisible(false);
//                    } else {
//                        m.setVisible(true);
//                    }
//                }
//            }
//        });
//    }

    public void refreshDataResume(String carType) {
        VisibleRegion vr = mMap.getProjection().getVisibleRegion();
        final Location center = new Location("center");
        center.setLatitude(vr.latLngBounds.getCenter().latitude);
        center.setLongitude(vr.latLngBounds.getCenter().longitude);
        Location MiddleLeftCornerLocation = new Location("midleft");
        MiddleLeftCornerLocation.setLatitude(center.getLatitude());
        MiddleLeftCornerLocation.setLongitude(vr.latLngBounds.southwest.longitude);
        float dis = center.distanceTo(MiddleLeftCornerLocation);
        ModelManager.getTotalDriversAroundLocation(self, center.getLatitude(), center.getLongitude(), dis / 1000, carType, false, new ModelManagerListener() {
                    @Override
                    public void onError() {
                        lblAvailableVehicle.setText(0 + "");
                    }

                    @Override
                    public void onSuccess(String json) {
                        for (int i = 0; i < listMarkers.size(); i++) {
                            listMarkers.get(i).getMarker().remove();
                            listMarkers.remove(i);
                        }
                        listDrivers = new ArrayList<>();
                        UserOnlineObj userOnlineObj = ParseJsonUtil.parseDriver(json);
                        listDrivers.addAll(userOnlineObj.getDriverOnlineObj());
                        ValueEventListener valueEventListener = new ValueEventListener() {
                            @Override
                            public void onDataChange(DataSnapshot dataSnapshot) {

                                for (DataSnapshot dsp : dataSnapshot.getChildren()) {
                                    if (listDrivers.size() > 0) {
                                        for (int i = 0; i < listDrivers.size(); i++) {
                                            if (dsp.getKey().equals(listDrivers.get(i).getDriverId())) {
                                                JSONObject object = null;
                                                try {
                                                    object = new JSONObject(dsp.getValue().toString());
                                                    String latitude = object.getString("lat");
                                                    String longitude = object.getString("lng");
                                                    String status = null;
                                                    if (!object.isNull("status")) {
                                                        status = object.getString("status");
                                                    }
                                                    if (status != null && status.equals("1")) {
                                                        Marker marker = mMap.addMarker(new MarkerOptions().icon(bitmapDescriptor)
                                                                .position(new LatLng(Double.parseDouble(latitude), Double.parseDouble(longitude))));
                                                        DriverUpdate driverUpdate = new DriverUpdate();
                                                        driverUpdate.setId(dsp.getKey());
                                                        driverUpdate.setMarker(marker);
                                                        listMarkers.add(driverUpdate);
                                                    }
                                                } catch (JSONException e) {
                                                    e.printStackTrace();
                                                }
                                            }
                                        }
                                    }

                                }

                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError databaseError) {

                            }

                        };
                        if (valueEventListener != null) {
                            ref.removeEventListener(valueEventListener);
                        }

                        ref.child("user").

                                addValueEventListener(valueEventListener);
                    }
                }

        );

    }

    @Override
    public void onResume() {
        super.onResume();
//        getActivity().runOnUiThread(new Runnable() {
//            @Override
//            public void run() {
//                Bitmap bitmap = ImageUtil.createBitmapFromUrl(preferencesManager.getDataCarType().getImageMarker());
//                int size = ImageUtil.getSizeBaseOnDensity(getActivity(), 35);
//                bitmap = ImageUtil.getResizedBitmap(bitmap, size, size);
//                bitmapDescriptor = BitmapDescriptorFactory.fromBitmap(bitmap);
//                link = preferencesManager.getDataCarType().getId();
//                refreshDataResume(link);
//            }
//        });


    }

    private BroadcastReceiver mReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            double latitude = Double.parseDouble(intent.getStringExtra("latitude"));
            double longitude = Double.parseDouble(intent.getStringExtra("longitude"));
            if (markerName != null) {
                markerName.remove();
            }
            markerName = mMap.addMarker(new MarkerOptions().position(new LatLng(latitude, longitude)).title("Driver"))
            ;
        }
    };

    public void changeLanguage() {

//        btnBook.setText(R.string.btn_next);
        btnBack.setText(R.string.btn_back);
        lbl_From.setText(R.string.lbl_from);
        lbl_To.setText(R.string.lbl_to);
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (hidden) {

        } else {

        }
    }


    @Override
    public void onMyLocationChange(Location lastKnownLocation) {
        mMap.clear();
        CameraUpdate myLoc = CameraUpdateFactory
                .newCameraPosition(new CameraPosition.Builder()
                        .target(new LatLng(lastKnownLocation.getLatitude(),
                                lastKnownLocation.getLongitude())).zoom(12)
                        .build());
        mMap.moveCamera(myLoc);
        mMap.setOnMyLocationChangeListener(null);


    }

    @Override
    public void onDestroy() {
        super.onDestroy();
//        getActivity().unregisterReceiver(mReceiver);
    }
// ===================== @OVERRIDE FOR DRAW ROUTING=====================

    @Override
    public void onRoutingFailure() {

    }

    @Override
    public void onRoutingStart() {

    }

    @Override
    public void onRoutingSuccess(PolylineOptions mPolyOptions, Route route) {
        if (startLocation != null || endLocation != null) {
            checkData = true;
            mMap.clear();
            setMarker(listMarkers);

            PolylineOptions polyOptions = new PolylineOptions();
            polyOptions.color(R.color.second_primary);
            polyOptions.width(10);
            polyOptions.addAll(mPolyOptions.getPoints());
            mMap.addPolyline(polyOptions);
            setStartMarkerAgain();
            setEndMarkerAgain();
            if (mPolyOptions.getPoints().size() > 0) {
                checkData = false;
            }

        }
    }

    protected void showDirection() {
        if (startLocation != null && endLocation != null) {
            routing = new Routing(Routing.TravelMode.DRIVING);
            routing.registerListener(this);
            routing.execute(startLocation, endLocation);
        }
    }

    // ===================== FUNCTION BASE FOR FRAGMENT =====================
    public void initView(View view) {
        btnIcGPS = (TextViewPixeden) view.findViewById(R.id.btnIcGPS);
        btnRefresh = (TextViewPixeden) view.findViewById(R.id.btnRefresh);
        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(new OnMapReadyCallback() {
            @Override
            public void onMapReady(GoogleMap googleMap) {
                mMap = googleMap;
                int currentApiVersion = android.os.Build.VERSION.SDK_INT;
                if (currentApiVersion >= Build.VERSION_CODES.M) {
                    requestAcessFineLocationPermission();
                } else {
                    if (ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    } else {
                        mMap.setMyLocationEnabled(true);
                    }
                }
            }
        });
        lblAvailableVehicle = (TextViewRaleway) view
                .findViewById(R.id.lblAvailableVehicle);
        btnBook = (ImageView) view.findViewById(R.id.btnBook);
        btnBack = (Button) view.findViewById(R.id.btnBack);
        txtFrom = (AutoCompleteTextView) view.findViewById(R.id.txtFrom);
        btnStart = (ImageView) view.findViewById(R.id.btnStart);
        txtTo = (AutoCompleteTextView) view.findViewById(R.id.txtTo);
        btnEnd = (ImageView) view.findViewById(R.id.btnEnd);
        btnLink1 = (TextViewRaleway) view.findViewById(R.id.btnLink1);
        btnLink1.setTypeface(null, Typeface.BOLD);
        btnLink2 = (TextViewRaleway) view.findViewById(R.id.btnLink2);
        btnLink3 = (TextViewRaleway) view.findViewById(R.id.btnLink3);
        viewLink1 = (View) view.findViewById(R.id.viewLink1);
        viewLink2 = (View) view.findViewById(R.id.viewLink2);
        viewLink3 = (View) view.findViewById(R.id.viewLink3);
        lbl_From = (TextViewRaleway) view.findViewById(R.id.lbl_From);
        lbl_To = (TextViewRaleway) view.findViewById(R.id.lbl_To);
        tvItem = (TextViewRaleway) view.findViewById(R.id.txtItem);
        rcvTypeCars = (RecyclerView) view.findViewById(R.id.rcvTypeCars);
    }

    public void createServiceRequest() {
//        Intent intent = new Intent();
//        intent.setAction("com.htcp.taxinear.ACTION_REQUEST");
//        getContext().sendBroadcast(intent);
        getMainActivity().startService(new Intent(getMainActivity(), RequestService.class));
    }

    public void initCarTypes() {
        adapter = new CarTypeAdapter(GlobalValue.getInstance().getListCarTypes());
        LinearLayoutPagerManager horizontalLayoutManagaer
                = new LinearLayoutPagerManager(getActivity(), LinearLayoutManager.HORIZONTAL, false, 3);
        rcvTypeCars.setLayoutManager(horizontalLayoutManagaer);
        rcvTypeCars.setAdapter(adapter);
        Picasso.get().load(listCarTypes.get(adapter.getPositionCheck()).getImageType()).into(btnBook);
        preferencesManager.setCarTypeData(listCarTypes.get(adapter.getPositionCheck()));
        Bitmap bitmap = ImageUtil.createBitmapFromUrl(listCarTypes.get(adapter.getPositionCheck()).getImageMarker());
        // resize
        int size = ImageUtil.getSizeBaseOnDensity(self, 35);
        bitmap = ImageUtil.getResizedBitmap(bitmap, size, size);
        bitmapDescriptor = BitmapDescriptorFactory.fromBitmap(bitmap);
        adapter.setOnItemClickListener(new CarTypeAdapter.ClickListener() {
            @Override
            public void onItemClick(int position, View v) {
                Bitmap bitmap = ImageUtil.createBitmapFromUrl(listCarTypes.get(position).getImageMarker());
                // resize
                int size = ImageUtil.getSizeBaseOnDensity(self, 35);
                bitmap = ImageUtil.getResizedBitmap(bitmap, size, size);
                bitmapDescriptor = BitmapDescriptorFactory.fromBitmap(bitmap);
                Picasso.get().load(listCarTypes.get(position).getImageType()).into(btnBook);

                link = "";
                link = listCarTypes.get(position).getId();
                if (!link.equals(preferencesManager.getDataCarType().getId())) {
                    for (int i = 0; i < listMarkers.size(); i++) {
                        listMarkers.get(i).getMarker().remove();
                        listMarkers.remove(i);
                    }
                }

                initDataMap(link);
                preferencesManager.setCarTypeData(listCarTypes.get(position));
            }
        });
    }

    public void initControl(View view) {
        btnBook.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (startLocation == null || endLocation == null || itemPrice == 0) {
                    showToast(R.string.message_please_select_start_and_end);
                } else {
//                    if (globalValue.getUser().getPhone().length() > 0) {
//                        if (!checkData) {
                    link = "";
                    int position = adapter.getPositionCheck();
                    for (int i = 0; i < position; i++) {
                        link = link + "I";
                    }
                    showDialogCreateRequest(link);
//                            createRequest(link);
//                        } else {
//                            showToast(getString(R.string.checkDirection));
//                        }


//                    } else {
//                        showToast(R.string.msg_no_phone_number);
//                    }
                }
            }
        });
        btnBack.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                clear();
                btnBack.setVisibility(View.GONE);
            }
        });

//        btnLink1.setOnClickListener(new OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                viewLink1.setVisibility(View.VISIBLE);
//                viewLink2.setVisibility(View.GONE);
//                viewLink3.setVisibility(View.GONE);
//                btnBook.setBackgroundResource(R.drawable.ic_cart3);
//                selectPeople(1);
//                initDataMap(link);
//            }
//        });
//
//        btnLink2.setOnClickListener(new OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                viewLink1.setVisibility(View.GONE);
//                viewLink2.setVisibility(View.VISIBLE);
//                viewLink3.setVisibility(View.GONE);
//                btnBook.setBackgroundResource(R.drawable.ic_cart2);
//                selectPeople(2);
//                initDataMap(link);
//            }
//        });
//
//        btnLink3.setOnClickListener(new OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                viewLink1.setVisibility(View.GONE);
//                viewLink2.setVisibility(View.GONE);
//                viewLink3.setVisibility(View.VISIBLE);
//                btnBook.setBackgroundResource(R.drawable.ic_cart1);
//                selectPeople(3);
//                initDataMap(link);
//            }
//        });

//        btnIcGPS.setOnClickListener(new OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                goToMyLocation();
//            }
//        });

        btnRefresh.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
//                txtFrom.getText().clear();
//                txtTo.getText().clear();
//                if (mMarkerEndLocation != null) {
//                    mMarkerStartLocation.remove();
//                }
//                if (mMarkerEndLocation != null) {
//                    mMarkerEndLocation.remove();
//                }
//                startLocation = null;
//
//                if (circle != null) {
//                    circle.remove();
//                }

                if (PermissionUtil.checkLocationPermission(getMainActivity())) {
                    refreshDriver();
                }
            }
        });
        btnStart.setOnClickListener(new OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            final GPSTracker tracker = new GPSTracker(mainActivity);
                                            if (tracker.canGetLocation() == false) {
                                                tracker.showSettingsAlert();
                                                showToast(R.string.message_wait_for_location);
                                            } else {
                                                startLocation = new LatLng(tracker.getLatitude(), tracker.getLongitude());
                                                mMap.animateCamera(CameraUpdateFactory
                                                        .newLatLngZoom(startLocation, 12));
                                                setStartMarker();
                                                String address = MapsUtil.getCompleteAddressString(getContext(), startLocation.latitude, startLocation.longitude);
                                                if (!address.isEmpty()) {
                                                    // Set marker's title
                                                    selectFromMap = true;
                                                    txtFrom.setText(address);
                                                }
//                                                        new MapsUtil.GetAddressByLatLng(new IMaps() {
//                                                            @Override
//                                                            public void processFinished(Object obj) {
//                                                                String address = (String) obj;
//                                                                if (!address.isEmpty()) {
//                                                                    // Set marker's title
//                                                                    selectFromMap = true;
//                                                                    txtFrom.setText(address);
//                                                                }
//                                                            }
//                                                        }).execute(startLocation);
                                            }
                                        }
                                    }

        );

        btnEnd.setOnClickListener(new

                                          OnClickListener() {

                                              @Override
                                              public void onClick(View v) {

                                                  final GPSTracker tracker = new GPSTracker(mainActivity);
                                                  if (tracker.canGetLocation() == false) {
                                                      tracker.showSettingsAlert();
                                                      showToast(R.string.message_wait_for_location);
                                                  } else {
                                                      endLocation = new LatLng(tracker.getLatitude(), tracker.getLongitude());
                                                      mMap.animateCamera(CameraUpdateFactory
                                                              .newLatLngZoom(endLocation, 12));
                                                      setEndMarker();

                                                      String address = MapsUtil.getCompleteAddressString(getContext(), endLocation.latitude, endLocation.longitude);
                                                      if (!address.isEmpty()) {
                                                          // Set marker's title
                                                          selectFromMap = true;
                                                          txtTo.setText(address);
                                                      }

//                                                      new MapsUtil.GetAddressByLatLng(new IMaps() {
//                                                          @Override
//                                                          public void processFinished(Object obj) {
//                                                              String address = (String) obj;
//                                                              if (!address.isEmpty()) {
//                                                                  // Set marker's title
//                                                                  selectFromMap = true;
//                                                                  txtTo.setText(address);
//                                                              }
//                                                          }
//                                                      }).execute(endLocation);
                                                  }
                                              }
                                          }

        );
        lbl_From.setOnClickListener(new

                                            OnClickListener() {
                                                @Override
                                                public void onClick(View v) {
                                                    txtFrom.requestFocus();
                                                    txtFromIsSelected = true;
                                                    txtToIsSelected = false;
                                                }
                                            }

        );
        lbl_To.setOnClickListener(new

                                          OnClickListener() {
                                              @Override
                                              public void onClick(View v) {
                                                  txtTo.requestFocus();
                                                  txtFromIsSelected = false;
                                                  txtToIsSelected = true;
                                              }
                                          }

        );

        tvItem.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                itemJsonData = "";
                itemPrice = 0;
                tvItem.setText(getString(R.string.describe_item));
                getItemByShip();
            }
        });

    }

    public void refreshDriver() {
        final GPSTracker tracker = new GPSTracker(mainActivity);
        if (tracker.canGetLocation() == false) {
            tracker.showSettingsAlert();
            showToast("Wait for location service");
        } else {
            LatLng currentLatLng = new LatLng(tracker.getLatitude(), tracker.getLongitude());
            CameraUpdate myLoc = CameraUpdateFactory
                    .newCameraPosition(new CameraPosition.Builder()
                            .target(currentLatLng).zoom(13).build());
            mMap.moveCamera(myLoc);
            link = listCarTypes.get(adapter.getPositionCheck()).getId();
            initDataMap(link);
        }

    }

    public void showDialogCreateRequest(final String link) {
        price = 0;
        String ppk = "0";
        String ppm = "0";
        String sf = "0";
        String taskRate = "0";
        String tastDefaultTime = "0";
        int linkPosition = 1;
        SettingObj settingObj = preferencesManager.getDataSettings();
        float[] results = new float[1];
        String msg = getString(R.string.msgEstimatedFare);
        Location.distanceBetween(startLocation.latitude, startLocation.longitude, endLocation.latitude, endLocation.longitude,
                results);
        estimateDistance = round(results[0] / 1000, 2) + "";

        dialog = new MaterialDialog(getActivity());
        dialog.setPositiveButton("Book Now", new OnClickListener() {
            @Override
            public void onClick(View v) {
                createRequest(link);
            }
        }).setNegativeButton("Cancel", new OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        ppk = listCarTypes.get(adapter.getPositionCheck()).getFee_per_kilometer();
        ppm = listCarTypes.get(adapter.getPositionCheck()).getFee_per_minute();
        sf = listCarTypes.get(adapter.getPositionCheck()).getStart_fare();
        taskRate = listCarTypes.get(adapter.getPositionCheck()).getTaskRate();
        tastDefaultTime = listCarTypes.get(adapter.getPositionCheck()).getTaskDefaultTime();
        linkPosition = 1;

//        if (settingObj != null) {
        price = Double.parseDouble(sf) + (round(results[0] / 1000, 2) / Double.parseDouble(settingObj.getEstimate_fare_speed())) * 60 * Double.parseDouble(ppm) + (round(results[0] / 1000, 2)) * Double.parseDouble(ppk) + Double.parseDouble(taskRate) * Double.parseDouble(tastDefaultTime)
                + itemPrice;
//        }
        preferencesManager.putStringValue("distanceLocation", round(price, 2) + "");
        msg = msg.replace("%.2f", priceRoundUp(round(price, 2)) + "");
        dialog.setMessage(msg);
        dialog.show();
    }

    private int priceRoundUp(double price) {
        int x = (int) Math.round(price);
        int t = (x + 49) / 50 * 50;
        Log.e("double", String.valueOf(price));
        Log.e("Estimate Cost", String.valueOf(x));
        Log.e("Round Cost", String.valueOf(t));
        return t;
    }


    public void showDialogAddPaymentForRequest(String message) {
        dialogPayment = new MaterialDialog(getActivity());
        dialogPayment.setMessage(message);
        dialogPayment.setPositiveButton("Add Point", new OnClickListener() {
            @Override
            public void onClick(View v) {
                dialogPayment.dismiss();
//                Intent intent = new Intent(getActivity(), AddPointActivity.class);
//                intent.putExtra("point", round(price, 2));
                startActivity(PaymentPointActivity.class);
                isAddMoney = true;
            }
        });
        dialogPayment.setNegativeButton("Cancel", new OnClickListener() {
            @Override
            public void onClick(View v) {
                dialogPayment.dismiss();
            }
        });
        dialogPayment.show();
    }

    private void refreshData(String carType) {
        final GPSTracker tracker = new GPSTracker(mainActivity);
        if (tracker.canGetLocation() == false) {
            lblAvailableVehicle.setText(0 + "");
        } else {
            ModelManager.getTotalDriversAroundLocation(self, tracker.getLatitude(), tracker.getLongitude(), 3, carType, true, new ModelManagerListener() {
                @Override
                public void onError() {
                    lblAvailableVehicle.setText(0 + "");
                }

                @Override
                public void onSuccess(String json) {
                    if (ParseJsonUtil.isSuccess(json)) {
                        lblAvailableVehicle.setText(ParseJsonUtil.getDriverCount(json));
                    } else {
                        lblAvailableVehicle.setText(0 + "");
                    }
                }
            });

        }
    }

//    String link = "I";

//    private void selectPeople(int num) {
//        if (num == 1) {
//            link = "I";
//            btnLink1.setTypeface(null, Typeface.BOLD);
//            btnLink2.setTypeface(null, Typeface.NORMAL);
//            btnLink3.setTypeface(null, Typeface.NORMAL);
//        } else if (num == 2) {
//            link = "II";
//            btnLink1.setTypeface(null, Typeface.NORMAL);
//            btnLink2.setTypeface(null, Typeface.BOLD);
//            btnLink3.setTypeface(null, Typeface.NORMAL);
//        } else if (num == 3) {
//            link = "III";
//            btnLink1.setTypeface(null, Typeface.NORMAL);
//            btnLink2.setTypeface(null, Typeface.NORMAL);
//            btnLink3.setTypeface(null, Typeface.BOLD);
//        }
//    }

    public static double round(double value, int places) {
        if (places < 0) throw new IllegalArgumentException();

        long factor = (long) Math.pow(10, places);
        value = value * factor;
        long tmp = Math.round(value);
        return (double) tmp / factor;
    }

    private void createRequest(final String link) {
        Log.e("data", "data:" + link);

        if (startLocation == null) {
            startLocation = new LatLng(Double.parseDouble(preferencesManager.getStringValue("STARTLATITUDE")), Double.parseDouble(preferencesManager.getStringValue("STARTLONGITUDE")));
        }
        if (endLocation == null) {
            endLocation = new LatLng(Double.parseDouble(preferencesManager.getStringValue("ENDLATITUDE")), Double.parseDouble(preferencesManager.getStringValue("ENDLONGITUDE")));
        }

        if (estimateDistance == null) {
            estimateDistance = preferencesManager.getStringValue("distanceLocation");
        }
//        Log.e("caculate", "caculate:" + getDistanceOnRoad(startLocation.latitude, startLocation.longitude, endLocation.latitude, endLocation.longitude));
        ModelManager.createRequest(PreferencesManager.getInstance(mainActivity)
                        .getToken(), preferencesManager.getDataCarType().getId(), startLocation.latitude + "",
                startLocation.longitude + "", txtFrom.getText().toString(),
                endLocation.latitude + "", endLocation.longitude + "", txtTo
                        .getText().toString(), estimateDistance, itemJsonData, mainActivity, true,
                new ModelManagerListener() {

                    @Override
                    public void onSuccess(String json) {
                        if (isAddMoney) {
                            isAddMoney = false;
                        }//0 No 1 Yes
                        globalValue.getUser().setBalance(0.0);
                        if (ParseJsonUtil.isSuccess(json)) {
                            if (ParseJsonUtil.getPayBeforeDeliverStatus(json).equals("0")){
                                Log.e("jsonCreate-->", "jsonCreate:" + json);
                                setDataCreateRequest(estimateDistance, preferencesManager.getDataCarType().getId());
                                createServiceRequest();
                                globalValue.setEstimate_fare(ParseJsonUtil.getEstimateFare(json));
                                preferencesManager.putStringValue("countDriver", ParseJsonUtil.getCountDriver(json));
                                preferencesManager.getInstance(getActivity()).putStringValue("estimate", globalValue.getEstimate_fare());
                                mainActivity
                                        .gotoActivity(WaitDriverConfirmActivity.class);
                                dialog.dismiss();
                            }else {
                                if (globalValue.getUser().getBalance() != null) {
                                    if (globalValue.getUser().getBalance() >= price) {
                                        Log.e("jsonCreate-->", "jsonCreate:" + json);
                                        setDataCreateRequest(estimateDistance, preferencesManager.getDataCarType().getId());
                                        createServiceRequest();
                                        globalValue.setEstimate_fare(ParseJsonUtil.getEstimateFare(json));
                                        preferencesManager.putStringValue("countDriver", ParseJsonUtil.getCountDriver(json));
                                        preferencesManager.getInstance(getActivity()).putStringValue("estimate", globalValue.getEstimate_fare());
                                        mainActivity
                                                .gotoActivity(WaitDriverConfirmActivity.class);
                                        dialog.dismiss();
                                    } else {
                                        String msg = getString(R.string.msgValidateBalance);
                                        msg = msg.replace("[a]", globalValue.getUser().getBalance() + "");
                                        msg = msg.replace("[b]", getString(R.string.lblCurrency) + priceRoundUp(round(price, 2)) + "");
                                        showDialogAddPaymentForRequest(msg);
                                    }
                                }
                            }
                        } else {
                            showToast(ParseJsonUtil.getMessage(json));
                        }
                    }

                    @Override
                    public void onError() {

                        showToast(R.string.message_have_some_error);
                    }
                });
    }

    public void setDataCreateRequest(String estimateDistance, String link) {
        preferencesManager.putStringValue(Constant.KEY_STARTLOCATION_LATITUDE, startLocation.latitude + "");
        preferencesManager.putStringValue(Constant.KEY_STARTLOCATION_LONGITUDE, startLocation.longitude + "");
        preferencesManager.putStringValue(Constant.KEY_ENDLOCATION_LATITUDE, endLocation.latitude + "");
        preferencesManager.putStringValue(Constant.KEY_ENDLOCATION_LONGITUDE, endLocation.latitude + "");
        preferencesManager.putStringValue(Constant.KEY_ADDRESS_START, txtFrom.getText().toString());
        preferencesManager.putStringValue(Constant.KEY_ADDRESS_TO, txtTo.getText().toString());
        preferencesManager.putStringValue(Constant.KEY_LINK, link);
        preferencesManager.putStringValue(Constant.KEY_ESTIMATE_DISTANCE, estimateDistance);
        preferencesManager.putStringValue(Constant.KEY_ITEM_JSON, itemJsonData);
    }

//    private String getDistanceOnRoad(double latitude, double longitude,
//                                     double prelatitute, double prelongitude) {
//        String result_in_kms = "";
//        String url = "http://maps.google.com/maps/api/directions/xml?origin="
//                + latitude + "," + longitude + "&destination=" + prelatitute
//                + "," + prelongitude + "&sensor=false&units=metric";
//        String tag[] = {"text"};
//        HttpResponse response = null;
//        try {
//            HttpClient httpClient = new DefaultHttpClient();
//            HttpContext localContext = new BasicHttpContext();
//            HttpPost httpPost = new HttpPost(url);
//            response = httpClient.execute(httpPost, localContext);
//            InputStream is = response.getEntity().getContent();
//            DocumentBuilder builder = DocumentBuilderFactory.newInstance()
//                    .newDocumentBuilder();
//            Document doc = builder.parse(is);
//            if (doc != null) {
//                NodeList nl;
//                ArrayList args = new ArrayList();
//                for (String s : tag) {
//                    nl = doc.getElementsByTagName(s);
//                    if (nl.getLength() > 0) {
//                        Node node = nl.item(nl.getLength() - 1);
//                        args.add(node.getTextContent());
//                    } else {
//                        args.add(" - ");
//                    }
//                }
//                result_in_kms = String.format("%s", args.get(0));
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        return result_in_kms.substring(0, result_in_kms.length() - 3);
//    }

    private void setUpMap() {

        if (mMap == null) {
            SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager()
                    .findFragmentById(R.id.map);
            mapFragment.getMapAsync(new OnMapReadyCallback() {
                @Override
                public void onMapReady(GoogleMap googleMap) {
                    mMap = googleMap;
//                    requestAcessFineLocationPermission();
                    if (PermissionUtil.checkLocationPermission(getActivity())) {
                        mMap.setMyLocationEnabled(true);
                        mMap.getUiSettings().setMyLocationButtonEnabled(true);

                        mMap.setOnCameraChangeListener(getCameraChangeListener());
//                    link = listCarTypes.get(adapter.getPositionCheck()).getId();
                        link = listCarTypes.get(adapter.getPositionCheck()).getId();
                        initDataMap(link);
                        setupAutoComplete(view);
                        setUpMapOnClick();
                        Location myLocation = mMap.getMyLocation();
                        if (myLocation != null) {
                            LatLng latLng = new LatLng(myLocation.getLatitude(), myLocation.getLongitude());
                            preferencesManager.setLocation(latLng);
                        }

                        mMap.setOnMyLocationChangeListener(new OnMyLocationChangeListener() {
                            @Override
                            public void onMyLocationChange(Location location) {
                                mMap.clear();
                                CameraUpdate myLoc = CameraUpdateFactory
                                        .newCameraPosition(new CameraPosition.Builder()
                                                .target(new LatLng(location.getLatitude(),
                                                        location.getLongitude())).zoom(12)
                                                .build());
                                mMap.moveCamera(myLoc);
                                mMap.setOnMyLocationChangeListener(null);
                            }
                        });
                        getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING);
                    } else {
//                        showSettingsDialog();
                    }
                }
            });
        }

//        mMap.setMyLocationEnabled(true);
        //close when fake location
    }

    // ===================== SETUP AUTO COMPLETE ADDRESS =====================
    public void setStartMarker() {
        if (startLocation != null) {
            PreferencesManager.getInstance(getActivity()).putStringValue("STARTLATITUDE", startLocation.latitude + "");
            PreferencesManager.getInstance(getActivity()).putStringValue("STARTLONGITUDE", startLocation.longitude + "");
            if (mMarkerStartLocation != null) {
                mMarkerStartLocation.remove();
            }
            iconMarker = BitmapFactory.decodeResource(
                    mainActivity.getResources(), R.drawable.ic_position_a);
            iconMarker = Bitmap.createScaledBitmap(iconMarker,
                    iconMarker.getWidth(), iconMarker.getHeight(),
                    false);
            mMarkerStartLocation = mMap.addMarker(new MarkerOptions().position(
                    startLocation).icon(
                    BitmapDescriptorFactory.fromBitmap(iconMarker)));
            showDirection();
        }
    }

    public static final int REQUEST_ACCESS_FINE_LOCATION = 99;

    public void setStartMarkerAgain() {
        if (startLocation != null) {
            if (mMarkerStartLocation != null) {
                mMarkerStartLocation.remove();
            }
            iconMarker = BitmapFactory.decodeResource(
                    mainActivity.getResources(), R.drawable.ic_position_a);
            iconMarker = Bitmap.createScaledBitmap(iconMarker,
                    iconMarker.getWidth(), iconMarker.getHeight(),
                    false);
            mMarkerStartLocation = mMap.addMarker(new MarkerOptions().position(
                    startLocation).icon(
                    BitmapDescriptorFactory.fromBitmap(iconMarker)));
        }
    }

    public void setEndMarker() {
        if (endLocation != null) {
            PreferencesManager.getInstance(getActivity()).putStringValue("ENDLATITUDE", endLocation.latitude + "");
            PreferencesManager.getInstance(getActivity()).putStringValue("ENDLONGITUDE", endLocation.longitude + "");
            if (mMarkerEndLocation != null) {
                mMarkerEndLocation.remove();
            }
            iconMarker = BitmapFactory.decodeResource(
                    mainActivity.getResources(), R.drawable.ic_position_b);
            iconMarker = Bitmap.createScaledBitmap(iconMarker,
                    iconMarker.getWidth(), iconMarker.getHeight(),
                    false);
            mMarkerEndLocation = mMap.addMarker(new MarkerOptions().position(
                    endLocation).icon(
                    BitmapDescriptorFactory.fromBitmap(iconMarker)));
            showDirection();
        }
    }

    public void setEndMarkerAgain() {
        if (endLocation != null) {
            if (mMarkerEndLocation != null) {
                mMarkerEndLocation.remove();
            }
            iconMarker = BitmapFactory.decodeResource(
                    mainActivity.getResources(), R.drawable.ic_position_b);
            iconMarker = Bitmap.createScaledBitmap(iconMarker,
                    iconMarker.getWidth(), iconMarker.getHeight(),
                    false);
            mMarkerEndLocation = mMap.addMarker(new MarkerOptions().position(
                    endLocation).icon(
                    BitmapDescriptorFactory.fromBitmap(iconMarker)));
        }
    }

    public void setUpMapOnClick() {
        // Click on map to get latitude and longitude.
        if (mMap != null)
            mMap.setOnMapClickListener(new OnMapClickListener() {
                @Override
                public void onMapClick(LatLng loc) {
                    // Hiding the keyboard when tab on map.
//                new MapsUtil.GetAddressByLatLng(new IMaps() {
//                    @Override
//                    public void processFinished(Object obj) {
//                        String address = (String) obj;
//                        if (!address.isEmpty()) {
//                            // Set marker's title
//                            if (txtFromIsSelected) {
//                                txtFrom.setText(address);
//                            } else {
//                                if (txtToIsSelected) {
//                                    txtTo.setText(address);
//                                }
//                            }
//                        }
//                    }
//                }).execute(loc);
                    if (txtFromIsSelected) {
                        txtFrom.setText(getCompleteAddressString(loc.latitude, loc.longitude));
                    } else {
                        if (txtToIsSelected) {
                            txtTo.setText(getCompleteAddressString(loc.latitude, loc.longitude));
                        }
                    }
                    closeKeyboard();
                    selectFromMap = true;
                    if (txtFromIsSelected) {
                        if (circle != null) {
                            circle.remove();
//                        mMap.clear();
                        }
                        startLocation = loc;
                        setStartMarker();
                        circle = mMap.addCircle(new CircleOptions()
                                .center(startLocation)
                                .radius(3000)
                                .strokeWidth(0.5f)
                                .strokeColor(Color.rgb(0, 136, 255))
                                .fillColor(Color.argb(20, 0, 136, 255)));
                        txtFrom.setDropDownHeight(0);
                    } else {
                        if (txtToIsSelected) {
                            endLocation = loc;
                            setEndMarker();
                            txtTo.setDropDownHeight(0);
                        }
                    }
                    // Get address by latlng async

                }
            });
    }

    private String getCompleteAddressString(double LATITUDE, double LONGITUDE) {
        String strAdd = "";
        Geocoder geocoder = new Geocoder(getActivity(), Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(LATITUDE, LONGITUDE, 1);
            if (addresses != null) {
                Address returnedAddress = addresses.get(0);
                StringBuilder strReturnedAddress = new StringBuilder("");

                if (returnedAddress.getMaxAddressLineIndex() > 0) {
                    for (int i = 0; i < returnedAddress.getMaxAddressLineIndex(); i++) {
                        if (i < returnedAddress.getMaxAddressLineIndex() - 1) {
                            strReturnedAddress.append(returnedAddress.getAddressLine(i)).append(", ");
                        } else {
                            strReturnedAddress.append(returnedAddress.getAddressLine(i)).append("");
                        }

                    }
                } else {
                    strReturnedAddress.append(returnedAddress.getAddressLine(0));
                }
                strAdd = strReturnedAddress.toString();
            } else {
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return strAdd;
    }

    public void setMarker(ArrayList<DriverUpdate> listMarkers) {
        ArrayList<DriverUpdate> listMarkerDatas = new ArrayList<>();
        listMarkerDatas.addAll(listMarkers);
        listMarkers.clear();
        for (int i = 0; i < listMarkerDatas.size(); i++) {
            Marker marker = mMap.addMarker(new MarkerOptions()
                    .position(listMarkerDatas.get(i).getMarker().getPosition()));
            BitmapDescriptor bitmapDescriptor = null;
            Bitmap bitmap = ImageUtil.createBitmapFromUrl(listCarTypes.get(adapter.getPositionCheck()).getImageMarker());
            // resize
            int size = ImageUtil.getSizeBaseOnDensity(self, 35);
            bitmap = ImageUtil.getResizedBitmap(bitmap, size, size);
            bitmapDescriptor = BitmapDescriptorFactory.fromBitmap(bitmap);
            marker.setIcon(bitmapDescriptor);
            DriverUpdate driverUpdate = new DriverUpdate();
            driverUpdate.setId(listMarkerDatas.get(i).getId());
            driverUpdate.setMarker(listMarkerDatas.get(i).getMarker());
            listMarkers.add(driverUpdate);
        }
    }

    public void setupAutoComplete(View view) {
        if (mThreadHandler == null) {
            mHandlerThread = new HandlerThread(TAG,
                    android.os.Process.THREAD_PRIORITY_BACKGROUND);
            mHandlerThread.start();

            // Initialize the Handler
            mThreadHandler = new Handler(mHandlerThread.getLooper()) {
                @Override
                public void handleMessage(Message msg) {
                    if (msg.what == 1) {
                        ArrayList<String> results = mAdapter.resultList;

                        if (results != null && results.size() > 0) {
                            mAdapter.notifyDataSetChanged();
                        } else {
                            mAdapter.notifyDataSetInvalidated();
                        }
                    }
                }
            };
        }
        txtFrom = (AutoCompleteTextView) view.findViewById(R.id.txtFrom);
        txtFrom.setAdapter(new PlacesAutoCompleteAdapter(self,
                R.layout.item_auto_place));
        txtFrom.setOnFocusChangeListener(new OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    txtFromIsSelected = true;
                    txtToIsSelected = false;
                } else {
                    txtFromIsSelected = false;
                    txtToIsSelected = true;
                }
            }
        });
        txtFrom.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view,
                                    int position, long id) {
                closeKeyboard();
// Get data associated with the specified position
// in the list (AdapterView)
                final String description = (String) parent
                        .getItemAtPosition(position);

                LatLng latLng = MapsUtil.getLocationFromAddress(getContext(), description);
                if (latLng!=null && latLng!=null) {
                    if (latLng.latitude != 0.0 && latLng.longitude != 0.0) {
                        mMap.animateCamera(CameraUpdateFactory
                                .newLatLngZoom(latLng, 12));

                        // Add marker
                        startLocation = latLng;
                        setStartMarker();
                    }
                }else {
                    Toast.makeText(getActivity(), getResources().getString(R.string.can_not_find_location), Toast.LENGTH_SHORT).show();
                }
                // Move camera to new address.
//                new MapsUtil.GetLatLngByAddress(new IMaps() {
//
//                    @Override
//                    public void processFinished(Object obj) {
//                        try {
//                            // Move camera smoothly
//                            LatLng latLng = (LatLng) obj;
//                            if (((LatLng) obj).latitude != 0.0 && ((LatLng) obj).longitude != 0.0) {
//                                mMap.animateCamera(CameraUpdateFactory
//                                        .newLatLngZoom(latLng, 12));
//
//                                // Add marker
//                                startLocation = latLng;
//                                setStartMarker();
//                            } else {
//                                Toast.makeText(getActivity(), "Can not find location, please try again", Toast.LENGTH_SHORT).show();
//                            }
//
//                            // Set marker's title
//                            // String address = description.replace("%20", " ");
//                            // mMarker.setTitle(address);
//                        } catch (Exception ex) {
//                            throw new RuntimeException(ex);
//                        }
//                    }
//                }).execute(description);
            }
        });

        txtFrom.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count,
                                          int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before,
                                      int count) {
                final String value = s.toString();
                if (value.length() > 0) {
                    // Remove all callbacks and messages
                    mThreadHandler.removeCallbacksAndMessages(null);

                    // Now add a new one
                    mThreadHandler.postDelayed(new Runnable() {

                        @Override
                        public void run() {
                            if (mAdapter == null) {
                                mAdapter = new PlacesAutoCompleteAdapter(self,
                                        R.layout.item_auto_place);
                            }
                            // Background thread
                            mAdapter.resultList = mAdapter.mPlaceAPI
                                    .autocomplete(value);

                            // Footer
                            if (mAdapter.resultList.size() > 0) {
                                mAdapter.resultList.add("footer");
                            }

                            // Post to Main Thread
                            mThreadHandler.sendEmptyMessage(1);
                        }
                    }, 500);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (selectFromMap) {
                    selectFromMap = false;
                } else {
                    txtFrom.setDropDownHeight(LayoutParams.WRAP_CONTENT);
                }
            }
        });

        txtTo = (AutoCompleteTextView) view.findViewById(R.id.txtTo);
        txtTo.setAdapter(new PlacesAutoCompleteAdapter(self,
                R.layout.item_auto_place));
        txtTo.setOnFocusChangeListener(new OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    txtToIsSelected = true;
                } else {
                    txtToIsSelected = false;
                }
            }
        });
        txtTo.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view,
                                    int position, long id) {
                closeKeyboard();
                // Get data associated with the specified position
                // in the list (AdapterView)
                final String description = (String) parent
                        .getItemAtPosition(position);

                // Move camera to new address.
                Log.e("description-->", "" + description);
                LatLng latLng = MapsUtil.getLocationFromAddress(getContext(), description);
                if (latLng != null && latLng.latitude != 0.0 && latLng.longitude != 0.0) {
                    mMap.animateCamera(CameraUpdateFactory
                            .newLatLngZoom(latLng, 12));

                    mMap.animateCamera(CameraUpdateFactory
                            .newLatLngZoom(latLng, 11));

                    // Add marker
                    endLocation = latLng;
                    setEndMarker();
                } else {
                    Toast.makeText(getActivity(), getResources().getString(R.string.can_not_find_location), Toast.LENGTH_SHORT).show();
                }
//                new MapsUtil.GetLatLngByAddress(new IMaps() {
//
//                    @Override
//                    public void processFinished(Object obj) {
//                        try {
//                            // Move camera smoothly
//                            LatLng latLng = (LatLng) obj;
//                            if (((LatLng) obj).latitude != 0.0 && ((LatLng) obj).longitude != 0.0) {
//                                mMap.animateCamera(CameraUpdateFactory
//                                        .newLatLngZoom(latLng, 11));
//
//                                // Add marker
//                                endLocation = latLng;
//                                setEndMarker();
//
//                            } else {
//                                Toast.makeText(getActivity(), "Can not find location, please try again", Toast.LENGTH_SHORT).show();
//                            }
//                            // Set marker's title
//                            // String address = description.replace("%20", " ");
//                            // mMarker.setTitle(address);
//                        } catch (Exception ex) {
//                            throw new RuntimeException(ex);
//                        }
//                    }
//                }).execute(description);
            }
        });

        txtTo.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count,
                                          int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before,
                                      int count) {
                final String value = s.toString();
                if (value.length() > 0) {
                    // Remove all callbacks and messages
                    mThreadHandler.removeCallbacksAndMessages(null);

                    // Now add a new one
                    mThreadHandler.postDelayed(new Runnable() {

                        @Override
                        public void run() {
                            if (mAdapter == null) {
                                mAdapter = new PlacesAutoCompleteAdapter(self,
                                        R.layout.item_auto_place);
                            }
                            // Background thread
                            mAdapter.resultList = mAdapter.mPlaceAPI
                                    .autocomplete(value);

                            // Footer
                            if (mAdapter.resultList.size() > 0) {
                                mAdapter.resultList.add("footer");
                            }

                            // Post to Main Thread
                            mThreadHandler.sendEmptyMessage(1);
                        }
                    }, 500);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (selectFromMap) {
                    selectFromMap = false;
                } else {
                    txtTo.setDropDownHeight(LayoutParams.WRAP_CONTENT);
                }
            }
        });
    }

//    public void goToMyLocation() {
//        final GPSTracker tracker = new GPSTracker(mainActivity);
//
//        if (tracker.canGetLocation() == false) {
//            tracker.showSettingsAlert();
//            showToast("Wait for location service");
//        } else {
//            LatLng currentLatLng = new LatLng(tracker.getLatitude(), tracker.getLongitude());
//            CameraUpdate myLoc = CameraUpdateFactory
//                    .newCameraPosition(new CameraPosition.Builder()
//                            .target(currentLatLng).zoom(13).build());
//            mMap.moveCamera(myLoc);
////            refreshData();
//        }
//    }

// ===================== DOMAIN =====================

    private void closeKeyboard() {
        try {
            InputMethodManager imm = (InputMethodManager) getActivity()
                    .getSystemService(Context.INPUT_METHOD_SERVICE);
            if (txtFrom.hasFocus()) {
                imm.hideSoftInputFromWindow(txtFrom.getWindowToken(), 0);
            } else {
                imm.hideSoftInputFromWindow(txtFrom.getWindowToken(), 0);
            }

            if (txtTo.hasFocus()) {
                imm.hideSoftInputFromWindow(txtTo.getWindowToken(), 0);
            } else {
                imm.hideSoftInputFromWindow(txtTo.getWindowToken(), 0);
            }
        } catch (Exception ex) {

        }
    }

    public void back() {
        clear();
        btnBack.setVisibility(View.GONE);
    }

    public void clear() {
        if (!isAddMoney) {
            if (mMap != null)
                mMap.clear();
            startLocation = null;
            endLocation = null;
            txtFrom.setText("");
            txtTo.setText("");
        }
    }

    private void requestLocationPermission() {
        Dexter.withActivity(getActivity())
                .withPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
                .withListener(new MultiplePermissionsListener() {
                    @Override
                    public void onPermissionsChecked(MultiplePermissionsReport report) {
                        // check if all permissions are granted
                        if (report.areAllPermissionsGranted()) {
                            Location myLocation = mMap.getMyLocation();
                            if (myLocation != null) {
                                LatLng latLng = new LatLng(myLocation.getLatitude(), myLocation.getLongitude());
                                preferencesManager.setLocation(latLng);
                            }
//                            Toast.makeText(getApplicationContext(), "All permissions are granted!", Toast.LENGTH_SHORT).show();
                        }
                        // check for permanent denial of any permission
                        if (report.isAnyPermissionPermanentlyDenied()) {
                            // show alert dialog navigating to Settings
                            showSettingsDialog();
                        }
                    }

                    @Override
                    public void onPermissionRationaleShouldBeShown(List<PermissionRequest> permissions, PermissionToken token) {
                        token.continuePermissionRequest();
                    }
                }).
                withErrorListener(new PermissionRequestErrorListener() {
                    @Override
                    public void onError(DexterError error) {
                        Toast.makeText(requireContext(), "Error occurred! ", Toast.LENGTH_SHORT).show();
                    }
                })
                .onSameThread()
                .check();
    }

    /**
     * Showing Alert Dialog with Settings option
     * Navigates user to app settings
     * NOTE: Keep proper title and message depending on your app
     */
    private void showSettingsDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle("Need Permissions");
        builder.setMessage("This app needs permission to use this feature. You can grant them in app settings.");
        builder.setPositiveButton("GOTO SETTINGS", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
                openSettings();
            }
        });
        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });
        builder.show();

    }

    // navigating user to app settings
    private void openSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        Uri uri = Uri.fromParts("package", getActivity().getPackageName(), null);
        intent.setData(uri);
        startActivityForResult(intent, 101);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        switch (requestCode) {
            case REQUEST_ACCESS_FINE_LOCATION: {
                // If request is cancelled, the result arrays are empty.
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    Location myLocation = mMap.getMyLocation();
                    if (myLocation != null) {
                        LatLng latLng = new LatLng(myLocation.getLatitude(), myLocation.getLongitude());
                        preferencesManager.setLocation(latLng);
                    }
                    if (ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    } else {
                        mMap.setMyLocationEnabled(true);
                    }
                } else {
                    requestAcessFineLocationPermission();
                    Toast.makeText(getActivity(), "This app needs permission to use this feature. You can grant them in app settings.", Toast.LENGTH_SHORT).show();
                }
                return;
            }

            // other 'case' statements for other permssions
        }
    }

    /*================================*/
    private void requestAcessFineLocationPermission() {
        if (ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(getActivity(), new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQUEST_ACCESS_FINE_LOCATION);
        } else {
            mMap.setMyLocationEnabled(true);
            Location myLocation = mMap.getMyLocation();
            if (myLocation != null) {
                LatLng latLng = new LatLng(myLocation.getLatitude(), myLocation.getLongitude());
                preferencesManager.setLocation(latLng);
            }
        }
    }

//    @Override
//    public void onResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
//        switch (requestCode) {
//            case REQUEST_ACCESS_FINE_LOCATION: {
//                // If request is cancelled, the result arrays are empty.
//                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
//                    Location myLocation = mMap.getMyLocation();
//                    if (myLocation != null) {
//                        LatLng latLng = new LatLng(myLocation.getLatitude(), myLocation.getLongitude());
//                        preferencesManager.setLocation(latLng);
//                    }
//                    if (ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
//                    } else {
//                        mMap.setMyLocationEnabled(true);
//                    }
//                } else {
//                    requestAcessFineLocationPermission();
//                    Toast.makeText(getActivity(), "This app needs permission to use this feature. You can grant them in app settings.", Toast.LENGTH_SHORT).show();
//                }
//                return;
//            }
//
//            // other 'case' statements for other permssions
//        }
//    }

    private void getItemByShip() {
        ArrayList<ItemObj> listItem = new ArrayList<>();
        String jobType = listCarTypes.get(adapter.getPositionCheck()).getId();
        ModelManager.getItemByShip(self, jobType, true,
                new ModelManagerListener() {
                    @Override
                    public void onSuccess(String json) {
                        if (ParseJsonUtil.isSuccess(json)) {
                            listItem.addAll(ParseJsonUtil.parseItemByShip(json));
                            showItemDialog(listItem);
                        } else {
                            showToast(ParseJsonUtil.getMessage(json));
                        }
                    }

                    @Override
                    public void onError() {
                        showToast(getResources().getString(
                                R.string.message_have_some_error));
                    }
                });
    }

    private void showItemDialog(ArrayList<ItemObj> listItem) {
        Log.e("Link", "" + listCarTypes.get(adapter.getPositionCheck()).getId());
        Dialog mItemDialog = new Dialog(self, R.style.Theme_AppCompat_Translucent);
        mItemDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        mItemDialog.setContentView(R.layout.dialog_item);
        ImageButton btnClose = mItemDialog.findViewById(R.id.btnBack);
        TextViewRaleway btnSubmit = mItemDialog.findViewById(R.id.submitButton);
        RecyclerView recyclerView = mItemDialog.findViewById(R.id.recyclerView);
        recyclerView.setHasFixedSize(true);
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false);
        recyclerView.setLayoutManager(layoutManager);
        ItemAdapter itemAdapter = new ItemAdapter(requireActivity(), listItem);
        recyclerView.setAdapter(itemAdapter);

        btnClose.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                mItemDialog.dismiss();
            }
        });

        btnSubmit.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                ArrayList<ItemObj> listSelectItem = itemAdapter.dataList;
                JSONArray arrItems = new JSONArray();
                StringBuilder responseText = new StringBuilder();
                String prefix = "";
                for (ItemObj itemObj : listSelectItem) {
                    if (itemObj.isItemCheck()) {
                        Log.e("Id", itemObj.getItemId());
                        Log.e("Quantity", "" + itemObj.getItemQuantity());
                        responseText.append(prefix);
                        prefix = ",";
                        responseText.append(itemObj.getItemName()).append(" x ").append(itemObj.getItemQuantity());
                        JSONObject jsonObject = new JSONObject();
                        try {
                            jsonObject.put("item_id", itemObj.getItemId());
                            jsonObject.put("item_qty", "" + itemObj.getItemQuantity());
                            arrItems.put(jsonObject);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                }
                //    Log.e("Item-Array", arrItems.toString());
                tvItem.setText(responseText.toString());
                itemJsonData = arrItems.toString();
                mItemDialog.dismiss();
            }
        });

        itemAdapter.setOnItemClickListener(new ItemAdapter.RvOnClickListener() {
            @Override
            public void onItemClick(boolean isChecked) {
                double total = 0;
                ArrayList<ItemObj> listSelectItem = itemAdapter.dataList;
                for (ItemObj itemObj : listSelectItem) {
                    if (itemObj.isItemCheck()) {
                        //      Log.e("Id", itemObj.getItemId());
                        //       Log.e("Quantity", "" + itemObj.getItemQuantity());
                        total = total + (itemObj.getItemPrice() * itemObj.getItemQuantity());
                    }
                }
                //Log.e("Total", "" + total);
                itemPrice = total;
                btnSubmit.setText(getString(R.string.select_item_total, total));
            }
        });

        btnSubmit.setText(getString(R.string.select_item_total, 0.0));
        mItemDialog.show();
        mItemDialog.setCancelable(true);
        Window window = mItemDialog.getWindow();
        window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
    }
}
