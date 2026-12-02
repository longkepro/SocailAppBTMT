package com.socialapp.android.feature.profile;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.MutableLiveData;

import com.socialapp.android.core.common.Result;
import com.socialapp.android.core.data.repository.AuthRepository;
import com.socialapp.android.core.data.repository.PostRepository;
import com.socialapp.android.core.data.repository.ProfileRepository;
import com.socialapp.android.core.model.FollowResult;
import com.socialapp.android.core.model.PageMeta;
import com.socialapp.android.core.model.PaginatedResult;
import com.socialapp.android.core.model.Post;
import com.socialapp.android.core.model.UserProfile;
import com.socialapp.android.feature.profile.viewmodel.ProfileViewModel;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.Collections;

public class ProfileViewModelTest {

    @Rule
    public final InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private ProfileRepository profileRepository;
    private PostRepository postRepository;
    private AuthRepository authRepository;

    @Before
    public void setUp() {
        profileRepository = mock(ProfileRepository.class);
        postRepository = mock(PostRepository.class);
        authRepository = mock(AuthRepository.class);

        when(authRepository.isLoggedIn()).thenReturn(true);
        PaginatedResult<Post> emptyFeed = new PaginatedResult<>(
                Collections.<Post>emptyList(),
                new PageMeta(1, 10, 0, 1, false)
        );
        when(postRepository.fetchFeed(
                anyString(), anyInt(), anyInt(), anyString(),
                nullable(Long.class), nullable(String.class), nullable(Long.class), anyString()
        )).thenReturn(new MutableLiveData<>(Result.success(emptyFeed)));
    }

    @Test
    public void toggleFollow_updatesOptimisticallyAndReconcilesWithServer() {
        UserProfile initial = new UserProfile(
                42L, "Alice", null, null, "user", "2026-01-01T00:00:00Z", 10, 5, 3, false
        );
        when(profileRepository.fetchProfile(42L))
                .thenReturn(new MutableLiveData<>(Result.success(initial)));

        MutableLiveData<Result<FollowResult>> followLive = new MutableLiveData<>(Result.loading(null));
        when(profileRepository.toggleFollow(42L)).thenReturn(followLive);

        ProfileViewModel viewModel = new ProfileViewModel(42L, profileRepository, postRepository, authRepository);
        viewModel.toggleFollow();

        Result<UserProfile> optimisticResult = viewModel.getProfile().getValue();
        assertNotNull(optimisticResult);
        assertNotNull(optimisticResult.getData());
        assertTrue(optimisticResult.getData().isFollowing());
        assertEquals(11, optimisticResult.getData().getFollowersCount());

        followLive.setValue(Result.success(new FollowResult(true, 15, "Đã theo dõi.")));

        Result<UserProfile> serverResult = viewModel.getProfile().getValue();
        assertNotNull(serverResult);
        assertNotNull(serverResult.getData());
        assertTrue(serverResult.getData().isFollowing());
        assertEquals(15, serverResult.getData().getFollowersCount());
    }

    @Test
    public void toggleFollow_rollsBackOnApiError() {
        UserProfile initial = new UserProfile(
                42L, "Alice", null, null, "user", "2026-01-01T00:00:00Z", 10, 5, 3, false
        );
        when(profileRepository.fetchProfile(42L))
                .thenReturn(new MutableLiveData<>(Result.success(initial)));

        MutableLiveData<Result<FollowResult>> followLive = new MutableLiveData<>(Result.loading(null));
        when(profileRepository.toggleFollow(42L)).thenReturn(followLive);

        ProfileViewModel viewModel = new ProfileViewModel(42L, profileRepository, postRepository, authRepository);
        viewModel.toggleFollow();

        Result<UserProfile> optimisticResult = viewModel.getProfile().getValue();
        assertNotNull(optimisticResult);
        assertNotNull(optimisticResult.getData());
        assertTrue(optimisticResult.getData().isFollowing());

        followLive.setValue(Result.error("Không thể theo dõi người dùng này.", 422, null));

        Result<UserProfile> rolledBack = viewModel.getProfile().getValue();
        assertNotNull(rolledBack);
        assertNotNull(rolledBack.getData());
        assertFalse(rolledBack.getData().isFollowing());
        assertEquals(10, rolledBack.getData().getFollowersCount());
        assertEquals("Không thể theo dõi người dùng này.", viewModel.getFeedback().getValue());
    }
}
