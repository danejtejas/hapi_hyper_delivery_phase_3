package com.hapihyper.delivery.fcm;

import static android.app.Notification.DEFAULT_SOUND;
import static android.app.Notification.DEFAULT_VIBRATE;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.AudioAttributes;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Vibrator;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import android.util.Log;
import android.widget.Toast;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.hapihyper.delivery.R;
import com.hapihyper.delivery.activities.Ac_ConfirmPayByCash;
import com.hapihyper.delivery.activities.ConfirmActivity;
import com.hapihyper.delivery.activities.SplashActivity;
import com.hapihyper.delivery.activities.StartTripForPassengerActivity;
import com.hapihyper.delivery.activities.WaitDriverConfirmActivity;
import com.hapihyper.delivery.config.Constant;
import com.hapihyper.delivery.config.GlobalValue;
import com.hapihyper.delivery.config.PreferencesManager;
import com.hapihyper.delivery.object.CurrentOrder;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Map;
import java.util.Random;

public class MyFirebaseMessagingService extends FirebaseMessagingService {
    private final String TAG = "GCMIntentService";
    public static final String KEY_DATA = "data";
    public static final String KEY_BODY = "body";
    public static final String KEY_ACTION = "action";
    public static final String KEY_STATUS = "KEY_STATUS";
    private static int NOTIFICATION_ID = 0;
    private static int REQUEST_CODE = 0;
    private PreferencesManager preferencesManager = PreferencesManager
            .getInstance(this);

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);

        Map<String, String> data = remoteMessage.getData();
        Log.d("FCM", data.toString());

        processReciverPush(this, remoteMessage);


    }

    /*@Override
    public void onNewToken(String token) {
        super.onNewToken(token);
        Log.d(TAG, "Refreshed token: " + token);

        saveToken(token);
    }*/

    private void saveToken(String token) {
        if (!MyGcmSharedPrefrences.getToken(this).equals(token)) {
            MyGcmSharedPrefrences.saveToken(MyFirebaseMessagingService.this, token);
        }
    }

    private void processReciverPush(Context context, RemoteMessage remoteMessage) {
        String action = remoteMessage.getData().get(KEY_ACTION);
        Log.d("FCM", action);
        String status = "";
        if (null == action) {
            return;
        }
        switch (action) {
            // Done
            case Constant.ACTION_PASSENGER_CREATE_REQUEST:
                //if (preferencesManager.isDriver()) {
                processCreateRequest(context, remoteMessage);
                //}
                break;
            case Constant.STATUS_ARRIVED_B:
                processTaskerArrivedB(context, remoteMessage);
                break;
            case Constant.STATUS_START_TASK:
                processTaskerStartTask(context, remoteMessage);
                break;
            case Constant.STATUS_ARRIVED_A:
                processDriverArrived(context, remoteMessage);
                break;
            case Constant.ACTION_CANCEL_TRIP:
                processCancelTrip(context, remoteMessage);
                break;
            case Constant.ACTION_PASSENGER_CANCEL_REQUEST:
                //if (preferencesManager.isDriver()
                //&& preferencesManager.getDriverCurrentScreen().equals(
                //"RequestPassengerActivity")) {
                processCancelRequest(context, remoteMessage);
                //}
                break;
            case Constant.ACTION_DRIVER_CONFIRM:
                //if (preferencesManager.isUser()
                //|| !preferencesManager.driverIsOnline()) {
                processDriverConfirm(context, remoteMessage);
                //}
                break;
            case Constant.ACTION_DRIVER_START_TRIP:
                //if (preferencesManager.isUser()
                //|| !preferencesManager.driverIsOnline()) {
                processDriverStartTrip(context, remoteMessage);
                //}
                break;
            case Constant.ACTION_DRIVER_END_TRIP:
                //if (preferencesManager.isUser()
                // || !preferencesManager.driverIsOnline()) {
                processDriverEndTrip(context, remoteMessage);
                //}
                break;
            case Constant.ACTION_APROVAL_UPDATE:
                processActionApproval(context, remoteMessage);
                break;
            case Constant.ACTION_APROVAL_REDEEM:
                processActionApproval(context, remoteMessage);
                break;
            case Constant.ACTION_APROVAL_TRANFER:
                processActionApproval(context, remoteMessage);
                break;
            case Constant.ACTION_INFORMATION:
                processInforPromotion(context, remoteMessage);
                break;
            case Constant.ACTION_DRIVER_APPROVED:
                processInforPromotion(context, remoteMessage);
                break;
//            case Constant.ACTION_DRIVER_ARRIVED:
//                processDriverArrived(context, remoteMessage);
//                break;

            case Constant.ACTION_PAY_BY_CASH:
                processActionConfirmPaidByCash(context, remoteMessage);
                break;

            case Constant.ACTION_DRIVER_CONFIRM_PAID_STATUS_CONFIRM:
                progcessConfirmPaidStatusConfirm(context, remoteMessage);
                break;
            case Constant.ACTION_DRIVER_CONFIRM_PAID_STATUS_CANCEL:
                progcessConfirmPaidStatusCancel(context, remoteMessage);
                break;

        }
    }

    private void progcessConfirmPaidStatusCancel(Context context, RemoteMessage remoteMessage) {
        boolean isShow = preferencesManager.appIsShow();
        if (isShow) {
            String msg = remoteMessage.getData().get(KEY_BODY);
            showMessage(msg);
            Log.e("push cancel", msg);
        }
    }

    public void showMessage(final String message) {
        Handler handler = new Handler(Looper.getMainLooper());

        handler.post(new Runnable() {

            @Override
            public void run() {
                Toast.makeText(getApplicationContext(), message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void progcessConfirmPaidStatusConfirm(Context context, RemoteMessage remoteMessage) {
        String msg = remoteMessage.getData().get(KEY_BODY);
//        preferencesManager.setPassengerCurrentScreen("RateDriverActivity");
        if (preferencesManager.appIsShow()) {
            /* CALL VIBRATE AND RINGTONE */
            vibratorAndRingtone();
            Intent intent = new Intent(Constant.ACTION_DRIVER_CONFIRM_PAID_STATUS_CONFIRM);
            // You can also include some extra remoteMessage.
            intent.putExtra(Constant.KEY_DATA, remoteMessage.getData().get(KEY_DATA));
            intent.putExtra(Constant.KEY_ACTION, remoteMessage.getData().get(KEY_ACTION));
            LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
        } else {
//            preferencesManager.setHaveANotifyPaidConfirm(data.getString("trip_id"), data.getString("payment_method"));
            /* CALL VIBRATE AND RINGTONE */
            /*vibratorAndRingtone();
            *//* CREATE NOTIFICATION *//*
            NotificationManager mNotificationManager = (NotificationManager) context
                    .getSystemService(Context.NOTIFICATION_SERVICE);
            String channelName = context.getString(R.string.notification_channel_name);
            Notification nNotification;
            Intent intent = new Intent(context, SplashActivity.class);
            intent.putExtra("pushNotification", true);
            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP
                    | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            PendingIntent contentIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT);


            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                int importance = NotificationManager.IMPORTANCE_HIGH;
                NotificationChannel mChannel;
                mChannel = new NotificationChannel(channelName, context.getResources().getString(R.string.app_name), importance);
                mChannel.enableVibration(true);
                AudioAttributes audioAttributes = new AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .build();
                mChannel.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), audioAttributes);
                mNotificationManager.createNotificationChannel(mChannel);
            }

            NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(
                    context, channelName)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle(context.getString(R.string.app_name))
                    .setStyle(
                            new NotificationCompat.BigTextStyle().bigText(msg))
                    .setContentText(msg)
                    .setAutoCancel(true)
                    .setPriority(NotificationCompat.PRIORITY_HIGH);

            Intent fullScreenIntent = new Intent(context, SplashActivity.class);
            PendingIntent fullScreenPendingIntent = PendingIntent.getActivity(context, 0, fullScreenIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            mBuilder.setFullScreenIntent(fullScreenPendingIntent, true);

            mBuilder.setContentIntent(contentIntent);
            nNotification = mBuilder.build();
            mNotificationManager.notify(NOTIFICATION_ID, nNotification);*/
            sendNotification("",context.getString(R.string.app_name),msg,"","");


        }
    }

    private void processActionConfirmPaidByCash(Context context, RemoteMessage remoteMessage) {
        String msg = remoteMessage.getData().get(KEY_BODY);
        preferencesManager.setTripId(remoteMessage.getData().get("trip_id"));
        if (preferencesManager.appIsShow()) {
            /* CALL VIBRATE AND RINGTONE */
            if (preferencesManager.driverIsOnline()) {
                vibratorAndRingtone();
                Intent intent = new Intent(context, Ac_ConfirmPayByCash.class);
                // You can also include some extra data.
                intent.putExtra(Constant.KEY_DATA, remoteMessage);
                intent.putExtra(Constant.TRIP_ID, remoteMessage.getData().get("trip_id"));
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            }
        } else {
//            preferencesManager.setHaveANotifyPaidConfirm(data.getString("trip_id"), data.getString("payment_method"));
//            preferencesManager.setCurrentOrderId("trip_id");
            /* CALL VIBRATE AND RINGTONE */
            /*vibratorAndRingtone();
            *//* CREATE NOTIFICATION *//*

            NotificationManager mNotificationManager = (NotificationManager) context
                    .getSystemService(Context.NOTIFICATION_SERVICE);
            String channelName = context.getString(R.string.notification_channel_name);
            Notification nNotification;
            Intent intent = new Intent(context, SplashActivity.class);
            intent.putExtra("pushNotification", true);
            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP
                    | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            PendingIntent contentIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                int importance = NotificationManager.IMPORTANCE_HIGH;
                NotificationChannel mChannel;
                mChannel = new NotificationChannel(channelName, context.getResources().getString(R.string.app_name), importance);
                mChannel.enableVibration(true);
                AudioAttributes audioAttributes = new AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .build();
                mChannel.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), audioAttributes);
                mNotificationManager.createNotificationChannel(mChannel);
            }

            NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(
                    context, channelName)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle(context.getString(R.string.app_name))
                    .setStyle(
                            new NotificationCompat.BigTextStyle().bigText(msg))
                    .setContentText(msg).setAutoCancel(true);
            mBuilder.setContentIntent(contentIntent);
            nNotification = mBuilder.build();
            mNotificationManager.notify(NOTIFICATION_ID, nNotification);*/
            sendNotification("",context.getString(R.string.app_name),msg,"","");

        }
    }


    private void processActionApproval(Context context, RemoteMessage remoteMessage) {
        String msg = remoteMessage.getData().get(KEY_BODY);
        if (preferencesManager.appIsShow()) {
            /* CALL VIBRATE AND RINGTONE */
            vibratorAndRingtone();
            Intent intent = new Intent(Constant.PUSH_NOTIFY_HISTORY);
            // You can also include some extra data.
            intent.putExtra(Constant.KEY_DATA, remoteMessage.getData().get(KEY_DATA));
            intent.putExtra(Constant.KEY_ACTION,
                    remoteMessage.getData().get(KEY_ACTION));
            LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
        } else {
            preferencesManager.setHistoryPush(true);
            /* CALL VIBRATE AND RINGTONE */
            vibratorAndRingtone();
            /* CREATE NOTIFICATION */
            NotificationManager mNotificationManager = (NotificationManager) context
                    .getSystemService(Context.NOTIFICATION_SERVICE);
            String channelName = context.getString(R.string.notification_channel_name);
            Notification nNotification;
            Intent intent = new Intent(context, SplashActivity.class);
            intent.putExtra(Constant.PUSH_NOTIFY_HISTORY, true);
            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP
                    | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            PendingIntent contentIntent = PendingIntent.getActivity(context, 0,
                    intent, PendingIntent.FLAG_UPDATE_CURRENT);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                int importance = NotificationManager.IMPORTANCE_HIGH;
                NotificationChannel mChannel;
                mChannel = new NotificationChannel(channelName, context.getResources().getString(R.string.app_name), importance);
                mChannel.enableVibration(true);
                AudioAttributes audioAttributes = new AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .build();
                mChannel.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), audioAttributes);
                mNotificationManager.createNotificationChannel(mChannel);
            }

            NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(
                    context, channelName)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle(context.getString(R.string.app_name))
                    .setStyle(
                            new NotificationCompat.BigTextStyle().bigText(msg))
                    .setContentText(msg).setAutoCancel(true);
            mBuilder.setContentIntent(contentIntent);
            nNotification = mBuilder.build();
            mNotificationManager.notify(NOTIFICATION_ID, nNotification);
        }
    }

    private void processTaskerStartTask(Context context, RemoteMessage remoteMessage) {
        String msg = remoteMessage.getData().get(KEY_BODY);
        preferencesManager.setBeginTask("1");
        if (preferencesManager.appIsShow()) {
            /* CALL VIBRATE AND RINGTONE */
            vibratorAndRingtone();
            Intent intent = new Intent(Constant.ACTION_TASKER_START_TASK);
            // You can also include some extra data.
            intent.putExtra(Constant.KEY_DATA, remoteMessage.getData().get(KEY_DATA));
            intent.putExtra(Constant.KEY_ACTION,
                    Constant.ACTION_TASKER_START_TASK);
            LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
        } else {
            preferencesManager.setStartWithOutMain(true);
            preferencesManager.setPassengerHavePush(true);
            /* CALL VIBRATE AND RINGTONE */
            /*vibratorAndRingtone();
            *//* CREATE NOTIFICATION *//*
            NotificationManager mNotificationManager = (NotificationManager) context
                    .getSystemService(Context.NOTIFICATION_SERVICE);
            String channelName = context.getString(R.string.notification_channel_name);
            Notification nNotification;
            Intent intent = new Intent(context, SplashActivity.class);
            intent.putExtra("pushNotification", true);
            intent.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP);
            PendingIntent contentIntent = PendingIntent.getActivity(context, 0,
                    intent, PendingIntent.FLAG_UPDATE_CURRENT);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                int importance = NotificationManager.IMPORTANCE_HIGH;
                NotificationChannel mChannel;
                mChannel = new NotificationChannel(channelName, context.getResources().getString(R.string.app_name), importance);
                mChannel.enableVibration(true);
                AudioAttributes audioAttributes = new AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .build();
                mChannel.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), audioAttributes);
                mNotificationManager.createNotificationChannel(mChannel);
            }

            NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(
                    context, channelName)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle(context.getString(R.string.app_name))
                    .setStyle(
                            new NotificationCompat.BigTextStyle().bigText(msg))
                    .setContentText(msg).setAutoCancel(true)
                    .setPriority(NotificationCompat.PRIORITY_HIGH);

            Intent fullScreenIntent = new Intent(context, SplashActivity.class);
            PendingIntent fullScreenPendingIntent = PendingIntent.getActivity(context, 0, fullScreenIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            mBuilder.setFullScreenIntent(fullScreenPendingIntent, true);

            mBuilder.setContentIntent(contentIntent);
            nNotification = mBuilder.build();
            mNotificationManager.notify(NOTIFICATION_ID, nNotification);*/
            sendNotification("",context.getString(R.string.app_name),msg,"","");

        }
    }

    private void processTaskerArrivedB(Context context, RemoteMessage remoteMessage) {
        String msg = remoteMessage.getData().get(KEY_BODY);
        preferencesManager.setArrivedB("1");
        if (preferencesManager.appIsShow()) {
            /* CALL VIBRATE AND RINGTONE */
            vibratorAndRingtone();
            Intent intent = new Intent(Constant.ACTION_TASKER_ARRIVED_B);
            // You can also include some extra data.
            intent.putExtra(Constant.KEY_DATA, remoteMessage.getData().get(KEY_DATA));
            intent.putExtra(Constant.KEY_ACTION,
                    Constant.ACTION_TASKER_ARRIVED_B);
            LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
        } else {
            preferencesManager.setStartWithOutMain(true);
            preferencesManager.setPassengerHavePush(true);
            /* CALL VIBRATE AND RINGTONE */
            /*vibratorAndRingtone();
            *//* CREATE NOTIFICATION *//*
            NotificationManager mNotificationManager = (NotificationManager) context
                    .getSystemService(Context.NOTIFICATION_SERVICE);
            String channelName = context.getString(R.string.notification_channel_name);
            Notification nNotification;
            Intent intent = new Intent(context, SplashActivity.class);
            intent.putExtra("pushNotification", true);
            intent.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP);
            PendingIntent contentIntent = PendingIntent.getActivity(context, 0,
                    intent, PendingIntent.FLAG_UPDATE_CURRENT);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                int importance = NotificationManager.IMPORTANCE_HIGH;
                NotificationChannel mChannel;
                mChannel = new NotificationChannel(channelName, context.getResources().getString(R.string.app_name), importance);
                mChannel.enableVibration(true);
                AudioAttributes audioAttributes = new AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .build();
                mChannel.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), audioAttributes);
                mNotificationManager.createNotificationChannel(mChannel);
            }

            NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(
                    context, channelName)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle(context.getString(R.string.app_name))
                    .setStyle(
                            new NotificationCompat.BigTextStyle().bigText(msg))
                    .setContentText(msg).setAutoCancel(true)
                    .setPriority(NotificationCompat.PRIORITY_HIGH);

            Intent fullScreenIntent = new Intent(context, SplashActivity.class);
            PendingIntent fullScreenPendingIntent = PendingIntent.getActivity(context, 0, fullScreenIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            mBuilder.setFullScreenIntent(fullScreenPendingIntent, true);

            mBuilder.setContentIntent(contentIntent);
            nNotification = mBuilder.build();
            mNotificationManager.notify(NOTIFICATION_ID, nNotification);*/
            sendNotification("",context.getString(R.string.app_name),msg,"","");

        }
    }

    private void processDriverArrived(Context context, RemoteMessage remoteMessage) {
        String msg = remoteMessage.getData().get(KEY_BODY);
        preferencesManager
                .setPassengerCurrentScreen("ShowPassengerActivity");
        preferencesManager.setArrived("1");
        if (preferencesManager.appIsShow()) {
            /* CALL VIBRATE AND RINGTONE */
            vibratorAndRingtone();
            //ConfirmActivity activity = new ConfirmActivity();
            //ConfirmActivity.open(context);
           /* Intent intent = new Intent(Constant.ACTION_DRIVER_ARRIVED);
            // You can also include some extra data.
            intent.putExtra(Constant.KEY_DATA, remoteMessage.getData().get(KEY_DATA));
            intent.putExtra(Constant.KEY_ACTION,
                    Constant.ACTION_DRIVER_ARRIVED);
            LocalBroadcastManager.getInstance(this).sendBroadcast(intent);*/
            Intent intent = new Intent(context,ConfirmActivity.class)
                    .putExtra(Constant.KEY_DATA,remoteMessage.getData().get(KEY_DATA))
                    .putExtra(Constant.KEY_ACTION,Constant.ACTION_DRIVER_ARRIVED);
            intent.addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } else {
            preferencesManager.setStartWithOutMain(true);
            preferencesManager.setPassengerHavePush(true);
            /* CALL VIBRATE AND RINGTONE */
          /*  vibratorAndRingtone();
            *//* CREATE NOTIFICATION *//*
            NotificationManager mNotificationManager = (NotificationManager) context
                    .getSystemService(Context.NOTIFICATION_SERVICE);

            String channelName = context.getString(R.string.notification_channel_name);
            Notification nNotification;

            Intent intent = new Intent(context, SplashActivity.class);
            intent.putExtra("pushNotification", true);
            intent.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP);
            PendingIntent contentIntent = PendingIntent.getActivity(context, 0,
                    intent, PendingIntent.FLAG_UPDATE_CURRENT);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                int importance = NotificationManager.IMPORTANCE_HIGH;
                NotificationChannel mChannel;
                mChannel = new NotificationChannel(channelName, context.getResources().getString(R.string.app_name), importance);
                mChannel.enableVibration(true);
                AudioAttributes audioAttributes = new AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .build();
                mChannel.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), audioAttributes);
                mNotificationManager.createNotificationChannel(mChannel);
            }

            NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(
                    context, channelName)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle(context.getString(R.string.app_name))
                    .setStyle(
                            new NotificationCompat.BigTextStyle().bigText(msg))
                    .setContentText(msg).setAutoCancel(true)
                    .setPriority(NotificationCompat.PRIORITY_HIGH);

            Intent fullScreenIntent = new Intent(context, SplashActivity.class);
            PendingIntent fullScreenPendingIntent = PendingIntent.getActivity(context, 0, fullScreenIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            mBuilder.setFullScreenIntent(fullScreenPendingIntent, true);

            mBuilder.setContentIntent(contentIntent);
            nNotification = mBuilder.build();
            mNotificationManager.notify(NOTIFICATION_ID, nNotification);*/
            sendNotification("",context.getString(R.string.app_name),msg,"","");
        }
    }

    // new code
    private void processInforPromotion(Context context, RemoteMessage remoteMessage) {
        String msg = remoteMessage.getData().get(KEY_BODY);
        /* CALL VIBRATE AND RINGTONE */
        vibratorAndRingtone();
        /* CREATE NOTIFICATION */
        NotificationManager mNotificationManager = (NotificationManager) context
                .getSystemService(Context.NOTIFICATION_SERVICE);
        String channelName = context.getString(R.string.notification_channel_name);
        Notification nNotification;

        Intent intent = new Intent(context, SplashActivity.class);
        intent.putExtra(Constant.PUSH_NOTIFY_HISTORY, true);
        intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP
                | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent contentIntent = PendingIntent.getActivity(context, 0,
                intent, PendingIntent.FLAG_UPDATE_CURRENT);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel mChannel;
            mChannel = new NotificationChannel(channelName, context.getResources().getString(R.string.app_name), importance);
            mChannel.enableVibration(true);
            AudioAttributes audioAttributes = new AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .build();
            mChannel.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), audioAttributes);
            mNotificationManager.createNotificationChannel(mChannel);
        }

        NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(
                context, channelName).setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(context.getString(R.string.app_name))
                .setStyle(new NotificationCompat.BigTextStyle().bigText(msg))
                .setContentText(msg).setAutoCancel(true);
        mBuilder.setContentIntent(contentIntent);
        nNotification = mBuilder.build();

        mNotificationManager.notify(NOTIFICATION_ID, nNotification);
    }
    // end new code

    private void processDriverConfirm(Context context, RemoteMessage remoteMessage) {
        String msg = remoteMessage.getData().get(KEY_BODY);
        String tripId = remoteMessage.getData().get("tripId");
        String trip_status = remoteMessage.getData().get("trip_status");
        /* PROCESS DATA */
        String json = remoteMessage.getData().get("tripId");
        CurrentOrder currentOrder = new CurrentOrder();
        currentOrder.setId(json);
    //    Log.e("currentOrder", "currentOrder:" + currentOrder.getStatus() + " ");
        GlobalValue.getInstance().setCurrentOrder(currentOrder);
        preferencesManager.setCurrentOrderId(tripId);
        preferencesManager.setPassengerIsInTrip(true);
        preferencesManager.setPassengerCurrentScreen("ConfirmActivity");
        preferencesManager.setPassengerHavePush(true);
        preferencesManager.setPassengerWaitConfirm(false);
        if (preferencesManager.appIsShow()) {
            /* CALL VIBRATE AND RINGTONE */
            vibratorAndRingtone();
          /*  Intent intent = new Intent(Constant.ACTION_DRIVER_CONFIRM);
            // You can also include some extra data.
            intent.putExtra(Constant.KEY_DATA,tripId);
            intent.putExtra(Constant.KEY_ACTION,
                    remoteMessage.getData().get(KEY_ACTION));
            intent.putExtra("trip_status",
                    trip_status);
            LocalBroadcastManager.getInstance(this).sendBroadcast(intent);*/

            Intent intent1 = new Intent(context, WaitDriverConfirmActivity.class);
            intent1.putExtra(Constant.KEY_DATA,tripId);
            intent1.putExtra(Constant.KEY_ACTION,remoteMessage.getData().get(KEY_ACTION));
            intent1.putExtra("trip_status",
                    trip_status);
           intent1.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent1);
        } else {
            preferencesManager.setStartWithOutMain(true);
            /* CALL VIBRATE AND RINGTONE */
           /* vibratorAndRingtone();
            *//* CREATE NOTIFICATION *//*
            NotificationManager mNotificationManager = (NotificationManager) context
                    .getSystemService(Context.NOTIFICATION_SERVICE);

            String channelName = context.getString(R.string.notification_channel_name);
            Notification nNotification;

            Intent intent = new Intent(context, SplashActivity.class);
            intent.putExtra("pushNotification", true);
            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP
                    | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            PendingIntent contentIntent = PendingIntent.getActivity(context, 0,
                    intent, PendingIntent.FLAG_UPDATE_CURRENT);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                int importance = NotificationManager.IMPORTANCE_HIGH;
                NotificationChannel mChannel;
                mChannel = new NotificationChannel(channelName, context.getResources().getString(R.string.app_name), importance);
                mChannel.enableVibration(true);
                AudioAttributes audioAttributes = new AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .build();
                mChannel.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), audioAttributes);
                mNotificationManager.createNotificationChannel(mChannel);
            }

            NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(
                    context,channelName)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle(context.getString(R.string.app_name))
                    .setStyle(
                            new NotificationCompat.BigTextStyle().bigText(msg))
                    .setContentText(msg).setAutoCancel(true);
            mBuilder.setContentIntent(contentIntent);
            nNotification = mBuilder.build();

            mNotificationManager.notify(NOTIFICATION_ID, nNotification);*/
            sendNotification("",context.getString(R.string.app_name),msg,"","");
        }
    }

    private void processDriverStartTrip(Context context, RemoteMessage remoteMessage) {
        String msg = remoteMessage.getData().get(KEY_BODY);
        preferencesManager
                .setPassengerCurrentScreen("StartTripForPassengerActivity");
        if (preferencesManager.appIsShow()) {
            /* CALL VIBRATE AND RINGTONE */
            vibratorAndRingtone();
            /*Intent intent = new Intent(Constant.ACTION_DRIVER_START_TRIP);
            // You can also include some extra remoteMessage.
            intent.putExtra(Constant.KEY_DATA, remoteMessage.getData().get(KEY_DATA));
            intent.putExtra(Constant.KEY_ACTION,
                    remoteMessage.getData().get(KEY_ACTION));
            LocalBroadcastManager.getInstance(this).sendBroadcast(intent);*/

            Intent intent = new Intent(context, StartTripForPassengerActivity.class)
                    .putExtra(Constant.KEY_DATA,remoteMessage.getData().get(KEY_DATA))
                    .putExtra(Constant.KEY_ACTION,remoteMessage.getData().get(KEY_ACTION))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } else {
            preferencesManager.setStartWithOutMain(true);
            preferencesManager.setPassengerHavePush(true);
            /* CALL VIBRATE AND RINGTONE */
           /* vibratorAndRingtone();
            *//* CREATE NOTIFICATION *//*
            NotificationManager mNotificationManager = (NotificationManager) context
                    .getSystemService(Context.NOTIFICATION_SERVICE);
            String channelName = context.getString(R.string.notification_channel_name);
            Notification nNotification;
            Intent intent = new Intent(context, SplashActivity.class);
            intent.putExtra("pushNotification", true);
            intent.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP);
            PendingIntent contentIntent = PendingIntent.getActivity(context, 0,
                    intent, PendingIntent.FLAG_UPDATE_CURRENT);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                int importance = NotificationManager.IMPORTANCE_HIGH;
                NotificationChannel mChannel;
                mChannel = new NotificationChannel(channelName, context.getResources().getString(R.string.app_name), importance);
                mChannel.enableVibration(true);
                AudioAttributes audioAttributes = new AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .build();
                mChannel.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), audioAttributes);
                mNotificationManager.createNotificationChannel(mChannel);
            }

            NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(
                    context,channelName)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle(context.getString(R.string.app_name))
                    .setStyle(
                            new NotificationCompat.BigTextStyle().bigText(msg))
                    .setContentText(msg).setAutoCancel(true);
            mBuilder.setContentIntent(contentIntent);
            nNotification = mBuilder.build();
            mNotificationManager.notify(NOTIFICATION_ID, nNotification);*/
            sendNotification("",context.getString(R.string.app_name),msg,"","");
        }
    }

    private void processDriverEndTrip(Context context, RemoteMessage remoteMessage) {
        String msg = remoteMessage.getData().get(KEY_BODY);
        preferencesManager.setPassengerCurrentScreen("RateDriverActivity");
        preferencesManager.setPassengerHaveDonePayment(false);
    if (preferencesManager.appIsShow()) {
            /* CALL VIBRATE AND RINGTONE */
            vibratorAndRingtone();
            Intent intent = new Intent(Constant.ACTION_DRIVER_END_TRIP);
            // You can also include some extra data.
            intent.putExtra(Constant.KEY_DATA, remoteMessage.getData().get(KEY_DATA));
            intent.putExtra(Constant.KEY_ACTION,
                    remoteMessage.getData().get(KEY_ACTION));
            LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
        } else {
            preferencesManager.setStartWithOutMain(true);
            preferencesManager.setPassengerHavePush(true);
            /* CALL VIBRATE AND RINGTONE */
          /*  vibratorAndRingtone();
            *//* CREATE NOTIFICATION *//*
            NotificationManager mNotificationManager = (NotificationManager) context
                    .getSystemService(Context.NOTIFICATION_SERVICE);

            String channelName = context.getString(R.string.notification_channel_name);
            Notification nNotification;
            Intent intent = new Intent(context, SplashActivity.class);
            intent.putExtra("pushNotification", true);
            intent.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP);
            PendingIntent contentIntent = PendingIntent.getActivity(context, 0,
                    intent, PendingIntent.FLAG_UPDATE_CURRENT);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                int importance = NotificationManager.IMPORTANCE_HIGH;
                NotificationChannel mChannel;
                mChannel = new NotificationChannel(channelName, context.getResources().getString(R.string.app_name), importance);
                mChannel.enableVibration(true);
                AudioAttributes audioAttributes = new AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .build();
                mChannel.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), audioAttributes);
                mNotificationManager.createNotificationChannel(mChannel);
            }

            NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(
                    context,channelName)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle(context.getString(R.string.app_name))
                    .setStyle(
                            new NotificationCompat.BigTextStyle().bigText(msg))
                    .setContentText(msg).setAutoCancel(true);
            mBuilder.setContentIntent(contentIntent);
            nNotification = mBuilder.build();

            mNotificationManager.notify(NOTIFICATION_ID, nNotification);*/
        sendNotification("",context.getString(R.string.app_name),msg,"","");
        }
    }

    // For driver
    private void processCreateRequest(Context context, RemoteMessage remoteMessage) {
        String msg = remoteMessage.getData().get(KEY_BODY);
        preferencesManager.setDriverCurrentScreen("RequestPassengerActivity");
        preferencesManager.setDriverIsInTrip();
        if (preferencesManager.driverIsOnline()) {
            if (preferencesManager.appIsShow()) {
                /* CALL VIBRATE AND RINGTONE */
                vibratorAndRingtone();
                Intent intent = new Intent(
                        Constant.ACTION_PASSENGER_CREATE_REQUEST);
                // You can also include some extra data.
                intent.putExtra(Constant.KEY_DATA,
                        remoteMessage.getData().get(KEY_DATA));
                intent.putExtra(Constant.KEY_ACTION,
                        remoteMessage.getData().get(KEY_ACTION));
                LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
            } else {
                preferencesManager.setDriverHavePush();
                /* CALL VIBRATE AND RINGTONE */
                //vibratorAndRingtone();
                sendNotification("",context.getString(R.string.app_name),msg,"","");
              /*  *//* CREATE NOTIFICATION *//*
                NotificationManager mNotificationManager = (NotificationManager) context
                        .getSystemService(Context.NOTIFICATION_SERVICE);
                String channelName = context.getString(R.string.notification_channel_name);
                Notification nNotification;
                Intent intent = new Intent(context, SplashActivity.class);
                intent.putExtra("pushNotification", true);
                intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP
                        | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                PendingIntent contentIntent = PendingIntent.getActivity(
                        context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    int importance = NotificationManager.IMPORTANCE_HIGH;
                    NotificationChannel mChannel;
                    mChannel = new NotificationChannel(channelName, context.getResources().getString(R.string.app_name), importance);
                    mChannel.enableVibration(true);
                    AudioAttributes audioAttributes = new AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                            .build();
                    mChannel.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), audioAttributes);
                    mNotificationManager.createNotificationChannel(mChannel);
                }

                NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(
                        context,channelName)
                        .setSmallIcon(R.mipmap.ic_launcher)
                        .setContentTitle(context.getString(R.string.app_name))
                        .setStyle(
                                new NotificationCompat.BigTextStyle()
                                        .bigText(msg)).setContentText(msg)
                        .setAutoCancel(true)
                        .setDefaults(Notification.DEFAULT_ALL)
                        .setPriority(NotificationCompat.PRIORITY_HIGH);

                mBuilder.setContentIntent(contentIntent);
                nNotification = mBuilder.build();
                mNotificationManager.notify(NOTIFICATION_ID, nNotification);*/
            }
        }
    }

    private void processCancelRequest(Context context, RemoteMessage remoteMessage) {
        if (preferencesManager.appIsShow()
                && preferencesManager.getDriverCurrentScreen().equals(
                "RequestPassengerActivity")) {
            /* CALL VIBRATE AND RINGTONE */
            vibratorAndRingtone();
            Intent intent = new Intent(Constant.ACTION_PASSENGER_CREATE_REQUEST);
            // You can also include some extra data.
            intent.putExtra(Constant.KEY_DATA, remoteMessage.getData().get(KEY_DATA));
            intent.putExtra(Constant.KEY_ACTION,
                    remoteMessage.getData().get(KEY_ACTION));
            LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
        } else {

        }
    }

    private void processCancelTrip(Context context, RemoteMessage remoteMessage) {
        String msg = remoteMessage.getData().get(KEY_BODY);
        preferencesManager.setDriverIsNotInTrip();
        preferencesManager.setPassengerCurrentScreen("");
        preferencesManager.setDriverCurrentScreen("");
        // preferencesManager.setPassengerIsInTrip(false);
        // preferencesManager.setPassengerWaitConfirm(false);
        if (preferencesManager.appIsShow()) {
            /* CALL VIBRATE AND RINGTONE */
            if (preferencesManager.isUser()
                    || !preferencesManager.driverIsOnline()) {
                vibratorAndRingtone();
                Intent intent = new Intent(Constant.ACTION_DRIVER_START_TRIP);
                // You can also include some extra data.
                intent.putExtra(Constant.KEY_DATA,
                        remoteMessage.getData().get(KEY_DATA));
                intent.putExtra(Constant.KEY_ACTION,
                        remoteMessage.getData().get(KEY_ACTION));
                LocalBroadcastManager.getInstance(this).sendBroadcast(intent);
            } else {
                if (preferencesManager.driverIsOnline()) {
                    vibratorAndRingtone();
                    Intent intent = new Intent(Constant.ACTION_CANCEL_TRIP);
                    // You can also include some extra data.
                    intent.putExtra(Constant.KEY_DATA,
                            remoteMessage.getData().get(KEY_DATA));
                    intent.putExtra(Constant.KEY_ACTION,
                            remoteMessage.getData().get(KEY_ACTION));
                    LocalBroadcastManager.getInstance(this).sendBroadcast(
                            intent);
                }
            }

        } else {
            preferencesManager.setStartWithOutMain(true);
            /* CALL VIBRATE AND RINGTONE */
            /*vibratorAndRingtone();
            *//* CREATE NOTIFICATION *//*
            NotificationManager mNotificationManager = (NotificationManager) context
                    .getSystemService(Context.NOTIFICATION_SERVICE);
            String channelName = context.getString(R.string.notification_channel_name);
            Notification nNotification;
            Intent intent = new Intent(context, SplashActivity.class);
            intent.putExtra("pushNotification", true);
            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP
                    | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            PendingIntent contentIntent = PendingIntent.getActivity(context, 0,
                    intent, PendingIntent.FLAG_UPDATE_CURRENT);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                int importance = NotificationManager.IMPORTANCE_HIGH;
                NotificationChannel mChannel;
                mChannel = new NotificationChannel(channelName, context.getResources().getString(R.string.app_name), importance);
                mChannel.enableVibration(true);
                AudioAttributes audioAttributes = new AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .build();
                mChannel.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), audioAttributes);
                mNotificationManager.createNotificationChannel(mChannel);
            }

            NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(
                    context,channelName)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle(context.getString(R.string.app_name))
                    .setStyle(
                            new NotificationCompat.BigTextStyle().bigText(msg))
                    .setContentText(msg).setAutoCancel(true);
            mBuilder.setContentIntent(contentIntent);
            nNotification = mBuilder.build();
            mNotificationManager.notify(NOTIFICATION_ID, nNotification);*/
            sendNotification("",context.getString(R.string.app_name),msg,"","");

        }
    }

    private void vibratorAndRingtone() {
        // For Vibrate
        Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        v.vibrate(1000);
        // For Sound
        Uri notification = RingtoneManager
                .getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        Ringtone r = RingtoneManager.getRingtone(getApplicationContext(),
                notification);
        r.play();
    }

    private void sendNotification(
            String thumbnailImage,
            String title,
            String message,
            String eventId,
            String redirectionUrl
    ) {
        String channelId = "notification_channel";
        String channelName = "com.hapihyper.delivery";
        NotificationManager notificationManager =
                (NotificationManager) this.getSystemService(Context.NOTIFICATION_SERVICE);

        Intent notificationIntent = getIntent();

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                new Random().nextInt(9999),
                notificationIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        Uri notificationTone = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        Notification notification;
        NotificationCompat.Builder builder = null;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // For Android O and above, create notification channel with IMPORTANCE_HIGH
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel mChannel = new NotificationChannel(channelId, channelName, importance);
            mChannel.setDescription(title);
            mChannel.setShowBadge(true);
            mChannel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);

            // Make sure the notification channel is created only once
            if (notificationManager.getNotificationChannel(channelId) == null) {
                notificationManager.createNotificationChannel(mChannel);
            }

            builder = new NotificationCompat.Builder(this, channelId);
        } else {
            // For Android below O, use PRIORITY_HIGH
            builder = new NotificationCompat.Builder(this);
            builder.setPriority(NotificationCompat.PRIORITY_HIGH);
        }

        notification = loadStandardNotification(builder, "https://hapihyper.com/img/logo.png", pendingIntent, title, message, notificationTone, pendingIntent);

        Vibrator vibe = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        vibe.vibrate(100);

        int NOTIFICATION_ID = new Random().nextInt(9999);
        notificationManager.notify(NOTIFICATION_ID, notification);
    }

    private @NonNull Intent getIntent() {
        Intent notificationIntent = new Intent(this, SplashActivity.class);
        notificationIntent.putExtra("pushNotification", true);
        notificationIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        return notificationIntent;
    }

    private Notification loadStandardNotification(
            NotificationCompat.Builder builder,
            String thumbnailImage,
            PendingIntent resultPendingIntent,
            String title,
            String msg,
            Uri notificationTone,
            PendingIntent pendingIntent) {
        Notification notification = null;
        try {
            builder.setSmallIcon(R.mipmap.ic_launcher)
                    .setAutoCancel(true)
                    .setColor(ContextCompat.getColor(this, R.color.blue_android))
                    .setPriority(NotificationCompat.PRIORITY_MAX)
                    .setDefaults(Notification.DEFAULT_SOUND | Notification.DEFAULT_VIBRATE)
                    .setContentIntent(resultPendingIntent)
                    .setContentTitle(title)
                    .setFullScreenIntent(pendingIntent, true)  // Ensure heads-up behavior
                    .setContentText(msg)
                    .setStyle(new NotificationCompat.BigTextStyle().bigText(msg))
                    .setSound(notificationTone);

            if (thumbnailImage != null && !thumbnailImage.isEmpty()) {
                if (!thumbnailImage.equals("na")) {
                    Bitmap bitmap = getBitmapFromUrl(thumbnailImage);
                    if (bitmap != null) {
                        builder.setLargeIcon(bitmap);
                        builder.setStyle(new NotificationCompat.BigPictureStyle().bigPicture(bitmap));
                    }
                }
            }

            notification = builder.build();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return notification;
        //https://hapihyper.com/img/logo.png
    }

    private Bitmap getBitmapFromUrl(String imageUrl) {
        try {
            URL url = new URL(imageUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setDoInput(true);
            connection.connect();
            InputStream input = connection.getInputStream();
            return BitmapFactory.decodeStream(input);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

}
