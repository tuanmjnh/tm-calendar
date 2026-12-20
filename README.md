# TM Calendar (TM Lịch Việt) — Bento UI & Linear Glass (Offline 100%)

Ứng dụng **TM Calendar** (tên hiển thị tiếng Việt: **TM Lịch Việt** — Âm – Dương Lịch Vạn Niên) viết bằng **Kotlin + Jetpack Compose + Material 3**, thiết kế mặc định theo ngôn ngữ **Bento UI bo góc vuông (`0.dp`)** hỗ trợ cả chế độ Sáng/Tối, tuỳ biến sâu phong cách **Linear Flat Glassmorphism** và hoạt động hoàn toàn ngoại tuyến.

## Tính năng nổi bật

- **Trang Hôm nay**: Hiển thị ngày Dương – Âm, Can Chi ngày/tháng/năm, Ngũ hành Nạp Âm, Tiết khí, đếm ngược Tết Nguyên Đán / Rằm / Mùng 1 / ngày lễ lớn, 12 Giờ Hoàng Đạo – Hắc Đạo, điểm ngày tốt – xấu và câu Trâm ngôn mỗi ngày.
- **Lịch tháng & Đổi ngày Âm ⇄ Dương**: Lướt tháng 1900–2100 mượt mà (`HorizontalPager`), tô màu riêng từng loại ngày, danh sách ngày lễ Việt Nam (`holidays_vn.json`) và công cụ đổi ngày hai chiều chuẩn UTC+7.
- **Chấm điểm ngày minh bạch & Tìm ngày tốt**: Bảng điểm theo 12 Trực, Nhị thập bát tú (28 sao), Ngọc Hạp Thông Thư và trọng số tuỳ chỉnh; giải thích chi tiết *"Vì sao được X điểm?"* theo 10 mục đích.
- **Hồ sơ tuổi gia đình & Xem hợp tuổi**: Lưu nhiều hồ sơ (bản thân, vợ/chồng, con cái, cha mẹ) để đối chiếu Tam Hợp, Lục Hợp, Tứ Hành Xung, Ngũ Hành Nạp Âm và tìm ngày tốt riêng cho từng người. Thao tác sửa/xoá gọn gàng bằng menu dropdown actions.
- **Kho 369+ câu Trâm ngôn & Ca dao Việt Nam**: Lọc theo 9 chủ đề, yêu thích, tự thêm câu riêng và chia sẻ thẻ vuông `0.dp` dạng ảnh PNG hoặc chữ.
- **Quản lý sự kiện Âm – Dương & Nhắc nhở**: Hỗ trợ ngày giỗ/sinh nhật lặp lại hàng năm theo Âm lịch (tự xử lý tháng thiếu 29 ngày), nhắc trước giờ/ngày/tuần bằng `AlarmManager` và `WorkManager`.
- **8 Home Screen Widgets (Jetpack Glance)**: Ngày 2x2, Ngày + Trâm ngôn 4x2, Lịch tháng 4x4, **Lịch tháng nhỏ gọn 4x2**, **Lịch & Trâm ngôn 4x2** (ô ngày thu gọn bên trái, lưới lịch mờ 7 cột bên phải, dải trâm ngôn toàn chiều rộng phía dưới), Điểm hợp tuổi 4x2, Giờ Hoàng đạo 4x1, Sự kiện sắp tới 4x2.
  - Có ảnh **demo preview** ngay trong bộ chọn widget và thẻ **xem trước trực tiếp** khi cấu hình.
  - **8 chủ đề widget** (`Tự động`, `Kính đêm`, `Kính sáng`, `AMOLED`, `Giấy dó`, `Tết đỏ`, `Ngọc bích`, `Biển đêm`) và **3 kiểu bo góc** (mặc định **`Vuông` `0.dp` không viền ngoài**; hỗ trợ `Bo nhẹ`, `Bo tròn`).
  - Hỗ trợ **ô bảng mờ (Table cell)** có thể bật/tắt cùng 3 thanh trượt tuỳ biến trực tiếp: **Độ đục / Trong suốt nền widget (5–100%)**, **Độ rõ ô bảng mờ (0–100%)** và **Độ đậm viền ngoài (0–100%, mặc định `0%`)**.
  - **Tự động cập nhật khi qua ngày mới**: Cập nhật trực tiếp lúc `00:00:05` qua `AlarmManager`, WorkManager dự phòng mỗi giờ, `updatePeriodMillis` 30 phút và kiểm tra lại ngày khi mở app (`onResume`).
- **Giao diện, Hiệu ứng & Sao lưu JSON 100% Offline**:
  - **5 phong cách giao diện** (mặc định **Bento UI** bo góc vuông `0.dp`): `Bento UI`, `Linear Glass` (Linear Flat Glassmorphism tương phản cao Dark & Light Mode), `Metro Phẳng`, `Material Dịu`, `Tạp Chí`.
  - **Tuỳ chỉnh trực tiếp bằng thanh trượt số**: Bo góc thẻ (`0–28 dp`), bo góc nút/ô (`0–24 dp`), độ dày viền (`0–2.5 dp`), độ đậm viền (`0–70%`), độ sáng viền kính Highlight (`0–100%`), và độ đục / trong suốt nền thẻ (`5–95%`).
  - **12 Theme Preset**, bảng 20 màu Metro, bộ chọn màu HEX/HSV tự do và màu riêng theo từng loại ngày.
  - **Thư viện 7 mẫu nền dựng sẵn** (`Theo Theme`, `Obsidian Linear`, `Cực quang ngọc`, `Ánh sáng sớm`, `Lụa đỏ tết`, `Đêm chàm`, `Sương ngọc trai`) kết hợp **tự tải ảnh nền từ máy** bằng Android Photo Picker.
  - **Cấu hình hiệu ứng chuyển trang** mượt mà (`Không`, `Mờ dần`, `Trượt nhẹ`, `Mờ & Phóng`) kèm thanh chỉnh thời lượng (`80–360 ms`), tối ưu loại bỏ bóng đổ nặng trong danh sách cuộn.
  - **Màn hình khởi động có animation** (khung Metro vẽ vòng, trăng lưỡi liềm và mặt trời quay).
  - Chế độ Đơn giản cho người lớn tuổi, xuất/nhập toàn bộ dữ liệu và preset qua JSON.

## Kiến trúc & Công nghệ

- **Single `:app` module** theo kiến trúc MVVM + Repository + Hilt DI:
  - `core.calendar`: Thuật toán Âm – Dương **Hồ Ngọc Đức (UTC+7)**, 24 Tiết khí, Can Chi, 12 Giờ Hoàng Đạo, ngày lễ Việt Nam.
  - `core.scoring`: Kho tri thức `almanac_rules.json`, `DayScoringEngine`, `CompatibilityEngine`.
  - `data`: Room (`AgeProfileEntity`, `CalendarEventEntity`, `QuoteRecordEntity`), DataStore (`ThemeAndAppSettings`), `BackupRepository`.
  - `feature.*`: `onboarding`, `today`, `calendar`, `daydetail`, `profiles`, `finder`, `quotes`, `events`, `settings`.
  - `widget` & `worker`: 8 Widget Jetpack Glance kèm `WidgetPreviewCard` và `WidgetConfigureActivity`, `MorningBriefWorker`, `MidnightRefreshWorker`, `ReminderReceiver`, `AlarmScheduler`.

## Quyền riêng tư & Lưu ý văn hoá

- **100% Offline**: Ứng dụng không khai báo quyền `INTERNET`, không chứa quảng cáo và không thu thập hay gửi dữ liệu ra ngoài thiết bị.
- **Lưu ý văn hoá**: Thông tin ngày tốt – xấu, sao chiếu, giờ hoàng đạo và hợp tuổi mang tính chất **tham khảo văn hoá – lịch pháp cổ truyền Việt Nam**.

## Biên dịch & Kiểm thử

```bash
# Chạy toàn bộ unit test & Robolectric test
./gradlew :app:testDebugUnitTest

# Đóng gói APK Debug / Release và AAB chuẩn Google Play
./gradlew :app:assembleDebug
./gradlew :app:assembleRelease
./gradlew :app:bundleRelease
```

## Quản lý phiên bản tự động (`version.properties`)

Phiên bản ứng dụng được quản lý tập trung tại tệp `version.properties` ở thư mục gốc:
```properties
VERSION_MAJOR=1
VERSION_MINOR=0
VERSION_PATCH=1
VERSION_CODE=2
```
- **Build trên máy (local)**: Đọc trực tiếp `VERSION_MAJOR.VERSION_MINOR.VERSION_PATCH` (`VERSION_CODE`) và hiển thị trong màn hình **Giới thiệu** dưới dạng `Phiên bản <versionName> (<versionCode>) · Offline 100%`.
- **Ghi đè nhanh bằng Gradle/env**: Có thể truyền `-PVERSION_NAME=1.2.3 -PVERSION_CODE=42` (hoặc biến môi trường `VERSION_NAME`, `VERSION_CODE`).
- **Build trên GitHub Actions**:
  - `versionName`: Tự động lấy từ Git tag `v*` (ví dụ `v1.2.0` → `1.2.0`) hoặc từ `release_tag` khi chạy tay; nếu không có tag sẽ tự động tăng số patch theo công thức `VERSION_MAJOR.VERSION_MINOR.(VERSION_PATCH + github.run_number)` để mỗi bản build luôn có số phiên bản mới.
  - `versionCode`: Tự động tăng theo công thức `VERSION_CODE (trong version.properties) + github.run_number` để luôn lớn hơn bản trước khi cài đè hoặc tải lên CH Play / Firebase App Distribution (vẫn có thể ghi đè qua input `version_code`).

## CI/CD GitHub Actions, Firebase App Distribution & Phát hành CH Play

Workflow `.github/workflows/android-release.yml` gồm 5 job tách biệt theo nguyên tắc quyền tối thiểu (`contents: read` mặc định, chỉ `publish_release` có `contents: write`):
1. **Validate (`validate`)**: Tự động tính toán & kiểm tra phiên bản, cài JDK 21, Android SDK 37.0 + Build Tools 37.0.0 (`android-actions/setup-android@v4`), Gradle `9.3.1` (đồng bộ với `gradle/wrapper/gradle-wrapper.properties` vì repository GitHub hiện không kèm `gradlew`/`gradle-wrapper.jar`), chạy unit test + Robolectric và Android Lint.
2. **Build Debug (`build_debug`)**: Đóng gói và xác minh chữ ký/metadata động của `TMCalendar-debug.apk` (ký cố định bằng `debug.keystore.base64`, ghi rõ mã **SHA-256** trong Summary để đối chiếu).
3. **Build Release (`build_release`)**: Xác minh keystore sản xuất (nếu không phải PR), kiểm tra biên dịch `TMCalendar-release.apk` và `TMCalendar-release.aab`. **Chỉ upload artifact release khi đã cấu hình đủ Production Signing Secrets** (`signed_mode=production`) — không upload bản ký khoá tạm nữa để tránh lỗi xung đột gói khi cài đè.
4. **Publish Release (`publish_release`)**: Chỉ chạy khi đẩy tag `v*` hoặc chạy tay `workflow_dispatch` có bật `publish_release = true` + nhập `release_tag` dạng `v*`, và **bắt buộc** `signed_mode == production` (từ chối phát hành bằng khoá tạm).
5. **Distribute to Firebase App Distribution (`distribute_firebase`)**: Đẩy APK bản test lên Firebase App Distribution **từ CI bằng Firebase CLI** mà **không cần thêm Firebase SDK hay quyền `INTERNET` vào ứng dụng** (app vẫn 100% offline). Chế độ mặc định `firebase_artifact = auto`: tự đẩy `TMCalendar-release.apk` **khi đã có Upload Key cố định**, và tự đẩy `TMCalendar-debug.apk` (ký cố định bằng `debug.keystore.base64`) khi chưa cấu hình Upload Key.

### Phương án ký ứng dụng lâu dài (cập nhật đè thoải mái, không xung đột gói)
Tạo **1 lần duy nhất** tệp khoá phát hành (`my-upload-key.jks`), sao lưu an toàn ngoài repo (`.gitignore` đã chặn `*.jks` / `*.keystore`) và đưa lên GitHub Secrets:

**Linux / macOS:**
```bash
keytool -genkeypair -v -keystore my-upload-key.jks -alias upload \
  -keyalg RSA -keysize 2048 -validity 10000
base64 -w0 my-upload-key.jks
```
**Windows PowerShell:**
```powershell
keytool -genkeypair -v -keystore my-upload-key.jks -alias upload `
  -keyalg RSA -keysize 2048 -validity 10000
[Convert]::ToBase64String([IO.File]::ReadAllBytes("my-upload-key.jks"))
```

Sau đó vào **GitHub Repo → Settings → Secrets and variables → Actions** thêm 3 Secrets:
1. `RELEASE_KEYSTORE_BASE64`: Chuỗi Base64 vừa xuất ở trên.
2. `STORE_PASSWORD`: Mật khẩu keystore đã đặt.
3. `KEY_PASSWORD`: Mật khẩu alias `upload` (thường trùng `STORE_PASSWORD`).

> **Quy tắc cài đè mượt mãi mãi:**
> - **Khi CHƯA thêm 3 Secrets trên:** chỉ tải & cài **`TMCalendar-debug.apk`** (ký cố định bằng `debug.keystore.base64` trong repo).
> - **Sau khi ĐÃ thêm 3 Secrets trên:** gỡ bản debug cũ 1 lần (nhớ **Sao lưu JSON** trước), cài **`TMCalendar-release.apk`** đầu tiên — từ đó về sau mọi bản update từ GitHub Actions, Firebase hay CH Play đều cài đè trực tiếp, giữ nguyên toàn bộ dữ liệu.

### Cấu hình Firebase App Distribution (tùy chọn, không ảnh hưởng app offline)
Thêm các Secrets sau trong **Settings → Secrets and variables → Actions**:
1. `FIREBASE_APP_ID` *(bắt buộc)*: Android App ID trên Firebase Console (dạng `1:1234567890:android:abcdef...`, ứng với package `com.aistudio.lichviet.vnhlqm`).
2. `FIREBASE_SERVICE_CREDENTIALS` *(bắt buộc)*: Nội dung JSON của Google Cloud Service Account có quyền **Firebase App Distribution Admin**.
3. `FIREBASE_TESTERS` *(tùy chọn)*: Danh sách email tester mặc định, phân cách bằng dấu phẩy (ví dụ: `tuanmjnhdeveloper@gmail.com`).
4. `FIREBASE_GROUPS` *(tùy chọn)*: Tên tester group trên Firebase Console (ví dụ: `internal-testers`).

### Tải lên Google Play Console (CH Play)
- Google Play Console yêu cầu tệp **Android App Bundle (`.aab`)** thay cho `.apk` đối với ứng dụng mới.
- Tải tệp `TMCalendar-release.aab` (từ bản phát hành sản xuất đã ký bằng Upload Key) tại mục **GitHub Releases** và upload ở **Google Play Console → Tạo bản phát hành → Tải gói ứng dụng (.aab)**.
