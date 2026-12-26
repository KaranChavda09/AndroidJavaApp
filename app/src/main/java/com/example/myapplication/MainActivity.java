package com.example.myapplication;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.data.ApiClient;
import com.example.myapplication.data.ApiService;
import com.example.myapplication.model.User;
import android.content.Intent;
import android.widget.Button;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    TextView apiResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        apiResult = findViewById(R.id.apiResult);
        getUserData();
        Button registerButton=findViewById(R.id.registerButton);

        registerButton.setOnClickListener(v->{
            Intent intent=new Intent(MainActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }


    private void getUserData() {

        ApiService apiService = ApiClient.getClient().create(ApiService.class);

        Call<User> call = apiService.getUser();
        call.enqueue(new Callback<User>() {

            @Override
            public void onResponse(
                    Call<User> call,
                    Response<User> response) {

                if (response.isSuccessful() && response.body() != null) {

                    User user = response.body();
                    String result = "ID: " + user.getId()
                                    + "\nName: " + user.getName()
                                    + "\nUsername: " + user.getUsername()
                                    + "\nEmail: " + user.getEmail();

                    apiResult.setText(result);

                } else {
                    apiResult.setText("API Error: " + response.code());
                }
            }

            @Override
            public void onFailure(
                    Call<User> call,
                    Throwable t) {
                apiResult.setText("Error: " + t.getMessage());
            }
        });
    }
}