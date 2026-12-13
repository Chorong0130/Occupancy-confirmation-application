package com.example.myapplication;

import android.graphics.Color;
import android.os.Bundle;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Arrays;
import java.util.Timer;
import java.util.TimerTask;

public class MainActivity extends AppCompatActivity {

    // =========================================================
    // 구성원 및 상태 설정
    // =========================================================

    private static final int MEMBER_COUNT = 6;
    private static final String KEY_MEMBER_STATES = "member_states";

    private static final int STATE_INITIAL = -1;
    private static final int STATE_PRESENT = 0;
    private static final int STATE_LECTURE = 2;

    // 구성원 1~4번: 6단계
    private static final int[] NORMAL_STATES = {
            R.string.status_present,
            R.string.status_meeting,
            R.string.status_lecture,
            R.string.status_on_campus,
            R.string.status_off_campus,
            R.string.status_off_work
    };

    // 구성원 5~6번: 7단계
    private static final int[] EXTENDED_STATES = {
            R.string.status_present,
            R.string.status_meeting,
            R.string.status_lecture,
            R.string.status_on_campus,
            R.string.status_off_campus,
            R.string.status_lab,
            R.string.status_off_work
    };

    private static final int[] BUTTON_IDS = {
            R.id.imageButton,
            R.id.imageButton2,
            R.id.imageButton3,
            R.id.imageButton4,
            R.id.imageButton5,
            R.id.imageButton6
    };

    private static final int[] IMAGE_IDS = {
            R.id.imageView,
            R.id.imageView2,
            R.id.imageView3,
            R.id.imageView4,
            R.id.imageView5,
            R.id.imageView6
    };

    private static final int[] STATUS_TEXT_IDS = {
            R.id.textView,
            R.id.textView2,
            R.id.textView3,
            R.id.textView4,
            R.id.textView5,
            R.id.textView6
    };

    // 재실 상태에서 실행할 애니메이션
    private static final int[] MOVE1_ANIMATIONS = {
            R.anim.kkhmove1,
            R.anim.jswmove1,
            R.anim.hhsmove1,
            R.anim.sshmove1,
            R.anim.drchangmove1,
            R.anim.rwjmove1
    };

    // 강의 상태에서 실행할 애니메이션
    private static final int[] MOVE2_ANIMATIONS = {
            R.anim.kkhmove2,
            R.anim.jswmove2,
            R.anim.hhsmove2,
            R.anim.sshmove2,
            R.anim.drchangmove2,
            R.anim.rwjmove2
    };

    // 구성원별 현재 표시 상태
    private final int[] memberStates = new int[MEMBER_COUNT];

    private final ImageView[] memberImages = new ImageView[MEMBER_COUNT];
    private final TextView[] statusTextViews = new TextView[MEMBER_COUNT];

    // =========================================================
    // RGB 색상 순환 설정
    // =========================================================

    private static final int MAX_COLOR = 200;
    private static final int TICK = 50;
    private static final int COLOR_STEP = MAX_COLOR / TICK;
    private static final long TIMER_INTERVAL_MS = 17L;

    // 기존 RGB 변화 방향 유지
    private static final int[][] COLOR_VECTORS = {
            { COLOR_STEP, 0, 0 },
            { 0, 0, -COLOR_STEP },
            { 0, COLOR_STEP, 0 },
            { -COLOR_STEP, 0, 0 },
            { 0, 0, COLOR_STEP },
            { 0, -COLOR_STEP, 0 }
    };

    private final int[] rgbColor = { 0, 0, 0 };
    private long colorTime = 0L;
    private int colorVectorIndex = 0;
    private Timer colorTimer;

    // =========================================================
    // Activity 생명주기
    // =========================================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().addFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        setContentView(R.layout.activity_main);

        getWindow().addFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                        | WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                        | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        );

        // 최초 실행 시 상태 문구가 표시되지 않도록 초기화
        Arrays.fill(memberStates, STATE_INITIAL);

        // 화면 회전 및 Activity 재생성 시 상태 복원
        restoreMemberStates(savedInstanceState);

        // View 초기화 및 공통 클릭 리스너 등록
        initializeMemberViews();
    }

    @Override
    protected void onStart() {
        super.onStart();
        startColorTimer();
    }

    @Override
    protected void onStop() {
        stopColorTimer();
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        // 방어적으로 Timer 정리
        stopColorTimer();

        // 실행 중인 View 애니메이션 정리
        for (ImageView imageView : memberImages) {
            if (imageView != null) {
                imageView.clearAnimation();
            }
        }

        super.onDestroy();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putIntArray(
                KEY_MEMBER_STATES,
                memberStates.clone()
        );

        super.onSaveInstanceState(outState);
    }

    // =========================================================
    // 구성원 View 및 상태 관리
    // =========================================================

    private void initializeMemberViews() {
        for (int i = 0; i < MEMBER_COUNT; i++) {
            memberImages[i] = findViewById(IMAGE_IDS[i]);
            statusTextViews[i] = findViewById(STATUS_TEXT_IDS[i]);

            ImageButton button = findViewById(BUTTON_IDS[i]);

            final int memberIndex = i;

            button.setOnClickListener(
                    view -> onMemberClicked(memberIndex)
            );

            // 복원된 상태 표시
            // Activity 재생성 자체로 애니메이션을 실행하지 않음
            updateMemberStatus(memberIndex, false);
        }
    }

    /**
     * 구성원별 상태 배열을 반환한다.
     *
     * index 0~3: 일반 6단계
     * index 4~5: 연구실을 포함한 7단계
     */
    private int[] getStatusResources(int memberIndex) {
        return memberIndex >= 4 ? EXTENDED_STATES : NORMAL_STATES;
    }

    /**
     * 모든 구성원이 공통으로 사용하는 클릭 처리 메서드.
     */
    private void onMemberClicked(int memberIndex) {
        int[] states = getStatusResources(memberIndex);

        memberStates[memberIndex] =
                (memberStates[memberIndex] + 1) % states.length;

        updateMemberStatus(memberIndex, true);
    }

    /**
     * 구성원 상태 문구 및 애니메이션을 갱신한다.
     */
    private void updateMemberStatus(
            int memberIndex,
            boolean playAnimation
    ) {
        int stateIndex = memberStates[memberIndex];
        int[] states = getStatusResources(memberIndex);

        if (stateIndex < 0 || stateIndex >= states.length) {
            statusTextViews[memberIndex].setText("");
            return;
        }

        // 문자열 리소스를 이용해 상태 표시
        statusTextViews[memberIndex].setText(
                states[stateIndex]
        );

        if (!playAnimation) {
            return;
        }

        if (stateIndex == STATE_PRESENT) {
            playMemberAnimation(
                    memberIndex,
                    MOVE1_ANIMATIONS[memberIndex]
            );

        } else if (stateIndex == STATE_LECTURE) {
            playMemberAnimation(
                    memberIndex,
                    MOVE2_ANIMATIONS[memberIndex]
            );
        }
    }

    /**
     * 구성원별 애니메이션 재생.
     */
    private void playMemberAnimation(
            int memberIndex,
            int animationResId
    ) {
        Animation animation = AnimationUtils.loadAnimation(
                getApplicationContext(),
                animationResId
        );

        memberImages[memberIndex].startAnimation(animation);
    }

    /**
     * 저장된 구성원 상태를 복원한다.
     */
    private void restoreMemberStates(Bundle savedInstanceState) {
        if (savedInstanceState == null) {
            return;
        }

        int[] savedStates = savedInstanceState.getIntArray(
                KEY_MEMBER_STATES
        );

        if (savedStates == null
                || savedStates.length != MEMBER_COUNT) {
            return;
        }

        for (int i = 0; i < MEMBER_COUNT; i++) {
            int savedIndex = savedStates[i];
            int stateCount = getStatusResources(i).length;

            // 잘못된 상태 인덱스에 대한 방어 처리
            if (savedIndex >= STATE_INITIAL
                    && savedIndex < stateCount) {

                memberStates[i] = savedIndex;

            } else {
                memberStates[i] = STATE_INITIAL;
            }
        }
    }

    // =========================================================
    // RGB 색상 순환 Timer
    // =========================================================

    private void startColorTimer() {
        // Timer 중복 생성 방지
        if (colorTimer != null) {
            return;
        }

        final Timer timer = new Timer("OccupancyColorTimer");
        colorTimer = timer;

        timer.schedule(
                new TimerTask() {
                    @Override
                    public void run() {
                        runOnUiThread(() -> {
                            // onStop 이후 남아 있는 UI 작업 무시
                            // 이전 Timer의 작업도 실행되지 않도록 방지
                            if (colorTimer != timer) {
                                return;
                            }

                            updateStatusTextColors();
                        });
                    }
                },
                TIMER_INTERVAL_MS,
                TIMER_INTERVAL_MS
        );
    }

    private void stopColorTimer() {
        Timer timer = colorTimer;

        // 대기 중인 기존 UI 작업을 먼저 무효화
        colorTimer = null;

        if (timer != null) {
            timer.cancel();
            timer.purge();
        }
    }

    /**
     * 기존 RGB 색상 순환 알고리즘 유지.
     * 반드시 UI 스레드에서 실행한다.
     */
    private void updateStatusTextColors() {
        if (colorTime != 0 && colorTime % TICK == 0) {
            colorVectorIndex =
                    colorVectorIndex == COLOR_VECTORS.length - 1
                            ? 0
                            : colorVectorIndex + 1;
        }

        colorTime++;

        for (int i = 0; i < 3; i++) {
            int nextColor =
                    rgbColor[i] + COLOR_VECTORS[colorVectorIndex][i];

            // 기존 코드의 색상 변화 조건 유지
            if (nextColor > 0) {
                rgbColor[i] = nextColor;
            }
        }

        int textColor = Color.rgb(
                rgbColor[0],
                rgbColor[1],
                rgbColor[2]
        );

        // 구성원 6명의 상태 문구 색상을 일괄 변경
        for (TextView textView : statusTextViews) {
            textView.setTextColor(textColor);
        }
    }
}
