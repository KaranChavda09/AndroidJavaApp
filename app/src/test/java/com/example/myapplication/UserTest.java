package com.example.myapplication;

import org.junit.Test;
import static org.junit.Assert.*;

import com.example.myapplication.model.User;

public class UserTest {

    @Test
    public void testUserDetails() {

        User user = new User(
                1,
                "Karan",
                "karan",
                "karan@gmail.com"
        );

        assertEquals(1, user.getId());
        assertEquals("Karan", user.getName());
        assertEquals("karan", user.getUsername());
        assertEquals("karan@gmail.com", user.getEmail());
    }
}