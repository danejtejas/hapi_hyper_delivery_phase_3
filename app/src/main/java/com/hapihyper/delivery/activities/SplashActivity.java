package com.hapihyper.delivery.activities;

import static androidx.core.content.ContentProviderCompat.requireContext;

import static com.google.gson.internal.$Gson$Types.arrayOf;

import android.Manifest;
import android.app.AlertDialog;
import android.app.NotificationManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.PackageManager.NameNotFoundException;
import android.content.pm.Signature;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.util.Base64;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.hapihyper.delivery.BaseActivity;
import com.hapihyper.delivery.R;
import com.hapihyper.delivery.ServiceUpdateLocation;
import com.hapihyper.delivery.config.Constant;
import com.hapihyper.delivery.config.GlobalValue;
import com.hapihyper.delivery.config.PreferencesManager;
import com.hapihyper.delivery.modelmanager.ModelManager;
import com.hapihyper.delivery.modelmanager.ModelManagerListener;
import com.hapihyper.delivery.modelmanager.ParseJsonUtil;
import com.hapihyper.delivery.object.CarType;
import com.hapihyper.delivery.object.RequestObj;
import com.hapihyper.delivery.object.SettingObj;
import com.hapihyper.delivery.service.GPSTracker;
import com.hapihyper.delivery.utility.NetworkUtil;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Locale;

public class SplashActivity extends BaseActivity {

    private final int SPLASH_DISPLAY_LENGHT = 1000;
    public static final int REQUEST_LOCATION = 101;
    Locale myLocale;
    private GPSTracker gps;

    public static final int NOTIFICATION_REQUEST_CODE = 102;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Start a fallback timer (e.g., 10 seconds)
        new Handler().postDelayed(() -> {
            // If we're still in SplashActivity (i.e., no transition happened yet), force a transition.
            if (!isFinishing()) {
                Log.d("SplashActivity", "Fallback timer triggered. Moving to next screen.");
                processNextScreen();
            }
        }, 10000); // 10,000 milliseconds = 10 seconds
        // End a fallback timer

        if (ContextCompat.checkSelfPermission(context,
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            requestLocationPermission();
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
                        PackageManager.PERMISSION_GRANTED
                ) {
                    ActivityCompat.requestPermissions(this,
                            new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                            NOTIFICATION_REQUEST_CODE);
                }
            } else {
                getAppKeyHash();
                if (preferencesManager.driverIsOnline()) {
                    Intent intent1 = new Intent(this, ServiceUpdateLocation.class);
                    startService(intent1);
                }

                NetworkUtil.enableStrictMode();
                getLanguage();
                /* CLEAR PUSH NOTIFICATION */
                NotificationManager notifManager = (NotificationManager) context
                        .getSystemService(Context.NOTIFICATION_SERVICE);
                notifManager.cancelAll();
                /*Check network & GPS*/
                gps = new GPSTracker(this);
                checkBaseCondition();
            }
        }
    }


    boolean isInside = false;
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case REQUEST_LOCATION: {
                // If request is cancelled, the result arrays are empty.
                if (grantResults.length > 0
                        && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // permission was granted, yay! Do the
                    // contacts-related task you need to do.
                    getAppKeyHash();

                    if (preferencesManager.driverIsOnline()) {
                        Intent intent1 = new Intent(this, ServiceUpdateLocation.class);
                        startService(intent1);
                    }

                    NetworkUtil.enableStrictMode();
                    getLanguage();
                    NotificationManager notifManager = (NotificationManager) context
                            .getSystemService(Context.NOTIFICATION_SERVICE);
                    notifManager.cancelAll();
                    /*Check network & GPS*/
                    gps = new GPSTracker(this);
                    checkBaseCondition();
                } else {

                    if (!isInside) {
                        if (count >= 1) {
                            isInside = true;
                            if (!ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.ACCESS_FINE_LOCATION)) {
                                // Permission was denied with "Don't ask again", show the settings dialog
                                new AlertDialog.Builder(context)
                                        .setTitle("Location Permission Needed")
                                        .setMessage("Please enable location permission in settings to use this feature.")
                                        .setPositiveButton("Go to Settings", (dialog, which) -> {
                                            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                                            intent.setData(Uri.fromParts("package", context.getPackageName(), null));
                                            context.startActivity(intent);
                                        })
                                        .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                                        .show();
                            }
                        }
                    }
                    Toast.makeText(this, "We need location permission to use this app", Toast.LENGTH_SHORT).show();
                    requestLocationPermission();
                }
                return;
            }
            case NOTIFICATION_REQUEST_CODE:{
                if (grantResults.length > 0
                        && grantResults[0] == PackageManager.PERMISSION_DENIED) {
                    ActivityCompat.requestPermissions(this,
                            new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                            NOTIFICATION_REQUEST_CODE);
                }
            }
        }
    }

    int count =0;
    private void requestLocationPermission() {
            count++;
            ActivityCompat.requestPermissions(SplashActivity.this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQUEST_LOCATION);
    }

    public void getLanguage() {
        if (PreferencesManager.getInstance(context).isChinase()) {
            myLocale = new Locale("zh");
            PreferencesManager.getInstance(context).setIsChinese();
        } else {
            myLocale = new Locale("en");
            PreferencesManager.getInstance(context).setIsEnglish();
        }
        Locale.setDefault(myLocale);
        Configuration config = new Configuration();
        config.locale = myLocale;
        getBaseContext().getResources().updateConfiguration(config,
                getBaseContext().getResources().getDisplayMetrics());
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    private void checkBaseCondition() {
        if (NetworkUtil.checkNetworkAvailable(this)) {

            if (!gps.canGetLocation()) {
                gps.showSettingsAlert();
            } else {
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        processNextScreen();
                    }
                }, SPLASH_DISPLAY_LENGHT);
            }
        } else {
            showWifiSetting(this);
        }
    }

    public void showWifiSetting(final Context act) {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(act);

        // Setting Dialog Title
        alertDialog.setTitle("Wifi is settings");

        // Setting Dialog Message
        alertDialog
                .setMessage("Wifi is not enabled. Do you want to go to settings menu?");

        // On pressing Settings button
        alertDialog.setPositiveButton("Settings",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        Intent intent = new Intent(
                                Settings.ACTION_SETTINGS);
                        act.startActivity(intent);
                        dialog.dismiss();
                    }
                });

        alertDialog.setNegativeButton("Cancel",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.cancel();
                    }
                });

        alertDialog.show();
    }


    private void processNextScreen() {
        // Check user login or not
        if ((preferencesManager.isAlreadyLogin())) {
            firstLogin();
        } else {
            if (preferencesManager.getIntroduction()) {
                gotoActivity(LoginActivity.class);
                finish();
            } else {
                gotoActivity(IntroActivity.class);
                finish();
            }

        }
    }

    public void firstLogin() {
        generalSettings();
    }

    public void generalSettings() {
        ModelManager.getGeneralSettings(preferencesManager.getToken(),
                self, true, new ModelManagerListener() {
                    @Override
                    public void onSuccess(String json) {
                        if (ParseJsonUtil.isSuccess(json)) {
                            SettingObj settingObj = ParseJsonUtil.getGeneralSettings(json);
                            ArrayList<CarType> listCarTypes = new ArrayList<CarType>();
                            listCarTypes.addAll(ParseJsonUtil.parseListCarTypes(json));
                            GlobalValue.getInstance().setListCarTypes(listCarTypes);
                            preferencesManager.setDataSetting(settingObj);
                            ModelManager.showInfoProfile(PreferencesManager.getInstance(self)
                                    .getToken(), self, true, new ModelManagerListener() {
                                @Override
                                public void onSuccess(String json) {
                                    Log.e("data", "data image:" + ParseJsonUtil.parseInfoProfile(json).getLinkImage());
                                    globalValue.setUser(ParseJsonUtil.parseInfoProfile(json));
                                    if (globalValue.getUser() != null && globalValue.getUser().getIsActive() != null && globalValue.getUser().getIsActive().equals("1")) {
                                        if (ParseJsonUtil.isSuccess(json)) {
                                            if (ParseJsonUtil.isDriverFromSplash(json)) {
                                                preferencesManager.setIsDriver();
                                                // If is driver check active or not
                                                if (ParseJsonUtil.driverIsActiveFromSplash(json)) {
                                                    preferencesManager.setDriverIsActive();
                                                } else {
                                                    preferencesManager.setDriverIsUnActive();
                                                }
                                            } else {
                                                preferencesManager.setIsUser();
                                            }

                                            // Check is normal user or driver user
                                            if (preferencesManager.isDriver()) {
                                                checkDriverOnline();
                                            } else {
                                                checkUserWithOutApi();
                                            }
                                        } else {
                                            PreferencesManager.getInstance(context).setLogout();
                                            gotoActivity(LoginActivity.class);
                                            finish();
                                        }
                                    } else {
                                        showToastMessage(getString(R.string.msgAccountInActive));
                                        PreferencesManager.getInstance(context).setLogout();
                                        gotoActivity(LoginActivity.class);
                                        finish();
                                    }

                                }

                                @Override
                                public void onError() {
                                    PreferencesManager.getInstance(context).setLogout();
                                    gotoActivity(LoginActivity.class);
                                    finish();
                                }
                            });
                        } else {
                            PreferencesManager.getInstance(context).setLogout();
                            gotoActivity(LoginActivity.class);
                            finish();
                        }
                    }

                    @Override
                    public void onError() {
                        PreferencesManager.getInstance(context).setLogout();
                        gotoActivity(LoginActivity.class);
                        finish();
                    }
                });
    }

    public void checkUserWithOutApi() {
        Log.e("token check", "token check:" + preferencesManager.getToken());
        ModelManager.showMyRequestForUser(preferencesManager.getToken(), self,
                true, new ModelManagerListener() {
                    @Override
                    public void onSuccess(String json) {
                        Log.e("json data", "json data checkUserWithOutApi:" + json);
                        if (ParseJsonUtil.isSuccess(json)) {
                            if (ParseJsonUtil.parseMyRequest(json).size() > 0) {
                                ArrayList<RequestObj> myData = ParseJsonUtil.parseMyRequest(json);
                                preferencesManager.setCurrentOrderId(myData.get(0).getId());
                                preferencesManager.setStartWithOutMain(true);
                                gotoActivity(WaitDriverConfirmActivity.class);
                                finish();
                            } else {
                                checkUserInTrip();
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

    public void checkDriverOnline() {
        if (globalValue.getUser().getDriverObj().getIsOnline()
                .equals(Constant.STATUS_IDLE)) {
            if (globalValue.getUser().getDriverObj().getStatus()
                    .equals(Constant.STATUS_IDLE)) {
                ModelManager.showTripHistory(PreferencesManager.getInstance(self)
                        .getToken(), "1", self, true, new ModelManagerListener() {
                    @Override
                    public void onSuccess(String json) {
                        if (ParseJsonUtil.isSuccess(json)) {
                            String status = ParseJsonUtil.parseTripStatus(json);
                            String passengerRate = ParseJsonUtil.parseTripPassengerRate(json);
                            String isWaitDriverConfirm = ParseJsonUtil.pareWaitDriverConfirm(json);
                            if (isWaitDriverConfirm.equals(Constant.TRIP_WAIT_DRIVER_NOTCONFIRM)) {
                                Intent intent = new Intent(SplashActivity.this, Ac_ConfirmPayByCash.class);
                                intent.putExtra(Constant.TRIP_ID, ParseJsonUtil.parseTripId(json));
                                startActivity(intent);
                            } else {
                                if (globalValue.getUser().getDriverObj().getStatus()
                                        .equals(Constant.STATUS_IDLE)) {
                                    countMyRequest();
                                } else {
                                    switch (status) {
                                        case Constant.TRIP_STATUS_PENDING_PAYMENT:
                                            Log.e("driverRate", "driverRate:" + passengerRate);
                                            if (passengerRate != null && !passengerRate.equals("")) {
                                                countMyRequest();
                                            } else {
                                                preferencesManager.setStartWithOutMain(true);
                                                gotoActivity(RatingPassengerActivity.class);
                                                finish();
                                            }
                                            break;
                                        case Constant.TRIP_STATUS_FINISH:
                                            Log.e("driverRate", "driverRate:" + passengerRate);
                                            if (passengerRate != null && !passengerRate.equals("")) {
                                                countMyRequest();
                                            } else {
                                                preferencesManager.setStartWithOutMain(true);
                                                gotoActivity(RatingPassengerActivity.class);
                                                finish();
                                            }
                                            break;
                                        default:
                                            countMyRequest();
                                            break;
                                    }
                                }
                            }
                        } else {
                            showToastMessage(ParseJsonUtil.getMessage(json));
                        }
                    }

                    @Override
                    public void onError() {
                        countMyRequest();
                    }
                });
            } else {
                if (globalValue.getUser().getDriverObj().getStatus()
                        .equals(Constant.STATUS_BUSY)) {
                    Log.e("driverRate", "driverRate busy");
                    checkDriverInTrip();
                }
            }
        } else {
            checkUserWithOutApi();
        }

    }

    private void checkDriverInTrip() {
        ModelManager.showTripHistory(PreferencesManager.getInstance(self)
                .getToken(), "1", self, true, new ModelManagerListener() {
            @Override
            public void onSuccess(String json) {
                Log.e("json data", "json data in trip:" + json);
                if (ParseJsonUtil.isSuccess(json)) {
                    String status = ParseJsonUtil.parseTripStatus(json);
                    String passengerRate = ParseJsonUtil.parseTripPassengerRate(json);
                    preferencesManager.setCurrentOrderId(ParseJsonUtil
                            .parseTripId(json));
                    switch (status) {
                        case Constant.TRIP_STATUS_APPROACHING:
                            preferencesManager.setStartWithOutMain(true);
                            gotoActivity(ShowPassengerActivity.class);
                            finish();
                            break;
                        case Constant.TRIP_STATUS_IN_PROGRESS:
                            preferencesManager.setDriverStartTrip(true);
                            preferencesManager.setStartWithOutMain(true);
                            gotoActivity(StartTripForDriverActivity.class);
                            finish();
                            break;
                        case Constant.STATUS_ARRIVED_A:
                            preferencesManager.setStartWithOutMain(true);
                            gotoActivity(StartTripForDriverActivity.class);
                            finish();
                            break;
                        case Constant.STATUS_ARRIVED_B:
                            preferencesManager.setStartWithOutMain(true);
                            gotoActivity(StartTripForDriverActivity.class);
                            finish();
                            break;
                        case Constant.STATUS_START_TASK:
                            preferencesManager.setStartWithOutMain(true);
                            gotoActivity(StartTripForDriverActivity.class);
                            finish();
                            break;
                        case Constant.TRIP_STATUS_PENDING_PAYMENT:
                            Log.e("passengerRate", "passengerRate:" + passengerRate);
                            if (passengerRate != null && !passengerRate.equals("")) {
                                if (preferencesManager.driverIsOnline()) {
                                    gotoActivity(RequestPassengerActivity.class);
                                    finish();
                                } else {
                                    gotoActivity(MainActivity.class);
                                    finish();
                                }

                            } else {
                                preferencesManager.setStartWithOutMain(true);
                                gotoActivity(RatingPassengerActivity.class);
                                finish();
                            }
                            break;
                        case Constant.TRIP_STATUS_FINISH:
                            Log.e("passengerRate", "passengerRate finish:" + passengerRate);
                            if (passengerRate != null && !passengerRate.equals("")) {
                                if (preferencesManager.driverIsOnline()) {
                                    gotoActivity(RequestPassengerActivity.class);
                                    finish();
                                } else {
                                    gotoActivity(MainActivity.class);
                                    finish();
                                }
                            } else {
                                preferencesManager.setStartWithOutMain(true);
                                gotoActivity(RatingPassengerActivity.class);
                                finish();
                            }
                            break;
                        default:
                            if (globalValue.getUser() != null && globalValue.getUser().getPhone() != null && !globalValue.getUser().getPhone().equals("")) {
                                gotoActivity(MainActivity.class);
                                finish();
                            } else {
                                gotoActivity(EditProfileFirstActivity.class);
                                finish();
                            }
                            break;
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

    private void checkUserInTrip() {
        ModelManager.showTripHistory(PreferencesManager.getInstance(self)
                .getToken(), "1", self, true, new ModelManagerListener() {
            @Override
            public void onSuccess(String json) {

                if (ParseJsonUtil.isSuccess(json)) {
                    String status = ParseJsonUtil.parseTripStatus(json);
                    String driverRate = ParseJsonUtil.parseTripDriverRate(json);
                    Log.e("status", "status:" + status);
                    String isWaitDriverConfirm = ParseJsonUtil.pareWaitDriverConfirm(json);
                    preferencesManager.setCurrentOrderId(ParseJsonUtil
                            .parseTripId(json));
                    if (isWaitDriverConfirm.equals(Constant.TRIP_WAIT_DRIVER_NOTCONFIRM)) {
                        preferencesManager.setPassengerCurrentScreen("");
                        gotoActivity(MainActivity.class);
                        finish();
                    } else {
                        switch (status) {
                            case Constant.TRIP_STATUS_APPROACHING:
                                preferencesManager.setStartWithOutMain(true);
                                gotoActivity(ConfirmActivity.class);
                                finish();
                                break;
                            case Constant.STATUS_ARRIVED_A:
                                preferencesManager.setStartWithOutMain(true);
                                Log.e("arrived", "arrived a");
                                preferencesManager.getPassengerCurrentScreen().equals(
                                        "ConfirmActivity");
                                gotoActivity(ConfirmActivity.class);
                                finish();
                                break;
                            case Constant.TRIP_STATUS_IN_PROGRESS:
                                preferencesManager.setStartWithOutMain(true);
                                Log.e("status", "status 2");
                                gotoActivity(StartTripForPassengerActivity.class);
                                finish();
                                break;
                            case Constant.STATUS_ARRIVED_B:
                                preferencesManager.setStartWithOutMain(true);
                                gotoActivity(StartTripForPassengerActivity.class);
                                finish();
                                break;
                            case Constant.STATUS_START_TASK:
                                preferencesManager.setStartWithOutMain(true);
                                gotoActivity(StartTripForPassengerActivity.class);
                                finish();
                                break;
                            case Constant.TRIP_STATUS_PENDING_PAYMENT:
                                Log.e("driverRate", "driverRate:" + driverRate);
                                if (driverRate != null && !driverRate.equals("")) {
                                    preferencesManager.setPassengerCurrentScreen("");
                                    gotoActivity(MainActivity.class);
                                    finish();
                                } else {
                                    preferencesManager.setStartWithOutMain(true);
                                    gotoActivity(RateDriverActivity.class);
                                    finish();
                                }
                                break;
                            default:
                                preferencesManager.setPassengerCurrentScreen("");
                                gotoActivity(MainActivity.class);
                                finish();
                                break;
                        }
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

    private void countMyRequest() {
        ModelManager.showMyRequest(preferencesManager.getToken(), self, true,
                new ModelManagerListener() {
                    @Override
                    public void onSuccess(String json) {
                        if (ParseJsonUtil.isSuccess(json)) {
                            if (ParseJsonUtil.parseMyRequest(json).size() > 0) {
                                preferencesManager.setStartWithOutMain(true);
                                gotoActivity(RequestPassengerActivity.class);
                                finish();
                            } else {
                                preferencesManager.setStartWithOutMain(true);
                                gotoActivity(RequestPassengerActivity.class);
                                finish();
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

    private void getAppKeyHash() {
        try {
            PackageInfo info = getPackageManager().getPackageInfo(
                    getPackageName(), PackageManager.GET_SIGNATURES);
            for (Signature signature : info.signatures) {
                MessageDigest md;

                md = MessageDigest.getInstance("SHA");
                md.update(signature.toByteArray());
                String something = new String(Base64.encode(md.digest(), 0));
                Log.d("Hash key", "HASH KEY : " + something);
            }
        } catch (NameNotFoundException e1) {
            // TODO Auto-generated catch block
        } catch (NoSuchAlgorithmException e) {
            // TODO Auto-generated catch block
        } catch (Exception e) {
        }

    }
}
