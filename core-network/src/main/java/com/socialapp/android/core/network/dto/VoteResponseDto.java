package com.socialapp.android.core.network.dto;

import androidx.annotation.Nullable;

import com.google.gson.annotations.SerializedName;

public class VoteResponseDto {

    @Nullable
    @SerializedName("message")
    public String message;

    @SerializedName("vote_score")
    public int voteScore;

    @SerializedName("user_vote")
    public int userVote;
}
