package app.morphed.extension.twitcasting.danmaku;

import android.graphics.Rect;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * The two ends of the danmaku patch. {@link #onComment} is called for every live comment
 * the app receives over its pubsub WebSocket; {@link #attach} is called with the live
 * viewing screen's root view and puts a {@link DanmakuView} into its video container.
 *
 * <p>Comments are deduplicated by id: the model is a data class, and its copy() runs the
 * same constructor the patch hooks, so one posted comment can be constructed more than once.
 * System comments (join notices and the like) are not flowed.
 */
public final class Danmaku {
    private static final String TAG = "TwitCastingDanmaku";
    private static final int TAG_KEY = 0x7e000201;
    private static final int SEEN_MAX = 1024;
    private static final int ATTACH_RETRIES = 20;
    private static final long ATTACH_RETRY_MS = 250;

    private static final CopyOnWriteArrayList<DanmakuView> VIEWS = new CopyOnWriteArrayList<>();
    private static final LinkedHashSet<Long> SEEN = new LinkedHashSet<>();

    private Danmaku() {
    }

    /** A live comment was received. Called on whatever thread parsed it. */
    public static void onComment(long id, String text, Boolean isSystemComment) {
        try {
            if (text == null || text.isEmpty() || Boolean.TRUE.equals(isSystemComment)) return;
            synchronized (SEEN) {
                if (!SEEN.add(id)) return;
                if (SEEN.size() > SEEN_MAX) {
                    Iterator<Long> oldest = SEEN.iterator();
                    oldest.next();
                    oldest.remove();
                }
            }
            for (DanmakuView view : VIEWS) view.onMessage(text);
        } catch (Throwable t) {
            Log.e(TAG, "Flowing a comment failed", t);
        }
    }

    /** The live viewing screen was created; put the overlay over its video. */
    public static void attach(View root) {
        try {
            root.post(() -> attachNow(root, 0));
        } catch (Throwable t) {
            Log.e(TAG, "Attaching the danmaku overlay failed", t);
        }
    }

    private static void attachNow(View root, int attempt) {
        try {
            int containerId = idOf(root, "videoContainer");
            View found = containerId == 0 ? null : root.findViewById(containerId);
            if (!(found instanceof ViewGroup)) {
                // The layout should already be inflated; retry briefly in case it is not.
                if (attempt < ATTACH_RETRIES) {
                    root.postDelayed(() -> attachNow(root, attempt + 1), ATTACH_RETRY_MS);
                }
                return;
            }
            ViewGroup container = (ViewGroup) found;
            if (container.getTag(TAG_KEY) instanceof DanmakuView) return;

            DanmakuView view = new DanmakuView(root.getContext());
            container.addView(view, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            container.setTag(TAG_KEY, view);
            VIEWS.addIfAbsent(view);

            // The video fragment is added to the container after this runs, and the video
            // moves without a layout of our own (rotation, full screen, portrait live):
            // stay on top of the container's children and follow the video every frame.
            ViewTreeObserver.OnPreDrawListener follow = () -> {
                followSafely(container, view);
                return true;
            };
            container.getViewTreeObserver().addOnPreDrawListener(follow);
            view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override
                public void onViewAttachedToWindow(View v) {
                }

                @Override
                public void onViewDetachedFromWindow(View v) {
                    VIEWS.remove(view);
                    if (container.getTag(TAG_KEY) == view) container.setTag(TAG_KEY, null);
                    ViewTreeObserver observer = container.getViewTreeObserver();
                    if (observer.isAlive()) observer.removeOnPreDrawListener(follow);
                }
            });
        } catch (Throwable t) {
            Log.e(TAG, "Attaching the danmaku overlay failed", t);
        }
    }

    private static void followSafely(ViewGroup container, DanmakuView view) {
        try {
            if (container.getChildCount() > 0
                    && container.getChildAt(container.getChildCount() - 1) != view) {
                view.bringToFront();
            }
            view.setVideoRect(videoRect(container, view));
        } catch (Throwable t) {
            Log.e(TAG, "Following the video for danmaku failed", t);
        }
    }

    /**
     * The video's rectangle in the overlay's coordinates: the liveVideoContainer inside the
     * video fragment (16:9, or the full portrait area), clipped to what is on screen.
     * Falls back to the whole overlay while the video fragment is not up yet.
     */
    private static Rect videoRect(ViewGroup container, DanmakuView view) {
        int videoId = idOf(container, "liveVideoContainer");
        View video = videoId == 0 ? null : container.findViewById(videoId);
        if (video == null || video.getWidth() == 0 || video.getHeight() == 0) {
            return new Rect(0, 0, view.getWidth(), view.getHeight());
        }
        Rect visible = new Rect();
        if (!video.getGlobalVisibleRect(visible) || visible.isEmpty()) return null;
        int[] overlayAt = new int[2];
        view.getLocationOnScreen(overlayAt);
        visible.offset(-overlayAt[0], -overlayAt[1]);
        return visible;
    }

    private static int idOf(View view, String name) {
        return view.getResources().getIdentifier(name, "id", view.getContext().getPackageName());
    }
}
