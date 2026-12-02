package com.socialapp.android.core.ui.base;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

/**
 * Lightweight ViewModelProvider.Factory for manual DI without reflection overhead.
 */
public final class SimpleViewModelFactory<T extends ViewModel> implements ViewModelProvider.Factory {

    public interface Creator<T extends ViewModel> {
        @NonNull
        T create();
    }

    private final Creator<T> creator;

    public SimpleViewModelFactory(@NonNull Creator<T> creator) {
        this.creator = creator;
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <VM extends ViewModel> VM create(@NonNull Class<VM> modelClass) {
        return (VM) creator.create();
    }
}
