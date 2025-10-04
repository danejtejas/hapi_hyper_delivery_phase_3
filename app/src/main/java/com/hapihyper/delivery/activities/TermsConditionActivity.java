package com.hapihyper.delivery.activities;

import android.os.Bundle;
import android.webkit.WebView;

import com.hapihyper.delivery.BaseActivity;
import com.hapihyper.delivery.R;
import com.hapihyper.delivery.modelmanager.ModelManager;
import com.hapihyper.delivery.modelmanager.ModelManagerListener;
import com.hapihyper.delivery.modelmanager.ParseJsonUtil;

public class TermsConditionActivity extends BaseActivity {
    private WebView webView;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_terms_condition);
        initAndSetHeader(R.string.terms_conditions);
        webView = findViewById(R.id.webView);
        getTermsCondition();
    }

    private void getTermsCondition() {
        ModelManager.getGeneralSettings(preferencesManager.getToken(), self,
                true, new ModelManagerListener() {
                    @Override
                    public void onSuccess(String json) {
                        if (ParseJsonUtil.isSuccess(json)) {
                            setResult(ParseJsonUtil.getTermsCondition(json));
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

    private void setResult(String htmlTerms) {
        String mimeType = "text/html";
        String encoding = "utf-8";
        String text = "<html><head>"
                + "<style type=\"text/css\">body{color: #000000;text-align:justify;line-height:1.2}"
                + "</style></head>"
                + "<body>"
                + htmlTerms
                + "</body></html>";

        webView.loadDataWithBaseURL(null, text, mimeType, encoding, null);
    }
}
