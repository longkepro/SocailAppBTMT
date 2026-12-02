package com.socialapp.android.core.network.api;

import com.socialapp.android.core.network.dto.MessageResponseDto;
import com.socialapp.android.core.network.dto.NotificationPaginatedResponseDto;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface NotificationApi {

    @GET("realtime/notifications")
    Call<NotificationPaginatedResponseDto> getNotifications(@Query("page") Integer page);

    @POST("realtime/notifications/mark-all-read")
    Call<MessageResponseDto> markAllRead();
}
