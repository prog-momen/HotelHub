package com.hotelhub.ui;

@FunctionalInterface
public interface HotelEnvironmentFactory {
    HotelEnvironment createEnvironment(boolean printNotifications);
}
