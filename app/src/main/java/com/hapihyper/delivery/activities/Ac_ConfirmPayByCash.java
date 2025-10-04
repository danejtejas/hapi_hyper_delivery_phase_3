package com.hapihyper.delivery.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.hapihyper.delivery.BaseActivity;
import com.hapihyper.delivery.R;
import com.hapihyper.delivery.config.Constant;
import com.hapihyper.delivery.modelmanager.ModelManager;
import com.hapihyper.delivery.modelmanager.ModelManagerListener;
import com.hapihyper.delivery.modelmanager.ParseJsonUtil;


public class Ac_ConfirmPayByCash extends BaseActivity {
    private TextView btnConfirm, btnCancel;
    private String tripId;


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.ac__confirm_pay_by_cash);

        init();
        initData();
        initControl();
    }

    private void initData() {
        Intent intent = getIntent();
        if (intent != null) {
            tripId = intent.getStringExtra(Constant.TRIP_ID);
        }
        if (tripId == null || tripId.isEmpty()) {
            tripId = preferencesManager.getTripId();
        }
    }

    public void init() {
        btnConfirm = (TextView) findViewById(R.id.btnConfirm);
        btnCancel = (TextView) findViewById(R.id.btnCancel);

    }

    public void initControl() {
        btnConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                btnCancel.setEnabled(false);
//                btnConfirm.setEnabled(false);
                confirm(Constant.ACTION_CONFIRM);
            }
        });
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                btnConfirm.setEnabled(false);
//                btnCancel.setEnabled(false);
                confirm(Constant.ACTION_CANCEL);
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    public void confirm(String action) {
        ModelManager.confirmPayByCash(tripId, action, this, true, new ModelManagerListener() {
            @Override
            public void onError() {
                showToastMessage(getString(R.string.message_have_some_error));
//                btnConfirm.setEnabled(true);
//                btnCancel.setEnabled(true);
            }

            @Override
            public void onSuccess(String json) {
                if (ParseJsonUtil.isSuccess(json)) {

                    preferencesManager.isFromBeforeOnline(false);
                    finish();
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_right);

                } else {
                    showToastMessage(ParseJsonUtil.getMessage(json));
                }
//                btnConfirm.setEnabled(true);
//                btnCancel.setEnabled(true);
            }
        });
    }

    private void cancelTripAPI() {
        ModelManager.cancelTrip(preferencesManager.getToken(), tripId, context, true,
                new ModelManagerListener() {
                    @Override
                    public void onSuccess(String json) {
                        if (ParseJsonUtil.isSuccess(json)) {
                            preferencesManager
                                    .setPassengerCurrentScreen("MainActivity");
                            if (preferencesManager.IsStartWithOutMain()) {
                                gotoActivity(MainActivity.class);
                                finish();
                                overridePendingTransition(
                                        R.anim.slide_in_right,
                                        R.anim.slide_out_right);
                            } else {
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
}
