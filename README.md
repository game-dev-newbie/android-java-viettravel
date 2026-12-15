# Viet Travel Guide — Cẩm nang du lịch Việt Nam

**Viet Travel Guide** là đồ án ứng dụng Android giúp người dùng khám phá địa điểm du lịch Việt Nam, tìm kiếm theo nhu cầu, xem thông tin chi tiết và lưu những nơi yêu thích. Ứng dụng được xây dựng bằng **Java và XML**, lấy dữ liệu từ REST API và lưu danh sách yêu thích trên thiết bị bằng SQLite.

Đồ án vận dụng mô hình **MVVM kết hợp Repository**, quản lý trạng thái giao diện bằng ViewModel/LiveData, xử lý yêu cầu bất đồng bộ và kiểm thử các luồng sử dụng trên điện thoại thật.

## Chức năng chính

| Màn hình | Chức năng |
|---|---|
| **Trang chủ** | Banner địa điểm nổi bật, tự chuyển sau 3 giây; ba nhóm Thiên nhiên, Lịch sử, Biển đảo; mỗi nhóm tối đa 4 card; mở chi tiết, tìm kiếm hoặc xem thêm theo danh mục. |
| **Khám phá** | Danh mục và tỉnh/thành lấy từ API; lọc thêm địa điểm nổi bật; Áp dụng và Đặt lại bộ lọc; phân trang 4 địa điểm/trang bằng Prev/Next. |
| **Chi tiết địa điểm** | Hiển thị mô tả, lịch sử, văn hóa, kiến trúc, thông tin tham quan, hoạt động, thẻ, liên hệ và nguồn tham khảo; ẩn mục thiếu dữ liệu; lưu hoặc bỏ yêu thích. |
| **Thư viện ảnh** | Vuốt ảnh trong màn hình chi tiết, hiển thị số thứ tự ảnh; mở ảnh toàn màn hình tại đúng vị trí đã chọn và vuốt xem tiếp. |
| **Yêu thích** | Lưu địa điểm vào SQLite, xem danh sách, xóa trực tiếp trên card và mở lại chi tiết; cập nhật danh sách khi quay lại màn hình. |
| **Tìm kiếm** | Chờ 400 ms sau khi ngừng nhập trước khi tìm; hủy yêu cầu cũ khi đổi từ khóa; xóa nhanh từ khóa; tự tải tiếp nếu kết quả vượt quá 50 địa điểm. |

Các luồng tải dữ liệu có trạng thái đang tải, thành công, rỗng, lỗi và thử lại. Ứng dụng giữ dữ liệu Home khi chuyển tab, lưu lựa chọn bộ lọc và khôi phục trạng thái màn hình khi Activity được tạo lại. Banner tạm dừng khi rời Home hoặc ứng dụng xuống nền.

## Công nghệ sử dụng

| Thành phần | Công nghệ |
|---|---|
| Ngôn ngữ và giao diện | Java, XML, Material Components |
| Kiến trúc | MVVM, Repository |
| Quản lý trạng thái | ViewModel, LiveData, SavedStateHandle |
| Kết nối API | Retrofit 2.12.0, Gson Converter 2.12.0 |
| Tải ảnh | Picasso 2.8 |
| Lưu trữ cục bộ | SQLiteOpenHelper, DAO |
| Danh sách và ảnh | GridView, BaseAdapter, ViewPager2, RecyclerView.Adapter |
| Điều hướng | Activity, Fragment, BottomNavigationView |
| Xử lý bất đồng bộ | Retrofit Callback, ExecutorService, Handler |
| Kiểm thử | JUnit 4, AndroidX Test, ActivityScenario |

## Kiến trúc và tổ chức mã nguồn

```mermaid
flowchart TD
    UI[Activity / Fragment] --> VM[ViewModel]
    VM --> REPO[Repository]
    REPO --> API[Retrofit / REST API]
    REPO --> DAO[FavoriteDAO / SQLite]
    VM --> STATE[LiveData / UiState]
    STATE --> UI
```

- **Activity/Fragment:** nhận thao tác, quan sát trạng thái và cập nhật giao diện.
- **ViewModel:** quản lý dữ liệu, bộ lọc, phân trang, vòng đời yêu cầu và trạng thái màn hình.
- **Repository:** làm việc với API hoặc nguồn lưu trữ cục bộ, trả kết quả về ViewModel.
- **Adapter:** gán dữ liệu và ảnh vào card hoặc trang ảnh, chuyển thao tác nhấn về màn hình.
- **DAO/DatabaseHelper:** đọc và ghi SQLite; Repository thực hiện các thao tác này trên luồng nền.

```text
app/src/main/
├── java/com/example/projectviettravel/
│   ├── adapter/           # Adapter địa điểm, yêu thích, banner và ảnh
│   ├── data/
│   │   ├── local/         # SQLiteOpenHelper và FavoriteDAO
│   │   ├── mapper/        # Chuyển Place thành FavoritePlace
│   │   ├── model/         # Các model dữ liệu
│   │   ├── remote/        # Retrofit, API service và response DTO
│   │   └── repository/    # Repository địa điểm, danh mục, tỉnh/thành, yêu thích
│   ├── ui/
│   │   ├── main/
│   │   ├── home/
│   │   ├── explore/
│   │   ├── detail/
│   │   ├── imageviewer/
│   │   ├── favorite/
│   │   └── search/
│   └── utils/             # UiState và các tiện ích
├── res/                   # Layout XML, drawable, chuỗi và giao diện
└── AndroidManifest.xml

app/src/test/              # Unit test và dữ liệu mẫu
app/src/androidTest/       # Kiểm thử trên thiết bị hoặc emulator
```

## Nguồn dữ liệu

### REST API

Base URL đang cấu hình trong [ApiClient.java](app/src/main/java/com/example/projectviettravel/data/remote/ApiClient.java):

```text
https://viettravel-api.onrender.com/api/v1/
```

| Phương thức | Endpoint | Dữ liệu |
|---|---|---|
| GET | `categories` | Danh sách danh mục |
| GET | `provinces` | Danh sách tên tỉnh/thành |
| GET | `places` | Danh sách địa điểm và thông tin phân trang |
| GET | `places/{id}` | Chi tiết một địa điểm |

Endpoint `places` hỗ trợ các tham số `category`, `province`, `search`, `featured`, `page` và `limit`. Ví dụ yêu cầu lọc Thiên nhiên, nổi bật, trang đầu:

```text
GET /api/v1/places?category=nature&featured=true&page=1&limit=4
```

Lựa chọn “Tất cả” được biểu diễn bằng `null` để Retrofit bỏ qua tham số. Khi tắt lọc nổi bật, ứng dụng cũng bỏ tham số `featured`.

Để dùng backend khác, thay `BASE_URL` trong `ApiClient.java`; URL cần kết thúc bằng `/` và backend cần giữ cấu trúc phản hồi tương thích với các DTO. Mã nguồn backend được triển khai riêng với ứng dụng Android.

### SQLite

Danh sách yêu thích nằm trong database **`viettravel.db`**, bảng **`favorite_places`**. Các trường gồm:

```text
place_id (khóa chính), name, province, thumbnail_url,
short_description, latitude, longitude, saved_at
```

Mỗi địa điểm được lưu một lần theo ID. Người dùng có thể xem dữ liệu yêu thích đã lưu và xóa khỏi danh sách bằng dữ liệu cục bộ. Ảnh phụ thuộc vào bộ nhớ đệm của Picasso hoặc kết nối mạng; việc tải chi tiết đầy đủ vẫn sử dụng API.

## Cài đặt và chạy

### Cấu hình dự án

| Thuộc tính | Giá trị hiện tại |
|---|---|
| Application ID | `com.example.projectviettravel` |
| Phiên bản ứng dụng | `1.0` — versionCode `1` |
| Android tối thiểu | Android 8.1 — API 27 |
| Compile SDK / Target SDK | 37 / 37 |
| Android Gradle Plugin | 9.3.3 |
| Gradle Wrapper | 9.5.0 |
| Mức tương thích mã Java | Java 11 |

### Chạy bằng Android Studio

1. Mở thư mục gốc dự án bằng Android Studio có hỗ trợ cấu hình Gradle/AGP trên.
2. Cài Android SDK Platform 37 qua SDK Manager nếu chưa có.
3. Cấu hình Gradle JDK tương thích; môi trường kiểm thử của đồ án dùng JBR đi kèm Android Studio. Mức Java 11 trong `compileOptions` là mức tương thích mã nguồn, không phải yêu cầu dùng JDK 11 để chạy Gradle.
4. Đồng bộ Gradle. Lần đầu cần Internet để tải Gradle và các thư viện.
5. Kết nối điện thoại bật USB debugging hoặc chọn emulator từ API 27 trở lên.
6. Chọn module `app` và nhấn **Run**. Cần kết nối Internet để tải danh mục, địa điểm và ảnh từ API.

Android Studio tạo `local.properties` chứa đường dẫn Android SDK của máy phát triển; không dùng nguyên đường dẫn SDK từ một máy khác.

### Build bằng dòng lệnh

Chạy tại thư mục gốc dự án. Với PowerShell trên Windows:

```powershell
.\gradlew.bat assembleDebug
```

Nếu terminal chưa có Java phù hợp, đặt `JAVA_HOME` tới JBR của Android Studio trước khi chạy. Ví dụ với vị trí cài đặt mặc định trên Windows:

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
.\gradlew.bat assembleDebug
```

APK debug được tạo tại:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Trên macOS/Linux, dùng `./gradlew` thay cho `.\gradlew.bat`.

## Kiểm thử

Chạy unit test và phân tích lint:

```powershell
.\gradlew.bat testDebugUnitTest lintDebug
```

Chạy kiểm thử chức năng khi điện thoại hoặc emulator đã kết nối:

```powershell
.\gradlew.bat connectedDebugAndroidTest --no-configuration-cache
```

Các ca dùng API thật cần Internet và backend phản hồi. Những trường hợp lỗi mạng, timeout, dữ liệu sai và phản hồi đến muộn được kiểm tra bằng nguồn dữ liệu mô phỏng trong unit test. Kiểm thử SQLite có database kiểm thử riêng; ca tích hợp trái tim có bước khôi phục bản ghi ban đầu.

Kết quả ghi nhận ngày **15/12/2026**:

| Hạng mục | Kết quả |
|---|---|
| Unit test | 53/53 đạt |
| Kiểm thử trên Vivo V2110, Android 13 | 11/11 đạt |
| Build debug | Thành công |
| Android Lint | 0 lỗi, 24 cảnh báo |

Các nhóm kiểm thử chính: dữ liệu API và xử lý lỗi; trạng thái Home; bộ lọc và phân trang; debounce tìm kiếm; lưu/xóa SQLite; chi tiết và thư viện ảnh; điều hướng, khôi phục Activity và tạm dừng banner khi xuống nền.

Báo cáo HTML được tạo sau khi chạy kiểm thử:

- Unit test: `app/build/reports/tests/testDebugUnitTest/index.html`.
- Kiểm thử thiết bị: `app/build/reports/androidTests/connected/debug/index.html`.
- Lint: `app/build/reports/lint-results-debug.html`.

## Tài liệu đồ án

- [Mô tả cấu trúc giao diện](LAYOUT_STRUCTURE.md).
- [Yêu cầu và các giai đoạn triển khai chức năng](FUNCTIONAL_IMPLEMENTATION.md).
- [Các kiểm thử quan trọng: bước thực hiện, kết quả mong đợi và đánh giá](BAO_CAO_KIEM_THU.md).
