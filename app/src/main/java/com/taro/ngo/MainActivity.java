package com.taro.ngo;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.*;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import androidx.vectordrawable.graphics.drawable.Animatable2Compat;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.load.resource.gif.GifDrawable;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;

public class MainActivity extends AppCompatActivity {
  private static final String HOME = "https://saddlebrown-armadillo-753569.hostingersite.com/android.php";
  private WebView web;
  private FrameLayout root;
  private ImageView splash;
  private View video;
  private WebChromeClient.CustomViewCallback videoCallback;
  private boolean pageDone, gifDone;

  @Override protected void onCreate(Bundle state) {
    super.onCreate(state);
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    root = new FrameLayout(this);
    SwipeRefreshLayout refresh = new SwipeRefreshLayout(this);
    web = new WebView(this);
    refresh.addView(web);
    root.addView(refresh);
    splash = new ImageView(this);
    splash.setBackgroundColor(getColor(R.color.splash));
    root.addView(splash);
    setContentView(root);
    fullScreen();

    WebSettings s = web.getSettings();
    s.setJavaScriptEnabled(true);
    s.setDomStorageEnabled(true);
    s.setMediaPlaybackRequiresUserGesture(false);
    CookieManager.getInstance().setAcceptThirdPartyCookies(web, true);
    refresh.setOnRefreshListener(web::reload);
    refresh.setOnChildScrollUpCallback((p, c) -> web.getScrollY() > 0);

    web.setWebViewClient(new WebViewClient() {
      @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
        Uri u = r.getUrl();
        String scheme = u.getScheme();
        if ("http".equals(scheme) || "https".equals(scheme)) return false;
        try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (Exception ignored) { }
        return true;
      }
      @Override public void onPageFinished(WebView v, String url) {
        refresh.setRefreshing(false);
        pageDone = true;
        hideSplash();
      }
      @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
        if (r.isForMainFrame()) v.loadDataWithBaseURL(HOME,
            "<body style='background:#0A0C1C;color:#fff;text-align:center;padding-top:30vh'><h3>No internet connection</h3><a style='color:#4af' href='" + HOME + "'>Retry</a>",
            "text/html", "utf-8", null);
      }
    });
    web.setWebChromeClient(new WebChromeClient() {
      @Override public void onShowCustomView(View v, CustomViewCallback cb) {
        video = v; videoCallback = cb;
        v.setBackgroundColor(Color.BLACK);
        root.addView(v);
      }
      @Override public void onHideCustomView() {
        root.removeView(video); video = null;
      }
    });
    getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
      @Override public void handleOnBackPressed() {
        if (video != null) videoCallback.onCustomViewHidden();
        else if (web.canGoBack()) web.goBack();
        else moveTaskToBack(true);
      }
    });

    Glide.with(this).asGif().load(R.raw.splash).listener(new RequestListener<GifDrawable>() {
      @Override public boolean onResourceReady(@NonNull GifDrawable g, @NonNull Object m, Target<GifDrawable> t, @NonNull DataSource d, boolean first) {
        g.setLoopCount(1);
        g.registerAnimationCallback(new Animatable2Compat.AnimationCallback() {
          @Override public void onAnimationEnd(Drawable x) { gifDone = true; hideSplash(); }
        });
        return false;
      }
      @Override public boolean onLoadFailed(GlideException e, Object m, @NonNull Target<GifDrawable> t, boolean first) {
        gifDone = true; hideSplash(); return false;
      }
    }).into(splash);
    // never stay stuck on the splash
    root.postDelayed(() -> { pageDone = gifDone = true; hideSplash(); }, 10000);

    Uri link = getIntent().getData();
    web.loadUrl(link != null ? link.toString() : HOME);
    startForegroundService(new Intent(this, PlaybackService.class));
  }

  private void hideSplash() {
    if (pageDone && gifDone && splash.getVisibility() == View.VISIBLE)
      splash.animate().alpha(0).setDuration(300).withEndAction(() -> splash.setVisibility(View.GONE));
  }
  private void fullScreen() {
    WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
    WindowInsetsControllerCompat c = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
    c.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
    c.hide(WindowInsetsCompat.Type.systemBars());
  }
  @Override public void onWindowFocusChanged(boolean f) { super.onWindowFocusChanged(f); if (f) fullScreen(); }
  @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); if (i.getData() != null) web.loadUrl(i.getDataString()); }
  // WebView is deliberately not paused, so audio continues in the background
  @Override protected void onDestroy() { stopService(new Intent(this, PlaybackService.class)); web.destroy(); super.onDestroy(); }
}
