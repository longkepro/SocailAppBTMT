package com.socialapp.android.core.network.api;

import com.socialapp.android.core.network.dto.ConversationDto;
import com.socialapp.android.core.network.dto.MessageDto;
import com.socialapp.android.core.network.dto.PaginatedResponseDto;
import com.socialapp.android.core.network.dto.SendMessageRequest;
import com.socialapp.android.core.network.dto.TypingRequest;
import com.socialapp.android.core.network.dto.UpdateReadMessageRequest;
import com.socialapp.android.core.network.dto.UpdateReadResponseDto;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ChatApi {

    @GET("realtime/conversations")
    Call<PaginatedResponseDto<ConversationDto>> getConversations(
            @Query("page") Integer page,
            @Query("per_page") Integer perPage
    );

    @GET("realtime/messages/{receiverId}")
    Call<PaginatedResponseDto<MessageDto>> getMessages(
            @Path("receiverId") long receiverId,
            @Query("page") Integer page,
            @Query("per_page") Integer perPage
    );

    @POST("realtime/sendmessage")
    Call<MessageDto> sendMessage(@Body SendMessageRequest request);

    @POST("realtime/updateReadMessageForReceiver")
    Call<UpdateReadResponseDto> updateReadMessage(@Body UpdateReadMessageRequest request);

    @POST("realtime/chat/typing")
    Call<Void> sendTyping(@Body TypingRequest request);
}
