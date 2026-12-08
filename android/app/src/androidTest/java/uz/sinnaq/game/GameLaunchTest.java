package uz.sinnaq.game;

import android.content.Intent;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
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
        WebView web = activity.findViewById(MainActivity.GAME_WEBVIEW_ID);
        assertNotNull("Native Activity must host a WebView", web);
        WebView target = web;
        target.addJavascriptInterface(bridge, "NativeTest");
        String script = "(async()=>{try{"
                + "const r=await fetch('./data/world/manifest.json');"
                + "const m=await r.json();"
                + "const t=await import('three');"
                + "const deadline=Date.now()+28000;"
                + "while(window.__SINNAQ_BOOT__?.state==='starting'&&Date.now()<deadline)"
                + "await new Promise(resolve=>setTimeout(resolve,150));"
                + "const boot=window.__SINNAQ_BOOT__||{state:'missing'};"
                + "const c=document.getElementById('game-canvas');"
                + "const gl=c&&(c.getContext('webgl2')||c.getContext('webgl'));"
                + "const storageKey='__SINNAQ_EMULATOR_STORAGE__';"
                + "localStorage.setItem(storageKey,'ok');"
                + "const storage=localStorage.getItem(storageKey)==='ok';"
                + "localStorage.removeItem(storageKey);"
                + "NativeTest.report(JSON.stringify({ok:r.ok,chunks:(m.chunks||[]).length,"
                + "three:t.REVISION,canvas:!!c,webgl:!!gl,storage,boot}));"
                + "}catch(e){NativeTest.report('ERROR:'+String(e&&e.stack||e));}})();";
        target.postDelayed(() -> target.evaluateJavascript(script, null), 1800);
        assertTrue("Game startup did not report back within 35 seconds",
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
        assertTrue("WebView DOM storage must be available for game saves", result.getBoolean("storage"));
        JSONObject boot = result.getJSONObject("boot");
        assertEquals("Game must finish its startup path", "ready", boot.getString("state"));
        assertTrue("Regional offline world must be enabled in APK", boot.getBoolean("regionalEnabled"));
        assertTrue("At least one real regional chunk must load", boot.getInt("loadedChunks") > 0);
        assertTrue("World chunk index must be retained", boot.getInt("totalChunks") > 0);
        activity.runOnUiThread(activity::finish);
    }
}
