package com.socialapp.android.core.model;

import androidx.annotation.NonNull;

public final class VoteResult {

    private final int voteScore;
    private final int userVote;
    @NonNull
    private final String message;

    public VoteResult(int voteScore, int userVote, @NonNull String message) {
        this.voteScore = voteScore;
        this.userVote = userVote;
        this.message = message;
    }

    public int getVoteScore() {
        return voteScore;
    }

    public int getUserVote() {
        return userVote;
    }

    @NonNull
    public String getMessage() {
        return message;
    }
}
