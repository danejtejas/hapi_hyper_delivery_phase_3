package com.hapihyper.delivery.fcm;

import android.util.Log;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

public class MyFirebaseInstanceIDService extends FirebaseMessagingService {

    private String TAG = MyFirebaseMessagingService.class.getSimpleName();

    @Override
    public void onNewToken(String token) {
        super.onNewToken(token);
        Log.d(TAG, "Refreshed token: " + token);
        saveToken(token);
    }

    private void saveToken(String token) {
        if (!MyGcmSharedPrefrences.getToken(this).equals(token)) {
            MyGcmSharedPrefrences.saveToken(MyFirebaseInstanceIDService.this, token);
        }
    }

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        // Handle received message
        Log.d(TAG, "Message received: " + remoteMessage.getData());
    }
}
