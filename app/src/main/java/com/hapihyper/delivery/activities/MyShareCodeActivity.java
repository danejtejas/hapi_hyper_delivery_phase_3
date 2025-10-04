package com.hapihyper.delivery.activities;

import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.hapihyper.delivery.BaseActivity;
import com.hapihyper.delivery.R;
import com.hapihyper.delivery.config.LinkApi;
import com.hapihyper.delivery.config.PreferencesManager;
import com.hapihyper.delivery.modelmanager.ModelManager;
import com.hapihyper.delivery.modelmanager.ModelManagerListener;
import com.hapihyper.delivery.modelmanager.ParseJsonUtil;
import com.hapihyper.delivery.widget.TextViewRaleway;

import org.json.JSONException;
import org.json.JSONObject;

public class MyShareCodeActivity extends BaseActivity {

    LinearLayout lytTapCode;
    TextViewRaleway txtCode;
    TextViewRaleway btnShareCode;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_share_code);
        initAndSetHeader(R.string.my_share_code);
        lytTapCode = findViewById(R.id.lytTapCode);
        txtCode = findViewById(R.id.shareCode);
        btnShareCode = findViewById(R.id.submitButton);
        getMyPromoCode();

        lytTapCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                referralCopied(txtCode.getText().toString());
            }
        });

        btnShareCode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareLink(txtCode.getText().toString());
            }
        });
    }

    private void shareLink(String link) {
        String shareLink = getString(R.string.referral_invite, globalValue.getUser().getFullName(), link);
        Intent sendIntent = new Intent();
        sendIntent.setAction(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, shareLink);
        sendIntent.setType("text/plain");
        startActivity(sendIntent);
    }

    private void referralCopied(String promoCode) {
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        android.content.ClipData clip = android.content.ClipData.newPlainText("Copied Text", promoCode);
        assert clipboard != null;
        clipboard.setPrimaryClip(clip);
        showToast(getString(R.string.copied));
    }

    private void getMyPromoCode() {
        ModelManager.getMyPromoCode(
                self, PreferencesManager.getInstance(mainActivity).getUserID(),
                true, new ModelManagerListener() {
                    @Override
                    public void onSuccess(String json) {
                        if (ParseJsonUtil.isSuccess(json)) {
                            try {
                                JSONObject jsonObject = new JSONObject(json);
                                txtCode.setText(jsonObject.getString(LinkApi.KEY_JSON_DATA));
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }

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

    private void showToast(String message) {
        Toast.makeText(MyShareCodeActivity.this, message, Toast.LENGTH_SHORT).show();
    }
}
