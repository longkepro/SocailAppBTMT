# SocialApp Android (Java + XML)

Ứng dụng Android native viết bằng **Java 17** và **XML ViewBinding** theo kiến trúc **Multi-Module MVVM**, kết nối với backend Laravel tại `Socail_App`.

## 1. Kiến trúc Module (14 Modules)

Dự án được tách thành tầng hạ tầng dùng chung (`core-*`), các module tính năng (`feature-*`), và module ghép nối (`app`):

| Module | Vai trò |
| --- | --- |
| `:app` | Entrypoint (`SocialApp`, `AppContainer`), `AppNavigatorImpl`, Product Flavors (`dev`, `prod`), cấu hình R8/ProGuard |
| `:core-model` | Các POJO bất biến thuần Java (`User`, `Post`, `Comment`, `Conversation`, `ChatMessage`, `UserNotification`, `PaginatedResult`, ...) |
| `:core-common` | `Result<T>`, `AppExecutors`, `Debouncer`, `DateTimeUtils` (tương thích API 24+), `ImageCompressor` |
| `:core-network` | Retrofit 2, OkHttp, `AuthInterceptor`, `TokenManager` (`EncryptedSharedPreferences`), `SessionEventBus`, `ApiErrorParser`, DTOs & Mappers |
| `:core-database` | Room v1 (`AppDatabase`, DAOs & Entities cache offline cho feed bài viết, hội thoại và tin nhắn) |
| `:core-realtime` | `PusherManager` (`ProcessLifecycleOwner`, tự ngắt kết nối sau 30 giây ở background), `SanctumHttpAuthorizer`, `RealtimePayloadParser` |
| `:core-data` | 7 Repository (`AuthRepository`, `PostRepository`, `CommentRepository`, `ChatRepository`, `NotificationRepository`, `ProfileRepository`, `UploadRepository`) và `RepositoryProvider` |
| `:core-ui` | Material 3 theme, `BaseActivity`, `BaseFragment`, `SimpleViewModelFactory`, `ImageLoader` (Glide), `AppNavigator` |
| `:feature-auth` | `SplashActivity`, `LoginActivity`, `RegisterActivity`, `ForgotPasswordActivity`, `MainActivity` (Bottom Navigation 4 tab + xử lý session 401) |
| `:feature-feed` | `FeedFragment` (bộ lọc All/Following, sắp xếp, danh mục, quảng cáo, cache Room, optimistic voting), `SearchActivity` |
| `:feature-post` | `PostDetailActivity` (render HTML an toàn bằng Jsoup + WebView, bình luận realtime qua `private-comment.{postId}`), `CreatePostActivity` |
| `:feature-chat` | `ConversationListFragment`, `ChatRoomActivity` (phân trang lịch sử ngược, indicator đang nhập có throttle, gửi ảnh) |
| `:feature-notification` | `NotificationFragment` (nhận thông báo realtime qua Pusher, cập nhật unread badge, đánh dấu đã đọc tất cả) |
| `:feature-profile` | `ProfileFragment`, `UserProfileActivity`, `FollowListActivity`, `EditProfileActivity` (follow optimistic, đổi tên/avatar/ảnh bìa/mật khẩu) |

## 2. Yêu cầu môi trường & Cấu hình

- **Android Gradle Plugin**: `8.7.3` | **Gradle Wrapper**: `8.11.1`
- **SDK**: `minSdk = 24`, `compileSdk = 34`
- **JDK**: **JDK 21** (khuyến nghị dùng JBR 21 đi kèm Android Studio: `C:\Program Files\Android\Android Studio\jbr`). Nếu máy cài mặc định JDK mới hơn (ví dụ JDK 25), `gradle.properties` đã cấu hình `org.gradle.java.home`, đồng thời cần đặt `$env:JAVA_HOME` trước khi chạy Gradle trên CLI.

### Cấu hình `local.properties`

Sao chép `local.properties.example` thành `local.properties` ở thư mục gốc của dự án Android và điền thông tin tương ứng:

```properties
sdk.dir=C\:\\Users\\<YOUR_USER>\\AppData\\Local\\Android\\Sdk
PUSHER_APP_KEY=your_pusher_app_key
PUSHER_APP_CLUSTER=ap1
```

> Lưu ý: Nếu chưa cấu hình `PUSHER_APP_KEY`, `PusherManager` sẽ tự động bỏ qua kết nối realtime (no-op) mà không gây crash ứng dụng; dữ liệu vẫn tải bình thường qua REST API.

## 3. Product Flavors & Build Types

Cấu hình trong `app/build.gradle`:

- **Flavors (`environment`)**:
  - `dev`: `applicationIdSuffix ".dev"`, `versionNameSuffix "-dev"`, `BASE_URL = "http://10.0.2.2:8000/"` (trỏ về Laravel chạy local từ Android Emulator).
  - `prod`: `BASE_URL = "https://socialapp-backend.onrender.com/"`.
- **Build Types**:
  - `debug`: `minifyEnabled false`
  - `release`: `minifyEnabled true`, `shrinkResources true`, áp dụng `proguard-rules.pro` bảo toàn DTOs Retrofit/Gson, Room Entities, Pusher, Jsoup và Glide.

## 4. Lệnh Gradle kiểm thử & đóng gói

Mở PowerShell tại `SocialApp_Android` và thiết lập `JAVA_HOME`:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'

# Chạy toàn bộ unit test trên các module
.\gradlew.bat testDebugUnitTest --no-daemon

# Chạy Android Lint trên bản devDebug
.\gradlew.bat :app:lintDevDebug --no-daemon

# Build APK cho môi trường dev & prod
.\gradlew.bat :app:assembleDevDebug :app:assembleProdDebug :app:assembleProdRelease --no-daemon
```

APK đầu ra nằm tại `app/build/outputs/apk/<flavor>/<buildType>/`.

## 5. Ghi chú mở rộng Backend tùy chọn

Ứng dụng đã tương thích hoàn toàn với các REST API và Pusher private channels hiện tại của backend Laravel. Trong tương lai nếu muốn nâng cao trải nghiệm mobile, có thể cân nhắc bổ sung ở phía backend:

1. **Firebase Cloud Messaging (FCM)**: Gửi push notification khi ứng dụng đang đóng hoàn toàn (khi không còn giữ WebSocket Pusher).
2. **Quên mật khẩu qua API / OTP**: Hiện tại backend dùng luồng web/reset truyền thống; bổ sung API gửi OTP xác nhận trực tiếp trên mobile sẽ rút ngắn thao tác trong `ForgotPasswordActivity`.
3. **Thu hồi / xóa tin nhắn hoặc đánh dấu đã đọc từng thông báo riêng lẻ**: Giúp mở rộng thêm thao tác quản trị hội thoại và danh sách thông báo trên thiết bị di động.
