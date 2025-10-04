package com.hapihyper.delivery.activities;

import android.annotation.TargetApi;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.hapihyper.delivery.BaseActivity;
import com.hapihyper.delivery.R;
import com.hapihyper.delivery.config.Constant;
import com.hapihyper.delivery.config.GlobalValue;
import com.hapihyper.delivery.config.PreferencesManager;
import com.hapihyper.delivery.modelmanager.ModelManager;
import com.hapihyper.delivery.modelmanager.ModelManagerListener;
import com.hapihyper.delivery.modelmanager.ParseJsonUtil;
import com.hapihyper.delivery.network.ProgressDialog;

import co.paystack.android.Paystack;
import co.paystack.android.PaystackSdk;
import co.paystack.android.Transaction;
import co.paystack.android.model.Card;
import co.paystack.android.model.Charge;


public class PaymentStripeFinishActivity extends BaseActivity {
    TextView btnSubmit, lblTitle;
    EditText cardNumberField, monthField, yearField, cvcField;
    ImageView imgLogo;
    private String amount = "0";
    ProgressDialog pDialog;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        PaystackSdk.initialize(this);
        super.onCreate(savedInstanceState);
        PaystackSdk.setPublicKey(getString(R.string.pay_stack_public_key));
        setContentView(R.layout.activity_credit_card_payment);
        pDialog = new ProgressDialog(this);
        btnSubmit = (TextView) findViewById(R.id.submitButton);
        cardNumberField = (EditText) findViewById(R.id.cardNumber);
        monthField = (EditText) findViewById(R.id.month);
        yearField = (EditText) findViewById(R.id.year);
        cvcField = (EditText) findViewById(R.id.cvc);
        imgLogo = (ImageView) findViewById(R.id.btnBack);
        lblTitle = (TextView) findViewById(R.id.lblTitle);
        lblTitle.setText(getString(R.string.credit_card));
        imgLogo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submitCard();
            }
        });
        amount = getIntent().getStringExtra("amount");
    }

    public void submitCard() {
        Card card = new Card(cardNumberField.getText().toString(),
                Integer.valueOf(monthField.getText().toString()),
                Integer.valueOf(yearField.getText().toString()),
                cvcField.getText().toString());
        if (card.validNumber() && card.validCVC() && card.validExpiryDate() && card.isValid()) {
            performCharge(GlobalValue.getInstance().getUser().getEmail(), card);
        } else {
            Toast.makeText(this, "Infomation invalid", Toast.LENGTH_SHORT).show();
        }
    }

    public void performCharge(String email, Card card) {
        showProgressDialog1();
        Charge charge = new Charge();
        charge.setCard(card);
        charge.setEmail(email);
        charge.setAmount((Integer.parseInt(amount) * 100));
        PaystackSdk.chargeCard(PaymentStripeFinishActivity.this, charge, new Paystack.TransactionCallback() {
            @Override
            public void onSuccess(Transaction transaction) {
                dismissProgressDialog();
                setPayment(amount, transaction.getReference(), Constant.PAYMENT_BY_STRIPE);
            }

            @Override
            public void beforeValidate(Transaction transaction) {

            }

            @Override
            public void onError(Throwable error, Transaction transaction) {
                Toast.makeText(PaymentStripeFinishActivity.this, error.getMessage(), Toast.LENGTH_SHORT).show();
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
                            PreferencesManager.getInstance(PaymentStripeFinishActivity.this)
                                    .setPassengerHaveDonePayment(true);
                            PreferencesManager.getInstance(PaymentStripeFinishActivity.this).setPassengerCurrentScreen("");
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

    private void setPayment(String point, String paymentId, String paymentMethod) {

        ModelManager.payment(PreferencesManager.getInstance(this).getToken(), point, paymentId, paymentMethod, this, true,
                new ModelManagerListener() {

                    @Override
                    public void onSuccess(String json) {
                        if (ParseJsonUtil.isSuccess(json)) {
                            if (ParseJsonUtil.getMessage(json)
                                    .equalsIgnoreCase("ok")) {
                                payment();
                            }
                        }
                    }

                    @Override
                    public void onError() {

                    }
                });
    }

    public static double round(double number, int digit) {
        if (digit > 0) {
            int temp = 1, i;
            for (i = 0; i < digit; i++)
                temp = temp * 10;
            number = number * temp;
            number = Math.round(number);
            number = number / temp;
            return number;
        } else
            return 0.0;
    }

    private void showProgressDialog1() {
        pDialog.setCancelable(false);
        pDialog.show();
    }

    private void dismissProgressDialog() {
        if (pDialog != null && pDialog.isShowing()) {
            pDialog.dismiss();
        }
    }
}