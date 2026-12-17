package com.example.myapplication;

import org.junit.Test;
import static org.junit.Assert.*;
import com.example.myapplication.utils.ValidationUtils;

public class ValidationUtilsTest {

    @Test
    public void testValidEmail() {

        assertTrue(
                ValidationUtils.isValidEmail("test@gmail.com")
        );
    }

    @Test
    public void testInvalidEmail() {

        assertFalse(
                ValidationUtils.isValidEmail("testgmail.com")
        );
    }

    @Test
    public void testValidPassword() {

        assertTrue(
                ValidationUtils.isValidPassword("123456")
        );
    }

    @Test
    public void testInvalidPassword() {

        assertFalse(
                ValidationUtils.isValidPassword("123")
        );
    }
}
