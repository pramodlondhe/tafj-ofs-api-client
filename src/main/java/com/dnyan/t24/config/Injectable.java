package com.dnyan.t24.config;

import com.google.inject.Guice;

public abstract class Injectable {
    public Injectable() {
        Guice.createInjector().injectMembers(this);
    }
}