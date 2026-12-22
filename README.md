# 🐾 English Quest Android — Intelligent Pet Tutor (Kotlin + Jetpack Compose + Ktor)

Ứng dụng **Native Android** học tiếng Anh thông minh cho trẻ em từ **3 đến 15 tuổi**, xây dựng bằng **Kotlin + Jetpack Compose + MVVM + Room + DataStore** (ưu tiên ngoại tuyến, giao diện tiếng Việt thân thiện) kết hợp máy chủ **Kotlin + Ktor Secure Gemini AI Gateway**.

## Kiến trúc đa module

- `:core:model` — Các mô hình miền thuần Kotlin dùng chung giữa Android và Ktor AI Gateway (`AgeStage`, `CefrBand`, `LearnerContextSnapshot`, `PedagogicalDecision`, `PetState`, `GatewayContract`).
- `:core:intelligence` — Bộ não **Learner Intelligence & 7-Step Pedagogical Decision Engine**:
  - `MasteryEngine`: Đường cong ghi nhớ FSRS/SM-2 cho từ vựng + Bayesian Knowledge Tracing (BKT) cho ngữ pháp.
  - `PronunciationAnalyzer`: Chấm điểm phát âm và theo dõi âm khó của người học Việt Nam (`/t/`, `/k/`, `/str/`, `/r/-/l/`...).
  - `AgePerformancePolicy`: Tách biệt khung trải nghiệm theo tuổi (3–5, 6–8, 9–11, 12–15) với độ khó thích nghi ZPD theo năng lực thực tế.
  - `HintLadderGenerator`: Thang gợi ý 3 tầng không phạt lỗi, luôn gợi ý trước khi hiện đáp án mẫu.
- `:core:pet-engine` — Hệ thống thú cưng đồng hành thông minh (`Mochi`, `Boba`, `Piko`) với ký ức dài hạn, tính cách tiến hóa theo thói quen học, cảm xúc gắn với bài học và **bất biến tuyệt đối: không bao giờ trừ điểm tình bạn, XP hay tiến độ khi nghỉ học hoặc làm sai**.
- `:core:curriculum` — Nội dung học ngoại tuyến được biên soạn riêng cho 4 lứa tuổi **3–5**, **6–8**, **9–11** và **12–15**.
- `:core:database` — Room SQLite (không dùng destructive migration để bảo vệ tiến độ học) + Preferences DataStore cho cài đặt phụ huynh.
- `:app` — Ứng dụng Native Android Jetpack Compose + MVVM + Device `TextToSpeech` + `SpeechRecognizer` chủ động (chỉ bật Micro khi bé bấm nút nói) + **Parent Zone** có Cổng Phụ huynh.
- `:ai-gateway` — Máy chủ **Kotlin + Ktor** gọi Google Gemini bằng biến môi trường `GEMINI_API_KEY` phía server (Secret Manager), tích hợp bộ lọc an toàn trẻ em và ẩn PII. **Tuyệt đối không lưu API key trong ứng dụng Android.**

## Kiểm thử & Build

```bash
# Chạy unit test toàn bộ bộ não học tập, Pet engine và Ktor AI Gateway
gradle :core:intelligence:test :core:pet-engine:test :ai-gateway:test

# Biên dịch APK Native Android Debug
gradle :app:assembleDebug

# Chạy máy chủ Kotlin Ktor AI Gateway cục bộ (chỉ truyền GEMINI_API_KEY ở môi trường server)
GEMINI_API_KEY="your-server-secret" gradle :ai-gateway:run
```
