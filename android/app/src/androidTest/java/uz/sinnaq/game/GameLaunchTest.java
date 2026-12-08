package uz.sinnaq.game;

import android.content.Intent;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.runner.AndroidJUnit4ClassRunner;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public final class GameLaunchTest {
    private static final class Bridge {
        final CountDownLatch latch = new CountDownLatch(1);
        final AtomicReference<String> result = new AtomicReference<>();
        @JavascriptInterface public void report(String value) {
            result.set(value);
            latch.countDown();
        }
    }

    @Test public void localGameAssetsAndWebGlLoad() throws Exception {
        var instrumentation = InstrumentationRegistry.getInstrumentation();
        Intent intent = new Intent(instrumentation.getTargetContext(), MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        MainActivity activity = (MainActivity) instrumentation.startActivitySync(intent);
        Bridge bridge = new Bridge();
        WebView web = activity.findViewById(activity.getWindow().getDecorView()
                .findViewById(android.R.id.content).getId());
        if (web == null) {
            android.view.ViewGroup root = activity.findViewById(android.R.id.content);
            web = (WebView) root.getChildAt(0);
        }
        assertNotNull("Native Activity must host a WebView", web);
        WebView target = web;
        target.addJavascriptInterface(bridge, "NativeTest");
        String script = "(async()=>{try{"
                + "const r=await fetch('./data/world/manifest.json');"
                + "const m=await r.json();"
                + "const t=await import('three');"
                + "const c=document.getElementById('game-canvas');"
                + "const gl=c&&(c.getContext('webgl2')||c.getContext('webgl'));"
                + "NativeTest.report(JSON.stringify({ok:r.ok,chunks:(m.chunks||[]).length,"
                + "three:t.REVISION,canvas:!!c,webgl:!!gl}));"
                + "}catch(e){NativeTest.report('ERROR:'+String(e&&e.stack||e));}})();";
        target.postDelayed(() -> target.evaluateJavascript(script, null), 2500);
        assertTrue("Game assets did not report back within 35 seconds",
                bridge.latch.await(35, TimeUnit.SECONDS));
        String raw = bridge.result.get();
        assertNotNull(raw);
        assertFalse("JS asset load failed: " + raw, raw.startsWith("ERROR:"));
        JSONObject result = new JSONObject(raw);
        assertTrue("Regional manifest must load from packaged assets", result.getBoolean("ok"));
        assertTrue("Regional chunk index must be present", result.getInt("chunks") > 0);
        assertEquals("160", result.getString("three"));
        assertTrue("Game canvas must exist", result.getBoolean("canvas"));
        assertTrue("WebGL must be available on the emulator", result.getBoolean("webgl"));
        activity.runOnUiThread(activity::finish);
    }
}
