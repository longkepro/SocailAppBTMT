package com.socialapp.android.core.network.dto;

import androidx.annotation.NonNull;

import com.google.gson.annotations.SerializedName;

public class ReportRequest {

    @NonNull
    @SerializedName("reason")
    public final String reason;

    public ReportRequest(@NonNull String reason) {
        this.reason = reason;
    }
}
