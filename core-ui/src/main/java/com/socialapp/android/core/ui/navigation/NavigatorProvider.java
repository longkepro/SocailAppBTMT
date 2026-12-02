package com.socialapp.android.core.ui.navigation;

import androidx.annotation.NonNull;

/**
 * Contract implemented by Application class so feature modules obtain AppNavigator cleanly.
 */
public interface NavigatorProvider {

    @NonNull
    AppNavigator getAppNavigator();
}
