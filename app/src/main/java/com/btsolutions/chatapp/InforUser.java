package com.btsolutions.chatapp;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContract;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.media.Image;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.blogspot.atifsoftwares.circularimageview.CircularImageView;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import com.squareup.picasso.Picasso;



import org.checkerframework.common.initializedfields.qual.InitializedFields;

import java.io.IOException;
import java.util.Calendar;
import java.util.HashMap;

import de.hdodenhof.circleimageview.CircleImageView;

public class InforUser extends AppCompatActivity {
    private Button UpdateAccountSettings;
    private TextView userNameTitle;
    private EditText userName, userStatus, userBirth;
    private CircularImageView userProfileImage;
    private DatePickerDialog picker;
    private String curentUserID;
    private FirebaseAuth mAuth;
    private DatabaseReference RootRef;
////

    private static final int GalleryPick = 1;
    private StorageReference UserProfileImageRef;
    private Uri imageUri;
    private ProgressDialog loadingBar;
    private Bitmap bitmap;
    private Toolbar infoToolBar;

    ///


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_infor_user);
        mAuth = FirebaseAuth.getInstance();
        curentUserID = mAuth.getCurrentUser().getUid();
        RootRef = FirebaseDatabase.getInstance().getReference();
        UserProfileImageRef = FirebaseStorage.getInstance().getReference().child("Profile Images");

        InitializeFields();


        userName.setVisibility(View.INVISIBLE);
        userNameTitle.setVisibility(View.VISIBLE);
        UpdateAccountSettings.setOnClickListener(view -> UpdateSettings());

        RetrieveUserInfo();


        userProfileImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
              Intent gallery = new Intent();
              gallery.setType("image/*");
              gallery.setAction(Intent.ACTION_GET_CONTENT);
              startActivityForResult(Intent.createChooser(gallery,"Sellect Image"),GalleryPick);

            }
        });

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode == GalleryPick && resultCode == RESULT_OK){
            imageUri = data.getData();
            try{
                loadingBar.setTitle("Set Profile Image");
                loadingBar.setMessage("Please wait, your profile image is updating");
                loadingBar.setCanceledOnTouchOutside(false);

                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(),imageUri);
                userProfileImage.setImageBitmap(bitmap);
                StorageReference filePath = UserProfileImageRef.child(curentUserID+ ".jpg");
                filePath.putFile(imageUri).addOnCompleteListener(new OnCompleteListener<UploadTask.TaskSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<UploadTask.TaskSnapshot> task) {
                        if(task.isSuccessful()){

                            Toast.makeText(InforUser.this, "Profile Image uploaded successfully", Toast.LENGTH_SHORT).show();
                            final String downloadUrl = task.getResult().getUploadSessionUri().toString();
                            RootRef.child("Users").child(curentUserID).child("image")
                                    .setValue(downloadUrl)
                                    .addOnCompleteListener(new OnCompleteListener<Void>() {
                                        @Override
                                        public void onComplete(@NonNull Task<Void> task) {
                                            if(task.isSuccessful())
                                            {
                                                Toast.makeText(InforUser.this, "Image save in Database, Successfully", Toast.LENGTH_SHORT).show();
                                            }
                                            else
                                            {
                                                String message = task.getException().toString();
                                                Toast.makeText(InforUser.this, "Error" + message, Toast.LENGTH_SHORT).show();
                                            }
                                        }
                                    });
                        }
                        else {
                            String message = task.getException().toString();
                            Toast.makeText(InforUser.this, "Error" + message, Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }catch (IOException e){
                e.printStackTrace();
            }
        }

   }

//    @Override
//    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
//        super.onActivityResult(requestCode, resultCode, data);
//        if(requestCode == CropImage.CROP_IMAGE_ACTIVITY_REQUEST_CODE && resultCode == RESULT_OK){
//            CropImage.ActivityResult result = CropImage.getActivityResult(data);
//            imageUri = result.getUri();
//            userProfileImage.setImageURI(imageUri);
//        }else{
//            Toast.makeText(this, "Error, try again", Toast.LENGTH_SHORT).show();
//        }
//    }


    private void InitializeFields() {
        UpdateAccountSettings = (Button) findViewById(R.id.updat_settings_button);
        userName = (EditText) findViewById(R.id.set_user_name);
        userStatus = (EditText) findViewById(R.id.set_profile_status);
        userBirth = (EditText) findViewById(R.id.set_profile_births);
        userProfileImage = findViewById(R.id.set_profile_image);
        userNameTitle = (TextView) findViewById(R.id.get_user_name);
        infoToolBar = (Toolbar) findViewById(R.id.info_toolbar);
        setSupportActionBar(infoToolBar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowCustomEnabled(true);
        getSupportActionBar().setTitle("Account Settings");
        loadingBar = new ProgressDialog(this);
        userNameTitle.setVisibility(View.INVISIBLE);
        //setting datepicker
        userBirth.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                final Calendar calendar = Calendar.getInstance();
                final int year = calendar.get(Calendar.YEAR);
                final int month = calendar.get(Calendar.MONTH);
                final int day = calendar.get(Calendar.DAY_OF_MONTH);
                picker = new DatePickerDialog(InforUser.this, new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                        userBirth.setText(dayOfMonth + "/" + (month + 1) + "/" + year);
                    }
                }, year, month, day);
                picker.show();
            }
        });

    }



    private void UpdateSettings() {
        String setUserName = userName.getText().toString();
        String setStatus = userStatus.getText().toString();
        String setImage = UserProfileImageRef.getDownloadUrl().toString();
        String SetBirth = userBirth.getText().toString();
        if(TextUtils.isEmpty(setUserName))
        {
            Toast.makeText(this,"please write your user name first...",Toast.LENGTH_SHORT).show();
        }
        if(TextUtils.isEmpty(setStatus))
        {
            Toast.makeText(this,"please write your status",Toast.LENGTH_SHORT).show();
        }

        else{
            HashMap<String,Object> profileMap = new HashMap<>();
            profileMap.put("uid",curentUserID);
            profileMap.put("image", String.valueOf(setImage));
            profileMap.put("name",setUserName);
            profileMap.put("status",setStatus);
            profileMap.put("birth_day",SetBirth);
            RootRef.child("Users").child(curentUserID).updateChildren(profileMap)
                    .addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            if(task.isSuccessful()){
                                sendUserToMainActivity();
                                Toast.makeText(InforUser.this,"Profile Updated Successfully...",Toast.LENGTH_SHORT);
                            }
                            else{
                                String message = task.getException().toString();
                                Toast.makeText(InforUser.this, "Errorr"+ message, Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
        }}
        private void RetrieveUserInfo() {
        RootRef.child("Users").child(curentUserID)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if((snapshot.exists()) && (snapshot.hasChild("name") && (snapshot.hasChild("image"))))
                        {
                             String retrieveUserName = snapshot.child("name").getValue().toString();
                            String retrieveStatus = snapshot.child("status").getValue().toString();
                            String retrieveBirth = snapshot.child("birth_day").getValue().toString();
                            String retrieveProfileImage = snapshot.child("image").getValue().toString();
                            Picasso.get().load(retrieveProfileImage).into(userProfileImage);
                            userName.setText(retrieveUserName);
                            userStatus.setText(retrieveStatus);
                            userBirth.setText(retrieveBirth);
                            userNameTitle.setText(retrieveUserName);

                        }
                        else if((snapshot.exists()) && (snapshot.hasChild("name"))){
                            String retrieveUserName = snapshot.child("name").getValue().toString();
                            String retrieveStatus = snapshot.child("status").getValue().toString();
                            String retrieveBirth = snapshot.child("birth_day").getValue().toString();

                            userName.setText(retrieveUserName);
                            userStatus.setText(retrieveStatus);
                            userBirth.setText(retrieveBirth);
                            userNameTitle.setText(retrieveUserName);
                        }
                        else
                        {
                            userName.setVisibility(View.VISIBLE);
                            userNameTitle.setVisibility(View.INVISIBLE);
                            Toast.makeText(InforUser.this, "Please set & update you profile information ", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });
        }
        private void sendUserToMainActivity(){
            Intent mainIntent = new Intent(InforUser.this,MainActivity.class);
            mainIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(mainIntent);
            finish();
        }
    }

