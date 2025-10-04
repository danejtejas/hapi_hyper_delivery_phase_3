package com.hapihyper.delivery.activities;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Paint;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.EditText;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.FirebaseApp;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.hapihyper.delivery.BaseActivity;
import com.hapihyper.delivery.R;
import com.hapihyper.delivery.config.PreferencesManager;
import com.hapihyper.delivery.fcm.MyGcmSharedPrefrences;
import com.hapihyper.delivery.modelmanager.ModelManager;
import com.hapihyper.delivery.modelmanager.ModelManagerListener;
import com.hapihyper.delivery.modelmanager.ParseJsonUtil;
import com.hapihyper.delivery.object.User;
import com.hapihyper.delivery.service.GPSTracker;
import com.hapihyper.delivery.social.facebook.FbUser;
import com.hapihyper.delivery.social.googleplus.GUser;
import com.hapihyper.delivery.social.googleplus.GooglePlusManager;
import com.hapihyper.delivery.widget.TextViewFontAwesome;

public class LoginActivity extends BaseActivity implements /*FaceBookManager.ICallbackLoginFacebook,*/ GooglePlusManager.ICallbackGoogleLogin {

    // ======= FOR THIS ACTIVITY ===========
    // Logcat tag
    private static final String TAG = "LoginActivity";
    private static final String TYPE_FACEBOOK = "0";
    private static final String TYPE_GOOGLEPLUS = "1";
    private String loginType = "";

    // ======= LOGIN BY FACEBOOK ===========

    RelativeLayout btnLoginFacebook, btnLoginGoogle;
    private boolean mIntentInProgress;
    public static final String MY_PREFS_NAME = "LinkApp";

    // Profile pic image size in pixels
    private static final int PROFILE_PIC_SIZE = 400;
    private TextViewFontAwesome txtRegister, txtForgotPassword, txtLogin;
    private EditText txtUsername, txtPassword;

    public GooglePlusManager googlePlusManager;
    private GPSTracker gps;
    private double latitude = 0, longitude = 0;

    String gcmId = "";


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //FaceBookManager.initSdk(self);
        googlePlusManager = new GooglePlusManager(self, this);
        // signOutFromGplus();


        setContentView(R.layout.layout_login);
        gps = new GPSTracker(this);

        FirebaseApp.initializeApp(this);
        FirebaseMessaging.getInstance().getToken().addOnSuccessListener(new OnSuccessListener<String>() {
            @Override
            public void onSuccess(String s) {
                gcmId = s;
                Log.e("TOKEN", "onSuccess: "+s);
            }
        });
        /*FirebaseInstanceId.getInstance().getInstanceId().addOnSuccessListener(new OnSuccessListener<InstanceIdResult>() {
            @Override
            public void onSuccess(InstanceIdResult instanceIdResult) {
                gcmId = instanceIdResult.getToken();
                MyGcmSharedPrefrences.saveToken(LoginActivity.this, instanceIdResult.getToken());
                Log.e("fcm_token", instanceIdResult.getToken());
            }
        });*/
        initView();
        initControl();

        context = this;
        LocalBroadcastManager.getInstance(this).registerReceiver(
                mMessageReceiver, new IntentFilter("custom-event-name"));
    }

    // ======= GET VIEW ===========
    private void initView() {
    //    btnLoginFacebook = (RelativeLayout) findViewById(R.id.btnLoginFacebook);
        btnLoginGoogle = (RelativeLayout) findViewById(R.id.btnLoginGoogle);
        txtRegister = (TextViewFontAwesome) findViewById(R.id.txtRegister);
        txtForgotPassword = (TextViewFontAwesome) findViewById(R.id.txtForgotPassword);
        txtLogin = (TextViewFontAwesome) findViewById(R.id.txtLogin);
        txtUsername = (EditText) findViewById(R.id.txtUsername);
        txtPassword = (EditText) findViewById(R.id.txtPassword);
        txtForgotPassword.setPaintFlags(txtForgotPassword.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
    }

    private void initControl() {
        // if (!GlobalValue.DEMO_STATUS) {
      /*  btnLoginFacebook.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loginType = TYPE_FACEBOOK;
                //loginFacebook();
            }
        });*/

        btnLoginGoogle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loginType = TYPE_GOOGLEPLUS;
                googlePlusManager.login();
            }
        });

//        } else {
//            btnLoginFacebook.setBackgroundResource(R.drawable.login_driver);
//            btnLoginGoogle.setBackgroundResource(R.drawable.login_passenger);
//            btnLoginFacebook.setOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View v) {
//                    login("nxhars@gmail.com", "Vin Diesel", "male", "https://lh6.googleusercontent.com/-TGQ6hweCZpk/AAAAAAAAAAI/AAAAAAAAAJ0/8IbXpKGLcUg/photo.jpg");
//                }
//            });
//            btnLoginGoogle.setOnClickListener(new View.OnClickListener() {
//                @Override
//                public void onClick(View v) {
//                    login("fruity.hieunx@gmail.com", "Christ Ho", "male", "https://graph.facebook.com/162035877492930/picture?type=large");
//                }
//            });
//        }
        txtRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, SignUpActivity.class);
                startActivity(intent);
            }
        });
        txtLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (gps.canGetLocation()) {
                    String imei = "123456";
                    latitude = gps.getLatitude();
                    longitude = gps.getLongitude();
                    Log.d("FCM_ID", "onClick: "+gcmId);
                    if (gcmId.equals(""))
                        gcmId = MyGcmSharedPrefrences.getToken(LoginActivity.this);
                    if (validate()) {
                        loginAccount(txtUsername.getText().toString(), txtPassword.getText().toString(), gcmId, imei, "1", latitude, longitude);
                    }
                }
            }
        });
        txtForgotPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDialogForgot();
            }
        });
    }

    public void showDialogForgot() {
        final Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_forgot_password);
        TextViewFontAwesome txtCancel = (TextViewFontAwesome) dialog.findViewById(R.id.txtCancel);
        TextViewFontAwesome txtSend = (TextViewFontAwesome) dialog.findViewById(R.id.txtSend);
        final EditText txtUsernameDialog = (EditText) dialog.findViewById(R.id.txtUsername);
        txtSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!txtUsernameDialog.getText().toString().equals("")) {
                    sendDataForgot(txtUsernameDialog.getText().toString());
                } else {
                    Toast.makeText(LoginActivity.this, getString(R.string.message_please_enter_full_information), Toast.LENGTH_SHORT).show();
                }
                dialog.dismiss();
            }
        });
        txtCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    public void sendDataForgot(String email) {
        ModelManager.forgotPassword(this, email, true, new ModelManagerListener() {
            @Override
            public void onError() {

            }

            @Override
            public void onSuccess(String json) {
                if (ParseJsonUtil.isSuccess(json)) {
                    Toast.makeText(LoginActivity.this, ParseJsonUtil.getMessage(json), Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(LoginActivity.this, ParseJsonUtil.getMessage(json), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    public boolean validate() {
        if (txtUsername.getText().toString().equals("")) {
            txtUsername.requestFocus();
            Toast.makeText(LoginActivity.this, getString(R.string.message_email), Toast.LENGTH_SHORT).show();
            return false;
        }
        if (txtPassword.getText().toString().equals("")) {
            txtPassword.requestFocus();
            Toast.makeText(LoginActivity.this, getString(R.string.message_password), Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    public void loginAccount(final String email, final String password, final String gcm_id, final String ime, final String type, final double lat, final double longitude) {
        ModelManager.loginAccount(this, email, password, gcm_id, ime, type, lat, longitude, true, new ModelManagerListener() {
            @Override
            public void onError() {
                Toast.makeText(LoginActivity.this, getString(R.string.message_have_some_error), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onSuccess(String json) {
                if (ParseJsonUtil.isSuccess(json)) {
                    Log.e("json", json);
                    // Check is user or driver
                    preferencesManager.setEmailId(email);
                    if (ParseJsonUtil.isDriverFromLogin(json)) {
                        preferencesManager.setIsDriver();
                        // If is driver check active or not
                        if (ParseJsonUtil.driverIsActive(json)) {
                            preferencesManager.setDriverIsActive();
                        } else {
                            preferencesManager.setDriverIsUnActive();
                        }
                    } else {
                        preferencesManager.setIsUser();
                    }

                    // Set Login
                    preferencesManager.setLogin();
                    // Set Token
                    preferencesManager.setToken(ParseJsonUtil
                            .getTokenFromLogin(json));
                    // Set User Id
                    preferencesManager.setUserID(ParseJsonUtil
                            .getIdFromLogin(json));
                    // gotoActivity(MainActivity.class);
                    gotoActivity(SplashActivity.class);
                    finish();
                } else {
                    Toast.makeText(LoginActivity.this, ParseJsonUtil.getMessage(json), Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
    // ======= LOGIN BY FACEBOOK ===========

    // Call login Facebook
    /*private void loginFacebook() {
        FaceBookManager.login(LoginActivity.this, this);
    }*/


    private void getUserFacebookData(final User user) {
        ModelManager.checkEmailLogin(user.getEmail(),
                context, true, new ModelManagerListener() {

                    @Override
                    public void onSuccess(String json) {
                        if (ParseJsonUtil
                                .isSuccessData(json)) {
                            Log.e("Login", "Email chua online");
                            String token = preferencesManager.getToken();
                            Log.e("token", token);
                            login(user.getEmail(), user.getFullName(), user.getGender(), user.getLinkImage());
                        } else {
                            Log.e("Login", "Email da online");
                            String token = preferencesManager.getToken();
                            Log.e("token", token);
                            ModelManager.checkTokenLogin(token, context, true, new ModelManagerListener() {

                                @Override
                                public void onSuccess(
                                        String json) {
                                    if (ParseJsonUtil.isSuccessData(json)) {
                                        Log.e("token", "token pass");
                                    } else {
                                        if (preferencesManager.isAlreadyLogin()) {
                                            preferencesManager.setLogout();
                                            logout();
                                        } else {
                                            login(user.getEmail(), user.getFullName(), user.getGender(), user.getLinkImage());
                                        }

                                    }

                                }

                                @Override
                                public void onError() {

                                }
                            });
                        }
                    }

                    @Override
                    public void onError() {
                        Log.e("Login", "Email online");
                    }
                });

    }
    // dialog login

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.app_name)
                .setMessage(R.string.msg_logout)
                .setPositiveButton(getString(R.string.yes),
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface arg0, int arg1) {
                                logout();
                            }
                        }).setNegativeButton(getString(R.string.no), null)
                .create().show();
    }

    private void logout() {
        ModelManager.logout(PreferencesManager.getInstance(context).getToken(),
                this, true, new ModelManagerListener() {
                    @Override
                    public void onSuccess(String json) {

                        if (ParseJsonUtil.isSuccess(json)) {
                            logoutApp();

                        } else {
                            logoutApp();
                        }
                    }

                    @Override
                    public void onError() {

                        showToastMessage(R.string.message_have_some_error);
                    }
                });
    }

    private void logoutApp() {
        PreferencesManager.getInstance(context).setLogout();
        finish();
        gotoActivity(LoginActivity.class);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_right);
    }

    // end

    private BroadcastReceiver mMessageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            // TODO Auto-generated method stub
            String message = intent.getStringExtra("message");
            Log.d("receiver", "Got message: " + message);
            showToastMessage(message);
        }
    };

    @Override
    protected void onDestroy() {
        // Unregister since the activity is about to be closed.
        LocalBroadcastManager.getInstance(this).unregisterReceiver(
                mMessageReceiver);
        gps.stopUsingGPS();
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        // TODO Auto-generated method stub
        showQuitDialog();
    }

    private void showQuitDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.app_name)
                .setMessage(R.string.msg_quit_app)
                .setPositiveButton(getString(R.string.yes),
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface arg0, int arg1) {
                                finish();
                                overridePendingTransition(
                                        R.anim.slide_in_right,
                                        R.anim.slide_out_right);
                            }
                        }).setNegativeButton(getString(R.string.no), null)
                .create().show();
    }

    // ======= LOGIN BY GOOGLE PLUS ===========
    @Override
    public void onActivityResult(int requestCode, int responseCode,
                                 android.content.Intent data) {
        super.onActivityResult(requestCode, responseCode, data);
       /* if (loginType.equals(TYPE_FACEBOOK)) {
            // For Facebook
            //FaceBookManager.onActivityResult(requestCode, responseCode, data);
        } *///else {
            if (loginType.equals(TYPE_GOOGLEPLUS)) {
                googlePlusManager.onActivityResult(requestCode, responseCode,data);
            }
        }
    //}

    //getProfileInformation();

    protected void onStart() {
        super.onStart();
        // mGoogleApiClient.connect();
    }

    protected void onStop() {
        super.onStop();
//        if (mGoogleApiClient.isConnected()) {
//            mGoogleApiClient.disconnect();
//        }
    }

    // =============================

    // ========= LOGIN TO SERVER =========
    public void login(final String email, final String name, String gender, final String image) {
//        TelephonyManager telephonyManager = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);
//        String ime = telephonyManager.getDeviceId();

//        if (gender.equals("0") || gender.equals("male")) {
//            gender = "Male";
//        } else {
//            if (gender.equals("1") || gender.equals("female")) {
//                gender = "Female";
//            }
//        }


        if (gps.canGetLocation() == false) {
            gps.showSettingsAlert();
            showToastMessage(R.string.message_wait_for_location);
        } else {
            String lat = gps.getLatitude() + "";
            String lng = gps.getLongitude() + "";
            final String genderData = "";

            Log.d("FCM_ID", "onClick: "+gcmId);
            if (gcmId.equals("")) {
                if (!MyGcmSharedPrefrences.getToken(this).equals("")) {
                    gcmId = MyGcmSharedPrefrences.getToken(this);
                    Log.e("fcm_token_", gcmId);
                }
            }
            String imei = "12345678";
            Log.e("lat long", "lat long:" + lat + "-" + lng);
            ModelManager.login(gcmId, email, imei, lat, lng, name,
                    genderData, image, this, true, new ModelManagerListener() {
                        @Override
                        public void onSuccess(String json) {

                            if (ParseJsonUtil.isSuccess(json)) {
                                // Check is user or driver
                                if (ParseJsonUtil.isDriverFromLogin(json)) {
                                    preferencesManager.setIsDriver();
                                    // If is driver check active or not
                                    if (ParseJsonUtil.driverIsActive(json)) {
                                        preferencesManager.setDriverIsActive();
                                    } else {
                                        preferencesManager.setDriverIsUnActive();
                                    }
                                } else {
                                    preferencesManager.setIsUser();
                                }

                                // Set Login
                                preferencesManager.setLogin();
                                // Set Token
                                preferencesManager.setToken(ParseJsonUtil.getTokenFromLogin(json));
                                // Set User Id
                                preferencesManager.setUserID(ParseJsonUtil.getIdFromLogin(json));
                                // gotoActivity(MainActivity.class);
                                gotoActivity(SplashActivity.class);
                                finish();
                            } else {
                                if (ParseJsonUtil.getIsActiveAsDriver(json).equals("1")) {
                                    login(email, name, genderData, image);
                                }
                                showToastMessage(ParseJsonUtil.getMessage(json));
                            }
                        }

                        @Override
                        public void onError() {
                            showToastMessage(R.string.message_have_some_error);
                        }
                    });
        }

    }

    /*@Override
    public void onLoginFbSuccess(FbUser user) {
        getUserFacebookData(user.toUser());
    }*/

   /* @Override
    public void onLoginFbError() {
        showToastMessage(R.string.cannot_login_by_facebook);
    }
*/
   /* @Override
    public void onLoginFBnoEmailPublic() {
        showToastMessage(R.string.lbl_login_fail_facebook_hidden_email);
    }*/

    /*@Override
    public void onLoginFBLoginOrtherUser() {
        showToastMessage(R.string.lbl_login_orther_user);
    }
*/
    @Override
    public void onLoginGgSuccess(GUser user) {
        preferencesManager.setEmailId(user.getEmail());
        login(user.getEmail(), user.getFullname(), user.getGender() + "", user.getAvatar());
    }

    @Override
    public void onLoginGgError() {
        showToastMessage(R.string.cannot_login_by_google);
    }
}
