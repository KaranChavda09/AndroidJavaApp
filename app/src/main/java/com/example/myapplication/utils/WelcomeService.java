package com.example.myapplication.utils;

public class WelcomeService {

    private final NameProvider provider;

    public WelcomeService(NameProvider provider) {
        this.provider = provider;
    }

    public String getWelcomeMessage() {
        return "Welcome " + provider.getName();
    }
}
