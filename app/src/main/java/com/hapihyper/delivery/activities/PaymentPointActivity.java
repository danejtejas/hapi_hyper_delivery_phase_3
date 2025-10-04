package com.hapihyper.delivery.activities;

import android.annotation.TargetApi;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.hapihyper.delivery.BaseActivity;
import com.hapihyper.delivery.R;
import com.hapihyper.delivery.config.Constant;
import com.hapihyper.delivery.config.GlobalValue;
import com.hapihyper.delivery.config.PreferencesManager;
import com.hapihyper.delivery.modelmanager.ModelManager;
import com.hapihyper.delivery.modelmanager.ModelManagerListener;
import com.hapihyper.delivery.modelmanager.ParseJsonUtil;
import com.hapihyper.delivery.network.ProgressDialog;
import com.hapihyper.delivery.object.User;
import com.hapihyper.delivery.widget.TextViewRaleway;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.regex.Pattern;

import co.paystack.android.PaystackSdk;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

//import com.paypal.android.sdk.payments.PayPalConfiguration;

public class PaymentPointActivity extends BaseActivity {

    private TextViewRaleway lblBalance;
    private EditText txtPoint;
    private LinearLayout btnPayment;
    ConstraintLayout btnStripe, btnBankTransfer;
    private TextView lblError;
    static String paymentId;
    private String point;
    String transactionReference;
    User user;

    private static final int REQUEST_CODE_PAYMENT = 1;
    private int MY_SCAN_REQUEST_CODE = 100;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final int delay = 10000;
    ProgressDialog pDialog;
    boolean isInitiated = false;
    boolean isRidePayment = false;
    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);
        initAndSetHeader(R.string.title_payment);
        pDialog = new ProgressDialog(this);
        getDataFromGlobal();
        initView();
        initControl();
    }


    private void getDataFromGlobal() {
        user = GlobalValue.getInstance().user;
    }

    public void initView() {
        initUI();
        lblBalance = (TextViewRaleway) findViewById(R.id.lblBalance);
        txtPoint = (EditText) findViewById(R.id.txtPoint);
        btnPayment = (LinearLayout) findViewById(R.id.btnPayment);
        btnStripe = (ConstraintLayout) findViewById(R.id.btnStripe);
        btnBankTransfer = findViewById(R.id.btnBankTransfer);
        //lblError = (TextView) findViewById(R.id.lbl_Error);

        // get balance
        lblBalance.setText(getString(R.string.lblCurrency) + user.getBalance().toString());
        isRidePayment = getIntent().getBooleanExtra("isRidePayment",false);
        if (isRidePayment){
            transferMoney();
        }
    }

    public void initControl() {
        PaystackSdk.setPublicKey(getString(R.string.pay_stack_public_key));
        btnStripe.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!txtPoint.getText()
                        .toString().trim().equals("")) {
                    Integer amount1 = Integer.parseInt(txtPoint.getText()
                            .toString().trim());
                    Intent intent = new Intent(PaymentPointActivity.this, PaymentStripeActivity.class);
                    intent.putExtra("amount", amount1 + "");
                    startActivity(intent);
                } else {
                    showToastMessage("Amount not blank");
                }
            }
        });

        btnBankTransfer.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                transferMoney();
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
        if (isInitiated) {
            showToastMessage("Please wait a moment. Once the payment is confirmed, your balance will be updated.");
        }
        if (transactionReference != null) {
            startRepeatingTask();
        }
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
    BottomSheetDialog bottomSheetDialog;
    public void transferMoney() {
        bottomSheetDialog = new BottomSheetDialog(this);
        bottomSheetDialog.setContentView(R.layout.dialog_bank_transfer);
        EditText etAccNo, etAmount;
        Button btnSubmit = bottomSheetDialog.findViewById(R.id.btn_submit);
        etAccNo = bottomSheetDialog.findViewById(R.id.ev_account_no);
        etAmount = bottomSheetDialog.findViewById(R.id.et_amt);

        if (!TextUtils.isEmpty(txtPoint.getText().toString())){
            etAmount.setText(txtPoint.getText().toString());
        }
        etAccNo.setText(preferencesManager.getEmailId());
        if (isRidePayment){
            btnSubmit.setActivated(false);
            etAmount.setEnabled(false);
            etAmount.setText(""+getIntent().getStringExtra("amount"));
            initiatePayment(etAccNo,etAmount);
        }
        //etAccNo.setText();
        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                initiatePayment(etAccNo, etAmount);
            }
        });

        bottomSheetDialog.show();
    }


    private void initiatePayment(EditText etAccNo, EditText etAmount) {
        if (TextUtils.isEmpty(etAccNo.getText().toString())) {
            showToastMessage("Kindly ensure all required fields are completed...");
            return;
        }
        if (TextUtils.isEmpty(etAmount.getText().toString())) {
            showToastMessage("Kindly ensure all required fields are completed...");
            return;
        }
        if (Integer.parseInt(etAmount.getText().toString())==0){
            showToastMessage("Please enter amount greater than 0");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(etAccNo.getText().toString().trim()).matches()){
            showToastMessage("Please enter valid mail id");
            return;
        }
        showProgressDialog();
        OkHttpClient client = new OkHttpClient();

        // Create the form body with the parameters
        RequestBody formBody = new FormBody.Builder()
                .add("token", preferencesManager.getToken())
                .add("email", etAccNo.getText().toString().trim())
                .add("amount", etAmount.getText().toString())
                .add("user_id", preferencesManager.getUserID())
                .build();

        // Build the request
        Request request = new Request.Builder()
                .url("https://hapihyper.com/admin/api/InitiateTransaction")
                .addHeader("Cookie", "PHPSESSID=7987ac5744a165b80dd3ac56778df7a6")
                .post(formBody)
                .build();


        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                e.printStackTrace();
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                if (response.isSuccessful()) {
                    // Payment link was created successfully
                    String responseBody = response.body().string();
                    JSONObject dataObject;
                    String paymentLink;
                    // Parse the response to get the payment link
                    JSONObject jsonResponse = null;
                    dismissProgressDialog();
                    try {
                        jsonResponse = new JSONObject(responseBody);
                        isInitiated = true;
                        paymentLink = jsonResponse.getString("data");
                        transactionReference = jsonResponse.getString("reference");
                        startActivity(new Intent(PaymentPointActivity.this, WebViewActivity.class)
                                .putExtra("URL", paymentLink));
                    } catch (JSONException e) {
                        dismissProgressDialog();
                        throw new RuntimeException(e);
                    }
                } else {
                    // Handle the error
                    Log.e("Payment Error", "Payment initialization failed: " + response.message());
                }
            }
        });
    }


    private void observingPayment() {
        OkHttpClient client = new OkHttpClient();
        RequestBody formBody = new FormBody.Builder()
                .add("reference", transactionReference)
                .add("user_id", preferencesManager.getUserID())
                .build();

        Request request = new Request.Builder()
                .url("https://hapihyper.com/admin/api/CheckPaymentStatus")
                .addHeader("Cookie", "PHPSESSID=7987ac5744a165b80dd3ac56778df7a6")
                .post(formBody)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                e.printStackTrace();
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    String responseData = response.body().string();
                    JSONObject jsonResponse = null;
                    try {
                        jsonResponse = new JSONObject(responseData);
                        Log.d("CHECKING", "onResponse: " + jsonResponse.getString("status"));
                        if (jsonResponse.getString("status").equals("1")) {
                            runOnUiThread(() -> showToastMessage("Payment Successfully initiated"));
                            dismissProgressDialog();
                            bottomSheetDialog.dismiss();
                            if (isRidePayment){
                                payment();
                            }
                            finish();
                            stopRepeatingTask();
                        } else {
                            stopRepeatingTask();
                            dismissProgressDialog();
                        }
                    } catch (JSONException e) {
                        stopRepeatingTask();
                        throw new RuntimeException(e);
                    }


                } else {
                    stopRepeatingTask();
                    System.out.println("Request failed: " + response.message());
                }
            }
        });
    }

    private void payment() {
        ModelManager.tripPayment(PreferencesManager.getInstance(this).getToken(),
                PreferencesManager.getInstance(this).getCurrentOrderId(), Constant.PAY_TRIP_BY_BALANCE, this, true,
                new ModelManagerListener() {
                    @TargetApi(Build.VERSION_CODES.JELLY_BEAN)
                    @Override
                    public void onSuccess(String json) {

                        if (ParseJsonUtil.isSuccess(json)) {
//							showRate(true);
                            PreferencesManager.getInstance(PaymentPointActivity.this)
                                    .setPassengerHaveDonePayment(true);
                            PreferencesManager.getInstance(PaymentPointActivity.this).setPassengerCurrentScreen("");
                            finishAffinity();
                            gotoActivity(MainActivity.class);
                            finish();

                        }
                    }

                    @Override
                    public void onError() {

                        showToastMessage(R.string.message_have_some_error);
                    }
                });
    }

    private void startRepeatingTask() {
        showProgressDialog();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                observingPayment();
                handler.postDelayed(this, delay);
            }
        }, delay);
    }

    private void stopRepeatingTask() {
        handler.removeCallbacksAndMessages(null);
    }

    public void showProgressDialog() {
        pDialog.setCancelable(false);
        pDialog.show();
    }

    public void dismissProgressDialog() {
        if (pDialog != null && pDialog.isShowing()) {
            pDialog.dismiss();
        }
    }


}
