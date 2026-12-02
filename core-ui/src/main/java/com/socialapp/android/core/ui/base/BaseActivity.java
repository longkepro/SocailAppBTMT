package com.socialapp.android.core.ui.base;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewbinding.ViewBinding;

import com.google.android.material.snackbar.Snackbar;
import com.socialapp.android.core.ui.navigation.AppNavigator;
import com.socialapp.android.core.ui.navigation.NavigatorProvider;

public abstract class BaseActivity<VB extends ViewBinding> extends AppCompatActivity {

    private VB binding;

    @NonNull
    protected abstract VB inflateBinding(@NonNull LayoutInflater inflater);

    protected void onViewReady(@Nullable Bundle savedInstanceState) {
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = inflateBinding(getLayoutInflater());
        setContentView(binding.getRoot());
        onViewReady(savedInstanceState);
    }

    @NonNull
    protected VB getBinding() {
        return binding;
    }

    @NonNull
    protected AppNavigator getNavigator() {
        return ((NavigatorProvider) getApplication()).getAppNavigator();
    }

    protected void showToast(@NonNull String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    protected void showSnackbar(@NonNull String message) {
        Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_SHORT).show();
    }
}
