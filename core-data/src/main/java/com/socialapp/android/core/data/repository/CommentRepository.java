package com.socialapp.android.core.data.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;

import com.socialapp.android.core.common.Result;
import com.socialapp.android.core.model.Comment;
import com.socialapp.android.core.model.PaginatedResult;
import com.socialapp.android.core.network.api.CommentApi;
import com.socialapp.android.core.network.dto.CreateCommentRequest;
import com.socialapp.android.core.network.dto.ReportRequest;
import com.socialapp.android.core.network.dto.UpdateCommentRequest;
import com.socialapp.android.core.network.mapper.DomainMappers;

public final class CommentRepository {

    private final CommentApi commentApi;

    public CommentRepository(@NonNull CommentApi commentApi) {
        this.commentApi = commentApi;
    }

    @NonNull
    public LiveData<Result<PaginatedResult<Comment>>> fetchComments(long postId, int page, int limit) {
        return RepositoryHelper.enqueue(
                commentApi.getComments(postId, page, limit),
                res -> DomainMappers.toPaginatedResult(res, dto -> DomainMappers.toComment(dto, postId))
        );
    }

    @NonNull
    public LiveData<Result<PaginatedResult<Comment>>> fetchReplies(long postId, long commentId, int page) {
        return RepositoryHelper.enqueue(
                commentApi.getReplies(commentId, page),
                res -> DomainMappers.toPaginatedResult(res, dto -> DomainMappers.toComment(dto, postId))
        );
    }

    @NonNull
    public LiveData<Result<Comment>> createComment(
            long postId,
            @Nullable Long parentId,
            @NonNull String content
    ) {
        return RepositoryHelper.enqueue(
                commentApi.createComment(new CreateCommentRequest(content, postId, parentId)),
                wrapper -> wrapper.data != null ? DomainMappers.toComment(wrapper.data, postId) : null
        );
    }

    @NonNull
    public LiveData<Result<Comment>> updateComment(long postId, long commentId, @NonNull String content) {
        return RepositoryHelper.enqueue(
                commentApi.updateComment(commentId, new UpdateCommentRequest(content)),
                wrapper -> wrapper.data != null ? DomainMappers.toComment(wrapper.data, postId) : null
        );
    }

    @NonNull
    public LiveData<Result<String>> deleteComment(long commentId) {
        return RepositoryHelper.enqueue(
                commentApi.deleteComment(commentId),
                dto -> dto.message != null ? dto.message : "Đã xóa bình luận."
        );
    }

    @NonNull
    public LiveData<Result<String>> reportComment(long commentId, @NonNull String reason) {
        return RepositoryHelper.enqueue(
                commentApi.reportComment(commentId, new ReportRequest(reason)),
                dto -> dto.message != null ? dto.message : "Đã gửi báo cáo."
        );
    }
}
