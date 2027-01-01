package com.th3nekit.finegram.tswan;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.os.Build;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.AbsSeekBar;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import androidx.recyclerview.widget.RecyclerView;

import org.telegram.messenger.SharedConfig;

/**
 * The three hub pages share one continuous position with the bottom indicator.
 * Only the two visible pages participate in a transition. A Home ↔ Archive tap
 * skips the expensive middle page but the indicator still travels its full path.
 */
final class TswanHubPager extends FrameLayout {
    interface Listener {
        void buildPage(int tab, LinearLayout column);
        void onPageSelected(int tab);
    }

    static final int COUNT = 3;
    private static final int DESIGN = 1;
    private static final int NONE = -1;
    private static final float COMMIT_DISTANCE = 0.32f;

    private final ViewGroup[] pages = new ViewGroup[COUNT];
    private final LinearLayout[] columns = new LinearLayout[COUNT];
    private final boolean[] dirty = {true, true, true};
    private final boolean[] ownsLayer = new boolean[COUNT];
    private final int[] screenOrigin = new int[2];
    private final int slop;
    private final int edgeWidth;
    private final int flingSpeed;
    private final int maxSpeed;
    private final ValueAnimator slide = ValueAnimator.ofFloat(0f, 1f);

    private Listener listener;
    private TswanHubTabBar bar;
    private int selected;
    private int destination = NONE;
    private int pending = NONE;
    private float progress;
    private float slideStart;
    private float slideEnd;
    private boolean settling;
    private boolean dragging;
    private boolean touching;
    private boolean blocked;
    private boolean backEdge;
    private boolean building;
    private boolean posted;
    private float downX;
    private float downY;
    private VelocityTracker velocity;

    private final Runnable applyPending = () -> {
        posted = false;
        drain();
    };

    TswanHubPager(Context context, int initialTab, RecyclerView designList) {
        super(context);
        ViewConfiguration config = ViewConfiguration.get(context);
        slop = config.getScaledTouchSlop();
        edgeWidth = Math.max(dp(24), config.getScaledEdgeSlop());
        flingSpeed = Math.max(dp(540), config.getScaledMinimumFlingVelocity());
        maxSpeed = config.getScaledMaximumFlingVelocity();
        selected = Math.max(0, Math.min(COUNT - 1, initialTab));
        for (int i = 0; i < COUNT; i++) {
            if (i == DESIGN && designList != null) {
                pages[i] = designList;
            } else {
                ColumnScroll scroll = new ColumnScroll(context);
                LinearLayout column = new LinearLayout(context);
                column.setOrientation(LinearLayout.VERTICAL);
                column.setPadding(dp(16), dp(8), dp(16), dp(24));
                scroll.addView(column, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
                pages[i] = scroll;
                columns[i] = column;
            }
            pages[i].setClipToPadding(false);
            pages[i].setVerticalScrollBarEnabled(false);
            pages[i].setVisibility(i == selected ? VISIBLE : INVISIBLE);
            addView(pages[i], new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        }
        slide.setInterpolator(new DecelerateInterpolator(1.45f));
        slide.addUpdateListener(a -> {
            float t = a.getAnimatedFraction();
            move(slideStart + (slideEnd - slideStart) * t);
        });
        slide.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (settling) complete(slideEnd == 1f);
            }
        });
    }

    void bind(TswanHubTabBar tabBar, Listener callback) {
        listener = callback;
        bar = tabBar;
        build(selected);
        bar.rest(selected);
        listener.onPageSelected(selected);
    }

    ScrollView scroll(int tab) {
        return pages[tab] instanceof ScrollView ? (ScrollView) pages[tab] : null;
    }

    LinearLayout column(int tab) {
        return columns[tab];
    }

    void setPageInsets(int top, int bottom) {
        for (ViewGroup page : pages) {
            int side = page instanceof RecyclerView ? dp(16) : 0;
            page.setPadding(side, top, side, bottom);
        }
    }

    void refresh(int tab) {
        dirty[tab] = true;
        drain();
    }

    void refreshAll() {
        for (int i = 0; i < COUNT; i++) dirty[i] = true;
        drain();
    }

    private void build(int tab) {
        if (!dirty[tab] || listener == null) return;
        dirty[tab] = false;
        building = true;
        try {
            // The RecyclerView owns both its children and its layout manager state.
            if (columns[tab] != null) {
                ((ColumnScroll) pages[tab]).rememberPosition();
                columns[tab].removeAllViews();
            }
            listener.buildPage(tab, columns[tab]);
        } finally {
            building = false;
        }
    }

    /** Never detach a slider, scrolling item or page while it owns a gesture. */
    private void drain() {
        if (listener == null || touching || dragging || settling || building) return;
        if (dirty[selected]) {
            if (pages[selected] instanceof RecyclerView && ((RecyclerView) pages[selected]).isComputingLayout()) {
                if (!posted) {
                    posted = true;
                    postOnAnimation(applyPending);
                }
                return;
            }
            build(selected);
        }
        if (pending != NONE) {
            int next = pending;
            pending = NONE;
            if (next != selected) select(next);
        }
    }

    void select(int tab) {
        if (listener == null || tab < 0 || tab >= COUNT) return;
        if (dragging || touching || building) {
            pending = tab;
            return;
        }
        if (settling) {
            // Reversing a tap continues from the current position without a snap.
            if (tab == selected || tab == destination) {
                pending = NONE;
                if ((tab == destination) != (slideEnd == 1f)) settle(tab == destination);
            } else {
                pending = tab;
            }
            return;
        }
        if (selected == tab) {
            if (pages[tab] instanceof RecyclerView) {
                ((RecyclerView) pages[tab]).smoothScrollToPosition(0);
            } else {
                scroll(tab).smoothScrollTo(0, 0);
            }
            return;
        }
        prepare(tab);
        settle(true);
    }

    private void prepare(int tab) {
        if (destination == tab) return;
        if (destination != NONE) hidePage(destination);
        destination = tab;
        build(tab);
        pages[tab].setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        pages[tab].setVisibility(VISIBLE);
        if (pages[selected] instanceof RecyclerView) ((RecyclerView) pages[selected]).stopScroll();
        if (isHardwareAccelerated() && animationsEnabled()) {
            takeLayer(selected);
            takeLayer(tab);
        }
        move(0f);
    }

    private boolean animationsEnabled() {
        return SharedConfig.animationsEnabled() &&
                (Build.VERSION.SDK_INT < 26 || ValueAnimator.areAnimatorsEnabled());
    }

    private void takeLayer(int tab) {
        View page = pages[tab];
        if (page.getLayerType() == LAYER_TYPE_NONE) {
            page.setLayerType(LAYER_TYPE_HARDWARE, null);
            ownsLayer[tab] = true;
        }
    }

    private void releaseLayer(int tab) {
        if (ownsLayer[tab]) {
            pages[tab].setLayerType(LAYER_TYPE_NONE, null);
            ownsLayer[tab] = false;
        }
    }

    private void hidePage(int tab) {
        pages[tab].setVisibility(INVISIBLE);
        pages[tab].setTranslationX(0f);
        releaseLayer(tab);
    }

    private void move(float p) {
        progress = Math.max(0f, Math.min(1f, p));
        float width = destination > selected ? getWidth() : -getWidth();
        pages[selected].setTranslationX(-progress * width);
        pages[destination].setTranslationX((1f - progress) * width);
        float position = selected + (destination - selected) * progress;
        bar.follow(position, (float) Math.sin(progress * Math.PI));
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (destination != NONE) move(progress);
    }

    private void stopSlide() {
        settling = false;
        if (slide.isStarted()) slide.cancel();
    }

    private void settle(boolean commit) {
        stopSlide();
        slideStart = progress;
        slideEnd = commit ? 1f : 0f;
        float distance = Math.abs(slideEnd - slideStart);
        boolean animate = isAttachedToWindow() && getWidth() > 0 && animationsEnabled();
        if (commit) bar.feedback(destination, animate);
        else bar.stopBounce();
        if (!animate || distance < 0.001f) {
            complete(commit);
            return;
        }
        settling = true;
        slide.setDuration(110L + Math.round(185f * Math.sqrt(distance)));
        slide.start();
    }

    private void complete(boolean commit) {
        settling = false;
        int previous = selected;
        if (commit) selected = destination;
        hidePage(commit ? previous : destination);
        destination = NONE;
        progress = 0f;
        pages[selected].setTranslationX(0f);
        pages[selected].setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_AUTO);
        releaseLayer(selected);
        bar.rest(selected);
        if (commit && listener != null) listener.onPageSelected(selected);
        drain();
    }

    /** ActionBarLayout also checks swipe-back on UP, so retain the original DOWN decision. */
    boolean allowSwipeBack(MotionEvent event) {
        if (event == null) return !settling && !dragging;
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            getLocationOnScreen(screenOrigin);
            float x = event.getRawX() - screenOrigin[0];
            float y = event.getRawY() - screenOrigin[1];
            backEdge = !settling && x >= 0 && x < edgeWidth && !ownsHorizontalGesture(pages[selected], x, y);
        }
        return backEdge;
    }

    @Override
    public boolean canScrollHorizontally(int direction) {
        return !backEdge && (direction < 0 ? selected > 0 : selected < COUNT - 1);
    }

    // Coordinates are local to each descendant. Account for ScrollView scrollY,
    // RecyclerView item bounds and translations, including nested filter chips.
    private static boolean ownsHorizontalGesture(View view, float x, float y) {
        if (view.getVisibility() != VISIBLE || view.getAlpha() <= 0f ||
                x < 0 || y < 0 || x >= view.getWidth() || y >= view.getHeight()) return false;
        if (view instanceof AbsSeekBar || view instanceof HorizontalScrollView ||
                view.canScrollHorizontally(-1) || view.canScrollHorizontally(1)) return true;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            x += group.getScrollX();
            y += group.getScrollY();
            for (int i = group.getChildCount() - 1; i >= 0; i--) {
                View child = group.getChildAt(i);
                if (ownsHorizontalGesture(child, x - child.getX(), y - child.getY())) return true;
            }
        }
        return false;
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            touching = true;
            downX = event.getX();
            downY = event.getY();
            boolean control = ownsHorizontalGesture(pages[selected], downX, downY);
            backEdge = downX < edgeWidth && !control;
            blocked = control || backEdge || settling || listener == null;
            if (!backEdge && getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
            if (velocity != null) velocity.recycle();
            velocity = blocked ? null : VelocityTracker.obtain();
        } else if (action == MotionEvent.ACTION_POINTER_DOWN) {
            blocked = true;
            if (dragging) {
                dragging = false;
                settle(false);
            }
        }
        if (velocity != null) velocity.addMovement(event);
        boolean handled = super.dispatchTouchEvent(event);
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL ||
                (action == MotionEvent.ACTION_DOWN && !handled)) {
            finishTouch();
            drain();
        }
        return handled;
    }

    private void finishTouch() {
        touching = dragging = false;
        if (velocity != null) {
            velocity.recycle();
            velocity = null;
        }
    }

    private boolean startDrag(MotionEvent event) {
        if (!touching || listener == null || blocked || settling || getWidth() == 0) return false;
        float dx = downX - event.getX();
        float dy = Math.abs(event.getY() - downY);
        if (dy > slop && dy >= Math.abs(dx)) blocked = true;
        if (blocked || Math.abs(dx) <= slop || Math.abs(dx) < 1.35f * dy) return false;
        int to = selected + (dx > 0f ? 1 : -1);
        if (to < 0 || to >= COUNT) return false;
        dragging = true;
        prepare(to);
        updateDrag(dx);
        return true;
    }

    private void updateDrag(float dx) {
        int to = selected + (dx > 0f ? 1 : -1);
        if (Math.abs(dx) > slop && to >= 0 && to < COUNT && to != destination) {
            prepare(to);
        }
        float directed = destination > selected ? dx : -dx;
        move((directed - slop) / Math.max(1, getWidth()));
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent event) {
        return settling || dragging || (event.getActionMasked() == MotionEvent.ACTION_MOVE && startDrag(event));
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_MOVE:
                if (dragging) updateDrag(downX - event.getX());
                else startDrag(event); // The page may be too short to consume DOWN.
                break;
            case MotionEvent.ACTION_CANCEL:
            case MotionEvent.ACTION_UP:
                if (!dragging) break;
                boolean commit = progress >= COMMIT_DISTANCE;
                if (velocity != null) {
                    velocity.computeCurrentVelocity(1000, maxSpeed);
                    float vx = velocity.getXVelocity();
                    if (Math.abs(vx) > flingSpeed && Math.abs(vx) > Math.abs(velocity.getYVelocity())) {
                        commit = destination > selected ? vx < 0f : vx > 0f;
                    }
                }
                dragging = false;
                settle(event.getActionMasked() == MotionEvent.ACTION_UP && commit);
                break;
        }
        return true;
    }

    private void stopMotion() {
        pending = NONE;
        finishTouch();
        stopSlide();
        removeCallbacks(applyPending);
        posted = false;
        if (destination != NONE) {
            hidePage(destination);
            destination = NONE;
            progress = 0f;
            pages[selected].setTranslationX(0f);
        }
        releaseLayer(selected);
        if (bar != null) {
            bar.stopBounce();
            bar.rest(selected);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        stopMotion();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        drain();
    }

    void dispose() {
        stopMotion();
        listener = null;
        bar = null;
    }

    /** Restore synchronously on layout, without retaining the old page in posted callbacks. */
    private static final class ColumnScroll extends ScrollView {
        private int restoreY = NONE;

        ColumnScroll(Context context) {
            super(context);
        }

        void rememberPosition() {
            restoreY = getScrollY();
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            super.onLayout(changed, l, t, r, b);
            if (restoreY != NONE) {
                scrollTo(0, restoreY);
                restoreY = NONE;
            }
        }
    }
}
