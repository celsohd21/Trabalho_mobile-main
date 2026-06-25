package com.registro_e_atendimento_dechamados.app;

import android.app.Application;
import com.parse.Parse;

public class App extends Application {
    @Override
    public void onCreate() {
        super.onCreate();

        Parse.initialize(new Parse.Configuration.Builder(this)
                .applicationId("sandbox-app-id")
                .server("https://parseapi.back4app.com/")
                .build()
        );
    }
}
