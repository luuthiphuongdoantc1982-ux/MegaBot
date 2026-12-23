# Trợ Lý Thi Android 1.1

Bản này nhận **văn bản được người dùng chủ động chọn/chia sẻ** từ ứng dụng khác. Không cần chụp màn hình hoặc tải ảnh. Có thêm bong bóng nổi để mở nhanh ứng dụng.

## Luồng sử dụng

1. Mở Trợ Lý Thi và nhập Gemini API key của riêng bạn.
2. Trong ứng dụng có hỗ trợ chọn/chia sẻ văn bản, bôi đen phần câu hỏi và các phương án.
3. Chọn **Trợ Lý Thi** trong menu **Xử lý văn bản** hoặc **Chia sẻ**.
4. Kiểm tra nội dung đã nhận đủ chưa, rồi nhấn **PHÂN TÍCH ĐÁP ÁN**.
5. Để bật bong bóng, quay lại Trợ Lý Thi, nhấn **BẬT BONG BÓNG NỔI**, rồi cấp quyền hiển thị trên ứng dụng khác. Chạm bong bóng để mở app; nhấn giữ để tắt.

## Tạo APK bằng Android + GitHub

1. Tải ZIP này và giải nén trên điện thoại.
2. Tạo repository GitHub mới.
3. Upload các file bên trong thư mục `tro-ly-thi-android` lên repository, giữ nguyên thư mục `.github/workflows`.
4. Mở tab **Actions**. Chạy workflow **Build APK** nếu chưa tự chạy.
5. Mở lần chạy thành công, tải artifact `TroLyThi-debug-apk`.
6. Giải nén artifact và cài `app-debug.apk` trên Android.

## Gemini

Ứng dụng dùng Gemini API với model ID `gemini-3.8-flash`. Bạn cần API key của riêng mình. Key được lưu cục bộ trong SharedPreferences của ứng dụng; không gửi APK hoặc key cho người khác. Xem tài liệu mô hình tại:
https://ai.google.dev/gemini-api/docs/models

## Giới hạn quan trọng

- Ứng dụng chỉ nhận phần văn bản mà ứng dụng nguồn cho phép chọn hoặc chia sẻ. Nếu nội dung là hình ảnh, canvas, hoặc ứng dụng chặn chọn/chia sẻ văn bản thì app không thể tự lấy được bằng cách này.
- Bong bóng chỉ là lối tắt mở Trợ Lý Thi. Nó không đọc toàn bộ màn hình, không tự chạm, và không tự chọn đáp án trong ứng dụng bên thứ ba.
- Đây là trợ lý học tập để luyện tập và giải thích; AI có thể sai, hãy kiểm tra lại kiến thức.
- Thời gian phản hồi phụ thuộc mạng, giới hạn API và độ dài nội dung; không đảm bảo luôn dưới 5 giây.
- APK do GitHub Actions tạo là debug APK để thử nghiệm cá nhân.
