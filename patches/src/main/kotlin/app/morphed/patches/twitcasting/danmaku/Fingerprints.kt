package app.morphed.patches.twitcasting.danmaku

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * A live comment arriving over TwitCasting's pubsub WebSocket. The API model classes keep
 * their names (Moshi generates adapters for them), so the class and constructor signature
 * are stable across app versions. The second constructor argument is the comment text.
 *
 * Past comments loaded when entering a stream come through a different REST model
 * (CommentResponse), so hooking this constructor only sees comments as they are posted.
 */
object CommentMessageFingerprint : Fingerprint(
    definingClass = "Lcom/sidefeed/api/pubsub/websocket/message/text/input/CommentMessage;",
    name = "<init>",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf(
        "J", // id
        "Ljava/lang/String;", // message
        "Ljava/lang/String;", // specialImage
        "J", // createdAt
        "Lcom/sidefeed/api/pubsub/websocket/message/text/input/UserMessage;", // author
        "Ljava/lang/Boolean;", // tweet
        "Ljava/lang/String;", // hashTag
        "Ljava/lang/Boolean;", // isAnonymous
        "Ljava/lang/Boolean;", // isSystemComment
        "Lcom/sidefeed/api/v2/comment/response/TranslatedMessages;"
    )
)

/**
 * The live viewing screen. Its layout has a FrameLayout named videoContainer holding the
 * video fragment, which is where the danmaku overlay is put.
 */
object LiveFragmentFingerprint : Fingerprint(
    definingClass = "Lst/moi/twitcasting/core/presentation/liveview/LiveFragment;",
    name = "onViewCreated",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf(
        "Landroid/view/View;",
        "Landroid/os/Bundle;"
    )
)
