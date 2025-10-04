package com.hapihyper.delivery.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.hapihyper.delivery.BaseActivity;
import com.hapihyper.delivery.R;
import com.hapihyper.delivery.config.PreferencesManager;
import com.hapihyper.delivery.object.BankListRes;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import co.paystack.android.PaystackSdk;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class BankTransferActivity extends AppCompatActivity {

    List<BankListRes> datumList = new ArrayList<>();
    List<String> bankName = new ArrayList<>();
    EditText etAccNo,etIfscCode,etAmount;
    AutoCompleteTextView spinBankName;
    String selectedBankCode;
    String transactionReference;
    protected PreferencesManager preferencesManager;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_bank_transfer);

        //PaystackSdk.setPublicKey(getString(R.string.pay_stack_public_key));

        Button btnSubmit = findViewById(R.id.btn_submit);
        etAccNo = findViewById(R.id.ev_account_no);
        //etIfscCode = findViewById(R.id.et_Ifsc_Code);
        etAmount = findViewById(R.id.et_amt);
        preferencesManager = PreferencesManager.getInstance(this);
       // spinBankName = findViewById(R.id.bankAutoCompleteTextView);

        //bankList();

        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                initiatePayment();
            }
        });
    }

   /* public void bankList(){
        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder()
                .url("https://api.paystack.co/bank")
                .addHeader("Authorization", "Bearer sk_test_e201ec410f2d03987d8667b5dcd10f60b27fb726")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {

            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                if (response.isSuccessful()) {
                    String res = response.body().string();
                    if (res != null) {
                        try {
                            JSONObject object = new JSONObject(res);
                            JSONArray myData = object.getJSONArray("data");
                            for (int i = 0; i < myData.length(); i++) {
                                JSONObject bankObject = myData.getJSONObject(i);
                                BankListRes bankListRes = new BankListRes();
                                bankListRes.setId(bankObject.getInt("id"));
                                bankListRes.setName(bankObject.getString("name"));
                                bankListRes.setCode(bankObject.getString("code"));
                                bankListRes.setSupportsTransfer(bankObject.getBoolean("supports_transfer"));
                                bankListRes.setCountry(bankObject.getString("country"));
                                bankListRes.setType(bankObject.getString("type"));
                                bankName.add(bankObject.getString("name"));
                                datumList.add(bankListRes);
                                Log.d("MY_RES", "onResponse: "+datumList);
                            }

                        } catch (Exception e) {
                           // Log.d(TAG, "onResponse: "+e);
                        }
                    }
                }
            }
        });

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.drop_down, bankName);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spinBankName.setAdapter(adapter);

        spinBankName.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                BankListRes selectedBank = datumList.get(position);
                String selectedBankCode = selectedBank.getCode();
            }
        });
    }*/

    private void initiatePayment(){
        OkHttpClient client = new OkHttpClient();

        MediaType JSON = MediaType.parse("application/json; charset=utf-8");

        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("email", etAccNo.getText().toString());
            jsonObject.put("amount", etAmount.getText().toString());
            jsonObject.put("token",preferencesManager.getToken());
            jsonObject.put("user_id",preferencesManager.getUserID());
        } catch (Exception e) {
            e.printStackTrace();
        }

        String jsonString = jsonObject.toString();

        RequestBody body = RequestBody.create(JSON, jsonString);

        Request request = new Request.Builder()
                .url("https://hapihyper.com/admin/api/InitiateTransaction")
                .post(body)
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
                    try {
                        jsonResponse = new JSONObject(responseBody);

                        //dataObject = jsonResponse.getJSONObject("data");
                        paymentLink = jsonResponse.getString("data");
                        //transactionReference = dataObject.getString("reference");

                        startActivity(new Intent(BankTransferActivity.this,WebViewActivity.class)
                                .putExtra("URL",paymentLink));
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }
                } else {
                    // Handle the error
                    Log.e("Payment Error", "Payment initialization failed: " + response.message());
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        observingPayment();
    }

    private void observingPayment(){

        OkHttpClient client = new OkHttpClient();

        String url = "https://api.paystack.co/transaction/verify/" + transactionReference;

        Request request = new Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer sk_test_e201ec410f2d03987d8667b5dcd10f60b27fb726")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                // Handle failure
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                if (response.isSuccessful()) {
                    // Handle the successful response
                    String responseData = response.body().string();
                    // Process the JSON response here

                    try {
                        JSONObject jsonResponse = new JSONObject(responseData);
                        JSONObject dataObject = jsonResponse.getJSONObject("data");
                        String status = dataObject.getString("status");
                        String reference = dataObject.getString("reference");
                        Log.d("STATUS", "onResponse: "+status+" reference"+reference);
                        Log.d("DATA", "onResponse: "+dataObject);
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }
                    System.out.println("Response: " + responseData);
                } else {
                    // Handle the error response
                    System.err.println("Error: " + response.message());
                }
            }
        });
    }
}