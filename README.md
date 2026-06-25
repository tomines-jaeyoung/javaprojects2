
# HealthMonitor v1.0 — 혈류 속도 측정 시스템

> 2학년 1학기 Android 프로그래밍 과제 (1차 구현)

## 📱 앱 소개

손목 센서와 얼굴 인식 기반으로 **혈류 속도를 실시간 측정**하고 데이터를 시각화하는 Android 헬스케어 앱입니다.

---

## 🖥️ 주요 화면

| 화면 | 설명 |
|------|------|
| 메인 대시보드 | 눈동자 인터랙션 + 실시간 혈류속도 표시 |
| 얼굴 인식 | 정면/측면 얼굴 스캔 및 분석 |
| 센서 확인 | 센서 착용 상태 체크리스트 |
| 실시간 스캔 | Chronometer 기반 혈류속도 실시간 측정 |
| 혈류속도 결과 | Peak/Mean/그래프/판정 표시 |
| 혈류 파형 | LIVE/정적 데이터 Velocity Waveform |
| 건강 데이터 추이 | 캘린더 기반 날짜별 측정 이력 |

---

## ⚙️ 사용 기술

- **언어**: Java
- **UI**: ViewFlipper, SlidingDrawer, Chronometer, ToggleButton, RadioButton, CalendarView, TableLayout
- **커스텀 뷰**: `DataGraphView`, `WaveformView` (Canvas 직접 드로잉)
- **데이터**: SharedPreferences, Intent 양방향 데이터 전송
- **Activity**: 총 7개, onActivityResult 역방향 전달

---

## 📊 Activity 구성

```
MainActivity → FaceScanActivity → SensorCheckActivity
    → ScanningActivity → BloodFlowActivity
    → WaveformActivity → HistoryActivity
```

---

## 🔗 링크

- **GitHub (v2 확장판)**: https://github.com/tomines-jaeyoung/HealthMonitor

---

## 👤 개발자

- **학과**: 인공지능소프트웨어학과
- **학번**: 2501110200
- **이름**: 김재영
