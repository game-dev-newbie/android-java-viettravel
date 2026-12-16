# VIETNAM TRAVEL GUIDE — ANDROID FUNCTIONAL IMPLEMENTATION SPECIFICATION

**Version:** 2.0  
**Project:** Vietnam Travel Guide  
**Platform:** Android Native (Java + XML)  
**Architecture:** MVVM + Repository  
**Networking:** Retrofit + Gson  
**Image Loading:** Picasso  
**Local Storage:** SQLiteOpenHelper + DAO  
**UI Components:** GridView, ViewPager2, BottomNavigationView, Material Components  
**Implementation Strategy:** Incremental Development — One Feature at a Time

---

# 1. Mục tiêu của giai đoạn triển khai

Ứng dụng Android đã hoàn thiện giao diện XML tĩnh và bước đầu kết nối thành công với Backend Express.

Hiện tại, hệ thống đã hoạt động được luồng cơ bản:

```text
Express Backend
    ↓
TravelApiService
    ↓
PlaceRepository
    ↓
HomeViewModel
    ↓
HomeFragment
    ↓
PlaceGridAdapter
    ↓
GridView
```

Ứng dụng đã có thể hiển thị dữ liệu API cho một Category Section trong HomeFragment.

Tuy nhiên, các chức năng khác vẫn chưa hoàn thiện hoặc chưa được kiểm thử. Đặc biệt, ứng dụng cần được bổ sung khả năng xử lý Loading, Empty, Error, Retry, vòng đời Fragment và các trạng thái giao diện.

## 1.1. Mục tiêu chính

Hoàn thiện lần lượt các chức năng:

1. Chuẩn hóa nền tảng networking và xử lý UI State.
2. Hoàn thiện một Category Section đang chạy trong Home.
3. Mở rộng Home thành ba Category Section.
4. Hoàn thiện Banner Home.
5. Hoàn thiện điều hướng giữa ba Fragment.
6. Xây dựng Explore với Category, Province, Featured Filter.
7. Hoàn thiện Pagination trong Explore.
8. Xây dựng PlaceDetail với nội dung API và Gallery.
9. Hoàn thiện ImageViewer.
10. Xây dựng Favorite bằng SQLite.
11. Xây dựng Search với debounce và kết quả GridView.
12. Kiểm thử tích hợp, vòng đời ứng dụng và các trạng thái ngoại lệ.

## 1.2. Nguyên tắc triển khai bắt buộc

**Không xây dựng toàn bộ chức năng cùng lúc.**

Mỗi chức năng phải được triển khai theo trình tự:

```text
Kiểm tra code hiện tại
        ↓
Xác định chức năng cần làm
        ↓
Chỉnh sửa các file liên quan
        ↓
Build ứng dụng
        ↓
Chạy thử trên điện thoại thật
        ↓
Kiểm tra trường hợp thành công
        ↓
Kiểm tra trường hợp lỗi
        ↓
Xác nhận hoàn thành
        ↓
Chuyển sang chức năng tiếp theo
```

Agent chỉ được thực hiện **một giai đoạn hoặc một nhiệm vụ con được chỉ định trong mỗi lượt làm việc**.

Không tự động thực hiện tất cả các giai đoạn sau khi hoàn thành một giai đoạn.

Khi kết thúc nhiệm vụ, Agent phải báo cáo kết quả để người phát triển kiểm tra trước khi giao nhiệm vụ tiếp theo.

---

# 2. Trạng thái project và những thành phần cần bảo toàn

## 2.1. Các thành phần đã có

Project đã có:

- 4 Activity.
- 3 Fragment.
- 16 XML Layout chính.
- Drawable Resource và ảnh placeholder.
- Java Model theo API Contract.
- Response DTO phục vụ Retrofit.
- SQLite Schema `favorite_places`.
- Các package được tổ chức theo MVVM + Repository.
- Retrofit, Gson và Picasso.
- Một luồng API lấy Place theo Category đã chạy được.

Không được tự ý thay thế hoặc xây dựng lại các thành phần này nếu không có lý do kỹ thuật cụ thể.

## 2.2. Các file Java chính

```text
com.example.projectviettravel/
│
├── ui/
│   ├── main/
│   │   ├── MainActivity.java
│   │   └── MainViewModel.java
│   │
│   ├── home/
│   │   ├── HomeFragment.java
│   │   └── HomeViewModel.java
│   │
│   ├── explore/
│   │   ├── ExploreFragment.java
│   │   └── ExploreViewModel.java
│   │
│   ├── favorite/
│   │   ├── FavoriteFragment.java
│   │   └── FavoriteViewModel.java
│   │
│   ├── search/
│   │   ├── SearchActivity.java
│   │   └── SearchViewModel.java
│   │
│   ├── detail/
│   │   ├── PlaceDetailActivity.java
│   │   └── PlaceDetailViewModel.java
│   │
│   └── imageviewer/
│       └── ImageViewerActivity.java
│
├── adapter/
│   ├── PlaceGridAdapter.java
│   ├── FavoriteGridAdapter.java
│   ├── BannerPagerAdapter.java
│   ├── GalleryPagerAdapter.java
│   └── ImageViewerPagerAdapter.java
│
├── data/
│   ├── model/
│   │   ├── Category.java
│   │   ├── Place.java
│   │   ├── PlaceDetail.java
│   │   ├── PlaceImage.java
│   │   └── FavoritePlace.java
│   │
│   ├── remote/
│   │   ├── ApiClient.java
│   │   ├── TravelApiService.java
│   │   └── dto/
│   │       ├── ApiResponse.java
│   │       ├── PaginatedResponse.java
│   │       └── Pagination.java
│   │
│   ├── local/
│   │   ├── DatabaseHelper.java
│   │   └── FavoriteDao.java
│   │
│   ├── mapper/
│   │   └── FavoriteMapper.java
│   │
│   └── repository/
│       ├── PlaceRepository.java
│       ├── CategoryRepository.java
│       └── FavoriteRepository.java
│
│
└── utils/
    ├── Constants.java
    ├── AppContainer.java
    └── CategoryIconMapper.java
```

Đây là cấu trúc mục tiêu dựa trên thiết kế đã thống nhất.

Agent phải kiểm tra file thực tế. Không được giả định rằng tất cả các class trên đều đã được tạo hoặc có đầy đủ phương thức.

Nếu một class chưa có thì chỉ tạo khi giai đoạn hiện tại thật sự cần đến nó.

## 2.3. Quy định không thay đổi cấu trúc dữ liệu

Giữ nguyên 5 Java Model:

- `Category`
- `Place`
- `PlaceDetail extends Place`
- `PlaceImage`
- `FavoritePlace`

Giữ nguyên ba Response DTO:

- `ApiResponse<T>`
- `PaginatedResponse<T>`
- `Pagination`

Giữ nguyên bảng SQLite:

`favorite_places`

Không tự ý bổ sung trường dữ liệu hoặc thiết kế bảng mới.

Có thể bổ sung getter, setter, constructor hoặc tiện ích ánh xạ nếu cần, nhưng không được thay đổi ý nghĩa của các thuộc tính đã thống nhất.

---

# 3. API Contract được sử dụng

Backend Express hiện cung cấp các endpoint sau.

| Endpoint | Mục đích | Response Data |
|---|---|---|
| `GET /api/v1/categories` | Danh sách danh mục | `List<Category>` |
| `GET /api/v1/provinces` | Danh sách tên tỉnh/thành phố | `List<String>` |
| `GET /api/v1/places` | Danh sách địa điểm theo bộ lọc | `List<Place>` + Pagination |
| `GET /api/v1/places/:id` | Chi tiết địa điểm | `PlaceDetail` |

## 3.1. API lấy danh sách địa điểm

```http
GET /api/v1/places
```

Các query parameter:

| Parameter | Type | Ý nghĩa |
|---|---|---|
| `category` | String | ID Category |
| `province` | String | Tên tỉnh/thành phố |
| `search` | String | Từ khóa tìm kiếm |
| `featured` | Boolean | Lọc địa điểm nổi bật |
| `page` | Integer | Trang hiện tại |
| `limit` | Integer | Số phần tử tối đa |

Quy tắc:

- Tham số không sử dụng được truyền `null` trong Retrofit để bỏ qua.
- Khi không lọc Featured, không gửi `featured=false`.
- Mặc định trang đầu tiên có `page=1`.
- Home sử dụng `limit=4` cho mỗi Category Section.
- Explore sử dụng `limit=4`.
- Search không có nút phân trang trên UI.
- Không tự tạo tham số API ngoài Contract.

## 3.2. API Provinces mới

```http
GET /api/v1/provinces
```

Dữ liệu trả về là danh sách `String` tên tỉnh/thành phố.

Nếu backend sử dụng cùng response envelope như các endpoint trước:

```json
{
  "success": true,
  "message": "Success",
  "data": [
    "Quảng Ninh",
    "Ninh Bình",
    "Đà Nẵng"
  ]
}
```

thì Retrofit có thể khai báo:

```java
@GET("provinces")
Call<ApiResponse<List<String>>> getProvinces();
```

**Bắt buộc kiểm tra JSON response thực tế trước khi triển khai.** Ví dụ trên mô tả cấu trúc dự kiến, không được xem là bằng chứng rằng backend đang trả chính xác envelope này.

Không tạo Java Model `Province`.

Không hardcode danh sách tỉnh/thành trong Android.

Có thể bổ sung `ProvinceRepository` hoặc một phương thức lấy tỉnh/thành trong Repository phù hợp, nhưng không cần tạo thêm các tầng không cần thiết.

---

# 4. Quy định kiến trúc và trách nhiệm từng lớp

## 4.1. Luồng dữ liệu từ Backend đến UI

```text
Backend Express
    ↓ HTTP response
Retrofit + Gson
    ↓ Java Object
Repository
    ↓ Callback / Result
ViewModel
    ↓ LiveData
Fragment / Activity
    ↓ Adapter
GridView / ViewPager2
```

## 4.2. Nhiệm vụ từng lớp

### ApiClient

- Khởi tạo Retrofit.
- Cấu hình Base URL.
- Cấu hình Gson Converter.
- Cung cấp TravelApiService.
- Không chứa logic giao diện.

### TravelApiService

- Khai báo các endpoint.
- Ánh xạ query parameter.
- Khai báo kiểu response.
- Không trực tiếp cập nhật UI.

### Repository

- Làm việc với Retrofit hoặc SQLite.
- Xử lý kết quả thành công/thất bại.
- Cung cấp dữ liệu cho ViewModel.
- Không chứa tham chiếu Fragment hoặc Activity.

### ViewModel

- Quản lý dữ liệu của màn hình.
- Quản lý Loading, Success, Empty, Error.
- Giữ các bộ lọc, trang hiện tại và trạng thái đã tải.
- Cung cấp LiveData cho UI.
- Không giữ tham chiếu trực tiếp đến View XML.

### Fragment / Activity

- Ánh xạ các View.
- Khởi tạo Adapter.
- Đăng ký sự kiện.
- Observe LiveData.
- Hiển thị các trạng thái.
- Điều hướng màn hình.

### Adapter

- Nhận dữ liệu.
- Inflate item XML.
- Bind dữ liệu.
- Tải ảnh bằng Picasso.
- Phát sự kiện tương tác khi cần.
- Không gọi API hoặc SQLite trực tiếp.

---

# 5. Chuẩn hóa trạng thái giao diện

Đây là nhiệm vụ ưu tiên đầu tiên vì Home hiện chưa xử lý đầy đủ Loading và Error.

## 5.1. Các trạng thái cần có

Mỗi phần giao diện phụ thuộc vào dữ liệu bất đồng bộ phải quản lý tối thiểu:

| State | Ý nghĩa | UI |
|---|---|---|
| Idle | Chưa bắt đầu tải | Trạng thái ban đầu |
| Loading | Đang tải dữ liệu | ProgressBar |
| Success | Tải thành công, có dữ liệu | GridView / Content |
| Empty | Tải thành công nhưng dữ liệu rỗng | Empty State |
| Error | Request thất bại | Error State + Retry |

Không đồng nhất Empty với Error.

Ví dụ:

- HTTP 200 với `data=[]`: Empty.
- Mất kết nối Internet: Error.
- HTTP 500: Error.
- HTTP 200 với bốn Place: Success.

## 5.2. Thiết kế State Management

Có thể xây dựng một class tái sử dụng:

```text
UiState<T>
│
├── Status
│   ├── IDLE
│   ├── LOADING
│   ├── SUCCESS
│   ├── EMPTY
│   └── ERROR
│
├── data: T
└── message: String
```

Class này chỉ mang dữ liệu trạng thái, không chứa các View Android.

Nếu project đã có LiveData riêng cho `loading`, `error` và `data` thì không bắt buộc chuyển đổi ngay sang `UiState<T>`.

Tuy nhiên, Agent phải chọn một chiến lược quản lý trạng thái nhất quán, tránh để các cờ mâu thuẫn.

Ví dụ không được xảy ra:

```text
Loading = true
Error visible = true
GridView visible = true
Empty visible = true
```

trong trường hợp tải dữ liệu lần đầu.

## 5.3. Phân biệt tải lần đầu và tải lại

Cần thiết kế hai hành vi:

**Initial Loading**

- Chưa có dữ liệu.
- Hiện ProgressBar.
- Ẩn Empty/Error.
- Khi thành công, hiển thị nội dung.

**Refresh / Retry**

- Đã có dữ liệu trước đó.
- Có thể giữ lại nội dung cũ trong lúc tải lại.
- Không xóa dữ liệu chỉ vì vừa bắt đầu request.
- Nếu request lỗi, giữ dữ liệu cũ và hiển thị thông báo lỗi phù hợp.

Không bắt buộc có Pull-to-Refresh trong giai đoạn này.

## 5.4. Quy tắc quản lý lifecycle

- Không gọi Retrofit trực tiếp trong Fragment.
- Không giữ View trong ViewModel.
- Observe LiveData bằng `getViewLifecycleOwner()`.
- Không tự động tải lại dữ liệu không cần thiết khi View được tạo lại.
- Không cập nhật View đã bị hủy.
- Quản lý hoặc hủy request không còn phù hợp khi cần.
- Dừng Handler và các tác vụ UI khi Fragment không còn hiển thị.

---

# 6. GIAI ĐOẠN 1 — Chuẩn hóa Networking và API Error Handling

**Mục tiêu:** Hoàn thiện nền tảng xử lý response trước khi mở rộng thêm chức năng giao diện.

## 6.1. File cần kiểm tra

```text
data/remote/ApiClient.java
data/remote/TravelApiService.java
data/remote/dto/ApiResponse.java
data/remote/dto/PaginatedResponse.java
data/remote/dto/Pagination.java
data/repository/PlaceRepository.java
```

## 6.2. Công việc

### Bước 1. Kiểm tra ApiClient

- Base URL chính xác.
- URL kết thúc bằng dấu `/`.
- Retrofit dùng GsonConverterFactory.
- Không tạo nhiều Retrofit instance không cần thiết.
- HTTPS hoạt động trên điện thoại thật.
- Không hardcode URL ở nhiều file.

### Bước 2. Kiểm tra TravelApiService

Đảm bảo có đầy đủ:

```java
getCategories()
getProvinces()
getPlaces(...)
getPlaceDetail(String id)
```

### Bước 3. Chuẩn hóa Repository

Repository cần phân biệt:

- HTTP 2xx thành công.
- HTTP 4xx.
- HTTP 5xx.
- Response body null.
- Response báo `success=false`.
- Dữ liệu danh sách rỗng.
- Lỗi mất Internet.
- Timeout.
- Request bị hủy.

Không trả một danh sách rỗng thay thế cho mọi trường hợp lỗi.

### Bước 4. Chuẩn hóa kết quả Callback

Repository cần cung cấp cho ViewModel đủ thông tin để phân biệt thành công và thất bại.

Có thể sử dụng favoriteCallback:

```java
interface PlacesCallback {
    void onSuccess(
        List<Place> places,
        Pagination pagination
    );

    void onError(
        String message
    );
}
```

Không bắt buộc thay đổi favoriteCallback hiện có nếu nó đã đáp ứng yêu cầu.

### Bước 5. Kiểm tra dữ liệu từ backend

Kiểm thử:

```http
GET /api/v1/places?category=nature&page=1&limit=4
```

Xác nhận:

- Response đúng Java Model.
- `data` được deserialize chính xác.
- `pagination` đọc được.
- Không có Gson mapping error.

## 6.3. Tiêu chí hoàn thành

- Networking hoạt động ổn định.
- Repository phân biệt được kết quả và lỗi.
- Không phát sinh request trực tiếp từ Fragment.
- Không làm hỏng luồng Home đang chạy.

**Sau giai đoạn này, dừng triển khai và kiểm thử.**

---

# 7. GIAI ĐOẠN 2 — Hoàn thiện một Category Section trong Home

**Mục tiêu:** Biến section Thiên nhiên đang chạy thành một chức năng hoàn chỉnh với Loading, Success, Empty, Error và Retry.

Đây là bước ưu tiên cao nhất.

## 7.1. Các file cần chỉnh sửa

```text
ui/home/HomeFragment.java
ui/home/HomeViewModel.java
adapter/PlaceGridAdapter.java

res/layout/fragment_home.xml
res/layout/item_home_category_section.xml
res/layout/layout_state_empty.xml
res/layout/layout_state_error.xml
```

## 7.2. Bước 1 — Kiểm tra UI State Container

Mỗi section cần có khả năng hiển thị những trạng thái riêng.

Đề xuất:

```text
Category Section
│
├── Category Header
│   ├── Category Name
│   └── View More Button
│
└── FrameLayout
    │
    ├── GridView
    │
    ├── ProgressBar
    │
    ├── Empty State
    │
    └── Error State
```

Nếu XML hiện tại chưa có các state container, Agent được phép chỉnh sửa bố cục section để bổ sung.

Ưu tiên tái sử dụng `layout_state_empty.xml` và `layout_state_error.xml`.

## 7.3. Bước 2 — HomeViewModel quản lý trạng thái

Trong giai đoạn này chỉ tải một Category.

ViewModel cần có:

```java
loadCategoryPlaces(String categoryId)
retryCategory(String categoryId)
```

Và trạng thái:

```text
categoryPlaces
categoryUiState
hasLoaded
isLoading
```

Có thể dùng LiveData riêng hoặc `UiState<List<Place>>`.

Yêu cầu:

- Không gửi request trùng khi đang Loading.
- Không tải lại nếu dữ liệu đã có và không có yêu cầu Refresh.
- Không đánh dấu `hasLoaded=true` khi request thất bại.
- Empty là trạng thái tải thành công.
- Retry phải thực hiện lại request.
- ViewModel không giữ GridView hoặc ProgressBar.

## 7.4. Bước 3 — HomeFragment quan sát trạng thái

Fragment cần:

```java
initViews()
initViewModel()
setupCategorySection()
setupAdapters()
setupListeners()
observeViewModel()
loadInitialData()
renderCategoryState(...)
```

Trong đó:

`renderCategoryState()` chịu trách nhiệm hiển thị hoặc ẩn component dựa vào trạng thái.

Ví dụ:

```text
Loading
    → Hiện ProgressBar

Success
    → Hiện GridView
    → adapter.setData(places)

Empty
    → Hiện Empty State

Error
    → Hiện Error State
    → Nút Retry có thể sử dụng
```

## 7.5. Bước 4 — Kiểm tra PlaceGridAdapter

Đảm bảo:

- Dùng `BaseAdapter`.
- Dùng ViewHolder.
- Tái sử dụng convertView.
- Dùng Picasso để tải ảnh.
- Có placeholder và error Drawable.
- Xử lý thumbnailUrl null/rỗng.
- Không hiển thị dữ liệu cũ khi View được tái sử dụng.
- `setData()` thông báo thay đổi danh sách.
- Không gọi API trong Adapter.

## 7.6. Bước 5 — Kiểm thử

### Trường hợp 1: API thành công

Kết quả mong đợi:

- ProgressBar xuất hiện trong lúc tải.
- GridView hiển thị tối đa 4 card.
- Ảnh được tải qua Picasso.
- Không còn ProgressBar sau khi hoàn tất.

### Trường hợp 2: API trả danh sách rỗng

- Ẩn GridView.
- Hiển thị Empty State.
- Không hiển thị Error State.

### Trường hợp 3: Mất kết nối mạng

- Không crash.
- Hiển thị thông báo lỗi.
- Nút Retry hoạt động khi kết nối trở lại.

### Trường hợp 4: Chuyển tab rồi quay lại

- Không tạo các section trùng nhau.
- Không gửi request lặp không cần thiết.
- Dữ liệu đã tải vẫn có thể được hiển thị.

### Trường hợp 5: Ảnh tải thất bại

- Card vẫn hiển thị tên và tỉnh.
- ImageView dùng ảnh placeholder.
- Không làm hỏng toàn bộ GridView.

## 7.7. Tiêu chí hoàn thành

Một Category Section hoạt động đầy đủ trong cả trạng thái thành công và thất bại.

**Không mở rộng sang ba section trước khi giai đoạn này chạy ổn định.**

---

# 8. GIAI ĐOẠN 3 — Mở rộng Home thành ba Category Section

**Mục tiêu:** Hoàn thiện ba section của Home, mỗi section có dữ liệu và trạng thái riêng.

## 8.1. File liên quan

```text
ui/home/HomeFragment.java
ui/home/HomeViewModel.java
data/repository/CategoryRepository.java
data/repository/PlaceRepository.java

adapter/PlaceGridAdapter.java
```

## 8.2. Bước 1 — Lấy danh sách Category

Gọi:

```http
GET /api/v1/categories
```

Không hardcode tên Category.

Có thể cố định ba ID cần hiển thị:

```text
nature
history
beach
```

Nhưng tên và thông tin danh mục phải lấy từ API.

Nếu backend không có category tương ứng, UI phải xử lý phù hợp thay vì crash.

## 8.3. Bước 2 — Tạo ba Category Section

Sử dụng chung:

`item_home_category_section.xml`

Không tạo ba XML khác nhau.

Mỗi section:

- Có Category ID.
- Có TextView tên.
- Có nút View More.
- Có GridView.
- Có Adapter riêng.
- Có trạng thái tải riêng.

## 8.4. Bước 3 — Quản lý dữ liệu bằng Category ID

HomeViewModel cần có khả năng quản lý:

```text
placesByCategory
│
├── nature
├── history
└── beach
```

Có thể sử dụng:

```java
Map<String, List<Place>>
```

hoặc một state object theo Category ID.

Cần kiểm soát:

```text
loadingByCategory
errorByCategory
loadedByCategory
```

Không sử dụng duy nhất một boolean Loading cho cả ba section nếu điều đó khiến các request đồng thời ghi đè trạng thái của nhau.

## 8.5. Bước 4 — Tải dữ liệu độc lập

```http
GET /places?category=nature&page=1&limit=4
GET /places?category=history&page=1&limit=4
GET /places?category=beach&page=1&limit=4
```

Mỗi request có thể hoàn thành theo thời gian khác nhau.

Khi dữ liệu Nature về trước, chỉ cập nhật GridView Nature.

Không đợi cả ba request hoàn thành mới bắt đầu hiển thị nếu không cần thiết.

## 8.6. Bước 5 — Xử lý lỗi độc lập

Ví dụ:

```text
Nature: Success
History: Error
Beach: Success
```

Kết quả:

- Nature hiển thị card.
- History hiển thị lỗi và Retry.
- Beach hiển thị card.

Không che toàn bộ Home chỉ vì một section thất bại.

## 8.7. Bước 6 — Nút View More

Mỗi section cần mang theo đúng Category ID.

Ví dụ:

```text
Nature → nature
History → history
Beach → beach
```

Khi nhấn View More, MainActivity phải chuyển sang ExploreFragment với Category ID tương ứng.

Ở giai đoạn này, có thể xây dựng favoriteCallback điều hướng từ Home đến MainActivity; việc áp dụng đầy đủ bộ lọc Explore sẽ hoàn thiện ở giai đoạn Explore.

## 8.8. Tiêu chí hoàn thành

- Home có đúng ba section.
- Mỗi section tối đa 4 card.
- Các section có thể tải độc lập.
- Không bị trùng View khi tải lại.
- Loading/Error/Retry hoạt động riêng.
- Không hardcode tên Category.
- Nút View More truyền đúng Category ID.

---

# 9. GIAI ĐOẠN 4 — Hoàn thiện Banner Home

**Mục tiêu:** Kết nối banner với API và triển khai hiệu ứng tự động chuyển ảnh.

## 9.1. File liên quan

```text
ui/home/HomeFragment.java
ui/home/HomeViewModel.java
adapter/BannerPagerAdapter.java

res/layout/item_banner.xml
res/layout/fragment_home.xml
```

## 9.2. Bước 1 — Lấy Featured Places

Gọi:

```http
GET /api/v1/places?featured=true&page=1&limit=5
```

Sử dụng tối đa 5 Place.

## 9.3. Bước 2 — Tạo BannerPagerAdapter

Adapter sử dụng:

- `List<Place>`.
- `item_banner.xml`.
- Picasso.
- Callback khi người dùng nhấn banner.

Dữ liệu hiển thị:

```text
thumbnailUrl
name
shortDescription
```

## 9.4. Bước 3 — Gắn ViewPager2

Trong HomeFragment:

```text
bannerViewPager
    ↓
BannerPagerAdapter
    ↓
List<Place>
```

Chỉ bắt đầu cơ chế chuyển tự động khi có dữ liệu hợp lệ.

## 9.5. Bước 4 — Auto Slide

Dùng Handler và Runnable.

Quy tắc:

- Khoảng 3 giây chuyển một lần.
- Sau ảnh cuối có thể quay về ảnh đầu.
- Không auto slide nếu số ảnh nhỏ hơn 2.
- Người dùng vẫn có thể vuốt thủ công.
- Indicator phản ánh vị trí hiện tại.

## 9.6. Bước 5 — Lifecycle

Cần quản lý favoriteCallback:

- Bắt đầu khi Home thực sự hiển thị.
- Dừng khi Home không còn hiển thị.
- Hủy favoriteCallback khi `onDestroyView()`.
- Không tạo nhiều Runnable trùng nhau.

Nếu MainActivity dùng `hide()`/`show()`, cần xử lý thêm trạng thái Fragment bị ẩn vì không thể mặc định `onStop()` luôn chạy khi chuyển tab.

## 9.7. Bước 6 — Click Banner

Nhấn banner mở PlaceDetailActivity bằng Place ID.

Nếu màn hình Detail chưa được triển khai ở giai đoạn này, chỉ hoàn thiện cơ chế favoriteCallback và Intent với dữ liệu ID phù hợp; không tự ý xây dựng toàn bộ Detail.

## 9.8. Tiêu chí hoàn thành

- Banner dùng dữ liệu thật.
- Ảnh tải qua Picasso.
- Tự chuyển đúng chu kỳ.
- Dừng khi Home không hiển thị.
- Không crash khi danh sách rỗng.
- Không tạo Handler chạy ngầm sau khi View bị hủy.

---

# 10. GIAI ĐOẠN 5 — Chuẩn hóa MainActivity và điều hướng

**Mục tiêu:** Hoàn thiện điều hướng giữa Home, Explore, Favorite và chuẩn bị đường đi đến các Activity phụ.

## 10.1. File liên quan

```text
ui/main/MainActivity.java
ui/main/MainViewModel.java

ui/home/HomeFragment.java
ui/explore/ExploreFragment.java
ui/favorite/FavoriteFragment.java
```

## 10.2. Bottom Navigation

Ba tab:

- Home.
- Explore.
- Favorite.

Yêu cầu:

- Khởi động ứng dụng hiển thị Home.
- Chuyển tab không tạo Fragment trùng.
- Không tạo lại dữ liệu không cần thiết.
- Giữ đúng trạng thái selected tab.
- Hoạt động bình thường khi hệ thống tái tạo Activity.

## 10.3. Giữ trạng thái Explore

Ví dụ:

```text
Explore đang:
Category = nature
Page = 3
```

Người dùng chuyển sang Favorite rồi quay lại Explore.

Yêu cầu:

```text
Category = nature
Page = 3
```

Không tự reset về trang 1 chỉ vì chuyển tab.

Có thể sử dụng:

- FragmentManager kết hợp giữ Fragment.
- ViewModel.
- Saved State phù hợp.

Không bắt buộc dùng Navigation Component nếu project chưa có.

## 10.4. Home → Explore

Nút Xem thêm phải có khả năng truyền Category ID.

Ví dụ:

```text
Home Section Nature
    ↓ View More
MainActivity
    ↓
ExploreFragment
    ↓
Category = nature
Page = 1
```

Đây là một yêu cầu chuyển trạng thái có chủ đích.

Khi người dùng nhấn View More, Explore phải áp dụng Category mới, khác với trường hợp chỉ nhấn tab Explore thông thường.

## 10.5. Card → Detail

Mọi card sử dụng Place ID.

Không truyền cả PlaceDetail nếu chưa có dữ liệu chi tiết.

Luồng:

```text
Place Card
    ↓
placeId
    ↓
PlaceDetailActivity
```

## 10.6. Tiêu chí hoàn thành

- Ba tab điều hướng chính xác.
- Không tạo Fragment trùng.
- Home giữ dữ liệu hợp lý.
- Explore có cơ chế lưu trạng thái.
- View More truyền được Category ID.
- Có cơ chế mở Detail từ card.
- Không tự động code toàn bộ chức năng Detail.

---

# 11. GIAI ĐOẠN 6 — Explore: Category và Province Filter

**Mục tiêu:** Hoàn thiện nguồn dữ liệu cho bộ lọc trước khi thực hiện logic filter.

Đây là giai đoạn sử dụng endpoint `/provinces` mới.

## 11.1. File liên quan

```text
data/remote/TravelApiService.java
data/repository/CategoryRepository.java
data/repository/ProvinceRepository.java

ui/explore/ExploreFragment.java
ui/explore/ExploreViewModel.java

res/layout/fragment_explore.xml
```

Nếu chọn phương án thêm `ProvinceRepository`, Agent tạo class mới trong package repository.

Không tạo model Province vì API trả `List<String>`.

## 11.2. Bước 1 — Tải Category

```http
GET /api/v1/categories
```

Category Dropdown hiển thị:

```text
Tất cả danh mục
Thiên nhiên
Lịch sử
Văn hóa
Biển đảo
...
```

Giá trị hiển thị là Category.name.

Giá trị dùng để gửi API là Category.id.

## 11.3. Bước 2 — Tải Province

```http
GET /api/v1/provinces
```

Province Dropdown hiển thị:

```text
Tất cả tỉnh/thành
Quảng Ninh
Ninh Bình
Đà Nẵng
...
```

Giá trị sử dụng cho API là chính String Province.

Không tự tạo danh sách tỉnh/thành hardcode.

## 11.4. Bước 3 — Giá trị "Tất cả"

"Tất cả danh mục" và "Tất cả tỉnh/thành" chỉ là lựa chọn của UI.

Không cần backend trả về chúng.

Quy tắc:

```text
Tất cả danh mục → category = null
Tất cả tỉnh/thành → province = null
```

## 11.5. Bước 4 — Loading và Error

Hai Dropdown phụ thuộc vào hai nguồn API khác nhau.

Cần xử lý:

- Category tải thành công, Province tải thành công.
- Category lỗi, Province thành công.
- Category thành công, Province lỗi.
- Cả hai lỗi.
- Danh sách trả về rỗng.

Không làm toàn bộ Explore crash hoặc không thể hiển thị chỉ vì một Dropdown lỗi.

Có thể cung cấp Retry cho từng nguồn hoặc nút tải lại bộ lọc chung.

## 11.6. Bước 5 — Chuẩn bị Featured

Featured sử dụng `SwitchMaterial`.

Quy tắc:

```text
OFF → featured = null
ON  → featured = true
```

Không gửi `featured=false` khi OFF.

## 11.7. Tiêu chí hoàn thành

- Category Dropdown có dữ liệu từ API.
- Province Dropdown có dữ liệu từ API.
- Hiển thị nhãn phù hợp.
- Không hardcode danh sách tỉnh/thành.
- Không tạo Province Model.
- Xử lý được lỗi tải Dropdown.
- Chưa cần triển khai Pagination ở giai đoạn này.

---

# 12. GIAI ĐOẠN 7 — Explore: Apply, Reset và kết quả GridView

**Mục tiêu:** Hoàn thiện khả năng lọc địa điểm với kết quả hiển thị bằng GridView.

## 12.1. File liên quan

```text
ui/explore/ExploreFragment.java
ui/explore/ExploreViewModel.java
data/repository/PlaceRepository.java
adapter/PlaceGridAdapter.java
```

## 12.2. Bước 1 — Phân biệt Draft và Applied Filter

ViewModel cần quản lý hai nhóm giá trị.

### Draft Filters

Những giá trị người dùng đang chọn:

```text
draftCategory
draftProvince
draftFeatured
```

### Applied Filters

Những giá trị đang được dùng để tải dữ liệu:

```text
appliedCategory
appliedProvince
appliedFeatured
```

Chọn Dropdown không được lập tức gửi request nếu thiết kế yêu cầu nút Apply.

## 12.3. Bước 2 — Apply

Khi người dùng nhấn Apply:

1. Sao chép Draft Filters sang Applied Filters.
2. Đặt page về 1.
3. Gửi request.
4. Chuyển UI sang Loading.
5. Nhận response.
6. Cập nhật GridView.
7. Cập nhật Pagination metadata.

Ví dụ:

```http
GET /places?category=nature&province=Quảng%20Ninh&featured=true&page=1&limit=4
```

## 12.4. Bước 3 — Reset

Nút Reset đưa các giá trị về:

```text
category = null
province = null
featured = null
page = 1
```

Sau đó gửi request để hiển thị danh sách không có bộ lọc.

Nếu file XML đang dùng tên Cancel, có thể đổi text hiển thị thành "Đặt lại" để đúng hành vi.

## 12.5. Bước 4 — GridView

Explore sử dụng:

- `PlaceGridAdapter`.
- `GridView` hai cột.
- Tối đa 4 card/trang.

Không tạo Adapter mới nếu PlaceGridAdapter hiện có đã đáp ứng được.

## 12.6. Bước 5 — Empty và Error

- Không có kết quả: Empty State.
- Lỗi kết nối: Error State.
- Retry: gọi lại request với Applied Filters hiện tại.
- Không reset bộ lọc khi lỗi.

## 12.7. Tiêu chí hoàn thành

- Apply thực hiện đúng bộ lọc.
- Reset xóa toàn bộ bộ lọc.
- GridView hiển thị đúng kết quả.
- Category và Province dùng giá trị đúng với API.
- Empty/Error/Retry hoạt động.
- Khi lỗi, không đánh mất trạng thái bộ lọc.

---

# 13. GIAI ĐOẠN 8 — Explore: Pagination

**Mục tiêu:** Hoàn thiện cơ chế Prev và Next cho danh sách địa điểm.

## 13.1. File liên quan

```text
ui/explore/ExploreFragment.java
ui/explore/ExploreViewModel.java
data/remote/dto/Pagination.java
```

## 13.2. Quy tắc phân trang

Mỗi request:

```text
limit = 4
```

ViewModel giữ:

```text
page
totalItems
totalPages
hasNextPage
```

## 13.3. Prev

- Nếu page = 1, nút Prev bị disable.
- Nếu page lớn hơn 1, cho phép quay về trang trước.
- Giữ nguyên Applied Filters.

## 13.4. Next

- Nếu `hasNextPage=false`, nút Next bị disable.
- Nếu còn trang tiếp theo, tăng page và gửi request.
- Giữ nguyên Applied Filters.

## 13.5. Trường hợp request thất bại

Không cập nhật trang được hiển thị thành công sang một trang khác nếu request trang mới thất bại.

Ví dụ:

```text
Đang hiển thị page 2.
Người dùng nhấn Next.
Request page 3 thất bại.
```

Kết quả:

- Giữ danh sách page 2 nếu đang áp dụng chiến lược giữ dữ liệu cũ.
- Hiển thị lỗi tải trang 3.
- Cho phép Retry page 3.
- Chỉ xác nhận page hiện tại là 3 sau khi request thành công.

Có thể tách `displayedPage` và `requestedPage` để quản lý rõ ràng.

## 13.6. Tránh request trùng

Khi đang tải trang:

- Không cho nhấn Next nhiều lần.
- Không cho nhấn Prev nhiều lần.
- Không để response cũ ghi đè trang mới.

## 13.7. Tiêu chí hoàn thành

- Phân trang đúng 4 item.
- Prev/Next đúng điều kiện.
- Không vượt quá trang hợp lệ.
- Khi thay đổi filter, quay về page 1.
- Khi chuyển tab rồi quay lại, trạng thái vẫn được giữ.
- Xử lý được request thất bại.

---

# 14. GIAI ĐOẠN 9 — PlaceDetail: Tải và hiển thị nội dung

**Mục tiêu:** Hoàn thiện màn hình chi tiết địa điểm bằng dữ liệu thật từ backend.

## 14.1. File liên quan

```text
ui/detail/PlaceDetailActivity.java
ui/detail/PlaceDetailViewModel.java

data/repository/PlaceRepository.java

res/layout/activity_place_detail.xml
res/layout/layout_detail_text_section.xml
```

## 14.2. Bước 1 — Nhận Place ID

Activity nhận:

```java
getIntent().getStringExtra("PLACE_ID");
```

Cần kiểm tra null hoặc ID không hợp lệ.

## 14.3. Bước 2 — Gọi API

```http
GET /api/v1/places/:id
```

Sử dụng:

```java
PlaceRepository.getPlaceDetail(...)
```

ViewModel quản lý:

```text
placeDetail
loading
error
```

## 14.4. Bước 3 — Hiển thị thông tin cơ bản

```text
name
province
address
categoryIds
```

Có thể ánh xạ Category ID sang tên danh mục nếu dữ liệu Category đã được tải.

Không sửa API để trả List<Category> thay thế categoryIds.

## 14.5. Bước 4 — Hiển thị các section

Các field:

```text
description
history
culturalValue
highlights
architecture
openingHours
ticketPriceInfo
recommendedDuration
bestTimeToVisit
transportation
visitTips
```

Yêu cầu:

- Gán nội dung đúng TextView.
- Nếu null hoặc chuỗi rỗng, ẩn cả section.
- Không để tiêu đề trống.
- Không hardcode dữ liệu placeholder khi đã có API thật.

## 14.6. Bước 5 — Activities và Tags

- Hiển thị danh sách activities.
- Hiển thị tags.
- Có thể tạo Chip động trong ChipGroup.
- Không hiển thị group nếu danh sách rỗng.

## 14.7. Bước 6 — Contact và Source

Các trường:

```text
officialWebsite
contactPhone
sourceUrl
wikipediaUrl
lastUpdatedAt
verifiedAt
```

Hiển thị trường có dữ liệu.

Không tạo các nút vô hiệu hoặc liên kết rỗng.

## 14.8. Bước 7 — Loading/Error

- Loading khi chưa có dữ liệu.
- Error khi không tải được.
- Retry gọi lại cùng Place ID.
- HTTP 404 hiển thị thông báo phù hợp.
- Không crash khi một số field null.

## 14.9. Tiêu chí hoàn thành

- Nhận Place ID chính xác.
- Tải được PlaceDetail.
- Hiển thị tất cả phần nội dung tương ứng.
- Ẩn nội dung thiếu.
- Loading/Error/Retry hoạt động.
- Chưa cần hoàn thiện Favorite hoặc Gallery ở giai đoạn này.

---

# 15. GIAI ĐOẠN 10 — PlaceDetail Gallery và ImageViewer

**Mục tiêu:** Hiển thị thư viện ảnh và xem ảnh toàn màn hình.

## 15.1. File liên quan

```text
adapter/GalleryPagerAdapter.java
adapter/ImageViewerPagerAdapter.java

ui/detail/PlaceDetailActivity.java
ui/imageviewer/ImageViewerActivity.java

res/layout/item_gallery_image.xml
res/layout/item_viewer_image.xml
```

## 15.2. Gallery

Dữ liệu:

```java
List<PlaceImage>
```

Sử dụng:

```text
GalleryPagerAdapter
    ↓
ViewPager2
```

Yêu cầu:

- Picasso tải ảnh từ PlaceImage.url.
- Có placeholder và error image.
- Người dùng vuốt thủ công.
- Có Image Counter.
- Không dùng Handler tự chuyển.
- Không crash khi images rỗng.

## 15.3. ImageViewer

Nhấn vào ảnh Gallery:

```text
PlaceDetailActivity
    ↓
ImageViewerActivity
```

Truyền:

- Danh sách URL.
- Vị trí ảnh được chọn.

Không cần gọi lại API.

## 15.4. Viewer

Yêu cầu:

- Nền tối.
- Ảnh lớn, không cắt nội dung.
- Vuốt ngang giữa các ảnh.
- Có Close Button.
- Có Image Counter.
- Không bắt buộc pinch-to-zoom trong giai đoạn đầu.

## 15.5. Tiêu chí hoàn thành

- Gallery hiển thị ảnh API.
- Picasso hoạt động đúng.
- Vuốt giữa các ảnh.
- Nhấn ảnh mở Viewer tại đúng vị trí.
- Quay lại Detail không làm mất dữ liệu cần thiết.
- Không crash với danh sách ảnh rỗng.

---

# 16. GIAI ĐOẠN 11 — SQLite Favorite: Tầng lưu trữ

**Mục tiêu:** Hoàn thiện chức năng lưu địa điểm yêu thích vào SQLite trước khi xây dựng giao diện Favorite.

## 16.1. File liên quan

```text
data/local/DatabaseHelper.java
data/local/FavoriteDao.java
data/mapper/FavoriteMapper.java
data/repository/FavoriteRepository.java
```

## 16.2. Bước 1 — DatabaseHelper

Sử dụng SQLiteOpenHelper.

Một bảng duy nhất:

```text
favorite_places
```

Không thay đổi SQLite Schema đã thống nhất.

## 16.3. Bước 2 — FavoriteDao

Cần có những phương thức tương đương:

```java
insert(FavoritePlace place)
delete(String placeId)
exists(String placeId)
getAll()
```

Có thể bổ sung phương thức cần thiết nhưng tránh mở rộng không phục vụ chức năng Favorite.

## 16.4. Bước 3 — FavoriteMapper

Chuyển:

```text
Place → FavoritePlace
```

hoặc:

```text
PlaceDetail → FavoritePlace
```

Không cần tạo thêm Model mới.

## 16.5. Bước 4 — FavoriteRepository

Repository làm việc với FavoriteDao.

Các thao tác SQLite phải được thực thi trên background thread bằng ExecutorService hoặc cơ chế tương đương.

Không truy vấn SQLite trực tiếp trên main thread.

## 16.6. Bước 5 — Kiểm thử tầng lưu trữ

Kiểm tra:

- Insert thành công.
- Không tạo bản ghi trùng ID.
- Exists trả đúng kết quả.
- Delete thành công.
- GetAll trả đúng danh sách.
- Dữ liệu vẫn còn sau khi đóng và mở lại ứng dụng.

## 16.7. Tiêu chí hoàn thành

Tầng SQLite Favorite hoạt động độc lập, chưa cần hoàn thiện giao diện.

---

# 17. GIAI ĐOẠN 12 — Favorite: Tích hợp với PlaceDetail

**Mục tiêu:** Cho phép thêm và xóa địa điểm yêu thích từ màn hình chi tiết.

## 17.1. File liên quan

```text
ui/detail/PlaceDetailActivity.java
ui/detail/PlaceDetailViewModel.java

data/repository/FavoriteRepository.java
```

## 17.2. Bước 1 — Kiểm tra trạng thái Favorite

Khi mở Detail:

```text
placeId
    ↓
FavoriteRepository.exists(placeId)
    ↓
isFavorite
```

ViewModel cung cấp:

```java
LiveData<Boolean>
```

để Activity cập nhật icon.

## 17.3. Bước 2 — Toggle Favorite

Khi người dùng nhấn icon:

```text
Nếu chưa yêu thích
    → Insert SQLite

Nếu đã yêu thích
    → Delete SQLite
```

Sau khi thao tác thành công:

- Cập nhật `isFavorite`.
- Đổi icon.
- Có thể thông báo bằng Snackbar.

## 17.4. Bước 3 — Trạng thái đang lưu

Để tránh người dùng nhấn liên tục gây thao tác trùng:

- Có trạng thái đang thực hiện.
- Tạm disable nút trong lúc ghi SQLite.
- Xử lý kết quả thành công hoặc thất bại.

## 17.5. Tiêu chí hoàn thành

- Thêm Favorite thành công.
- Xóa Favorite thành công.
- Icon phản ánh dữ liệu SQLite.
- Đóng mở lại Detail vẫn đúng trạng thái.
- Không phụ thuộc Internet để kiểm tra một Place đã lưu hay chưa.

---

# 18. GIAI ĐOẠN 13 — FavoriteFragment

**Mục tiêu:** Hiển thị danh sách yêu thích từ SQLite.

## 18.1. File liên quan

```text
ui/favorite/FavoriteFragment.java
ui/favorite/FavoriteViewModel.java

adapter/FavoriteGridAdapter.java

res/layout/fragment_favorite.xml
res/layout/item_favorite_place.xml
```

## 18.2. Bước 1 — Lấy dữ liệu

```text
FavoriteFragment
    ↓
FavoriteViewModel
    ↓
FavoriteRepository
    ↓
SQLite
    ↓
List<FavoritePlace>
```

## 18.3. Bước 2 — FavoriteGridAdapter

Dùng `BaseAdapter`.

Hiển thị:

```text
thumbnailUrl
name
province
shortDescription
```

Dùng Picasso để tải ảnh.

Ảnh URL không đảm bảo có thể hiển thị offline nếu chưa được cache.

Không tạo bảng lưu ảnh mới.

## 18.4. Bước 3 — GridView

- Hai cột.
- Nhiều hàng.
- Cuộn dọc.
- Sử dụng FavoriteGridAdapter.

## 18.5. Bước 4 — Empty State

Nếu SQLite rỗng:

```text
Bạn chưa có địa điểm yêu thích.
```

Không hiển thị GridView rỗng mà không có thông báo.

## 18.6. Bước 5 — Xóa trực tiếp trên card

Nút trái tim trên card:

```text
FavoriteGridAdapter
    ↓ Callback
FavoriteFragment
    ↓
FavoriteViewModel
    ↓
FavoriteRepository
    ↓
SQLite
```

Adapter không được gọi DAO trực tiếp.

## 18.7. Bước 6 — Đồng bộ sau khi quay lại Detail

Ví dụ:

1. Mở Favorite.
2. Chọn một địa điểm.
3. Detail mở ra.
4. Xóa Favorite trong Detail.
5. Quay lại Favorite.

Yêu cầu:

- Card đã xóa không còn hiển thị.
- Không cần restart ứng dụng.

Có thể tải lại trong `onResume()` hoặc dùng cơ chế quan sát dữ liệu thay đổi phù hợp.

## 18.8. Tiêu chí hoàn thành

- Favorite hiển thị dữ liệu SQLite.
- Xóa trực tiếp hoạt động.
- Empty State hoạt động.
- Dữ liệu cập nhật khi quay lại.
- Mở Detail bằng placeId.
- Không crash khi offline.

---

# 19. GIAI ĐOẠN 14 — SearchActivity

**Mục tiêu:** Hoàn thiện chức năng tìm kiếm địa điểm với GridView cuộn dọc.

## 19.1. File liên quan

```text
ui/search/SearchActivity.java
ui/search/SearchViewModel.java

data/repository/PlaceRepository.java
adapter/PlaceGridAdapter.java

res/layout/activity_search.xml
```

## 19.2. Bước 1 — Nhận nội dung từ EditText

Sử dụng TextWatcher.

Không gọi API trực tiếp trong `onTextChanged()`.

## 19.3. Bước 2 — Debounce

Thời gian đề xuất:

```text
400 ms
```

Khi người dùng tiếp tục nhập, hủy tác vụ chờ trước đó.

Chỉ thực hiện tìm kiếm khi người dùng dừng nhập đủ thời gian.

## 19.4. Bước 3 — Gọi API

```http
GET /api/v1/places?search=ha%20long&page=1&limit=50
```

Search không có các nút phân trang.

Với backend giới hạn tối đa 50 phần tử, nếu tổng kết quả lớn hơn 50 thì cần có chiến lược tải tiếp dữ liệu ở tầng ViewModel/Repository.

Không được mặc định limit=50 luôn lấy toàn bộ kết quả.

## 19.5. Bước 4 — Tránh response cũ ghi đè

Ví dụ:

```text
Request A = "ha"
Request B = "ha long"
```

Nếu B hoàn thành trước A, kết quả A không được ghi đè B.

Có thể sử dụng:

- Request version.
- Hủy request cũ.
- Hoặc kết hợp cả hai.

## 19.6. Bước 5 — GridView

Sử dụng:

- PlaceGridAdapter.
- GridView hai cột.
- Cuộn dọc.
- Không có Next/Prev.

## 19.7. Bước 6 — UI States

Cần có:

- Initial: chưa nhập từ khóa.
- Loading.
- Success.
- Empty.
- Error.

Nếu ô tìm kiếm rỗng, không gửi request tìm kiếm không cần thiết.

## 19.8. Bước 7 — Clear Search

Nút Clear:

- Xóa EditText.
- Hủy debounce đang chờ.
- Vô hiệu hóa kết quả từ request tìm kiếm cũ.
- Đưa UI về Initial State.

## 19.9. Bước 8 — Mở Detail

Khi nhấn card:

```text
SearchActivity
    ↓
PlaceDetailActivity
    ↓
PLACE_ID
```

## 19.10. Tiêu chí hoàn thành

- Tìm kiếm được từ khóa.
- Debounce hoạt động.
- Không hiển thị response cũ.
- Clear hoạt động.
- Empty/Error/Retry hoạt động.
- GridView không có phân trang UI.
- Mở Detail đúng Place ID.

---

# 20. GIAI ĐOẠN 15 — Kiểm thử tích hợp và hoàn thiện trải nghiệm

**Mục tiêu:** Đảm bảo các chức năng đã phát triển hoạt động cùng nhau ổn định.

## 20.1. Kiểm thử điều hướng

```text
Home → Explore
Home → Search
Home → Detail
Explore → Detail
Search → Detail
Favorite → Detail
Detail → ImageViewer
ImageViewer → Detail
Detail → Màn hình trước
```

## 20.2. Kiểm thử vòng đời

- Chuyển tab liên tục.
- Đóng mở lại Activity.
- Quay lại bằng nút Back hệ thống.
- Xoay màn hình nếu ứng dụng hỗ trợ.
- Đưa app xuống background rồi mở lại.
- Đảm bảo banner không chạy ngầm không cần thiết.

## 20.3. Kiểm thử kết nối mạng

- Mạng bình thường.
- Tắt Wi-Fi và dữ liệu di động.
- Backend không phản hồi.
- Timeout.
- HTTP 404.
- HTTP 500.
- Ảnh bị lỗi URL.

## 20.4. Kiểm thử dữ liệu

- Danh sách Place rỗng.
- Category không có địa điểm.
- Địa điểm không có ảnh.
- PlaceDetail thiếu field nullable.
- Gallery rỗng.
- Search không có kết quả.
- Explore chỉ có một trang.
- Explore có nhiều trang.
- Favorite rỗng.
- Favorite có nhiều bản ghi.

## 20.5. Kiểm thử UI

- Không chồng lấn component.
- Không cắt nội dung card.
- GridView Home hiển thị đúng hai hàng.
- Bottom Navigation hoạt động.
- ProgressBar xuất hiện đúng thời điểm.
- Error State có Retry.
- Empty State có nội dung phù hợp.
- Snackbar/Toast không che những thao tác quan trọng.
- Picasso hiển thị placeholder khi ảnh lỗi.

## 20.6. Kiểm thử hiệu năng cơ bản

- Không gọi API lặp vô hạn.
- Không tạo nhiều Adapter không cần thiết.
- Không tạo nhiều Handler trùng nhau.
- Không thực hiện SQLite trên main thread.
- Không giữ tham chiếu View đã bị hủy.
- Không để request cũ cập nhật sai dữ liệu mới.
- Không để thao tác lưu Favorite bị gửi nhiều lần.

---

# 21. Thứ tự triển khai bắt buộc

| Giai đoạn | Chức năng | Phụ thuộc |
|---|---|---|
| 1 | Networking & Error Handling | Luồng Home hiện có |
| 2 | Home — Một Section hoàn chỉnh | Giai đoạn 1 |
| 3 | Home — Ba Category Section | Giai đoạn 2 |
| 4 | Home — Banner | Giai đoạn 3 |
| 5 | Main Navigation | Giai đoạn 4 |
| 6 | Explore — Category & Province | Giai đoạn 5 |
| 7 | Explore — Apply & Reset | Giai đoạn 6 |
| 8 | Explore — Pagination | Giai đoạn 7 |
| 9 | PlaceDetail — Nội dung | Giai đoạn 8 |
| 10 | Gallery & ImageViewer | Giai đoạn 9 |
| 11 | Favorite — SQLite Layer | Giai đoạn 10 |
| 12 | Favorite — Toggle trong Detail | Giai đoạn 11 |
| 13 | FavoriteFragment | Giai đoạn 12 |
| 14 | SearchActivity | Giai đoạn 13 |
| 15 | Kiểm thử tổng thể | Tất cả giai đoạn |

Thứ tự này là kế hoạch triển khai mặc định. Các bước được chia nhỏ để giảm rủi ro và tránh chỉnh sửa đồng thời nhiều phần chưa kiểm thử.

Một số lớp dùng chung như PlaceRepository hoặc PlaceGridAdapter sẽ được tái sử dụng nhiều lần, nhưng Agent không được tự ý thiết kế lại chúng mỗi khi triển khai màn hình mới.

---

# 22. Quy tắc làm việc cho Coding Agent

## 22.1. Trước khi lập trình

Agent phải:

1. Đọc các file liên quan đến giai đoạn được giao.
2. Xác định phần nào đã hoạt động.
3. Xác định những phương thức đã tồn tại.
4. Không tạo trùng class hoặc method.
5. Không thay đổi cấu trúc thư mục khi không cần thiết.
6. Đối chiếu tên View ID thực tế trong XML.
7. Đối chiếu Retrofit interface với response backend.
8. Kiểm tra dependency đã cài trước khi thêm thư viện mới.

## 22.2. Trong khi lập trình

- Chỉ sửa những file cần thiết.
- Giữ nguyên kiến trúc MVVM + Repository.
- Không gọi API trực tiếp trong Fragment/Activity.
- Không truy vấn SQLite trực tiếp trong Adapter.
- Không tạo Java Model mới khi không cần thiết.
- Không thay đổi API Contract.
- Không thay GridView bằng RecyclerView.
- Không thay Picasso bằng Glide.
- Không hardcode Category/Province trong logic dữ liệu.
- Không hardcode URL API ở nhiều nơi.
- Không tạo thêm Activity hoặc Fragment.
- Không làm mất các XML Layout đã hoàn thiện.
- Không viết các chức năng thuộc giai đoạn sau.
- Không tạo tầng kiến trúc mới chỉ để tăng số lượng class.
- Không sử dụng Java AsyncTask đã lỗi thời.

## 22.3. Sau khi lập trình

Agent cần:

1. Kiểm tra lỗi compile.
2. Chạy Gradle build nếu môi trường hỗ trợ.
3. Kiểm tra resource và View ID.
4. Kiểm tra khả năng hoạt động của chức năng mới.
5. Kiểm tra không làm hỏng chức năng cũ.
6. Báo cáo những file đã sửa.
7. Báo cáo những phương thức đã thêm.
8. Báo cáo những trường hợp đã kiểm thử.
9. Nêu rõ những phần chưa thể xác minh nếu không có thiết bị hoặc backend.
10. Dừng tại đúng phạm vi nhiệm vụ được giao.

Không tuyên bố một chức năng đã chạy thành công trên điện thoại thật nếu Agent chỉ kiểm tra build hoặc không có quyền truy cập thiết bị.

---

# 23. Mẫu giao nhiệm vụ cho từng giai đoạn

Mỗi lần yêu cầu Agent triển khai, sử dụng cấu trúc:

```text
DỰ ÁN: Vietnam Travel Guide Android

GIAI ĐOẠN CẦN THỰC HIỆN:
[Ghi số và tên giai đoạn]

MỤC TIÊU:
[Mô tả chức năng cần hoàn thành]

PHẠM VI:
Chỉ thực hiện các công việc trong giai đoạn
được chỉ định theo tài liệu
ANDROID FUNCTIONAL IMPLEMENTATION SPECIFICATION.

YÊU CẦU:

1. Đọc code hiện tại trước khi sửa.
2. Giữ nguyên các chức năng đã hoạt động.
3. Tuân thủ MVVM + Repository.
4. Không sửa các file không liên quan.
5. Không triển khai chức năng thuộc giai đoạn sau.
6. Không tự ý thay đổi Java Model,
   SQLite Schema hoặc API Contract.
7. Build và kiểm tra lỗi.

BÁO CÁO SAU KHI HOÀN THÀNH:

- Danh sách file đã chỉnh sửa.
- Các hàm đã thêm hoặc thay đổi.
- Luồng hoạt động của chức năng.
- Các trường hợp kiểm thử.
- Lỗi hoặc giới hạn còn tồn tại.
- Những việc chưa được thực hiện.

Sau khi báo cáo, dừng lại.
```

---

# 24. Nhiệm vụ nên thực hiện ngay bây giờ

**Nhiệm vụ đầu tiên: Chuẩn hóa UI State cho một Category Section trong HomeFragment.**

Không cần phát triển thêm Explore, Detail hoặc Favorite vào lúc này.

Phạm vi cụ thể:

### A. Kiểm tra code hiện tại

Đọc:

```text
HomeFragment.java
HomeViewModel.java
PlaceRepository.java
PlaceGridAdapter.java

fragment_home.xml
item_home_category_section.xml
layout_state_empty.xml
layout_state_error.xml
```

### B. Hoàn thiện trạng thái

Cho một Category Section:

```text
Idle
Loading
Success
Empty
Error
```

### C. Hoàn thiện Retry

Khi request thất bại:

- Hiển thị Error State.
- Nút Retry gọi lại đúng request.
- Không tạo Adapter hoặc Section trùng.
- Không gửi request đồng thời trùng nhau.

### D. Hoàn thiện trạng thái ảnh

- Picasso dùng URL từ API.
- Có placeholder.
- Có error image.
- Không bị lưu ảnh cũ sai item khi GridView tái sử dụng View.

### E. Kiểm thử

- Có mạng.
- Không có mạng.
- API trả dữ liệu rỗng.
- Ảnh lỗi.
- Chuyển tab rồi quay lại.
- Nhấn Retry liên tiếp.

**Tiêu chí kết thúc:** Một Category Section của Home hoạt động ổn định, có đầy đủ xử lý trạng thái và không phá vỡ luồng dữ liệu hiện tại.

Sau khi chức năng này được kiểm thử và xác nhận hoàn thành, mới chuyển sang giai đoạn tiếp theo.

---

# 25. Kết luận

Mục tiêu của giai đoạn phát triển hiện tại không chỉ là khiến ứng dụng gọi được API, mà còn xây dựng một quy trình xử lý dữ liệu có tổ chức, có khả năng bảo trì và có thể tái sử dụng giữa các màn hình.

Mỗi chức năng cần đi qua các tầng:

```text
Data Source
    ↓
Repository
    ↓
ViewModel
    ↓
LiveData / UI State
    ↓
Fragment / Activity
    ↓
Adapter / View
```

Việc triển khai theo từng giai đoạn giúp:

- Giảm số lượng lỗi phát sinh đồng thời.
- Dễ xác định file gây lỗi.
- Kiểm soát rõ tiến độ.
- Tránh viết trùng logic.
- Tái sử dụng những thành phần đã hoạt động.
- Dễ phân công Coding Agent.
- Thuận tiện kiểm thử trực tiếp trên điện thoại Android.

**Nguyên tắc quan trọng nhất: Hoàn thiện một chức năng từ dữ liệu đến giao diện, kiểm thử đầy đủ, sau đó mới chuyển sang chức năng tiếp theo.**