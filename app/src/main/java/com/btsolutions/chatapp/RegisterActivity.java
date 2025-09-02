package com.btsolutions.chatapp;



import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;

import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class RegisterActivity extends AppCompatActivity {
    private Button CreateAccountButton;
    private EditText UserEmail,UserPassword,UserName,UserConfirmPassword;
    private TextView AlreadyHaveAccoundtLink,textAdImage;
    private DatabaseReference RootRef;
    private FirebaseAuth mAuth;
    private ProgressDialog loadingBar;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
           mAuth = FirebaseAuth.getInstance();
           RootRef = FirebaseDatabase.getInstance().getReference();
        InitializedFields();
        AlreadyHaveAccoundtLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
sendUserToLoginActivity();
            }
        });
        CreateAccountButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                CreateNewAccount();
            }
        });}
            private void CreateNewAccount(){

                String email = UserEmail.getText().toString();
                String password = UserPassword.getText().toString();
                String confirmpassword = UserConfirmPassword.getText().toString();

           if(TextUtils.isEmpty(email)){
               Toast.makeText(this, "Please enter email", Toast.LENGTH_SHORT).show();
           }
                if(TextUtils.isEmpty(password)){
                    Toast.makeText(this, "Please enter password", Toast.LENGTH_SHORT).show();
                }
                if(TextUtils.isEmpty(confirmpassword)){
                    Toast.makeText(this, "Please enter confirm password", Toast.LENGTH_SHORT).show();
                }
                else
                {
                    loadingBar.setTitle("Creating New Account");
                    loadingBar.setMessage("Please wait");
                    loadingBar.setCanceledOnTouchOutside(true);
                    loadingBar.show();

            mAuth.createUserWithEmailAndPassword(email,password)
        .addOnCompleteListener(task ->  {

                if(task.isSuccessful()){

                    String currentUserID = mAuth.getCurrentUser().getUid();
                    RootRef.child("Users").child(currentUserID).setValue("");
                    sendUserToMainActivity();
                    Toast.makeText(RegisterActivity.this, "Account Create Successfully", Toast.LENGTH_SHORT).show();
                    loadingBar.dismiss();
                }
                else {
                    String message = task.getException().toString();
                    Toast.makeText(RegisterActivity.this, "Error" + message, Toast.LENGTH_SHORT).show();
                    loadingBar.dismiss();
                }

        });
                }
            }



    private void InitializedFields(){
        CreateAccountButton = (Button) findViewById(R.id.buttonSigUp);
        UserEmail = (EditText) findViewById(R.id.inputEmail);
        UserPassword = (EditText) findViewById(R.id.inputPassword);

        UserConfirmPassword = (EditText) findViewById(R.id.inputConfirmPassword);
        AlreadyHaveAccoundtLink = (TextView) findViewById(R.id.textSignIn);
loadingBar = new ProgressDialog(this);


    }
    private void sendUserToLoginActivity(){
        Intent loginIntent = new Intent(RegisterActivity.this,LoginActivity.class);
        startActivity(loginIntent);
    }
    private void sendUserToMainActivity(){
        Intent mainIntent = new Intent(RegisterActivity.this,MainActivity.class);
       mainIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(mainIntent);
        finish();
    }
}