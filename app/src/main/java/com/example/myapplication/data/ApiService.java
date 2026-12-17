package com.example.myapplication.data;
import com.example.myapplication.model.User;

import retrofit2.Call;
import retrofit2.http.GET;

public interface ApiService {
    @GET("users/1")
    Call<User> getUser();
}