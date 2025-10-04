package com.hapihyper.delivery.activities;

import android.Manifest;
import android.content.Intent;
import android.graphics.Bitmap;
import android.media.ThumbnailUtils;
import android.os.Bundle;
import android.provider.MediaStore;
import androidx.annotation.Nullable;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.hapihyper.delivery.BaseActivity;
import com.hapihyper.delivery.R;
import com.hapihyper.delivery.modelmanager.ModelManager;
import com.hapihyper.delivery.modelmanager.ModelManagerListener;
import com.hapihyper.delivery.utility.NetworkUtil;
import com.karumi.dexter.Dexter;
import com.karumi.dexter.PermissionToken;
import com.karumi.dexter.listener.PermissionDeniedResponse;
import com.karumi.dexter.listener.PermissionGrantedResponse;
import com.karumi.dexter.listener.PermissionRequest;
import com.karumi.dexter.listener.single.PermissionListener;
import com.rm.freedrawview.FreeDrawView;
import com.rm.freedrawview.PathDrawnListener;

public class SignatureActivity extends BaseActivity {
    FreeDrawView mSignatureView;
    ImageView imageUndo, imageClear, imageGallery, imageCamera;
    boolean isSign = false, isPhoto = false;
    TextView btnSubmit;
    public final int REQUEST_IMAGE_CAPTURE_IMAGE_ONE = 1;
    Bitmap receiverSignBitmap, receiverPhotoBitmap;
    EditText edtReceiverName;
    private DatabaseReference ref;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signature);
        mSignatureView = findViewById(R.id.signatureView);
        imageUndo = findViewById(R.id.imageUndo);
        imageClear = findViewById(R.id.imageClear);
        imageGallery = findViewById(R.id.imageGallery);
        imageCamera = findViewById(R.id.imageCamera);
        btnSubmit = findViewById(R.id.submitButton);
        edtReceiverName = findViewById(R.id.edtNameReceiver);
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        ref = database.getReference();

        imageCamera.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Dexter.withActivity(SignatureActivity.this)
                        .withPermission(Manifest.permission.CAMERA)
                        .withListener(new PermissionListener() {
                            @Override
                            public void onPermissionGranted(PermissionGrantedResponse response) {
                                openCamera();
                            }

                            @Override
                            public void onPermissionDenied(PermissionDeniedResponse response) {

                            }

                            @Override
                            public void onPermissionRationaleShouldBeShown(PermissionRequest permission, PermissionToken token) {
                                token.continuePermissionRequest();
                            }
                        }).check();
            }
        });


        imageUndo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mSignatureView.undoLast();
                if (mSignatureView.getUndoCount() == 0) {
                    isSign = false;
                }
            }
        });

        imageClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
               // mSignatureView.clearDrawAndHistory();
                isSign = false;
            }
        });

        mSignatureView.setOnPathDrawnListener(new PathDrawnListener() {
            @Override
            public void onPathStart() {

            }

            @Override
            public void onNewPathDrawn() {
                isSign = true;
            }
        });


        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validate()) {
                    mSignatureView.getDrawScreenshot(new FreeDrawView.DrawCreatorListener() {
                        @Override
                        public void onDrawCreated(Bitmap draw) {
                            receiverSignBitmap = draw;

                            if (NetworkUtil.checkNetworkAvailable(SignatureActivity.this)) {
                                String name = edtReceiverName.getText().toString();
                                sentData(preferencesManager.getToken(), globalValue.getCurrentOrder().getId(), name, globalValue.getCurrentOrder().getPassengerId(), globalValue.getCurrentOrder().getDriverId(), receiverPhotoBitmap, receiverSignBitmap);
                            } else {
                                Toast.makeText(self, getString(R.string.no_intenet), Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onDrawCreationError() {
                            showToast(getString(R.string.sign_error));
                        }
                    });
                }
            }
        });
    }

    private void sentData(String token, String tripId, String name, String passengerId, String userId, Bitmap userPhoto, Bitmap sign) {
        ModelManager.signature(SignatureActivity.this, token, tripId, name, passengerId, userId, userPhoto, sign, true, new ModelManagerListener() {
            @Override
            public void onError() {
                Toast.makeText(self, getString(R.string.message_have_some_error), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onSuccess(String json) {
                preferencesManager.setDriverCurrentScreen("");
                preferencesManager.setDriverIsNotInTrip();
                preferencesManager.setCurrentOrderId("");

                preferencesManager.setDriverStatus("1");
                ref.child("user").child(preferencesManager.getUserID()).child("status").setValue("1");
                preferencesManager.setDriverCurrentScreen("");
                preferencesManager.setDriverIsNotInTrip();
                gotoActivityWithClearTop(RequestPassengerActivity.class);
                finish();
            }
        });
    }

    public boolean validate() {
        if (edtReceiverName.getText().toString().isEmpty()) {
            showToast(getString(R.string.validation_name));
            return false;
        }
        if (!isSign) {
            showToast(getString(R.string.validation_sign));
            return false;
        }
        if (!isPhoto) {
            showToast(getString(R.string.validation_picture));
            return false;
        }
        return true;
    }

    private void showToast(String message) {
        Toast.makeText(SignatureActivity.this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE_CAPTURE_IMAGE_ONE) {
            if (resultCode == RESULT_OK) {
                Bundle extras = data.getExtras();
                Bitmap imageBitmap = (Bitmap) extras.get("data");
                setImgPhoto1(imageBitmap);
                isPhoto = true;
            }
        }
    }

    public void setImgPhoto1(Bitmap imageBitmap) {
        int dimension = getSquareCropDimensionForBitmap(imageBitmap);
        Bitmap imageConvert = ThumbnailUtils.extractThumbnail(imageBitmap, dimension, dimension);
        receiverPhotoBitmap = imageConvert;
        imageCamera.setImageBitmap(imageConvert);
    }

    public int getSquareCropDimensionForBitmap(Bitmap bitmap) {
        return Math.min(bitmap.getWidth(), bitmap.getHeight());
    }

    private void openCamera() {
        Intent takePictureIntent = new Intent(
                MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent
                .resolveActivity(getPackageManager()) != null) {
            startActivityForResult(takePictureIntent,
                    REQUEST_IMAGE_CAPTURE_IMAGE_ONE);
        }
    }
}
