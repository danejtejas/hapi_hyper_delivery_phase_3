package com.hapihyper.delivery.activities;


import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.ThumbnailUtils;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.androidquery.AQuery;
import com.hapihyper.delivery.BaseActivity;
import com.hapihyper.delivery.R;
import com.hapihyper.delivery.adapters.StateAdapter;
import com.hapihyper.delivery.fragment.RegisterFragment;
import com.hapihyper.delivery.modelmanager.ModelManager;
import com.hapihyper.delivery.modelmanager.ModelManagerListener;
import com.hapihyper.delivery.modelmanager.ParseJsonUtil;
import com.hapihyper.delivery.object.StateObj;
import com.hapihyper.delivery.utility.ImageUtil;
import com.hapihyper.delivery.utility.NetworkUtil;
import com.hapihyper.delivery.utility.PermissionUtil;
import com.hapihyper.delivery.widget.CircleImageView;
import com.hapihyper.delivery.widget.TextViewPixeden;
import com.soundcloud.android.crop.Crop;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by Administrator on 10/26/2016.
 */
public class SignUpActivity extends BaseActivity implements View.OnClickListener {
    private EditText txtUpdateNameDrive, txtUpdatePhone, txtUpdateEmail, txtPassword, txtUpdateAddress, sp_city, txtUpdatePostCode, txtAccount;
    private Spinner sp_state;
    private CircleImageView imgProfile;
    public static int SELECT_PHOTO = 1000;
    ArrayList<StateObj> listStates = new ArrayList<>();
    private TextViewPixeden btnSave;
    private Bitmap yourSelectedImage;
    private ImageButton btnBackUpdate;

    StateAdapter adapterStates;
    public final int REQUEST_IMAGE_CAPTURE_IMAGE_TWO = 3;
    private static final int MY_PERMISSIONS_REQUEST = 102;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);
        initUI();
        initControl();
        initData();
    }

    public void initUI() {
        txtUpdateNameDrive = (EditText) findViewById(R.id.txtUpdateNameDrive);
        txtUpdatePhone = (EditText) findViewById(R.id.txtUpdatePhone);
        txtAccount = (EditText) findViewById(R.id.txtAccount);
        txtUpdateEmail = (EditText) findViewById(R.id.txtUpdateEmail);
        txtPassword = (EditText) findViewById(R.id.txtPassword);
        txtUpdateAddress = (EditText) findViewById(R.id.txtUpdateAddress);
        sp_city = (EditText) findViewById(R.id.sp_city);
        txtUpdatePostCode = (EditText) findViewById(R.id.txtUpdatePostCode);
        sp_state = (Spinner) findViewById(R.id.sp_state);
        imgProfile = (CircleImageView) findViewById(R.id.imgProfile);
        btnSave = (TextViewPixeden) findViewById(R.id.btnSave);
        btnBackUpdate = (ImageButton) findViewById(R.id.btnBackUpdate);

        adapterStates = new StateAdapter(self, listStates);
        sp_state.setAdapter(adapterStates);
    }

    public void initControl() {
        imgProfile.setOnClickListener(this);
        btnSave.setOnClickListener(this);
        btnBackUpdate.setOnClickListener(this);
    }

    public void initData() {
        setDateStates();
    }

    public boolean validate() {
//        if (listStates.size() <= 0) {
//            Toast.makeText(self, getString(R.string.messsage_state_empty), Toast.LENGTH_SHORT).show();
//            setDateStates();
//            return false;
//        }
        if (!NetworkUtil.checkNetworkAvailable(self)) {
            Toast.makeText(SignUpActivity.this, getString(R.string.msg_check_net_work), Toast.LENGTH_SHORT).show();
            return false;
        }

        if (yourSelectedImage == null) {
            Toast.makeText(SignUpActivity.this, getString(R.string.lblValidateImage), Toast.LENGTH_SHORT).show();
            return false;
        }
        if (txtUpdateNameDrive.getText().toString().equals("")) {
            txtUpdateNameDrive.requestFocus();
            Toast.makeText(SignUpActivity.this, getString(R.string.message_name), Toast.LENGTH_SHORT).show();
            return false;
        }
        if (txtUpdatePhone.getText().toString().equals("")) {
            txtUpdatePhone.requestFocus();
            Toast.makeText(SignUpActivity.this, getString(R.string.message_phone), Toast.LENGTH_SHORT).show();
            return false;
        }
        if (txtUpdateEmail.getText().toString().equals("")) {
            txtUpdateEmail.requestFocus();
            Toast.makeText(SignUpActivity.this, getString(R.string.message_email), Toast.LENGTH_SHORT).show();
            return false;
        }
        if (!isValidEmailAddress(txtUpdateEmail.getText().toString())) {
            txtUpdateEmail.requestFocus();
            Toast.makeText(SignUpActivity.this, getString(R.string.message_email2), Toast.LENGTH_SHORT).show();
            return false;
        }
        if (txtPassword.getText().toString().equals("")) {
            txtPassword.requestFocus();
            Toast.makeText(SignUpActivity.this, getString(R.string.message_password), Toast.LENGTH_SHORT).show();
            return false;

        }
        if (txtUpdateAddress.getText().toString().equals("")) {
            txtUpdateAddress.requestFocus();
            Toast.makeText(SignUpActivity.this, getString(R.string.message_address), Toast.LENGTH_SHORT).show();
            return false;
        }
        if (sp_city.getText().toString().equals("")) {
            Toast.makeText(SignUpActivity.this, getString(R.string.message_State), Toast.LENGTH_SHORT).show();
            sp_city.requestFocus();
            return false;
        }
        if (txtUpdatePostCode.getText().toString().equals("")) {
            txtUpdatePostCode.requestFocus();
            Toast.makeText(SignUpActivity.this, getString(R.string.message_postcode), Toast.LENGTH_SHORT).show();
            return false;
        }
//        if (!txtAccount.getText().toString().equals("")) {
//            if (!isValidEmailAddress(txtAccount.getText().toString())) {
//                txtAccount.requestFocus();
//                Toast.makeText(SignUpActivity.this, getString(R.string.message_Acount2), Toast.LENGTH_SHORT).show();
//                return false;
//            }
//        }
        return true;
    }

    public boolean isValidEmailAddress(String email) {
        String ePattern = "^[a-zA-Z0-9.!#$%&'*+/=?^_`{|}~-]+@((\\[[0-9]{1,3}\\.[0-9]{1,3}\\.[0-9]{1,3}\\.[0-9]{1,3}\\])|(([a-zA-Z\\-0-9]+\\.)+[a-zA-Z]{2,}))$";
        java.util.regex.Pattern p = java.util.regex.Pattern.compile(ePattern);
        java.util.regex.Matcher m = p.matcher(email);
        return m.matches();
    }

    public void sendData() {
        if (validate()) {
            String stateId = "0";
            if (listStates.size() > 0) {
                stateId = listStates.get(sp_state.getSelectedItemPosition()).getStateId();
            }

            ModelManager.registerAccount(this, txtUpdateNameDrive.getText().toString(), txtUpdatePhone.getText().toString(), txtUpdateEmail.getText().toString(),
                    txtPassword.getText().toString(), txtUpdateAddress.getText().toString(), stateId, sp_city.getText().toString(), txtUpdatePostCode.getText().toString(), txtAccount.getText().toString(),
                    yourSelectedImage, true, new ModelManagerListener() {
                        @Override
                        public void onError() {
                            Toast.makeText(self, getString(R.string.message_have_some_error), Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onSuccess(String json) {
                            if (ParseJsonUtil.isSuccess(json)) {
                                finish();
                            }
                            Toast.makeText(SignUpActivity.this, ParseJsonUtil.getMessage(json), Toast.LENGTH_SHORT).show();

                        }
                    });
        }
    }


    public void setDateStates() {
        if (NetworkUtil.checkNetworkAvailable(getBaseContext())) {
            ModelManager.getAllSates(this, true, new ModelManagerListener() {
                @Override
                public void onError() {
                    Toast.makeText(self, getString(R.string.loadding_state_error), Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onSuccess(String json) {
                    if (ParseJsonUtil.isSuccess(json)) {
                        if (listStates.size() > 0) {
                            listStates.clear();
                        }
//                    listStates = new ArrayList<StateObj>();
                        List<StateObj> listTemp = ParseJsonUtil.parseListStates(json);
                        if (listTemp != null) {
                            listStates.addAll(listTemp);
                            adapterStates.notifyDataSetChanged();
                        }
                    } else {
                        Toast.makeText(self, ParseJsonUtil.getMessage(json), Toast.LENGTH_SHORT).show();
                    }
                }
            });
        } else {
            Toast.makeText(self, getString(R.string.no_intenet), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.imgProfile:
                if (PermissionUtil.checkReadWriteStoragePermission(SignUpActivity.this)) {
                   // Crop.pickImage(SignUpActivity.this);
                    if (ContextCompat.checkSelfPermission(getBaseContext(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                        // Permission is not granted
                        ActivityCompat.requestPermissions(SignUpActivity.this, new String[]{Manifest.permission.CAMERA}, MY_PERMISSIONS_REQUEST);
                        return;
                    }
                    Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                    if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
                        startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE_IMAGE_TWO);
                    }
                }
                break;
            case R.id.btnSave:
                sendData();
                break;
            case R.id.btnBackUpdate:
                finish();
                break;
        }
    }

    private void beginCrop(Uri source) {
        Uri destination = Uri.fromFile(new File(getCacheDir(), "cropped"));
        Crop.of(source, destination).asSquare().start(this);
    }

    private void handleCrop(int resultCode, Intent result) {
        if (resultCode == RESULT_OK) {
            InputStream imageStream = null;
            try {
                imageStream = getContentResolver().openInputStream(Crop.getOutput(result));
                yourSelectedImage = BitmapFactory.decodeStream(imageStream);
                AQuery aQuery = new AQuery(this);
                aQuery.id(R.id.imgProfile).image(yourSelectedImage);

            } catch (FileNotFoundException e) {
                e.printStackTrace();
            }

        } else if (resultCode == Crop.RESULT_ERROR) {
            Toast.makeText(this, Crop.getError(result).getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    /*@Override
    protected void onActivityResult(int requestCode, int resultCode, Intent imageReturnedIntent) {
        super.onActivityResult(requestCode, resultCode, imageReturnedIntent);
        if (requestCode == Crop.REQUEST_PICK && resultCode == RESULT_OK) {
            beginCrop(imageReturnedIntent.getData());
        } else if (requestCode == Crop.REQUEST_CROP) {
            handleCrop(resultCode, imageReturnedIntent);
        }
    }*/


    @Override
    protected void onActivityResult(int requestCode, int resultCode,
                                    Intent imageReturnedIntent) {
       /* if (shareFaceBook) {
            ((ShareFragment) fragments[SHARE]).shareFaceBook(requestCode,
                    resultCode, imageReturnedIntent);
        }*/
        super.onActivityResult(requestCode, resultCode, imageReturnedIntent);
       // switch (requestCode) {
            //case REQUEST_IMAGE_CAPTURE_IMAGE_TWO:
        if (requestCode == Crop.REQUEST_PICK && resultCode == RESULT_OK) {
            beginCrop(imageReturnedIntent.getData());
        } else if (requestCode == Crop.REQUEST_CROP) {
            handleCrop(resultCode, imageReturnedIntent);
        }
             //   break;
     //   }
    }
}
