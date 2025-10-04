package com.hapihyper.delivery.social.googleplus;

import android.content.Intent;
import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;
import android.util.Log;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.hapihyper.delivery.utility.AppUtil;
import com.hapihyper.delivery.widget.dialog.MyProgressDialog;

/**
 * Created by Trang PV
 * Release 06/17/16 v1.0
 */
public class GooglePlusManager {

    public static final String TAG = "GooglePlusManager";
    public static final int RC_SIGN_IN = 9001;

    private GoogleSignInClient mGoogleSignInClient;
    private FragmentActivity mActivity;
    private MyProgressDialog mDialog;

    private ICallbackGoogleLogin mCallbackGoogleLogin;

    /**
     * interface callback where called
     */
    public interface ICallbackGoogleLogin {
        void onLoginGgSuccess(GUser user);

        void onLoginGgError();
    }

    /**
     * Constructor
     *
     * @param activity
     * @param iCallbackGoogleLogin callback
     */
    public GooglePlusManager(FragmentActivity activity, ICallbackGoogleLogin iCallbackGoogleLogin) {
        this.mActivity = activity;
        mCallbackGoogleLogin = iCallbackGoogleLogin;
        mDialog = new MyProgressDialog(mActivity);

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .build();
        mGoogleSignInClient = GoogleSignIn.getClient(activity, gso);
    }

    // [START signIn]
    public void login() {
        mDialog.show();
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        mActivity.startActivityForResult(signInIntent, RC_SIGN_IN);
    }
    // [END signIn]

    /**
     * Call this in the #activity.onActivityResult()
     */
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            handleSignInResult(task);
        }
    }

    // [START handleSignInResult]
    private void handleSignInResult(Task<GoogleSignInAccount> completedTask) {
        try {
            GoogleSignInAccount acct = completedTask.getResult(ApiException.class);
            if (acct != null) {
                // Signed in successfully, show authenticated UI.
                GUser user = new GUser();
                user.setFullname(acct.getDisplayName());
                user.setEmail(acct.getEmail());

                if (acct.getPhotoUrl() == null) {
                    user.setAvatar("http://wiseheartdesign.com/images/articles/default-avatar.png");
                } else {
                    user.setAvatar(acct.getPhotoUrl().toString());
                }
                user.setId(acct.getId());
                user.setGender(""); // Not available in GoogleSignInAccount

                mDialog.dismiss();
                mCallbackGoogleLogin.onLoginGgSuccess(user);
            }
        } catch (ApiException e) {
            // The ApiException status code indicates the detailed failure reason.
            Log.w(TAG, "signInResult:failed code=" + e.getStatusCode());
            mDialog.dismiss();
            mCallbackGoogleLogin.onLoginGgError();
        }
    }

    // [START signOut]
    public void signOut() {
        mGoogleSignInClient.signOut().addOnCompleteListener(mActivity, new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                // Signed out successfully
                AppUtil.showToast(mActivity, "Signed out");
            }
        });
    }

    public void onStart() {
        GoogleSignInAccount account = GoogleSignIn.getLastSignedInAccount(mActivity);
        if (account != null) {
            // Handle automatic sign-in
            GUser user = new GUser();
            user.setFullname(account.getDisplayName());
            user.setEmail(account.getEmail());

            if (account.getPhotoUrl() == null) {
                user.setAvatar("http://wiseheartdesign.com/images/articles/default-avatar.png");
            } else {
                user.setAvatar(account.getPhotoUrl().toString());
            }
            user.setId(account.getId());
            user.setGender("");

            mCallbackGoogleLogin.onLoginGgSuccess(user);
        }
    }
}
