package com.hapihyper.delivery.activities;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;

import com.hapihyper.delivery.BaseActivity;
import com.hapihyper.delivery.R;
import com.hapihyper.delivery.config.PreferencesManager;
import com.hapihyper.delivery.modelmanager.ModelManager;
import com.hapihyper.delivery.modelmanager.ModelManagerListener;
import com.hapihyper.delivery.modelmanager.ParseJsonUtil;
import com.hapihyper.delivery.widget.TextViewRaleway;

public class PromotionActivity extends BaseActivity {

    TextViewRaleway btnApply;
    EditText edtPromoCode;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_promotion);
        initAndSetHeader(R.string.promotions);
        btnApply = findViewById(R.id.applyButton);
        edtPromoCode = findViewById(R.id.edtPromoCode);

        btnApply.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String promoCode = edtPromoCode.getText().toString();
                if (promoCode.isEmpty()) {
                    showToastMessage(getString(R.string.enter_promo_code));
                } else {
                    applyPromoCode(promoCode);
                }
            }
        });
    }

    private void applyPromoCode(String promoCode) {
        ModelManager.applyPromoCode(
                self, PreferencesManager.getInstance(mainActivity).getUserID(), promoCode,
                true, new ModelManagerListener() {
                    @Override
                    public void onSuccess(String json) {
                        promoCode(ParseJsonUtil.getMessage(json));
                    }

                    @Override
                    public void onError() {
                        showToastMessage(getResources().getString(
                                R.string.message_have_some_error));
                    }
                });
    }

    private void promoCode(String message) {
        new AlertDialog.Builder(PromotionActivity.this)
                .setTitle(getString(R.string.promotions))
                .setMessage(message)
                .setIcon(R.mipmap.ic_launcher)
                .setPositiveButton(getString(R.string.ok), new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        edtPromoCode.setText("");
                        edtPromoCode.requestFocus();
                    }
                })
                .show();
    }
}
