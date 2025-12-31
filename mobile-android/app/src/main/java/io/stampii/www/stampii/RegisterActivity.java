package io.stampii.www.stampii;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.support.annotation.NonNull;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;



public class RegisterActivity extends AppCompatActivity {

    private EditText editTextFName;
    private EditText editTextLName;
    private EditText editTextPassword;
    private EditText editTextPassword2;
    private EditText editTextEmail;
    private Button buttonSubmit;
    private FirebaseAuth mAuth;
    private FirebaseDatabase database;
    private ProgressDialog progressDialog;
    private static final String TAG = "RegisterActivity";
    private FirebaseUser user;
    private UserRegistration userDetails = new UserRegistration();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Log out any currently logged in users.
        mAuth = FirebaseAuth.getInstance();
        if (mAuth != null) {
            mAuth.getInstance().signOut();
        }

        // Link the resources
        editTextFName = (EditText) findViewById(R.id.editTextFName);
        editTextLName = (EditText) findViewById(R.id.editTextLName);
        editTextEmail = (EditText) findViewById(R.id.editTextEmail);
        editTextPassword = (EditText) findViewById(R.id.editTextPassword);
        buttonSubmit = (Button) findViewById(R.id.buttonSubmit);
        progressDialog = new ProgressDialog(this);

        // Submit functionality
        // TODO Add REGEX
        buttonSubmit.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                String email = editTextEmail.getText().toString().trim();
                String fname = editTextFName.getText().toString().trim();
                String lname = editTextLName.getText().toString().trim();

                // Sets up the time value to put as the key
                Calendar cal = Calendar.getInstance();
                Date date=cal.getTime();
                DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
                // Sets up the value for the reference in the root node
                String formattedDate=dateFormat.format(date);

                userDetails.setFname(fname);
                userDetails.setLname(lname);
                userDetails.setEmail(email);
                userDetails.setRegDate(formattedDate);

                authenticateUser();
            }
        });

    }

    private void authenticateUser() {
        // Set the userRegistration details

        String email = editTextEmail.getText().toString().trim();
        String password  = editTextPassword.getText().toString().trim();

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        Context context = getApplicationContext();
                        if (task.isSuccessful()) {

                            // Sign in success, update UI with the signed-in user's information
                            Log.d(TAG, "createUserWithEmail:success");
                            FirebaseUser user = mAuth.getCurrentUser();
                            Toast.makeText(context,user.getUid(),Toast.LENGTH_LONG).show();

                            progressDialog.setMessage("Registering, please wait...");
                            progressDialog.show();

                            DatabaseReference myRef = FirebaseDatabase.getInstance().getReference("users");
                            myRef.child(user.getUid()).setValue(userDetails);
                            //userDetails.getLname() + ", " + userDetails.getFname()
                            Toast.makeText(RegisterActivity.this, "Database upload success!",
                                    Toast.LENGTH_LONG).show();

                            startActivity(new Intent(getApplicationContext(), LoginActivity.class));


                        } else {
                            // If sign in fails, display a message to the user.
                            Log.w(TAG, "createUserWithEmail:failure", task.getException());
                            Toast.makeText(RegisterActivity.this, "Authentication failed.",
                                    Toast.LENGTH_LONG).show();

                        }

                        // ...
                    }
                });
    }




}
