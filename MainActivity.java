package com.kadir.player;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.webkit.*;
import android.widget.*;
import android.view.*;
import androidx.appcompat.app.AppCompatActivity;
import org.json.*;
public class MainActivity extends AppCompatActivity {
 WebView web; FrameLayout root; View custom; WebChromeClient.CustomViewCallback callback;
 static final String HOME="https://dulo.foo/";
 static boolean valid(String s){try {Uri u=Uri.parse(s);return "https".equalsIgnoreCase(u.getScheme()) && u.getHost()!=null;}catch(Exception e){return false;}}
 static boolean media(String s){String p=Uri.parse(s).getPath();return p!=null && p.toLowerCase(java.util.Locale.ROOT).matches(".*\\.(mp4|m3u8|mpd|webm)$");}
 void play(String url){if(!valid(url)){Toast.makeText(this,"HTTPS video URL required",Toast.LENGTH_SHORT).show();return;}startActivity(new Intent(this,PlayerActivity.class).putExtra("url",url));}
 Button button(String t,Runnable r){Button b=new Button(this);b.setText(t);b.setOnClickListener(v->r.run());return b;}
 @Override public void onCreate(Bundle b){super.onCreate(b);root=new FrameLayout(this);LinearLayout layout=new LinearLayout(this);layout.setOrientation(1);LinearLayout bar=new LinearLayout(this);bar.addView(button("Home",()->web.loadUrl(HOME)));bar.addView(button("Player",()->{EditText input=new EditText(this);input.setHint("https://…/video.m3u8");new androidx.appcompat.app.AlertDialog.Builder(this).setTitle("Authorized video URL").setView(input).setPositiveButton("Play",(d,w)->play(input.getText().toString().trim())).setNegativeButton("Cancel",null).show();}));bar.addView(button("History",()->history()));layout.addView(bar);web=new WebView(this);layout.addView(web,new LinearLayout.LayoutParams(-1,0,1));root.addView(layout);setContentView(root);WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setJavaScriptCanOpenWindowsAutomatically(false);
 web.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){String u=r.getUrl().toString();if(!valid(u))return true;if(r.isForMainFrame()&&media(u)){play(u);return true;}return false;}});
 web.setWebChromeClient(new WebChromeClient(){@Override public void onShowCustomView(View v,CustomViewCallback c){if(custom!=null){c.onCustomViewHidden();return;}custom=v;callback=c;root.addView(v,new FrameLayout.LayoutParams(-1,-1));}@Override public void onHideCustomView(){if(custom!=null){root.removeView(custom);custom=null;callback.onCustomViewHidden();callback=null;}}});if(b==null)web.loadUrl(HOME);else web.restoreState(b);}
 void history(){try{JSONArray a=new JSONArray(getSharedPreferences("history",0).getString("items","[]"));String[] names=new String[a.length()];for(int i=0;i<a.length();i++)names[i]=a.getJSONObject(i).getString("url");new androidx.appcompat.app.AlertDialog.Builder(this).setTitle("Watch history").setItems(names,(d,i)->play(names[i])).setNeutralButton("Clear",(d,i)->getSharedPreferences("history",0).edit().clear().apply()).setNegativeButton("Close",null).show();}catch(Exception e){Toast.makeText(this,"History unavailable",0).show();}}
 @Override public void onBackPressed(){if(custom!=null){web.getWebChromeClient().onHideCustomView();}else if(web.canGoBack())web.goBack();else super.onBackPressed();}
 @Override protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);web.saveState(b);}
 @Override protected void onDestroy(){web.destroy();super.onDestroy();}
}
