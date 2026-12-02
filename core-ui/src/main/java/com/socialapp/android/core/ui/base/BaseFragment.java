package com.socialapp.android.core.ui.base;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewbinding.ViewBinding;

import com.google.android.material.snackbar.Snackbar;
import com.socialapp.android.core.ui.navigation.AppNavigator;
import com.socialapp.android.core.ui.navigation.NavigatorProvider;

public abstract class BaseFragment<VB extends ViewBinding> extends Fragment {

    @Nullable
    private VB binding;

    @NonNull
    protected abstract VB inflateBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container);

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = inflateBinding(inflater, container);
        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @NonNull
    protected VB getBinding() {
        if (binding == null) {
            throw new IllegalStateException("ViewBinding accessed outside fragment view lifecycle.");
        }
        return binding;
    }

    @NonNull
    protected AppNavigator getNavigator() {
        return ((NavigatorProvider) requireActivity().getApplication()).getAppNavigator();
    }

    protected void showToast(@NonNull String message) {
        if (getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }

    protected void showSnackbar(@NonNull String message) {
        if (binding != null) {
            Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_SHORT).show();
        }
    }
}
