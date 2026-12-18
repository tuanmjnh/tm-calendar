# PROMPT: ỨNG DỤNG LỊCH VIỆT ANDROID (ÂM – DƯƠNG SONG SONG)

> Cách dùng: dán **Phần A (Prompt chính)** vào AI Studio trước, sau đó lần lượt dán từng **Giai đoạn** ở Phần B để AI làm từng bước (tránh bị cắt code, dễ sửa lỗi). Phần C là các prompt dùng khi sửa lỗi / nâng cấp.

---

## PHẦN A — PROMPT CHÍNH (dán đầu tiên)

Bạn là một Senior Android Engineer kiêm UI/UX Designer. Hãy thiết kế và viết toàn bộ mã nguồn cho một ứng dụng **Android native** tên tạm là **"Lịch Việt"** với các yêu cầu bên dưới. Trả lời bằng tiếng Việt, code kèm comment tiếng Việt ngắn gọn.

### 1. Công nghệ bắt buộc
- Ngôn ngữ: **Kotlin**; UI: **Jetpack Compose** (Material 3 nhưng tuỳ biến toàn bộ shape về góc vuông).
- Kiến trúc: **MVVM + Clean Architecture**, tách module/package: `core-calendar` (thuật toán lịch), `feature-*`, `data`, `ui`, `widget`.
- Lưu trữ: **Room** (sự kiện, hồ sơ tuổi), **DataStore** (cài đặt, theme).
- Widget: **Jetpack Glance (App Widget)**.
- Nhắc việc: **WorkManager + AlarmManager** (exact alarm có xin quyền đúng chuẩn Android 12+/13+/14).
- DI: Hilt. Coroutines + Flow. minSdk 26, targetSdk mới nhất.
- **Hoạt động hoàn toàn offline**, không cần internet, không thu thập dữ liệu cá nhân.

### 2. Chức năng cốt lõi

#### 2.1 Lịch âm – dương song song
- Xem lịch **tháng / tuần / ngày / năm**. Mỗi ô ngày hiển thị **số dương lịch lớn** và **số âm lịch nhỏ** (ngày 1 âm hiển thị dạng "1/tháng", tháng nhuận có ký hiệu).
- Vuốt ngang đổi tháng, chạm để xem chi tiết ngày, nút "Hôm nay", chọn nhanh tháng/năm.
- Hiển thị: Can Chi của **ngày, tháng, năm**, tiết khí, ngày Rằm/Mùng 1, ngày lễ Việt Nam (dương + âm), các ngày kỷ niệm/văn hoá (Tết, Thanh minh, Đoan Ngọ, Trung Thu, Vu Lan, ông Công ông Táo…).
- Công cụ **đổi ngày Dương ⇄ Âm** hai chiều.
- Dùng **thuật toán chuẩn của Hồ Ngọc Đức** (múi giờ UTC+7) để tính âm lịch, tháng nhuận, Sóc, Tiết khí. Viết unit test đối chiếu với ít nhất 20 mốc ngày đã biết (Tết các năm 2020–2030, tháng nhuận 2023, 2025…).

#### 2.2 Ngày tốt – xấu & chấm điểm
Với mỗi ngày, tính và hiển thị:
- **Trực** (12 trực: Kiến, Trừ, Mãn, Bình, Định, Chấp, Phá, Nguy, Thành, Thu, Khai, Bế).
- **Nhị thập bát tú** (28 sao) – cát/hung.
- **Ngày Hoàng đạo / Hắc đạo** và **giờ Hoàng đạo / Hắc đạo** trong ngày (12 canh giờ).
- Các **ngày kiêng kỵ**: Tam Nương, Nguyệt Kỵ (5, 14, 23 âm), Dương Công Kỵ Nhật, Sát chủ, Thọ tử, Vãng vong, Nguyệt phá, Không phòng…
- **Sao tốt / sao xấu** trong ngày (Thiên đức, Nguyệt đức, Thiên hỷ, Sinh khí… / Thiên cương, Địa phá, Kiếp sát…).
- **Nạp âm ngũ hành** của ngày, hướng xuất hành tốt (Hỷ thần, Tài thần, Hạc thần).
- **Điểm tổng quát của ngày (0–100)** + nhãn: Rất tốt / Tốt / Bình thường / Xấu / Rất xấu, hiển thị bằng thang màu và thanh điểm. Công thức điểm phải **minh bạch, nằm trong 1 file riêng `DayScoringEngine.kt`**, có trọng số cấu hình được (Trực, Tú, Hoàng/Hắc đạo, sao tốt/xấu, ngày kỵ), và màn hình "Vì sao ngày này được X điểm?" liệt kê từng yếu tố cộng/trừ.
- **Việc nên làm / không nên làm** trong ngày (Cưới hỏi, Khai trương, Động thổ, Nhập trạch, Xuất hành, Ký hợp đồng, Mua xe, Cầu tài, Cầu an, Khám bệnh…).
- Bảng điểm theo **từng mục đích** (ví dụ: ngày 18/12 tốt cho Khai trương 85đ, xấu cho Cưới hỏi 40đ).

#### 2.3 Cá nhân hoá theo tuổi / năm sinh
- Người dùng nhập **họ tên (tuỳ chọn), ngày tháng năm sinh (dương hoặc âm), giờ sinh (tuỳ chọn), giới tính** → tạo **hồ sơ tuổi**. Hỗ trợ **nhiều hồ sơ** (bản thân, vợ/chồng, con, cha mẹ) và chuyển nhanh giữa các hồ sơ.
- Tính: Can Chi năm sinh, **mệnh nạp âm** (ví dụ Giáp Tý – Hải Trung Kim), cung mệnh, tuổi mụ, ngũ hành bản mệnh.
- Với mỗi ngày, tính **độ hợp với tuổi người dùng**: Tam hợp, Lục hợp (cộng điểm); Lục xung, Tương hại, Tương hình, Tương phá, xung khắc ngũ hành, ngày phạm Thiên can tương xung (trừ điểm).
- Hiển thị **điểm cá nhân hoá (0–100)** = kết hợp điểm ngày chung + độ hợp tuổi, kèm lời đề xuất cụ thể dạng: *"Hôm nay hợp tuổi bạn (Lục hợp Tý – Sửu). Nên: ký kết, gặp đối tác. Tránh: động thổ. Giờ tốt: Dần, Mão, Ngọ."*
- **Tìm ngày tốt**: chọn mục đích + khoảng thời gian (ví dụ: "Khai trương trong 3 tháng tới") → trả về danh sách top ngày tốt nhất cho tuổi đã chọn, sắp xếp theo điểm, kèm giờ đẹp. Với cưới hỏi: cho chọn 2 hồ sơ (cô dâu & chú rể) và tính ngày hợp cả hai.
- Xem **tổng quan năm/tháng theo tuổi** (năm nay hạn gì: Tam tai, Kim lâu, Hoang ốc, sao chiếu mệnh – chỉ mang tính tham khảo văn hoá).

#### 2.4 Câu châm ngôn / trâm ngôn cuộc sống
- Hiển thị **một câu mỗi ngày** trên màn hình chính và widget; chạm để xem thêm, vuốt để đổi câu, nút **yêu thích**, **chia sẻ dạng ảnh đẹp** (thẻ quote có nền kính), **sao chép**.
- Tạo sẵn **tối thiểu 365 câu** offline (file JSON `quotes.json` trong assets), chia chủ đề: Nhân sinh, Kiên trì, Gia đình, Tình bạn, Công việc, Sức khoẻ tinh thần, Thiền/Phật học, Ca dao–tục ngữ Việt Nam, Danh ngôn thế giới.
- Ghi rõ tác giả/nguồn; **chỉ dùng câu thuộc phạm vi công cộng, ca dao tục ngữ, hoặc tự viết mới – không chép nguyên văn nội dung có bản quyền**.
- Cho phép chọn chủ đề yêu thích, thêm câu của riêng mình, và chọn chế độ "ngẫu nhiên" hoặc "theo ngày cố định" (cùng một ngày luôn ra cùng một câu).

#### 2.5 Widget màn hình nền (Glance)
Tạo nhiều widget, cấu hình được qua màn hình Configure khi thêm:
1. **Widget Ngày 2x2**: số dương lớn, ngày âm, Can Chi, điểm ngày.
2. **Widget Ngày + Trâm ngôn 4x2**: ngày dương/âm + 1 câu trâm ngôn.
3. **Widget Lịch tháng 4x4 / 4x5**: lưới tháng, ngày âm nhỏ, tô màu ngày tốt/xấu, đánh dấu sự kiện.
4. **Widget Điểm ngày theo tuổi 4x2**: điểm cá nhân hoá, 3 giờ hoàng đạo, lời khuyên ngắn.
5. **Widget Giờ Hoàng đạo 4x1** (thanh 12 canh giờ, tô màu giờ tốt).
6. **Widget Sự kiện sắp tới 4x2** (kể cả giỗ / ngày âm lặp hàng năm).
- Tuỳ chỉnh từng widget: màu chủ đạo, độ trong suốt/độ mờ kính, cỡ chữ, chọn hồ sơ tuổi, chủ đề quote, chọn giao diện sáng/tối/tự động.
- Cập nhật tự động lúc 00:00 và khi đổi múi giờ/ngày; tối ưu pin; bấm vào widget mở đúng ngày tương ứng.
- Khi cần trong suốt thật sự trên launcher, dùng nền bán trong suốt có viền mảnh (không phụ thuộc blur hệ thống).

#### 2.6 Sự kiện & nhắc việc
- Thêm sự kiện theo **ngày dương hoặc ngày âm**; lặp hàng năm theo âm lịch (giỗ, sinh nhật âm lịch), lặp theo tháng/tuần.
- Nhắc trước 0 phút / 1 giờ / 1 ngày / 1 tuần; nhắc **Mùng 1, Rằm** (bật/tắt).
- Thông báo buổi sáng: *"Hôm nay 18/12 – 9 tháng 11 âm. Điểm ngày 78. Giờ tốt: …. Câu trâm ngôn: …"*.

### 3. Thiết kế giao diện (rất quan trọng)

**Phong cách: Flat UI kiểu Metro (Windows Phone) kết hợp Glassmorphism, tuyệt đối KHÔNG bo góc.**

- **Mọi thành phần góc vuông 100%** (`RoundedCornerShape(0.dp)` / `RectangleShape`): nút, thẻ, ô lịch, dialog, bottom sheet, chip, input, widget, thanh điểm. Tạo `AppShapes` toàn cục đặt tất cả shape = 0dp và ghi đè Material3 Shapes.
- **Metro**: dùng **Live Tiles** (ô vuông/chữ nhật lớn) cho màn hình chính, typography lớn – đậm – mảnh tương phản, nhiều khoảng trắng, lưới 8dp, icon phẳng đơn sắc, chuyển động trượt ngang/xoay nhẹ kiểu Metro (turnstile, slide).
- **Glass (hiệu ứng kính)**: lớp nền mờ bán trong suốt phía sau các tile/thẻ/dialog. Dùng `RenderEffect.createBlurEffect` / `Modifier.blur` cho Android 12+ (API 31+); **fallback** cho API thấp: nền trắng/đen alpha 12–25% + viền 1dp alpha mảnh + gradient nhẹ. Có cài đặt **"Độ mờ kính"** (0–100%) và **"Độ trong suốt"**.
- Nền app: ảnh/ gradient động theo tiết khí hoặc mùa, hoặc cho người dùng chọn ảnh từ máy; tự bóng đổi màu chữ để đảm bảo độ tương phản (WCAG AA).
- **Màu sắc tuỳ biến**: 
  - Chọn **màu nhấn (accent)** từ bảng 20 màu kiểu Metro (Lime, Green, Emerald, Teal, Cyan, Cobalt, Indigo, Violet, Pink, Magenta, Crimson, Red, Orange, Amber, Yellow, Brown, Olive, Steel, Mauve, Taupe) + bộ chọn màu tự do (HEX/HSV).
  - Chế độ **Sáng / Tối / Tự động / AMOLED đen**; hỗ trợ **Material You (dynamic color)** tuỳ chọn.
  - Tuỳ chỉnh riêng màu cho: ngày tốt, ngày xấu, cuối tuần, ngày lễ, ngày hôm nay, ngày âm.
  - **Bộ giao diện (Theme Preset)** có sẵn: Metro Classic, Glass Night, Tết Đỏ, Trà Xanh, Mực Tàu, Hoàng Hôn… lưu/nhập/xuất được.
- Phông chữ: tách riêng chữ số lớn (font số dạng Metro như Segoe UI Light / "Inter"/"Roboto Flex") và chữ nội dung; có tuỳ chọn cỡ chữ (A-/A+) và font hỗ trợ tiếng Việt tốt, hiển thị chữ Hán Nôm cho Can Chi (tuỳ chọn).
- Điều hướng đơn giản: **Bottom navigation 4–5 mục** góc vuông: Lịch · Hôm nay · Tìm ngày tốt · Sự kiện · Cài đặt. Mọi thao tác chính ≤ 2 chạm. Có chế độ **"Đơn giản"** cho người lớn tuổi (chữ to, ít thông tin, tương phản cao).
- Animation: 150–250ms, mượt, tôn trọng cài đặt "giảm chuyển động".
- Hỗ trợ **TalkBack**, tablet/gập (layout hai cột), xoay ngang.

### 4. Màn hình chính (tối thiểu)
1. **Hôm nay**: tile lớn (dương/âm/can chi/điểm), tile giờ hoàng đạo, tile trâm ngôn, tile việc nên/không nên, tile điểm theo tuổi.
2. **Lịch** (tháng/tuần/năm) + bottom sheet chi tiết ngày.
3. **Chi tiết ngày** (đầy đủ mục 2.2 + 2.3 + giải thích điểm).
4. **Tìm ngày tốt**.
5. **Hồ sơ tuổi** (danh sách + thêm/sửa).
6. **Trâm ngôn** (hôm nay, yêu thích, theo chủ đề).
7. **Sự kiện & nhắc việc**.
8. **Cài đặt** (Giao diện, Widget, Thông báo, Dữ liệu sao lưu/khôi phục JSON, Giới thiệu & lưu ý).
9. **Đổi ngày Âm ⇄ Dương**.

### 5. Chất lượng & lưu ý
- Dữ liệu ngày tốt/xấu mang tính **văn hoá – tham khảo, không phải khoa học**; hiển thị dòng lưu ý nhỏ trong màn hình chi tiết và phần Giới thiệu. Không dùng ngôn từ gây sợ hãi/ép buộc.
- Tách **dữ liệu tri thức** (bảng Trực, Tú, sao, giờ hoàng đạo, hợp–xung) ra file JSON/Kotlin object riêng để dễ chỉnh sửa, có chú thích nguồn tham chiếu.
- Viết **unit test** cho: đổi âm–dương, Can Chi, Trực, Tú, điểm ngày, hợp tuổi.
- Xử lý: tháng nhuận, năm nhuận, đổi múi giờ, ngày giờ hệ thống thay đổi, khởi động lại máy (khôi phục alarm/widget).
- Hiệu năng: tính toán cache theo tháng, không tính lại trên main thread, cold start < 1.5 giây.
- Cung cấp **`build.gradle.kts`, `AndroidManifest.xml`, cấu trúc thư mục đầy đủ, hướng dẫn build bằng Android Studio**, và bản `README.md`.

### 6. Cách bạn (AI) làm việc
1. Trước tiên **đề xuất cấu trúc dự án + danh sách file**, chờ tôi xác nhận.
2. Sau đó viết code **theo từng giai đoạn** (tôi sẽ yêu cầu từng giai đoạn). Mỗi file đưa ra **đầy đủ, chạy được, không để TODO bỏ trống**.
3. Nếu có điểm mơ hồ, hãy **hỏi tối đa 5 câu quan trọng nhất** rồi mới làm.
4. Cuối mỗi giai đoạn liệt kê: đã làm gì, cách test, việc còn lại.

---

## PHẦN B — CÁC GIAI ĐOẠN (dán lần lượt)

**Giai đoạn 1 – Khung dự án & Theme**
> Hãy tạo cấu trúc dự án, `build.gradle.kts`, Hilt, Navigation Compose, `AppTheme` với **tất cả shape = 0dp**, bảng 20 màu Metro, hệ thống Glass (`GlassSurface` composable có blur + fallback), DataStore lưu cài đặt giao diện. Làm màn hình Cài đặt > Giao diện chọn màu nhấn, độ mờ, chế độ sáng/tối để xem trước ngay.

**Giai đoạn 2 – Lõi lịch âm dương**
> Viết module `core-calendar`: thuật toán Hồ Ngọc Đức (đổi dương⇄âm, tháng nhuận, tiết khí), Can Chi ngày/tháng/năm/giờ, giờ hoàng đạo. Kèm unit test với các mốc đã biết. Chưa làm UI.

**Giai đoạn 3 – UI lịch**
> Làm màn hình Lịch tháng (dương lớn + âm nhỏ), vuốt đổi tháng, bottom sheet chi tiết ngày, tile "Hôm nay" kiểu Metro, đổi ngày âm⇄dương.

**Giai đoạn 4 – Ngày tốt xấu & chấm điểm**
> Viết Trực, Nhị thập bát tú, sao tốt/xấu, ngày kỵ, `DayScoringEngine` có trọng số và màn hình giải thích điểm. Dữ liệu tách file JSON.

**Giai đoạn 5 – Hồ sơ tuổi & cá nhân hoá**
> Hồ sơ tuổi (Room), mệnh nạp âm, hợp–xung tam hợp/lục hợp/xung/hại/hình/phá, điểm cá nhân hoá, lời đề xuất, màn hình Tìm ngày tốt (kể cả 2 người).

**Giai đoạn 6 – Trâm ngôn**
> Tạo `quotes.json` ≥ 365 câu (tiếng Việt, đủ chủ đề, nguồn rõ ràng/ca dao tục ngữ/tự viết), màn hình quote, yêu thích, chia sẻ ảnh thẻ kính.

**Giai đoạn 7 – Sự kiện & thông báo**
> Room sự kiện âm/dương, lặp theo âm lịch, nhắc việc, thông báo buổi sáng, nhắc Mùng 1/Rằm, xử lý quyền Android 13/14, khôi phục sau khởi động lại.

**Giai đoạn 8 – Widget Glance**
> Làm 6 widget ở mục 2.5, màn hình cấu hình, cập nhật lúc 00:00, nhiều kích thước, tuỳ chỉnh màu/độ mờ.

**Giai đoạn 9 – Hoàn thiện**
> Chế độ Đơn giản cho người lớn tuổi, accessibility, tablet, sao lưu/khôi phục, onboarding 3 bước, tối ưu hiệu năng, README và hướng dẫn build APK.

---

## PHẦN C — ĐỀ XUẤT THÊM (mình bổ sung dựa trên ý tưởng của bạn)

Có thể dán các mục này vào prompt khi muốn mở rộng:

**Tính năng nên có**
1. **Onboarding nhanh**: nhập năm sinh ngay lần đầu để cá nhân hoá luôn.
2. **Xem tuổi hợp làm ăn / kết hôn / sinh con** (hợp tuổi 2 người, tuổi hợp làm ăn).
3. **Giờ tốt theo tuổi** (không chỉ hoàng đạo chung).
4. **Bói/gợi ý vui theo ngày** (chỉ mang tính giải trí, tách rõ khỏi dữ liệu chính).
5. **Đếm ngược**: Tết Nguyên Đán, Rằm, giỗ, sinh nhật âm lịch.
6. **Ngày lễ Việt Nam đầy đủ** + hiển thị ngày nghỉ bù theo năm (cập nhật qua file JSON có thể thay mà không cần update app).
7. **Ghi chú/nhật ký ngắn theo ngày** và chọn tâm trạng (emoji phẳng) → thống kê tháng.
8. **Lịch gia đình**: nhiều hồ sơ, xem điểm của cả nhà một lúc.
9. **Chia sẻ ngày tốt** thành ảnh thẻ kính đẹp gửi Zalo/Messenger.
10. **Tìm kiếm**: gõ "rằm tháng 7", "ngày 3/2 âm 2027" để nhảy tới.
11. **Hiển thị trên màn hình khoá / thông báo thường trực** (ongoing notification) tuỳ chọn.
12. **Quick Settings Tile** & **App Shortcut** (long-press icon: Hôm nay, Tìm ngày tốt, Thêm sự kiện).
13. **Wear OS / đồng hồ** (mở rộng sau), **icon app động theo ngày** (themed icon Android 13).
14. **Live wallpaper / hình nền ngày** từ quote + ngày âm dương.
15. **Xuất lịch** sang file ICS / đồng bộ với Google Calendar (một chiều, tuỳ chọn).
16. **Đa ngôn ngữ**: Việt / Anh / Hán Việt; **lịch âm Trung Quốc** (tuỳ chọn).
17. **Chế độ riêng tư**: khoá bằng vân tay cho hồ sơ gia đình và ghi chú.

**Về quyền riêng tư & chất lượng**
- Không quảng cáo theo dõi, không yêu cầu đăng nhập; dữ liệu nằm trên máy.
- Phiên bản có thể thêm "Premium một lần" để mở khoá bộ giao diện và widget nâng cao (nếu bạn muốn phát hành).
- Ghi rõ nguồn thuật toán/dữ liệu và khuyến cáo "mang tính tham khảo".

---

## PHẦN D — PROMPT SỬA LỖI MẪU

- *"Build bị lỗi sau, hãy sửa và giải thích nguyên nhân ngắn gọn: [dán log]"*
- *"Widget không cập nhật lúc 0h, kiểm tra WorkManager/Glance và sửa."*
- *"Hiệu ứng kính bị giật trên máy yếu, hãy tối ưu hoặc tự động giảm blur theo hiệu năng."*
- *"Ngày 1 âm tháng X năm Y hiển thị sai, hãy viết test tái hiện và sửa thuật toán."*
- *"Hãy rà soát toàn bộ UI và loại bỏ mọi chỗ còn bo góc."*

---

## GHI CHÚ NHỎ KHI DÙNG AI STUDIO
- AI Studio (Build mode) thường tạo **web app**; để ra **dự án Android native (Kotlin/Compose)**, hãy dùng chế độ chat thường, yêu cầu xuất file theo từng giai đoạn rồi chép vào **Android Studio** để build. Nếu muốn thử nhanh giao diện trước, có thể bảo AI làm **bản demo web** của giao diện Metro + Glass, rồi mới chuyển sang Compose.
- Nên làm tuần tự từng giai đoạn; sau mỗi giai đoạn hãy build thử rồi mới sang bước tiếp.
- Cần kiểm tra lại thuật toán âm lịch với lịch chính thống (ví dụ lịch của Hồ Ngọc Đức) trước khi phát hành.
