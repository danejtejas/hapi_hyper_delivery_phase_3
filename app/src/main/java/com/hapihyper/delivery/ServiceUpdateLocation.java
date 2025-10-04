package com.hapihyper.delivery;

import android.app.Service;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import androidx.annotation.Nullable;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.hapihyper.delivery.config.GlobalValue;
import com.hapihyper.delivery.config.PreferencesManager;
import com.hapihyper.delivery.modelmanager.ModelManager;
import com.hapihyper.delivery.modelmanager.ModelManagerListener;
import com.hapihyper.delivery.object.UserUpdate;
import com.hapihyper.delivery.service.GPSTracker;

/**
 * Created by Administrator on 11/18/2016.
 */

public class ServiceUpdateLocation extends Service {
    public static String ACTION = "SEND_LOCATION_FROM_SERVICE";
    public static String LOCATION_LAT_LAST = "LOCATION_LAT_LAST";
    public static String LOCATION_LONG_LAST = "LOCATION_LONG_LAST";
    GPSTracker gpsTracker;
    private DatabaseReference ref;
    Handler handler = new Handler();

    Runnable runnable = new Runnable() {

        @Override
        public void run() {
            // TODO Auto-generated method stub
            gpsTracker = new GPSTracker(getApplicationContext());
            if (gpsTracker.canGetLocation()) {
                if (PreferencesManager.getInstance(getApplicationContext()).isDriver()) {
                    if (PreferencesManager.getInstance(getApplicationContext()).driverIsOnline()) {
                        String status = PreferencesManager.getInstance(getApplicationContext()).getDriverStatus();
                        if (status.isEmpty()) status = "1";
                        if (gpsTracker.getLatitude() != 0 && gpsTracker.getLongitude() != 0) {
                            ref.child("user").child(PreferencesManager.getInstance(getApplicationContext()).getUserID()).setValue(new UserUpdate(gpsTracker.getLatitude() + "", gpsTracker.getLongitude() + "", status, GlobalValue.getInstance().user.getCarObj().getTypeCar()));
                            updateCoornidate(gpsTracker.getLatitude(), gpsTracker.getLongitude());
                        }

                    }
                }
            }
            handler.postDelayed(runnable, 30000);
        }
    };

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // TODO Auto-generated method stub
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        ref = database.getReference();


        handler.postDelayed(runnable, 30000);
//        gpsTracker = new GPSTracker(getApplicationContext());
        return START_NOT_STICKY;
    }

    public void updateCoornidate(final double latitude, final double longtitude) {
        ModelManager.updateCoordinate(PreferencesManager.getInstance(this).getToken(), latitude + "", longtitude + "", this, false, new ModelManagerListener() {
            @Override
            public void onError() {

            }

            @Override
            public void onSuccess(String json) {
                if (PreferencesManager.getInstance(getApplicationContext()).driverIsOnline()) {
                    updateCoornidate(gpsTracker.getLatitude(), gpsTracker.getLongitude());
                }
            }
        });

    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        super.onTaskRemoved(rootIntent);
        gpsTracker.stopUsingGPS();
        this.stopSelf();
        handler.removeCallbacks(runnable);
    }

    @Override
    public void onDestroy() {
        if (gpsTracker != null)
            gpsTracker.stopUsingGPS();
        this.stopSelf();
        handler.removeCallbacks(runnable);
        super.onDestroy();
    }
}
