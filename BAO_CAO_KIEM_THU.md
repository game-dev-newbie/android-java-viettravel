# Các kiểm thử quan trọng của đồ án VietTravel

Đánh giá dưới đây dựa trên báo cáo kiểm thử đã chạy ngày 15/12/2026: **53 unit test và 11 kiểm thử trên thiết bị đều đạt**, không có ca thất bại hoặc bị bỏ qua. Thiết bị kiểm thử chức năng: **Vivo V2110, Android 13**.

Các bảng tập trung vào kiểm thử nghiệp vụ; những ca có cùng mục đích được gộp chung một dòng. Không liệt kê hai test mẫu kiểm tra phép cộng và tên package. Unit test dùng dữ liệu hoặc phản hồi mô phỏng; kiểm thử chức năng dùng ứng dụng trên thiết bị, API thật hoặc SQLite tùy từng ca. “Tạo lại Activity” là thao tác kiểm thử khôi phục màn hình, không đồng nghĩa với đã kiểm tra hệ điều hành kết thúc toàn bộ tiến trình.

## 1. Unit test quan trọng

### 1.1. API và xử lý phản hồi

| Tên kiểm thử | Các bước thực hiện | Kết quả mong đợi | Đánh giá |
|---|---|---|---|
| UT-01 — Ánh xạ JSON API sang model | 1. Đọc mẫu JSON đã lưu từ API Home.<br>2. Chuyển JSON thành danh sách địa điểm và thông tin phân trang.<br>3. Kiểm tra các trường của địa điểm đầu tiên. | Đọc được 4 địa điểm; địa điểm đầu là Vịnh Hạ Long, thuộc Quảng Ninh; mẫu dữ liệu có trang 1, giới hạn 4, tổng 17 địa điểm và 5 trang. | Đạt — kiểm tra bằng mẫu JSON đã lưu, không gọi API trực tiếp trong unit test. |
| UT-02 — Gửi đúng tham số và bỏ bộ lọc không dùng | 1. Tạo yêu cầu lấy danh mục `nature`, trang 1, giới hạn 4.<br>2. Để tỉnh/thành và từ khóa là `null`.<br>3. Kiểm tra thêm trường hợp nổi bật OFF và ON. | URL chỉ chứa bộ lọc cần dùng; OFF bỏ tham số `featured`, ON gửi `true`; không gửi `featured=false`. | Đạt. |
| UT-03 — Nhận dữ liệu và phân trang thành công | 1. Gửi yêu cầu lấy địa điểm.<br>2. Mô phỏng phản hồi thành công có danh sách và thông tin phân trang.<br>3. Kiểm tra favoriteCallback. | Callback thành công nhận đúng danh sách và thông tin phân trang; favoriteCallback lỗi không được gọi. | Đạt. |
| UT-04 — Phân biệt danh sách rỗng với dữ liệu không hợp lệ | 1. Lần lượt mô phỏng danh sách rỗng, body `null`, data `null` và danh sách chứa phần tử `null`.<br>2. Kiểm tra kết quả xử lý. | Danh sách rỗng là phản hồi thành công; các trường hợp dữ liệu không hợp lệ trả lỗi, không chuyển phần tử `null` sang Adapter. | Đạt. |
| UT-05 — Phản hồi nghiệp vụ thất bại | 1. Mô phỏng body có `success=false` và thông báo lỗi.<br>2. Lặp lại với thông báo chỉ chứa khoảng trắng. | Giữ thông báo hữu ích từ máy chủ và bỏ khoảng trắng thừa; dùng thông báo dự phòng nếu thông báo rỗng. | Đạt. |
| UT-06 — Lỗi HTTP | 1. Mô phỏng HTTP 404.<br>2. Mô phỏng HTTP 503.<br>3. Kiểm tra favoriteCallback và thông báo. | Trả lỗi tương ứng; không coi lỗi HTTP là danh sách rỗng; lỗi máy chủ có thông báo phù hợp. | Đạt — mã lỗi máy chủ được mô phỏng trong test hiện có là 503. |
| UT-07 — Mất kết nối, timeout và JSON sai | 1. Mô phỏng lỗi phân giải tên miền.<br>2. Mô phỏng timeout.<br>3. Mô phỏng JSON không đọc được. | Có thông báo riêng phù hợp từng lỗi; không lộ chi tiết lỗi nội bộ; không chuyển lỗi thành kết quả rỗng. | Đạt — kiểm thử mô phỏng, không tắt mạng của điện thoại. |
| UT-08 — Hủy yêu cầu không phát sinh kết quả muộn | 1. Gửi yêu cầu rồi hủy.<br>2. Cho nguồn dữ liệu trả thành công hoặc thất bại sau khi hủy. | Không gọi favoriteCallback thành công hoặc lỗi của yêu cầu đã hủy. | Đạt. |

### 1.2. Home

| Tên kiểm thử | Các bước thực hiện | Kết quả mong đợi | Đánh giá |
|---|---|---|---|
| UT-09 — Trạng thái tải danh mục lần đầu | 1. Khởi tạo HomeViewModel.<br>2. Tải danh mục Thiên nhiên.<br>3. Mô phỏng trả về 4 địa điểm. | Trạng thái chuyển đúng `IDLE → LOADING → SUCCESS`; dữ liệu có 4 địa điểm. | Đạt. |
| UT-10 — Chống gửi yêu cầu tải trùng | 1. Bắt đầu tải một danh mục.<br>2. Gọi tải và thử lại liên tục khi yêu cầu chưa hoàn tất. | Chỉ gửi một yêu cầu; dùng đúng danh mục, trang 1 và giới hạn 4. | Đạt. |
| UT-11 — Giữ dữ liệu khi đăng ký quan sát lại | 1. Tải thành công danh sách có dữ liệu hoặc danh sách rỗng.<br>2. Gỡ rồi đăng ký lại observer.<br>3. Gọi tải ban đầu lần nữa. | Giữ nguyên dữ liệu hoặc trạng thái rỗng; không gửi yêu cầu tải lại không cần thiết. | Đạt — kiểm tra ở mức ViewModel. |
| UT-12 — Thử lại sau lỗi lần đầu | 1. Tải danh mục và mô phỏng lỗi.<br>2. Gọi tải ban đầu lại.<br>3. Gọi Retry và mô phỏng thành công. | Không tự tải lặp sau lỗi; Retry tạo yêu cầu mới; trạng thái chuyển về thành công khi nhận dữ liệu. | Đạt. |
| UT-13 — Giữ dữ liệu cũ khi tải lại bị lỗi | 1. Tải thành công 4 địa điểm.<br>2. Tải lại và mô phỏng timeout.<br>3. Thử lại với phản hồi rỗng. | Dữ liệu cũ còn trong lúc tải lại và khi lỗi; phản hồi rỗng thành công mới chuyển sang trạng thái rỗng. | Đạt. |
| UT-14 — Giới hạn số card của một danh mục | 1. Cho nguồn dữ liệu trả về 6 địa điểm.<br>2. Kiểm tra danh sách Home nhận được.<br>3. Thay đổi danh sách đầu vào sau favoriteCallback. | Home chỉ giữ 4 địa điểm; không sửa danh sách đầu vào; thay đổi đầu vào không làm mất dữ liệu đã giữ. | Đạt. |
| UT-15 — Ba danh mục tải độc lập | 1. Trả về ba danh mục Thiên nhiên, Lịch sử và Biển đảo.<br>2. Cho hai danh mục thành công, một danh mục lỗi.<br>3. Thử lại danh mục lỗi. | Mỗi danh mục có trạng thái riêng; lỗi một mục không làm mất dữ liệu mục khác; Retry chỉ tải mục được yêu cầu. | Đạt. |
| UT-16 — Danh mục bị thiếu và lỗi danh sách danh mục | 1. Mô phỏng API chỉ trả về Biển đảo.<br>2. Ở trường hợp khác, cho tải danh mục lỗi nhưng banner thành công.<br>3. Thử lại tải danh mục liên tục. | Không tải địa điểm cho danh mục không có; banner vẫn có dữ liệu khi danh mục lỗi; không gửi Retry trùng khi đang tải. | Đạt. |
| UT-17 — Banner có 0, 1, 5 hoặc nhiều hơn 5 địa điểm | 1. Lần lượt trả về các danh sách banner rỗng, một phần tử và năm phần tử.<br>2. Kiểm tra thêm phản hồi có tám phần tử. | Phân biệt đúng trạng thái rỗng và thành công; banner giữ tối đa 5 địa điểm; kết quả rỗng được lưu lại. | Đạt. |
| UT-18 — Đóng HomeViewModel và phản hồi đến muộn | 1. Bắt đầu tải banner, danh mục và các section.<br>2. Xóa ViewModel khỏi ViewModelStore.<br>3. Trả favoriteCallback sau khi ViewModel đã đóng. | Các yêu cầu đang giữ được hủy; favoriteCallback muộn không thay đổi trạng thái. | Đạt. |

### 1.3. Khám phá: bộ lọc và phân trang

| Tên kiểm thử | Các bước thực hiện | Kết quả mong đợi | Đánh giá |
|---|---|---|---|
| UT-19 — Hai nguồn bộ lọc tải độc lập | 1. Tải danh mục và tỉnh/thành.<br>2. Mô phỏng từng nguồn lỗi riêng hoặc cả hai cùng lỗi.<br>3. Thử lại nguồn lỗi; kiểm tra thêm phản hồi rỗng. | Nguồn thành công và lựa chọn liên quan được giữ; chỉ nguồn lỗi được tải lại; Retry không trùng; phản hồi rỗng được lưu lại. | Đạt. |
| UT-20 — Nhận danh mục bằng ID từ Home | 1. Đặt lựa chọn `beach` trước khi API danh mục trả về.<br>2. Trả danh sách có thứ tự khác vị trí mặc định.<br>3. Kiểm tra thêm ID không tồn tại. | Giữ ID đang chờ; lựa chọn dựa trên ID, không dựa vào tên hoặc vị trí; ID không hợp lệ được xóa sau khi có dữ liệu danh mục. | Đạt. |
| UT-21 — Giữ lựa chọn bộ lọc và quy ước “Tất cả” | 1. Lưu danh mục, tỉnh/thành và bật nổi bật.<br>2. Tạo ViewModel khác dùng cùng SavedStateHandle.<br>3. Chọn lại “Tất cả” và tắt nổi bật. | Đọc lại đúng lựa chọn đã lưu; “Tất cả” có giá trị `null`; nổi bật ON là `true`, OFF là `null`. | Đạt — kiểm tra SavedStateHandle, không mô phỏng kết thúc tiến trình. |
| UT-22 — Làm sạch dữ liệu bộ lọc | 1. Trả danh mục `null`, thiếu ID, thiếu tên hoặc trùng ID.<br>2. Trả danh sách mới không còn lựa chọn đã lưu. | Bỏ mục không hợp lệ, gộp ID trùng; xóa lựa chọn danh mục hoặc tỉnh/thành không còn trong danh sách thành công. | Đạt. |
| UT-23 — Chỉ tải khi Áp dụng; Retry dùng bộ lọc đã áp dụng | 1. Chỉnh danh mục, tỉnh/thành và nổi bật.<br>2. Nhấn Áp dụng hai lần khi đang tải.<br>3. Đổi lựa chọn tỉnh/thành nhưng chưa áp dụng.<br>4. Mô phỏng lỗi rồi Retry. | Chỉnh lựa chọn chưa gửi yêu cầu; Áp dụng chỉ gửi một yêu cầu khi đang tải; Retry dùng tỉnh/thành đã áp dụng trước đó. | Đạt. |
| UT-24 — Đặt lại bộ lọc | 1. Đặt một danh mục.<br>2. Gọi Đặt lại.<br>3. Trả kết quả rỗng rồi gọi tải ban đầu lại. | Xóa bộ lọc đang chọn và đã áp dụng; gửi yêu cầu không lọc; giữ trạng thái rỗng mà không tải lại vô ích. | Đạt. |
| UT-25 — Mở danh mục mới thay thế yêu cầu cũ | 1. Bắt đầu tải kết quả.<br>2. Mở danh mục Biển đảo từ Home.<br>3. Cho yêu cầu mới hoàn tất rồi trả lỗi muộn từ yêu cầu cũ. | Yêu cầu cũ bị hủy; yêu cầu mới dùng `beach`; lỗi muộn không ghi đè kết quả mới. | Đạt. |
| UT-26 — Lỗi trang tiếp theo và Retry đúng trang | 1. Tải thành công trang 1 trong danh sách có nhiều trang.<br>2. Gọi Next liên tục và mô phỏng lỗi trang 2.<br>3. Retry trang 2, sau đó gọi Prev. | Next không gửi trùng; khi lỗi vẫn giữ trang 1 và dữ liệu cũ; Retry yêu cầu trang 2; chỉ xác nhận trang 2 sau thành công; Prev yêu cầu trang 1. | Đạt. |
| UT-27 — Danh sách chỉ có một trang | 1. Trả kết quả có tổng một trang và không có trang tiếp theo.<br>2. Gọi Next và Prev. | Cả hai hướng không khả dụng; không gửi thêm yêu cầu. | Đạt. |
| UT-28 — Đóng ViewModel bộ lọc | 1. Bắt đầu tải hai nguồn bộ lọc.<br>2. Đóng ViewModel.<br>3. Trả dữ liệu hoặc lỗi đến muộn. | Hủy cả hai yêu cầu; phản hồi muộn không cập nhật trạng thái. | Đạt. |

### 1.4. Chi tiết địa điểm

| Tên kiểm thử | Các bước thực hiện | Kết quả mong đợi | Đánh giá |
|---|---|---|---|
| UT-29 — Mã địa điểm không hợp lệ | 1. Yêu cầu tải chi tiết với ID chỉ chứa khoảng trắng.<br>2. Kiểm tra số yêu cầu và trạng thái. | Không gọi Repository; chuyển sang trạng thái lỗi. | Đạt. |
| UT-30 — Retry cùng địa điểm và chống tải trùng | 1. Gọi tải cùng ID nhiều lần.<br>2. Mô phỏng lỗi.<br>3. Gọi Retry nhiều lần khi đang tải. | Không gửi yêu cầu trùng; Retry vẫn dùng ID ban đầu. | Đạt. |
| UT-31 — Giữ chi tiết có trường nullable và bỏ favoriteCallback muộn | 1. Trả model chi tiết có các trường chưa được gán.<br>2. Gọi tải lại cùng ID.<br>3. Đóng ViewModel rồi trả lỗi muộn. | Giữ model đã nhận; không tải lại không cần thiết; hủy yêu cầu đang giữ; lỗi muộn không xóa dữ liệu. | Đạt — kiểm tra tầng ViewModel, không khẳng định đã kiểm tra mọi cách ẩn section trên giao diện. |

### 1.5. Tìm kiếm

| Tên kiểm thử | Các bước thực hiện | Kết quả mong đợi | Đánh giá |
|---|---|---|---|
| UT-32 — Gộp các lần gõ bằng debounce | 1. Nhập liên tiếp `h`, `ha`, `ha long`.<br>2. Chưa kích hoạt tác vụ chờ rồi kiểm tra số yêu cầu.<br>3. Kích hoạt tác vụ chờ cuối cùng.<br>4. Đổi từ khóa thành khoảng trắng. | Chỉ gửi một yêu cầu cho `ha long`, giới hạn 50; từ khóa rỗng hủy yêu cầu cũ và đưa trạng thái về ban đầu. | Đạt — dùng bộ lập lịch giả lập; không đo chính xác 400 ms bằng đồng hồ thực. |
| UT-33 — Từ khóa mới không bị phản hồi cũ ghi đè | 1. Gửi tìm kiếm `ha`.<br>2. Đổi sang `hue` khi đang chờ debounce.<br>3. Trả kết quả cũ, sau đó trả kết quả mới và lỗi muộn của yêu cầu cũ. | Bỏ qua phản hồi cũ; giữ trạng thái chờ và kết quả của từ khóa mới. | Đạt. |
| UT-34 — Tìm kiếm trên 50 kết quả | 1. Trả 50 địa điểm ở trang 1, còn trang 2.<br>2. Cho trang 2 lỗi.<br>3. Retry và trả thêm 5 địa điểm. | Tự tải trang 2; giữ 50 kết quả khi lỗi; Retry chỉ tải trang lỗi; kết quả cuối có 55 địa điểm. | Đạt — dữ liệu phân trang được mô phỏng. |
| UT-35 — Xóa từ khóa hoặc đóng ViewModel khi đang chờ | 1. Nhập từ khóa rồi xóa trước khi tác vụ chờ chạy.<br>2. Nhập lại và đóng ViewModel trước khi tác vụ chờ chạy. | Hủy tác vụ chờ; không phát sinh yêu cầu tìm kiếm. | Đạt. |

## 2. Kiểm thử chức năng trên thiết bị

| Tên kiểm thử | Các bước thực hiện | Kết quả mong đợi | Đánh giá |
|---|---|---|---|
| CN-01 — Chuyển tab và khôi phục danh mục Khám phá | 1. Mở Home rồi chuyển sang Khám phá với danh mục Biển đảo.<br>2. Quay lại Home.<br>3. Mở Khám phá với danh mục Lịch sử.<br>4. Tạo lại MainActivity. | Nhận đúng ID danh mục; Home bị ẩn và giảm trạng thái vòng đời khi rời tab; quay lại dùng cùng View của Home; sau khi tạo lại Activity vẫn ở Khám phá và giữ danh mục Lịch sử. | Đạt trên Vivo V2110. |
| CN-02 — Dữ liệu Home, banner và điều hướng | 1. Mở Home, chờ API trả dữ liệu.<br>2. Kiểm tra ba section và số card.<br>3. Chuyển sang Khám phá, chờ 3,6 giây rồi quay lại Home.<br>4. Đưa Activity xuống trạng thái dừng, chờ rồi khôi phục.<br>5. Bấm một card, quay lại rồi mở tìm kiếm. | Mỗi section có 4 card; số chấm bằng số banner và chấm có kích thước hiển thị; banner dừng khi rời Home hoặc Activity dừng, tiếp tục khi quay lại; card mở chi tiết với đúng `PLACE_ID`; nút tìm kiếm mở SearchActivity. | Đạt trên Vivo V2110. |
| CN-03 — Bộ lọc giữ lựa chọn khi đổi tab và tạo lại màn hình | 1. Mở Khám phá từ Home với danh mục Biển đảo.<br>2. Chờ danh mục và tỉnh/thành tải từ API.<br>3. Chọn một tỉnh/thành, bật nổi bật.<br>4. Đổi tab rồi quay lại; tạo lại Activity.<br>5. Chọn “Tất cả” và tắt nổi bật. | Hiển thị đúng tên Biển đảo; giữ tỉnh/thành và công tắc qua các lần chuyển màn hình; chọn “Tất cả” và OFF đưa giá trị tương ứng về `null`. | Đạt trên Vivo V2110. |
| CN-04 — Áp dụng, đặt lại và phân trang Khám phá | 1. Mở danh mục Thiên nhiên và chờ kết quả.<br>2. Chọn Quảng Ninh rồi Áp dụng.<br>3. Kiểm tra tỉnh/thành của kết quả.<br>4. Đặt lại, sang trang 2.<br>5. Tạo lại Activity rồi quay về trang 1. | Ban đầu có 4 card; kết quả áp dụng thuộc Quảng Ninh; Đặt lại xóa danh mục và tỉnh/thành; Next chuyển sang trang 2, giữ trang 2 sau khi tạo lại Activity; Prev trở về trang 1. | Đạt với API thật trên Vivo V2110. |
| CN-05 — Lưu SQLite, chống trùng và đọc lại dữ liệu | 1. Dùng database kiểm thử riêng.<br>2. Chèn cùng một địa điểm hai lần, với tọa độ `null`.<br>3. Kiểm tra tồn tại và danh sách.<br>4. Đóng rồi mở lại database.<br>5. Xóa địa điểm. | Chỉ có một bản ghi; đọc đúng tên và giá trị tọa độ `null`; bản ghi còn sau khi mở lại database; sau xóa không còn bản ghi. | Đạt — kiểm tra mở lại database, không mô phỏng khởi động lại điện thoại. |
| CN-06 — Chi tiết, yêu thích, Gallery và xem ảnh | 1. Mở chi tiết `place_001`.<br>2. Chờ nội dung và trạng thái trái tim.<br>3. Bấm trái tim để đảo trạng thái lưu, kiểm tra SQLite.<br>4. Tạo lại Activity.<br>5. Chuyển Gallery đến ảnh thứ hai và bấm ảnh.<br>6. Đóng trình xem ảnh. | Hiển thị tên Vịnh Hạ Long; trạng thái trái tim khớp SQLite và được khôi phục; Gallery có ít nhất hai ảnh; Viewer mở đúng ảnh thứ hai; quay về Detail vẫn giữ ảnh đang chọn. | Đạt. Test khôi phục bản ghi yêu thích ban đầu trong phần dọn dẹp của ca kiểm thử. |
| CN-07 — Xóa yêu thích trực tiếp trên card | 1. Thêm một địa điểm kiểm thử vào SQLite.<br>2. Mở tab Yêu thích.<br>3. Bấm trái tim xóa trên card kiểm thử.<br>4. Kiểm tra lại danh sách và SQLite. | Card biến mất; bản ghi được xóa khỏi SQLite; thao tác danh sách yêu thích dùng dữ liệu cục bộ. | Đạt — ca này không tắt Wi-Fi/dữ liệu di động; kiểm tra luồng SQLite không cần gọi API cho bản ghi kiểm thử. |
| CN-08 — Tìm kiếm, khôi phục, xóa và kết quả rỗng | 1. Mở Search, nhập `Hạ Long`.<br>2. Chờ kết quả rồi tạo lại Activity.<br>3. Bấm xóa từ khóa.<br>4. Nhập `zzzzkhongcodiadiemnay123`. | Tìm được địa điểm; giữ từ khóa và kết quả khi tạo lại Activity; nút xóa đưa về trạng thái ban đầu; từ khóa không khớp đưa về trạng thái rỗng. | Đạt với API thật trên Vivo V2110. |
| CN-09 — Địa điểm không tồn tại và Retry | 1. Mở chi tiết với ID `place_999999`.<br>2. Chờ phản hồi lỗi.<br>3. Bấm Thử lại.<br>4. Kiểm tra ID vẫn đang được dùng. | Hiển thị “Địa điểm này không còn tồn tại.”; Retry vẫn dùng `place_999999`; không đổi sang địa điểm khác. | Đạt — kiểm tra HTTP 404 từ API thật. |
| CN-10 — Thiếu ID chi tiết và Viewer không có ảnh | 1. Mở Detail không truyền `PLACE_ID`.<br>2. Mở Viewer không truyền danh sách ảnh.<br>3. Tạo lại Viewer. | Detail hiển thị trạng thái lỗi; Viewer không crash và bộ đếm hiển thị `0 / 0`. | Đạt trên Vivo V2110. |
