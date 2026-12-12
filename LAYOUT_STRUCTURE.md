# VIETNAM TRAVEL GUIDE — ANDROID UI IMPLEMENTATION SPECIFICATION

**Version:** 1.0  
**Platform:** Android Native  
**Language:** Java  
**UI Technology:** XML Layout + Android Material Components  
**Current Phase:** Static UI Implementation  
**Architecture:** MVVM + Repository (sẽ triển khai ở giai đoạn sau)

---

# 1. Mục tiêu triển khai

Xây dựng toàn bộ giao diện XML cho ứng dụng **Vietnam Travel Guide — Cẩm nang du lịch Việt Nam** dựa trên cấu trúc Activity, Fragment và các thành phần giao diện đã được thống nhất.

Ở giai đoạn hiện tại, chỉ tập trung vào việc xây dựng bộ khung giao diện hoàn chỉnh, có tính thẩm mỹ, thống nhất và dễ dàng tích hợp dữ liệu thật trong các giai đoạn tiếp theo.

## 1.1. Yêu cầu chính

- Tạo đầy đủ 16 file XML trong thư mục `res/layout`.
- Tạo các Drawable Resource cần thiết để hỗ trợ giao diện.
- Tạo đầy đủ icon cho 8 danh mục du lịch theo API Contract.
- Sử dụng hình ảnh tĩnh được lưu trong thư mục `res/drawable` để minh họa giao diện.
- Tập trung thiết kế giao diện phù hợp với điện thoại Android.
- Tổ chức giao diện thành các layout lớn và các layout con có khả năng tái sử dụng.
- Sử dụng GridView cho toàn bộ danh sách card địa điểm.
- Sử dụng ViewPager2 cho banner và gallery ảnh.
- Sử dụng BottomNavigationView để hiển thị ba tab chính.
- Sử dụng Android Material Components cho các thành phần phù hợp.
- Tạo tài nguyên màu sắc và chuỗi văn bản tập trung trong `res/values`.
- Đảm bảo tên ID của các View rõ ràng và có tính nhất quán để thuận tiện cho việc lập trình Java sau này.

## 1.2. Giới hạn công việc

Giai đoạn này **chỉ xây dựng giao diện XML và các resource hỗ trợ**.

Không thực hiện:

- Gọi API bằng Retrofit.
- Xử lý dữ liệu JSON.
- Xây dựng ViewModel, Repository hoặc DAO.
- Thêm, xóa hoặc truy vấn SQLite.
- Viết Adapter Java.
- Viết logic điều hướng giữa các Activity và Fragment.
- Viết logic tìm kiếm, lọc, phân trang.
- Viết xử lý sự kiện click.
- Viết Handler để tự động chuyển banner.
- Triển khai chức năng yêu thích.
- Triển khai chức năng phóng to ảnh.

Các component cần thiết cho những chức năng trên vẫn phải được thiết kế đầy đủ trong XML, nhưng chưa cần hoạt động.

**Quan trọng:** Không tự ý thay đổi cấu trúc Java Model, SQLite Table hoặc API Contract đã được thống nhất.

---

# 2. Trạng thái project hiện tại

Project Android Studio hiện đã tồn tại 7 file Java và các layout XML tương ứng nhưng chưa có nội dung giao diện hoàn chỉnh:

### 4 Activity

1. `MainActivity`
2. `SearchActivity`
3. `PlaceDetailActivity`
4. `ImageViewerActivity`

### 3 Fragment

1. `HomeFragment`
2. `ExploreFragment`
3. `FavoriteFragment`

Agent cần kiểm tra cấu trúc project hiện có trước khi thực hiện.

**Không được tạo project Android mới.**

**Không được tạo trùng các file Activity hoặc Fragment đã có.**

Nếu 7 file layout chính đã tồn tại thì chỉnh sửa trực tiếp các file đó. Nếu chưa tồn tại thì tạo mới với tên được quy định trong tài liệu.

Giữ nguyên package name, cấu hình Gradle, AndroidManifest và cấu trúc Java hiện có, trừ khi cần bổ sung dependency thực sự cần thiết để XML có thể được biên dịch.

---

# 3. Định hướng thiết kế giao diện

## 3.1. Phong cách thiết kế

Ứng dụng có chủ đề du lịch Việt Nam, vì vậy giao diện nên mang phong cách:

- Hiện đại, đơn giản, trực quan.
- Sử dụng màu sắc gợi liên tưởng đến thiên nhiên, du lịch và khám phá.
- Bố cục thoáng, có khoảng cách hợp lý.
- Card địa điểm ưu tiên hình ảnh lớn, rõ ràng.
- Typography dễ đọc, phân cấp nội dung rõ.
- Các thành phần tương tác có trạng thái trực quan.
- Thiết kế nhất quán giữa các màn hình.

Đề xuất phong cách thị giác:

**Modern Travel Guide — Light Theme**

Không thiết kế giao diện quá nhiều màu sắc hoặc quá nhiều hiệu ứng trang trí không cần thiết.

## 3.2. Bảng màu đề xuất

Các màu sắc dưới đây là định hướng ban đầu. Agent có thể tinh chỉnh để đạt tính thẩm mỹ, nhưng phải quản lý tập trung trong `colors.xml`.

| Resource | Màu đề xuất | Công dụng |
|---|---|---|
| `color_primary` | `#147D73` | Màu chủ đạo xanh ngọc |
| `color_primary_dark` | `#0D5F58` | Trạng thái đậm |
| `color_primary_light` | `#E1F3EF` | Nền nhấn nhẹ |
| `color_secondary` | `#F2A65A` | Màu nhấn phụ |
| `color_background` | `#F7F9F8` | Nền ứng dụng |
| `color_surface` | `#FFFFFF` | Nền card |
| `color_text_primary` | `#20302D` | Chữ chính |
| `color_text_secondary` | `#71817B` | Chữ phụ |
| `color_border` | `#E2E9E6` | Đường viền |
| `color_favorite` | `#E65365` | Icon yêu thích |
| `color_error` | `#D64545` | Trạng thái lỗi |
| `color_disabled` | `#B8C3BE` | Thành phần không khả dụng |
| `color_overlay` | `#66000000` | Overlay trên ảnh |

### Quy tắc màu sắc

- Không hardcode mã màu trực tiếp trong layout XML.
- Mọi mã màu phải được khai báo trong `res/values/colors.xml`.
- Các layout tham chiếu màu qua `@color/...` hoặc theme attributes.
- Nếu cần màu mới, phải bổ sung vào `colors.xml` với tên có ý nghĩa.
- Có thể tạo thêm ColorStateList cho các trạng thái selected, checked và disabled.

Ví dụ:

```xml
android:textColor="@color/color_text_primary"
android:backgroundTint="@color/color_primary"
```

## 3.3. Quy tắc quản lý String

Tất cả nội dung text cố định, text placeholder và mô tả minh họa phải được khai báo trong:

`res/values/strings.xml`

Không hardcode trực tiếp nội dung văn bản trong XML layout.

Ví dụ:

```xml
<string name="app_name">Vietnam Travel Guide</string>
<string name="home_title">Khám phá Việt Nam</string>
<string name="search_hint">Tìm địa điểm du lịch...</string>
<string name="btn_view_more">Xem thêm</string>
<string name="btn_apply_filter">Áp dụng</string>
<string name="btn_reset_filter">Đặt lại</string>
<string name="favorite_empty_title">Chưa có địa điểm yêu thích</string>
```

Các chuỗi nội dung giả lập như tên địa điểm, mô tả, địa chỉ, lịch sử, giá vé và giờ hoạt động cũng phải được tạo thành String Resource.

Có thể sử dụng tiền tố `demo_` cho nội dung minh họa:

```text
demo_place_name_01
demo_place_province_01
demo_place_description_01
demo_place_history_01
demo_ticket_price
demo_opening_hours
```

Đối với những chuỗi sẽ được thay bằng dữ liệu API sau này, nên đặt tên theo vai trò của chúng.

Ví dụ `detail_history_placeholder` thay vì tên quá chung chung như `text1`.

## 3.4. Quy tắc quản lý kích thước

Tạo hoặc cập nhật:

`res/values/dimens.xml`

Khai báo các kích thước sử dụng nhiều lần.

Đề xuất:

| Resource | Giá trị |
|---|---|
| `spacing_xs` | 4dp |
| `spacing_sm` | 8dp |
| `spacing_md` | 12dp |
| `spacing_lg` | 16dp |
| `spacing_xl` | 24dp |
| `screen_padding` | 16dp |
| `card_corner_radius` | 14dp |
| `card_elevation` | 2dp |
| `grid_spacing` | 12dp |
| `bottom_navigation_height` | Theo Material Component |
| `banner_height` | 200dp |
| `gallery_height` | 260dp |

Agent có thể thêm những dimension khác khi cần.

Kích thước chữ phải dùng `sp`, không dùng `dp`.

Không nên cố định chiều cao mọi card bằng một giá trị quá nhỏ khiến nội dung bị cắt. Với các GridView cố định hai hàng ở Home, có thể thống nhất một chiều cao item phù hợp rồi dùng chung.

---

# 4. Quy định hình ảnh và Drawable Resources

## 4.1. Hình ảnh minh họa

Trong giai đoạn này, chưa sử dụng ảnh từ API.

Toàn bộ ảnh địa điểm được hiển thị bằng Drawable Resource trong project.

Ví dụ:

```text
res/drawable/
├── img_ha_long.jpg
├── img_hoi_an.jpg
├── img_trang_an.jpg
├── img_da_lat.jpg
├── img_hue.jpg
├── img_phu_quoc.jpg
├── img_sapa.jpg
└── img_banner_default.jpg
```

Agent cần kiểm tra thư mục `drawable` hiện tại.
- Trong thư mục hiện tại có img_ha_long.jpeg và img_banner_default.jpeg. Cứ dùng lại hai ảnh đó là được, không cần tạo hay dùng thêm nếu có thể dùng nhé
- Nếu đã có ảnh phù hợp, ưu tiên sử dụng lại.
- Nếu chưa có, có thể bổ sung ảnh mẫu phù hợp với chủ đề du lịch từ các nguồn được phép sử dụng.
- Không dùng URL Internet trực tiếp trong layout XML.
- Không sử dụng hình ảnh có watermark hoặc không rõ quyền sử dụng.
- Không đặt ảnh minh họa trong thư mục Java.
- Có thể sử dụng JPG hoặc WebP cho ảnh phong cảnh.
- Nên tối ưu dung lượng ảnh để tránh làm APK quá lớn.

Nếu không có điều kiện bổ sung ảnh thật, cần tạo Drawable placeholder có tính thẩm mỹ, tránh tham chiếu đến những resource không tồn tại.

Các ảnh tĩnh này chỉ phục vụ giai đoạn xây dựng UI. Sau này sẽ được thay bằng hình ảnh tải từ API thông qua Picasso.

Ví dụ:

```xml
android:src="@drawable/img_ha_long"
```

## 4.2. Icon hệ thống

Các icon cần thiết gồm:

```text
ic_home.xml
ic_explore.xml
ic_favorite.xml
ic_favorite_outline.xml
ic_search.xml
ic_back.xml
ic_close.xml
ic_clear.xml
ic_location.xml
ic_filter.xml
ic_clock.xml
ic_ticket.xml
ic_calendar.xml
ic_phone.xml
ic_globe.xml
ic_next.xml
ic_previous.xml
ic_error.xml
ic_empty.xml
ic_placeholder.xml
```

Các icon này nên là Vector Drawable XML để hiển thị sắc nét trên nhiều kích thước màn hình.

Agent có thể bổ sung icon khác nếu thực sự cần cho những thành phần trong giao diện.

## 4.3. Icon cho 8 danh mục du lịch

Đây là yêu cầu bắt buộc.

Theo API Contract, hệ thống có 8 category ID:

| Category ID | Tên | Drawable bắt buộc |
|---|---|---|
| `nature` | Thiên nhiên | `ic_category_nature.xml` |
| `history` | Lịch sử | `ic_category_history.xml` |
| `culture` | Văn hóa | `ic_category_culture.xml` |
| `beach` | Biển đảo | `ic_category_beach.xml` |
| `architecture` | Kiến trúc | `ic_category_architecture.xml` |
| `ecotourism` | Sinh thái | `ic_category_ecotourism.xml` |
| `spiritual` | Tâm linh | `ic_category_spiritual.xml` |
| `entertainment` | Giải trí | `ic_category_entertainment.xml` |

Các icon phải có ý nghĩa trực quan đúng với danh mục.

Ví dụ:

- Nature: Núi hoặc cảnh quan thiên nhiên.
- History: Di tích hoặc biểu tượng lịch sử.
- Culture: Biểu tượng văn hóa.
- Beach: Sóng biển.
- Architecture: Công trình kiến trúc.
- Ecotourism: Cây xanh hoặc rừng.
- Spiritual: Chùa hoặc kiến trúc tâm linh.
- Entertainment: Biểu tượng vui chơi, giải trí.

**Quy tắc quan trọng:**

Không tạo `iconName` mới trong API Model.

Android sẽ sử dụng category ID để ánh xạ sang Drawable Resource tương ứng trong giai đoạn sau.

Vì vậy, tên file icon phải nhất quán với các ID phía trên.

## 4.4. Drawable bổ trợ

Ngoài các icon, Agent có thể cần thêm:

```text
bg_search_bar.xml
bg_rounded_card.xml
bg_banner_overlay.xml
bg_filter_container.xml
bg_chip_selected.xml
bg_chip_unselected.xml
bg_image_placeholder.xml
```

Những file này dùng làm background, border, gradient hoặc shape.

Mọi màu được sử dụng trong các drawable đó cũng phải tham chiếu đến `colors.xml`.

---

# 5. Cấu trúc 16 file layout XML bắt buộc

```text
res/layout/
│
├── activity_main.xml
├── activity_search.xml
├── activity_place_detail.xml
├── activity_image_viewer.xml
│
├── fragment_home.xml
├── fragment_explore.xml
├── fragment_favorite.xml
│
├── item_place.xml
├── item_favorite_place.xml
├── item_home_category_section.xml
├── item_banner.xml
├── item_gallery_image.xml
├── item_viewer_image.xml
│
├── layout_state_empty.xml
├── layout_state_error.xml
└── layout_detail_text_section.xml
```

Ngoài 16 file trên, Agent phải tự tạo các resource phụ trợ cần thiết.

Không giới hạn tổng số file trong `drawable`, `menu`, `values` hoặc các thư mục resource khác.

Tuy nhiên, không tự ý tạo thêm Activity hoặc Fragment ngoài thiết kế hiện tại.

---

# 6. Thiết kế Activity Layouts

## 6.1. activity_main.xml

### Mục đích

Là layout gốc của ứng dụng, chứa vùng hiển thị Fragment và thanh Bottom Navigation.

### Component Tree

```text
CoordinatorLayout / ConstraintLayout
│
├── FragmentContainerView
│   id: fragmentContainer
│   width: match_parent
│   height: available_space
│
└── BottomNavigationView
    id: bottomNavigation
    │
    ├── Home
    ├── Explore
    └── Favorite
```

### Yêu cầu

- BottomNavigationView nằm cố định phía dưới màn hình.
- FragmentContainerView chiếm toàn bộ không gian còn lại.
- Thanh Bottom Navigation có ba mục.
- Mỗi mục có icon và nhãn.
- Sử dụng `menu_bottom_navigation.xml` trong `res/menu`.
- Màu selected và unselected phải được thiết kế rõ ràng.
- Không tạo vùng nội dung trùng với BottomNavigationView.
- Bảo đảm giao diện không bị che bởi system navigation bar.
- Có thiết kế trạng thái tab được chọn.

### XML phụ trợ

```text
res/menu/menu_bottom_navigation.xml
res/drawable/ic_home.xml
res/drawable/ic_explore.xml
res/drawable/ic_favorite.xml
```

---

## 6.2. activity_search.xml

### Mục đích

Màn hình tìm kiếm địa điểm du lịch.

### Component Tree

```text
ConstraintLayout / LinearLayout
│
├── MaterialToolbar
│   └── Navigation Back Icon
│
├── Search Input Container
│   └── MaterialCardView / TextInputLayout
│       │
│       ├── Search Icon
│       ├── EditText
│       │   id: edtSearch
│       └── ImageButton
│           id: btnClearSearch
│
└── FrameLayout
    │
    ├── GridView
    │   id: gridSearchResults
    │   numColumns: 2
    │
    ├── ProgressBar
    │
    ├── Empty State
    │
    └── Error State
```

### Yêu cầu

- Có nút quay lại.
- Có ô nhập từ khóa.
- Có nút xóa nội dung tìm kiếm.
- GridView gồm hai cột, nhiều hàng, cuộn dọc.
- Sử dụng `item_place.xml` cho mỗi kết quả.
- Không có nút phân trang.
- Có vùng dành cho Loading, Empty và Error State.
- Ô nhập có background bo góc.
- Thiết kế đủ không gian để bàn phím Android xuất hiện mà không che hoàn toàn nội dung.

### Layout con

```text
item_place.xml
layout_state_empty.xml
layout_state_error.xml
```

Ở thời điểm hiện tại, GridView chưa cần hiển thị dữ liệu động.

Có thể sử dụng công cụ preview của Android Studio như `tools:listitem` để xem cấu trúc card trong Layout Editor.

Không viết Adapter Java chỉ để cung cấp dữ liệu demo.

---

## 6.3. activity_place_detail.xml

### Mục đích

Hiển thị toàn bộ nội dung chi tiết của một địa điểm du lịch.

### Component Tree

```text
CoordinatorLayout / ConstraintLayout
│
├── MaterialToolbar
│   └── Back Icon
│
└── FrameLayout
    │
    ├── NestedScrollView
    │   │
    │   └── LinearLayout (vertical)
    │       │
    │       ├── Gallery Container
    │       │   ├── ViewPager2
    │       │   └── Image Counter
    │       │
    │       ├── Place Header
    │       │   ├── Place Name
    │       │   ├── Province / Address
    │       │   ├── Category ChipGroup
    │       │   └── Favorite Button
    │       │
    │       ├── Introduction Section
    │       ├── History Section
    │       ├── Cultural Value Section
    │       ├── Highlights Section
    │       ├── Architecture Section
    │       │
    │       ├── Visitor Information
    │       │   ├── Opening Hours
    │       │   ├── Ticket Price
    │       │   ├── Recommended Duration
    │       │   ├── Best Time To Visit
    │       │   ├── Transportation
    │       │   └── Visit Tips
    │       │
    │       ├── Activities Section
    │       │
    │       ├── Tags Section
    │       │
    │       └── Contact & Sources
    │           ├── Official Website
    │           ├── Contact Phone
    │           ├── Wikipedia URL
    │           ├── Source URL
    │           ├── Last Updated
    │           └── Verified Date
    │
    ├── ProgressBar
    │
    └── Error State
```

### Gallery

- Sử dụng ViewPager2.
- Chiều cao gợi ý khoảng 260dp.
- Có bộ đếm hình ảnh, ví dụ `1 / 5`.
- Không tự động chuyển ảnh.
- Hình ảnh có bo góc phù hợp.
- Mỗi ảnh sử dụng `item_gallery_image.xml`.
- Trong giai đoạn UI tĩnh, sử dụng Drawable Resource.

### Place Header

Gồm:

- Tên địa điểm nổi bật.
- Tỉnh/thành phố.
- Địa chỉ.
- Danh mục biểu diễn bằng Chip.
- Nút Favorite dạng trái tim.

Các thông tin sử dụng String Resource placeholder.

### Content Sections

Sử dụng layout tái sử dụng `layout_detail_text_section.xml` cho:

- Description.
- History.
- Cultural Value.
- Highlights.
- Architecture.

Mỗi section gồm tiêu đề và nội dung.

### Visitor Information

Dùng một MaterialCardView lớn chứa các dòng thông tin.

Mỗi dòng có thể có:

- Icon.
- TextView nhãn.
- TextView giá trị.

Không cần tạo thêm XML riêng cho từng dòng nếu có thể xây dựng trực tiếp trong layout chính.

### Activities và Tags

Sử dụng ChipGroup hoặc các Chip tĩnh để mô phỏng:

- Hoạt động trải nghiệm.
- Nhãn đặc trưng địa điểm.

### Contact & Source

Hiển thị các trường:

- Official Website.
- Contact Phone.
- Wikipedia URL.
- Source URL.
- Last Updated.
- Verified Date.

Có thể trình bày theo dạng các dòng thông tin hoặc Text Button.

### Yêu cầu về dữ liệu null

Ở giai đoạn XML, cần tổ chức mỗi section thành một container riêng.

Sau này khi xử lý Java, có thể dùng:

```java
section.setVisibility(View.GONE);
```

để ẩn toàn bộ section khi dữ liệu API null hoặc rỗng.

Không thiết kế nội dung quá phụ thuộc vào các field luôn có giá trị.

### Layout con

```text
item_gallery_image.xml
layout_detail_text_section.xml
layout_state_error.xml
```

---

## 6.4. activity_image_viewer.xml

### Mục đích

Hiển thị ảnh địa điểm ở kích thước lớn hoặc toàn màn hình.

### Component Tree

```text
FrameLayout
│
├── ViewPager2
│   id: imageViewerPager
│   └── item_viewer_image.xml
│
├── ImageButton
│   id: btnCloseViewer
│
└── TextView
    id: txtImagePosition
```

### Yêu cầu

- Nền tối.
- Hình ảnh được đặt ở trung tâm.
- Sử dụng `fitCenter` hoặc phương án tương tự để không cắt ảnh.
- Nút đóng dễ quan sát.
- Có bộ đếm vị trí ảnh.
- ViewPager2 chiếm phần lớn diện tích màn hình.
- Không có BottomNavigationView.

### Layout con

`item_viewer_image.xml`

Ở giai đoạn này chưa cần tích hợp thư viện zoom.

---

# 7. Thiết kế Fragment Layouts

## 7.1. fragment_home.xml

### Mục đích

Trang chủ của ứng dụng, giới thiệu các địa điểm du lịch nổi bật và các danh mục khám phá.

### Component Tree

```text
FrameLayout
│
├── ScrollView
│   id: homeScrollView
│   │
│   └── LinearLayout (vertical)
│       │
│       ├── Header
│       │   ├── App Title / Welcome Text
│       │   └── Subtitle
│       │
│       ├── Banner Container
│       │   ├── ViewPager2
│       │   │   id: bannerViewPager
│       │   └── Banner Indicator
│       │
│       ├── Search Bar
│       │   └── MaterialCardView
│       │       ├── Search Icon
│       │       └── Search Hint
│       │
│       └── Category Sections
│           │
│           ├── Section 1
│           │   └── item_home_category_section.xml
│           │
│           ├── Section 2
│           │   └── item_home_category_section.xml
│           │
│           └── Section 3
│               └── item_home_category_section.xml
│
├── ProgressBar
│
└── Error State
```

### Banner

- ViewPager2.
- Có không gian cho tên địa điểm và mô tả.
- Sử dụng `item_banner.xml`.
- Có indicator.
- Sử dụng ảnh Drawable.
- Thiết kế sẵn để sau này có thể chuyển ảnh mỗi 3 giây.
- Không viết Handler trong giai đoạn này.

### Search Bar

- MaterialCardView hoặc layout bo góc.
- Có icon tìm kiếm.
- Có dòng chữ placeholder.
- Không cần sử dụng EditText ngay trong Home.

### Category Sections

Có 3 section mặc định.

Mỗi section có:

- Tên danh mục.
- Nút Xem thêm.
- GridView hai cột.
- Tối đa 4 item, tương ứng hai hàng.

Sử dụng `item_home_category_section.xml` làm layout chung.

### Quy tắc GridView trong Home

- Toàn bộ Home cuộn dọc bằng ScrollView.
- GridView trong mỗi section không cuộn riêng.
- Không có cuộn ngang.
- Kích thước GridView phải đủ cho tối đa hai hàng.
- Tránh sử dụng GridView `wrap_content` thiếu kiểm soát khi đặt trong ScrollView.
- Có thể xác định chiều cao GridView dựa trên kích thước card.
- Không dùng RecyclerView thay GridView.

### Layout con

```text
item_banner.xml
item_home_category_section.xml
item_place.xml
layout_state_error.xml
```

---

## 7.2. fragment_explore.xml

### Mục đích

Cho phép người dùng khám phá địa điểm theo danh mục, tỉnh/thành phố và trạng thái nổi bật.

### Component Tree

```text
ConstraintLayout / LinearLayout
│
├── Header
│   └── TextView: Explore Title
│
├── Filter Container
│   └── MaterialCardView
│       │
│       ├── Category Filter
│       │   └── Spinner / Material Dropdown
│       │
│       ├── Province Filter
│       │   └── Spinner / Material Dropdown
│       │
│       ├── SwitchMaterial
│       │   id: switchFeatured
│       │
│       └── Filter Buttons
│           ├── btnResetFilter
│           └── btnApplyFilter
│
├── Results Header
│   ├── Results Title
│   └── Result Count
│
├── FrameLayout
│   │
│   ├── GridView
│   │   id: gridExplorePlaces
│   │   numColumns: 2
│   │
│   ├── ProgressBar
│   ├── Empty State
│   └── Error State
│
└── Pagination Container
    ├── btnPrev
    ├── txtPageIndicator
    └── btnNext
```

### Filter

Bao gồm:

- Category dropdown.
- Province dropdown.
- Featured SwitchMaterial.
- Apply button.
- Reset button.

Trong XML cần bố trí các trường rõ ràng, có nhãn.

Có thể hiển thị các giá trị placeholder như:

- Tất cả danh mục.
- Tất cả tỉnh/thành.
- Chỉ địa điểm nổi bật.

### GridView

- 2 cột.
- Mỗi trang tối đa 4 card.
- Sử dụng `item_place.xml`.
- Có khoảng cách ngang và dọc phù hợp.
- Card đủ lớn để đọc tên, tỉnh và mô tả ngắn.
- Có vùng loading, error và empty.

### Pagination

- Prev button.
- TextView số trang.
- Next button.

Ví dụ placeholder:

`Trang 1 / 5`

Trong giai đoạn XML, chỉ cần thiết kế trạng thái hiển thị của các nút. Logic enable/disable sẽ được xử lý bằng Java sau.

### Layout con

```text
item_place.xml
layout_state_empty.xml
layout_state_error.xml
```

---

## 7.3. fragment_favorite.xml

### Mục đích

Hiển thị danh sách địa điểm yêu thích được lưu trong SQLite.

### Component Tree

```text
ConstraintLayout / LinearLayout
│
├── Header
│   ├── TextView: Favorite Title
│   └── TextView: Description
│
└── FrameLayout
    │
    ├── GridView
    │   id: gridFavoritePlaces
    │   numColumns: 2
    │
    ├── ProgressBar
    │
    └── Empty State
```

### GridView

- Hai cột.
- Nhiều hàng.
- Cuộn dọc.
- Sử dụng `item_favorite_place.xml`.
- Có khoảng cách giữa các card.
- Có nút trái tim trên card để phục vụ chức năng xóa yêu thích sau này.

### Empty State

Hiển thị thông báo:

"Bạn chưa lưu địa điểm yêu thích nào."

Có thể kèm icon trái tim và mô tả ngắn.

### Layout con

```text
item_favorite_place.xml
layout_state_empty.xml
```

Không cần Pagination.

---

# 8. Thiết kế Item Layouts

## 8.1. item_place.xml

### Mục đích

Card địa điểm dùng chung cho Home, Explore và Search.

### Component Tree

```text
MaterialCardView
│
└── LinearLayout (vertical)
    │
    ├── ImageView
    │   id: imgPlaceThumbnail
    │
    └── Content Container
        │
        ├── TextView
        │   id: txtPlaceName
        │
        ├── Location Row
        │   ├── Location Icon
        │   └── TextView
        │       id: txtPlaceProvince
        │
        └── TextView
            id: txtShortDescription
```

### Yêu cầu

- Card bo góc.
- Hình ảnh chiếm phần lớn diện tích phía trên.
- Có tên địa điểm, tỉnh/thành và mô tả ngắn.
- Tên tối đa khoảng hai dòng.
- Mô tả ngắn tối đa khoảng hai dòng.
- Nếu nội dung quá dài, sử dụng ellipsize.
- Các card trong GridView nên có chiều cao thống nhất.
- Không tạo nút Favorite trên card Place ở giai đoạn đầu.
- Sử dụng ảnh Drawable để hiển thị mẫu.
- Toàn bộ card có thể được nhấn trong tương lai.

---

## 8.2. item_favorite_place.xml

### Mục đích

Card địa điểm yêu thích.

### Component Tree

```text
MaterialCardView
│
└── LinearLayout (vertical)
    │
    ├── FrameLayout
    │   ├── ImageView
    │   │   id: imgFavoriteThumbnail
    │   │
    │   └── ImageButton
    │       id: btnRemoveFavorite
    │
    └── Content Container
        ├── TextView: Name
        ├── TextView: Province
        └── TextView: Description
```

### Yêu cầu

- Đồng nhất kích thước với `item_place.xml`.
- Có icon trái tim ở góc ảnh.
- Sử dụng màu `color_favorite`.
- Có trạng thái trực quan khi được nhấn.
- Nội dung lấy từ placeholder String Resource.
- Không triển khai logic xóa SQLite.

---

## 8.3. item_home_category_section.xml

### Mục đích

Layout dùng chung để xây dựng ba section danh mục trên Home.

### Component Tree

```text
LinearLayout (vertical)
│
├── LinearLayout (horizontal)
│   ├── TextView
│   │   id: txtCategoryName
│   └── MaterialButton
│       id: btnViewMore
│
└── GridView
    id: gridCategoryPlaces
    numColumns: 2
```

### Yêu cầu

- Tiêu đề căn trái.
- Nút Xem thêm căn phải.
- GridView có tối đa hai hàng.
- Chiều cao GridView được bố trí để không cuộn riêng.
- Khoảng cách giữa các section đủ lớn.
- Sử dụng cùng một layout cho cả ba category.

---

## 8.4. item_banner.xml

### Mục đích

Một item trong banner ViewPager2 của Home.

### Component Tree

```text
MaterialCardView / FrameLayout
│
├── ImageView
│   id: imgBanner
│
└── Overlay Container
    ├── TextView
    │   id: txtBannerTitle
    └── TextView
        id: txtBannerDescription
```

### Yêu cầu

- Hình ảnh lớn.
- Bo góc.
- Text được hiển thị dễ đọc trên ảnh.
- Có gradient overlay nếu cần.
- Tên địa điểm nổi bật.
- Mô tả ngắn.
- Sẵn sàng cho tương tác mở PlaceDetail sau này.

---

## 8.5. item_gallery_image.xml

### Mục đích

Một ảnh trong Gallery ViewPager2 tại PlaceDetail.

### Component Tree

```text
FrameLayout
│
├── ImageView
│   id: imgGallery
│
└── TextView
    id: txtImageCaption
```

### Yêu cầu

- Hiển thị ảnh với kích thước lớn.
- Có chú thích ảnh nếu muốn.
- Không tự động chuyển ảnh.
- Sẵn sàng cho sự kiện nhấn mở ImageViewer.
- Sử dụng ảnh Drawable.

---

## 8.6. item_viewer_image.xml

### Mục đích

Một ảnh trong ImageViewer toàn màn hình.

### Component Tree

```text
FrameLayout
│
└── ImageView
    id: imgFullscreen
```

### Yêu cầu

- Nền tối.
- ImageView nằm trung tâm.
- Hiển thị ảnh không bị cắt.
- Có thể thay bằng Zoomable ImageView ở giai đoạn sau.

---

# 9. Thiết kế Reusable Layouts

## 9.1. layout_state_empty.xml

### Component Tree

```text
LinearLayout (vertical)
│
├── ImageView
│   id: imgEmptyState
│
├── TextView
│   id: txtEmptyTitle
│
└── TextView
    id: txtEmptyMessage
```

### Yêu cầu

Sử dụng lại cho:

- Explore không có kết quả.
- Favorite chưa có dữ liệu.
- Search chưa nhập từ khóa.
- Search không có kết quả.

Các nội dung placeholder được tạo trong `strings.xml`.

---

## 9.2. layout_state_error.xml

### Component Tree

```text
LinearLayout (vertical)
│
├── ImageView
│   id: imgError
│
├── TextView
│   id: txtErrorMessage
│
└── MaterialButton
    id: btnRetry
```

### Yêu cầu

- Có icon thông báo lỗi.
- Có nội dung thông báo.
- Có nút Thử lại.
- Thiết kế thống nhất ở những màn hình gọi API.
- Không viết logic Retry.

---

## 9.3. layout_detail_text_section.xml

### Component Tree

```text
LinearLayout (vertical)
│
├── TextView
│   id: txtSectionTitle
│
└── TextView
    id: txtSectionContent
```

### Yêu cầu

- Dùng chung cho Description, History, Cultural Value, Highlights và Architecture.
- Tiêu đề có font weight rõ ràng.
- Nội dung có line spacing phù hợp.
- Không cố định chiều cao nội dung.
- Có thể ẩn toàn bộ section ở giai đoạn Java khi dữ liệu null.

---

# 10. Quy định bố cục GridView

Ứng dụng thống nhất sử dụng GridView cho tất cả danh sách card địa điểm.

| Màn hình | Columns | Số item | Cuộn |
|---|---|---|---|
| Home Section | 2 | Tối đa 4 | Không cuộn riêng |
| Explore | 2 | Tối đa 4/trang | Cuộn dọc khi cần |
| Favorite | 2 | Không giới hạn | Cuộn dọc |
| Search | 2 | Theo kết quả | Cuộn dọc |

### Quy tắc

- Sử dụng `android:numColumns="2"`.
- Có horizontalSpacing và verticalSpacing.
- Đảm bảo kích thước card cân đối.
- Không sử dụng RecyclerView để thay GridView trong các danh sách địa điểm.
- Không bọc các GridView nhiều hàng bằng ScrollView khi không cần.
- Home sử dụng ScrollView làm vùng cuộn dọc chính.
- Tránh nested scrolling gây xung đột.

---

# 11. Quy định Preview trong Android Studio

Vì chưa triển khai Adapter Java và dữ liệu API, cần hỗ trợ việc xem trước giao diện ngay trong Android Studio.

## 11.1. Sử dụng tools namespace

Trong các layout cần thiết, khai báo:

```xml
xmlns:tools="http://schemas.android.com/tools"
```

Có thể sử dụng:

```xml
tools:text="@string/demo_place_name_01"
tools:src="@drawable/img_ha_long"
tools:listitem="@layout/item_place"
```

Các thuộc tính `tools:` chỉ dùng để hỗ trợ Layout Editor, không được đóng gói làm dữ liệu hiển thị khi chạy ứng dụng.

## 11.2. Quy tắc placeholder

- Dùng `tools:text` cho các nội dung chỉ phục vụ preview.
- Dùng `tools:src` để minh họa hình ảnh trong Layout Editor.
- Có thể sử dụng `android:src` đối với những Drawable cần xuất hiện thật trong bản UI tĩnh.
- Tất cả nguồn ảnh tham chiếu phải tồn tại.
- Không hardcode các URL API.
- Không cần viết Adapter giả chỉ để hiện card khi chạy.

**Lưu ý:** `tools:listitem` chỉ giúp xem trước một số danh sách trong Layout Editor. Khi chạy ứng dụng, GridView vẫn cần Adapter để tạo item thực tế. ViewPager2 cũng cần Adapter để hiển thị các trang ảnh. Việc tích hợp này thuộc giai đoạn Java sau.

Đối với những vùng như Banner, Gallery hoặc Category Sections, Agent có thể sử dụng placeholder nền và `tools:` preview phù hợp. Không được viết thêm logic Java để giả lập chuyển trang khi nhiệm vụ chỉ là XML.

---

# 12. Quy định tài nguyên bổ sung

Ngoài 16 layout, Agent cần kiểm tra và bổ sung tài nguyên cần thiết.

## 12.1. Menu

```text
res/menu/menu_bottom_navigation.xml
```

## 12.2. Values

```text
res/values/colors.xml
res/values/strings.xml
res/values/dimens.xml
res/values/themes.xml
```

## 12.3. Drawable

```text
res/drawable/
│
├── Icons hệ thống
├── 8 Icons category
├── Background shapes
├── Gradient overlays
├── Image placeholders
└── Ảnh địa điểm minh họa
```

### Yêu cầu đối với tài nguyên

- Tên file chữ thường, sử dụng snake_case.
- Không dùng dấu tiếng Việt trong tên resource.
- Không tạo hai resource trùng tên.
- Không tham chiếu đến resource chưa tồn tại.
- Các Drawable Vector phải có cấu trúc XML hợp lệ.
- Các màu trong Drawable XML tham chiếu `@color/...`.
- Mọi string cố định trong layout tham chiếu `@string/...`.

---

# 13. Quy định về khả năng mở rộng

Mặc dù chỉ triển khai giao diện tĩnh, cách đặt ID và cấu trúc layout phải thuận tiện để kết nối Java sau này.

Các View quan trọng phải có ID ổn định.

Ví dụ:

```text
fragment_home.xml
├── bannerViewPager
├── btnOpenSearch
└── categorySectionsContainer

fragment_explore.xml
├── spinnerCategory
├── spinnerProvince
├── switchFeatured
├── btnApplyFilter
├── btnResetFilter
├── gridExplorePlaces
├── btnPrev
├── txtPageIndicator
└── btnNext

fragment_favorite.xml
└── gridFavoritePlaces

activity_search.xml
├── edtSearch
├── btnClearSearch
└── gridSearchResults

activity_place_detail.xml
├── galleryViewPager
├── btnFavorite
└── detailContent

activity_image_viewer.xml
├── imageViewerPager
├── btnCloseViewer
└── txtImagePosition
```

Agent có thể bổ sung ID cho các View khác khi cần, nhưng nên giữ thống nhất tên ID đã được quy định.

Không sử dụng những ID chung chung như:

```text
text1
button2
image3
layout4
```

---

# 14. Yêu cầu kiểm tra sau khi triển khai

Sau khi tạo xong giao diện, Agent cần tự kiểm tra các nội dung sau.

## 14.1. Kiểm tra số lượng file

- Đủ 4 Activity XML.
- Đủ 3 Fragment XML.
- Đủ 6 Item XML.
- Đủ 3 Reusable XML.
- Có đầy đủ Drawable phụ trợ.
- Có 8 icon Category.
- Có Bottom Navigation Menu.
- Có `colors.xml`, `strings.xml`, `dimens.xml`.

## 14.2. Kiểm tra giao diện

- Không có View chồng lấn bất hợp lý.
- Text không bị cắt hoặc tràn khỏi card.
- Card có kích thước nhất quán.
- Các khoảng cách được sử dụng thống nhất.
- Giao diện hiển thị tốt trên điện thoại có chiều ngang khoảng 360dp–420dp.
- Layout vẫn thích ứng khi màn hình nhỏ hoặc font scale tăng.
- BottomNavigationView không bị che.
- MaterialToolbar có khoảng cách phù hợp với status bar.
- Giao diện Detail có thể cuộn toàn bộ nội dung.
- Home có cấu trúc cuộn dọc hợp lý.
- Explore và Favorite không có xung đột scroll.

## 14.3. Kiểm tra tài nguyên

- Không có lỗi Resource Not Found.
- Không có lỗi XML Parsing.
- Không có ID trùng gây khó truy cập.
- Không có màu hardcode trong layout.
- Không có placeholder text hardcode trong layout.
- Không thiếu icon category.
- Không thiếu ảnh được tham chiếu.
- Không có dependency được thêm vào nếu không thực sự cần thiết.

## 14.4. Kiểm tra build

Sau khi hoàn thành, cần chạy Gradle build để kiểm tra XML và resource.

Nếu quá trình build báo lỗi từ các thành phần Java đã có sẵn, cần phân biệt rõ lỗi có tồn tại trước khi thực hiện hay được tạo ra do thay đổi resource.

Không tự ý xây dựng thêm logic nghiệp vụ ngoài phạm vi để che giấu lỗi.

---

# 15. Quy tắc thực hiện dành cho Coding Agent

1. Kiểm tra cấu trúc Android Studio project hiện tại trước khi tạo file.
2. Giữ nguyên các Activity và Fragment Java hiện có.
3. Hoàn thiện 7 layout chính trước.
4. Tạo 6 item layout dùng chung.
5. Tạo 3 reusable layout.
6. Tạo đầy đủ Menu Resource, Drawable Resource và Values Resource cần thiết.
7. Tạo 8 category icon với tên được quy định.
8. Sử dụng hình ảnh minh họa lấy từ drawable.
9. Toàn bộ màu sắc phải được định nghĩa trong `colors.xml`.
10. Toàn bộ nội dung văn bản cố định và placeholder phải được định nghĩa trong `strings.xml`.
11. Ưu tiên sử dụng `dimens.xml` cho các kích thước lặp lại.
12. Đảm bảo giao diện có thể xem trước trong Android Studio.
13. Không tạo Java Adapter, ViewModel, Repository hoặc logic xử lý sự kiện.
14. Không thay đổi API Contract hoặc các Java Model.
15. Không tạo thêm Activity hoặc Fragment.
16. Không thay thế GridView bằng RecyclerView.
17. Không tự ý mở rộng chức năng ngoài tài liệu.
18. Kiểm tra resource và build trước khi hoàn thành.
19. Báo cáo những file đã tạo mới, những file đã chỉnh sửa và vấn đề còn tồn tại.
20. Ưu tiên giao diện hoàn chỉnh về cấu trúc, có tính tái sử dụng và thuận tiện cho việc tích hợp Java ở giai đoạn sau.

---

# 16. Kết quả mong đợi

Sau khi Agent hoàn thành, project Android Studio cần có:

**16 XML Layout hoàn chỉnh**, gồm:

- 4 Activity Layout.
- 3 Fragment Layout.
- 6 Item Layout.
- 3 Reusable Layout.

**Các tài nguyên hỗ trợ đầy đủ**, gồm:

- 8 Drawable icon Category.
- Icon điều hướng và chức năng.
- Drawable background, shape, gradient.
- Ảnh minh họa du lịch.
- Menu cho BottomNavigationView.
- Colors, Strings, Dimens và Theme.

**Mức độ hoàn thành mong đợi:**

Giao diện đã có đầy đủ cấu trúc để nhóm tiếp tục triển khai:

- Java Activity và Fragment.
- Adapter cho GridView.
- ViewPager2 Adapter.
- Retrofit Networking.
- ViewModel và LiveData.
- Repository.
- SQLite Favorite.
- Tìm kiếm và lọc.
- Phân trang.
- Điều hướng.
- Loading / Empty / Error State.

Các chức năng trên chưa cần hoạt động ở giai đoạn hiện tại.

## Kết luận

Nhiệm vụ hiện tại là **xây dựng toàn bộ nền tảng giao diện XML của Vietnam Travel Guide**, không phải lập trình ứng dụng hoàn chỉnh.

Tập trung vào chất lượng bố cục, tài nguyên, tính nhất quán của các component và cấu trúc có thể tái sử dụng.

Sau khi hoàn thiện bộ UI XML, các thành viên khác trong nhóm có thể bắt đầu triển khai logic Java, API và SQLite dựa trên những ID và layout đã thống nhất mà không cần thiết kế lại giao diện từ đầu.