package com.example.healthmonitor;

import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * 건강 데이터 히스토리 액티비티 (수정본)
 */
public class HistoryActivity extends AppCompatActivity {

    private AutoCompleteTextView actSearchDate;
    private CheckBox cbDangerFilter;
    private TextView tvTotalCount;
    private CalendarView calendarView;
    private Button btnHistoryToMain;

    // 테이블 날짜 및 수치/상태 업데이트를 위한 뷰 주소 바인딩
    private TextView tvDate1, tvDate2, tvDate3, tvDate4;
    private TextView tvValue1, tvValue2, tvValue3, tvValue4;

    private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.KOREA);
    private SimpleDateFormat monthFmt = new SimpleDateFormat("yyyy-MM", Locale.KOREA);
    private Random random = new Random();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        initViews();
        setupAutoComplete();
        setupListeners();
    }

    private void initViews() {
        actSearchDate    = findViewById(R.id.actSearchDate);
        cbDangerFilter   = findViewById(R.id.cbDangerFilter);
        tvTotalCount     = findViewById(R.id.tvTotalCount);
        calendarView     = findViewById(R.id.calendarView);
        btnHistoryToMain = findViewById(R.id.btnHistoryToMain);

        // 날짜 및 수치 변경을 위해 추가 매칭
        tvDate1 = findViewById(R.id.tvDate1);
        tvDate2 = findViewById(R.id.tvDate2);
        tvDate3 = findViewById(R.id.tvDate3);
        tvDate4 = findViewById(R.id.tvDate4);

        tvValue1 = findViewById(R.id.tvValue1);
        tvValue2 = findViewById(R.id.tvValue2);
        tvValue3 = findViewById(R.id.tvValue3);
        tvValue4 = findViewById(R.id.tvValue4);

        // 최초 실행 시에는 오늘 날짜 기준으로 하단 테이블 리스트 채우기
        Calendar now = Calendar.getInstance();
        updateTableDataByBaseDate(now.getTime());

        actSearchDate.setHint("날짜 검색 (예: " + monthFmt.format(now.getTime()) + ")");
    }

    /**
     * [핵심 수정] 기준 날짜를 던져주면 그 날짜 및 과거 1일 전, 2일 전, 3일 전 데이터로
     * 하단 TableLayout 리스트의 날짜와 더미 수치를 동적으로 변경해 주는 함수
     */
    private void updateTableDataByBaseDate(Date baseDate) {
        if (tvDate1 == null) return;

        Calendar cal = Calendar.getInstance();
        cal.setTime(baseDate);

        // 1행 데이터 (기준일 당일)
        tvDate1.setText(sdf.format(cal.getTime()));
        tvValue1.setText((60 + random.nextInt(20)) + " cm/s");

        // 2행 데이터 (1일 전)
        cal.add(Calendar.DAY_OF_YEAR, -1);
        tvDate2.setText(sdf.format(cal.getTime()));
        tvValue2.setText((35 + random.nextInt(15)) + " cm/s"); // 시뮬레이션용 다소 위험 수치

        // 3행 데이터 (2일 전)
        cal.add(Calendar.DAY_OF_YEAR, -1);
        tvDate3.setText(sdf.format(cal.getTime()));
        tvValue3.setText((60 + random.nextInt(25)) + " cm/s");

        // 4행 데이터 (3일 전)
        cal.add(Calendar.DAY_OF_YEAR, -1);
        tvDate4.setText(sdf.format(cal.getTime()));
        tvValue4.setText((60 + random.nextInt(20)) + " cm/s");
    }

    private void setupAutoComplete() {
        Calendar cal = Calendar.getInstance();
        List<String> hintList = new ArrayList<>();
        SimpleDateFormat dayFmt = new SimpleDateFormat("yyyy-MM-dd", Locale.KOREA);
        SimpleDateFormat mFmt   = new SimpleDateFormat("yyyy-MM", Locale.KOREA);

        for (int i = 0; i < 8; i++) {
            hintList.add(dayFmt.format(cal.getTime()));
            cal.add(Calendar.DAY_OF_YEAR, -1);
        }
        cal = Calendar.getInstance();
        for (int i = 0; i < 3; i++) {
            hintList.add(mFmt.format(cal.getTime()));
            cal.add(Calendar.MONTH, -1);
        }

        String[] dateHints = hintList.toArray(new String[0]);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                dateHints
        );
        actSearchDate.setAdapter(adapter);

        // 1. 자동완성 드롭다운 리스트 항목 선택 시 검색 실행
        actSearchDate.setOnItemClickListener((parent, view, position, id) -> {
            String selectedDate = (String) parent.getItemAtPosition(position);
            filterByDate(selectedDate);
        });

        // 2. 검색창 직접 타이핑 후 키보드에서 '돋보기(검색)' 또는 '엔터' 클릭 시 검색 실행
        actSearchDate.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                    (event != null && event.getKeyCode() == android.view.KeyEvent.KEYCODE_ENTER)) {

                String inputText = actSearchDate.getText().toString().trim();
                if (!inputText.isEmpty()) {
                    filterByDate(inputText);
                }
                return true; // 이벤트 소비 처리
            }
            return false;
        });
    }

    private void setupListeners() {
        cbDangerFilter.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                tvTotalCount.setText("3건");
                tvTotalCount.setTextColor(0xFFEF5350);
            } else {
                tvTotalCount.setText("28건");
                tvTotalCount.setTextColor(0xFFFFFFFF);
            }
        });

        // 달력에서 날짜(4월 등) 클릭했을 때의 리스너
        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            String selectedDate = year + "-" + String.format("%02d", month + 1)
                    + "-" + String.format("%02d", dayOfMonth);
            actSearchDate.setText(selectedDate);
            filterByDate(selectedDate); // ➔ 선택한 날짜 필터링 메커니즘 가동
        });

        btnHistoryToMain.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(
                    HistoryActivity.this, MainActivity.class);
            intent.addFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });
    }

    /**
     * [버그 수정 완료] 날짜 쿼리를 전달받아 데이터 리스트를 동적으로 바꿉니다.
     */
    private void filterByDate(String dateStr) {
        try {
            Date parsedDate;
            Calendar targetCal = Calendar.getInstance();

            // 월 단위 검색(yyyy-MM, 예: 2026-03) 처리 보정
            if (dateStr.length() == 7) {
                parsedDate = monthFmt.parse(dateStr);
                targetCal.setTime(parsedDate);
                // 🚨 핵심 디버깅: 1일로 세팅되어 전 달로 튕기는 것을 막기 위해 해당 월의 '마지막 날'로 지정
                int maxDay = targetCal.getActualMaximum(Calendar.DAY_OF_MONTH);
                targetCal.set(Calendar.DAY_OF_MONTH, maxDay);
            } else {
                // 일 단위 검색(yyyy-MM-dd) 처리
                parsedDate = sdf.parse(dateStr);
                targetCal.setTime(parsedDate);
            }

            // 파싱 및 날짜 보정이 완료된 시점을 기준으로 하단 레이아웃을 다시 갱신
            updateTableDataByBaseDate(targetCal.getTime());

            // 검색 결과 UI 강조 보완 (같은 달 조회 시에도 리프레시 체감 효과 제공)
            tvTotalCount.setText(random.nextInt(6) + 2 + "건");
            tvTotalCount.setTextColor(0xFF4FC3F7);

        } catch (ParseException e) {
            e.printStackTrace();
        }
    }
}