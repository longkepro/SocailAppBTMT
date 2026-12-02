package com.socialapp.android.feature.feed;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.MutableLiveData;

import com.socialapp.android.core.common.Result;
import com.socialapp.android.core.data.repository.AuthRepository;
import com.socialapp.android.core.data.repository.PostRepository;
import com.socialapp.android.core.model.Advertisement;
import com.socialapp.android.core.model.Category;
import com.socialapp.android.core.model.PageMeta;
import com.socialapp.android.core.model.PaginatedResult;
import com.socialapp.android.core.model.Post;
import com.socialapp.android.core.model.User;
import com.socialapp.android.core.model.VoteResult;
import com.socialapp.android.feature.feed.viewmodel.FeedViewModel;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

public class FeedViewModelTest {

    @Rule
    public final InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private PostRepository postRepository;
    private AuthRepository authRepository;

    @Before
    public void setUp() {
        postRepository = mock(PostRepository.class);
        authRepository = mock(AuthRepository.class);

        when(authRepository.isLoggedIn()).thenReturn(true);
        when(postRepository.fetchCategories())
                .thenReturn(new MutableLiveData<>(Result.success(Collections.<Category>emptyList())));
        when(postRepository.fetchAdvertisements(anyString()))
                .thenReturn(new MutableLiveData<>(Result.success(Collections.<Advertisement>emptyList())));
        when(postRepository.observeCachedFeed(anyString()))
                .thenReturn(new MutableLiveData<>(Collections.<Post>emptyList()));
    }

    @Test
    public void votePost_updatesOptimisticallyAndReconcilesWithServer() {
        Post initialPost = samplePost(10L, "Hello", 5, 0);
        PaginatedResult<Post> page = new PaginatedResult<>(
                Collections.singletonList(initialPost),
                new PageMeta(1, 10, 1, 1, false)
        );
        when(postRepository.fetchFeed(
                anyString(), anyInt(), anyInt(), anyString(),
                nullable(Long.class), nullable(String.class), nullable(Long.class), anyString()
        )).thenReturn(new MutableLiveData<>(Result.success(page)));

        MutableLiveData<Result<VoteResult>> upvoteLiveData = new MutableLiveData<>(Result.loading(null));
        when(postRepository.upvote(10L)).thenReturn(upvoteLiveData);

        FeedViewModel viewModel = new FeedViewModel(postRepository, authRepository);
        viewModel.votePost(initialPost, true);

        List<Post> optimisticList = viewModel.getPosts().getValue();
        assertNotNull(optimisticList);
        assertEquals(1, optimisticList.size());
        assertEquals(6, optimisticList.get(0).getVoteScore());
        assertEquals(1, optimisticList.get(0).getUserVote());

        upvoteLiveData.setValue(Result.success(new VoteResult(8, 1, "Đã bình chọn.")));

        List<Post> reconciledList = viewModel.getPosts().getValue();
        assertNotNull(reconciledList);
        assertEquals(8, reconciledList.get(0).getVoteScore());
        assertEquals(1, reconciledList.get(0).getUserVote());
    }

    @Test
    public void votePost_rollsBackOnApiError() {
        Post initialPost = samplePost(10L, "Hello", 5, 0);
        PaginatedResult<Post> page = new PaginatedResult<>(
                Collections.singletonList(initialPost),
                new PageMeta(1, 10, 1, 1, false)
        );
        when(postRepository.fetchFeed(
                anyString(), anyInt(), anyInt(), anyString(),
                nullable(Long.class), nullable(String.class), nullable(Long.class), anyString()
        )).thenReturn(new MutableLiveData<>(Result.success(page)));

        MutableLiveData<Result<VoteResult>> upvoteLiveData = new MutableLiveData<>(Result.loading(null));
        when(postRepository.upvote(10L)).thenReturn(upvoteLiveData);

        FeedViewModel viewModel = new FeedViewModel(postRepository, authRepository);
        viewModel.votePost(initialPost, true);

        List<Post> optimisticList = viewModel.getPosts().getValue();
        assertNotNull(optimisticList);
        assertEquals(6, optimisticList.get(0).getVoteScore());

        upvoteLiveData.setValue(Result.error("Mất kết nối máy chủ", 500, null));

        List<Post> rolledBackList = viewModel.getPosts().getValue();
        assertNotNull(rolledBackList);
        assertEquals(5, rolledBackList.get(0).getVoteScore());
        assertEquals(0, rolledBackList.get(0).getUserVote());
        assertEquals("Mất kết nối máy chủ", viewModel.getError().getValue());
    }

    @Test
    public void setSort_refreshesFeedFromPageOne() {
        Post newestPost = samplePost(1L, "Newest", 1, 0);
        PaginatedResult<Post> newestPage = new PaginatedResult<>(
                Collections.singletonList(newestPost),
                new PageMeta(1, 10, 1, 1, false)
        );
        when(postRepository.fetchFeed(
                eq("all_newest_all"), eq(1), eq(10), eq("newest"),
                isNull(), isNull(), isNull(), eq("all")
        )).thenReturn(new MutableLiveData<>(Result.success(newestPage)));

        Post popularPost = samplePost(99L, "Popular", 25, 0);
        PaginatedResult<Post> popularPage = new PaginatedResult<>(
                Collections.singletonList(popularPost),
                new PageMeta(1, 10, 1, 1, false)
        );
        when(postRepository.fetchFeed(
                eq("all_popular_all"), eq(1), eq(10), eq("popular"),
                isNull(), isNull(), isNull(), eq("all")
        )).thenReturn(new MutableLiveData<>(Result.success(popularPage)));

        FeedViewModel viewModel = new FeedViewModel(postRepository, authRepository);
        viewModel.setSort("popular");

        assertEquals("popular", viewModel.getSort());
        verify(postRepository).fetchFeed("all_popular_all", 1, 10, "popular", null, null, null, "all");

        List<Post> posts = viewModel.getPosts().getValue();
        assertNotNull(posts);
        assertEquals(1, posts.size());
        assertEquals(99L, posts.get(0).getId());
    }

    private static Post samplePost(long id, String title, int voteScore, int userVote) {
        User author = new User(1L, "Tester", "tester@example.com", null, null, "user", true, null, "2026-01-01T00:00:00Z");
        return new Post(
                id,
                title,
                null,
                "<p>Body</p>",
                null,
                null,
                null,
                "2026-01-01T00:00:00Z",
                null,
                author,
                0,
                voteScore,
                userVote,
                false
        );
    }
}
