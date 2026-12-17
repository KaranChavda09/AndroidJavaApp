package com.example.myapplication;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

import com.example.myapplication.utils.NameProvider;
import com.example.myapplication.utils.WelcomeService;

public class WelcomeServiceTest {

    @Test
    public void testWelcomeMessage() {

        NameProvider provider = mock(NameProvider.class);

        when(provider.getName()).thenReturn("Karan");

        WelcomeService service = new WelcomeService(provider);

        assertEquals(
                "Welcome Karan",
                service.getWelcomeMessage()
        );

        verify(provider).getName();
    }
}
