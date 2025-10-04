package com.hapihyper.delivery.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.hapihyper.delivery.BaseActivity;
import com.hapihyper.delivery.R;
import com.hapihyper.delivery.config.GlobalValue;
import com.hapihyper.delivery.config.PreferencesManager;
import com.hapihyper.delivery.modelmanager.ModelManager;
import com.hapihyper.delivery.modelmanager.ModelManagerListener;
import com.hapihyper.delivery.modelmanager.ParseJsonUtil;
import com.hapihyper.delivery.object.User;
import com.hapihyper.delivery.widget.TextViewRaleway;

//import com.paypal.android.sdk.payments.PayPalConfiguration;

public class AddPointActivity extends BaseActivity {

    private TextViewRaleway lblBalance;
    private EditText txtPoint;
    private LinearLayout btnPayment, btnStripe;
    private TextView lblError;
    static String paymentId;
    private String point;
    private String pointAdd = "";

    User user;

    private static final int REQUEST_CODE_PAYMENT = 1;
    private int MY_SCAN_REQUEST_CODE = 100;

    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);
        initAndSetHeader(R.string.title_payment);
        getDataFromGlobal();
        getDataFromIntent();
        initView();
        initControl();
    }

    public void getDataFromIntent() {
        pointAdd = getIntent().getStringExtra("point");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }

    private void getDataFromGlobal() {
        user = GlobalValue.getInstance().user;
    }

    public void initView() {
        initUI();
        lblBalance = (TextViewRaleway) findViewById(R.id.lblBalance);
        txtPoint = (EditText) findViewById(R.id.txtPoint);
        btnPayment = (LinearLayout) findViewById(R.id.btnPayment);
        btnStripe = (LinearLayout) findViewById(R.id.btnStripe);
        //lblError = (TextView) findViewById(R.id.lbl_Error);

        // get balance
        lblBalance.setText(getString(R.string.lblCurrency) + user.getBalance().toString());
        txtPoint.setText(point);
    }

    public void initControl() {
        btnStripe.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!txtPoint.getText()
                        .toString().trim().equals("")) {
                    Double amount1 = Double.parseDouble(txtPoint.getText()
                            .toString().trim());
                    if (amount1 < Double.parseDouble(point)) {
                        showToastMessage("Point is invalid");
                    } else {
                        Intent intent = new Intent(AddPointActivity.this, PaymentStripeActivity.class);
                        intent.putExtra("amount", amount1 + "");
                        startActivity(intent);
                    }

                } else {
                    showToastMessage("Amount not blank");
                }


            }
        });

    }

    private void setPayment(String point, String paymentId, String paymentMethod) {

        ModelManager.payment(preferencesManager.getToken(), txtPoint.getText()
                        .toString(), paymentId, paymentMethod, self, true,
                new ModelManagerListener() {

                    @Override
                    public void onSuccess(String json) {
                        if (ParseJsonUtil.isSuccess(json)) {
                            showToastMessage(R.string.lbl_success);
                            if (ParseJsonUtil.getMessage(json)
                                    .equalsIgnoreCase("ok")) {
                                txtPoint.setText("");
                                // finish();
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

    @Override
    public void onResume() {
        // TODO Auto-generated method stub
        super.onResume();
        Log.e("eee", "onResume" + "  getData");
        getData();
        txtPoint.setText("");
    }

    public void getData() {
        ModelManager.showInfoProfile(
                PreferencesManager.getInstance(mainActivity).getToken(), self,
                true, new ModelManagerListener() {
                    @Override
                    public void onSuccess(String json) {
                        Log.e("json", "json:" + json);
                        if (ParseJsonUtil.isSuccess(json)) {
                            GlobalValue.getInstance().setUser(
                                    ParseJsonUtil.parseInfoProfile(json));
                            user = ParseJsonUtil.parseInfoProfile(json);
                            lblBalance.setText(getString(R.string.lblCurrency) + user.getBalance().toString());
                            Log.e("eee", "getData" + "  lblBalance");
                        }
                    }

                    @Override
                    public void onError() {

                    }
                });
    }
}
