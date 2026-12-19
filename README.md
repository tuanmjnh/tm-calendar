# TM Calendar (TM Lịch Việt) — Metro & Glass Night (Offline 100%)

Ứng dụng **TM Calendar** (tên hiển thị tiếng Việt: **TM Lịch Việt** — Âm – Dương Lịch Vạn Niên) viết bằng **Kotlin + Jetpack Compose + Material 3**, thiết kế theo ngôn ngữ **Metro phẳng góc vuông (`0.dp`) kết hợp Kính mờ (Glassmorphism)** và hoạt động hoàn toàn ngoại tuyến.

## Tính năng nổi bật

- **Trang Hôm nay**: Hiển thị ngày Dương – Âm, Can Chi ngày/tháng/năm, Ngũ hành Nạp Âm, Tiết khí, đếm ngược Tết Nguyên Đán / Rằm / Mùng 1 / ngày lễ lớn, 12 Giờ Hoàng Đạo – Hắc Đạo, điểm ngày tốt – xấu và câu Trâm ngôn mỗi ngày.
- **Lịch tháng & Đổi ngày Âm ⇄ Dương**: Lướt tháng 1900–2100 mượt mà (`HorizontalPager`), tô màu riêng từng loại ngày, danh sách ngày lễ Việt Nam (`holidays_vn.json`) và công cụ đổi ngày hai chiều chuẩn UTC+7.
- **Chấm điểm ngày minh bạch & Tìm ngày tốt**: Bảng điểm theo 12 Trực, Nhị thập bát tú (28 sao), Ngọc Hạp Thông Thư và trọng số tuỳ chỉnh; giải thích chi tiết *"Vì sao được X điểm?"* theo 10 mục đích.
- **Hồ sơ tuổi gia đình & Xem hợp tuổi**: Lưu nhiều hồ sơ (bản thân, vợ/chồng, con cái, cha mẹ) để đối chiếu Tam Hợp, Lục Hợp, Tứ Hành Xung, Ngũ Hành Nạp Âm và tìm ngày tốt riêng cho từng người.
- **Kho 369+ câu Trâm ngôn & Ca dao Việt Nam**: Lọc theo 9 chủ đề, yêu thích, tự thêm câu riêng và chia sẻ thẻ vuông `0.dp` dạng ảnh PNG hoặc chữ.
- **Quản lý sự kiện Âm – Dương & Nhắc nhở**: Hỗ trợ ngày giỗ/sinh nhật lặp lại hàng năm theo Âm lịch (tự xử lý tháng thiếu 29 ngày), nhắc trước giờ/ngày/tuần bằng `AlarmManager` và `WorkManager`.
- **6 Home Screen Widgets (Jetpack Glance)**: Ngày 2x2, Ngày + Trâm ngôn 4x2, Lịch tháng 4x4, Điểm hợp tuổi 4x2, Giờ Hoàng đạo 4x1, Sự kiện sắp tới 4x2 — cấu hình đồng bộ giao diện kính mờ góc vuông.
- **Giao diện & Sao lưu JSON 100% Offline**: 6 preset (mặc định **Glass Night**), bảng 20 màu Metro, chọn màu HEX/HSV, chỉnh độ mờ kính, chọn ảnh nền bằng Android Photo Picker, chế độ Đơn giản cho người lớn tuổi, xuất/nhập toàn bộ dữ liệu và preset qua JSON.

## Kiến trúc & Công nghệ

- **Single `:app` module** theo kiến trúc MVVM + Repository + Hilt DI:
  - `core.calendar`: Thuật toán Âm – Dương **Hồ Ngọc Đức (UTC+7)**, 24 Tiết khí, Can Chi, 12 Giờ Hoàng Đạo, ngày lễ Việt Nam.
  - `core.scoring`: Kho tri thức `almanac_rules.json`, `DayScoringEngine`, `CompatibilityEngine`.
  - `data`: Room (`AgeProfileEntity`, `CalendarEventEntity`, `QuoteRecordEntity`), DataStore (`ThemeAndAppSettings`), `BackupRepository`.
  - `feature.*`: `onboarding`, `today`, `calendar`, `daydetail`, `profiles`, `finder`, `quotes`, `events`, `settings`.
  - `widget` & `worker`: 6 Widget Jetpack Glance, `MorningBriefWorker`, `MidnightRefreshWorker`, `AlarmScheduler`.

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

## CI/CD GitHub Actions & Phát hành CH Play

Workflow `.github/workflows/android-release.yml` gồm 4 job tách biệt theo nguyên tắc quyền tối thiểu (`contents: read` mặc định, chỉ `publish_release` có `contents: write`):
1. **Validate (`validate`)**: Cài JDK 21, Android SDK 37.0 + Build Tools 37.0.0 (`android-actions/setup-android@v4`), Gradle `9.3.1` (đồng bộ với `gradle/wrapper/gradle-wrapper.properties` vì repository GitHub hiện không kèm `gradlew`/`gradle-wrapper.jar`), chạy unit test + Robolectric và Android Lint.
2. **Build Debug (`build_debug`)**: Đóng gói và xác minh chữ ký/metadata `TMCalendar-debug.apk`.
3. **Build Release (`build_release`)**: Xác minh keystore sản xuất (nếu không phải PR), đóng gói và kiểm tra `TMCalendar-release.apk` cùng `TMCalendar-release.aab`. Khi thiếu Secrets trên nhánh thường/PR, CI chỉ tạo artifact **test-only** ký bằng khoá tạm (`signed_mode=ephemeral`).
4. **Publish Release (`publish_release`)**: Chỉ chạy khi đẩy tag `v*` hoặc chạy tay `workflow_dispatch` có bật `publish_release = true` + nhập `release_tag` dạng `v*`, và **bắt buộc** `signed_mode == production` (từ chối phát hành bằng khoá tạm).

### Cấu hình khoá ký phát hành (Upload Key) trong GitHub Secrets
Để phát hành `.aab` / `.apk` sản xuất và tạo GitHub Release, thêm 3 Secrets trong **Settings → Secrets and variables → Actions**:
1. `RELEASE_KEYSTORE_BASE64`: Chuỗi Base64 của tệp `.jks` có alias `upload` (`base64 -w0 my-upload-key.jks`).
2. `STORE_PASSWORD`: Mật khẩu keystore.
3. `KEY_PASSWORD`: Mật khẩu alias `upload`.

### Tải lên Google Play Console (CH Play)
- Google Play Console yêu cầu tệp **Android App Bundle (`.aab`)** thay cho `.apk` đối với ứng dụng mới.
- Tải tệp `TMCalendar-release.aab` (từ bản phát hành sản xuất đã ký bằng Upload Key) tại mục **GitHub Releases** và upload ở **Google Play Console → Tạo bản phát hành → Tải gói ứng dụng (.aab)**.

