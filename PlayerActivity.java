package com.kadir.player;
import android.app.PictureInPictureParams;
import android.os.Bundle;
import android.util.Rational;
import android.widget.*;
import android.content.res.Configuration;
import androidx.appcompat.app.AppCompatActivity;
import androidx.media3.common.*;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;
import androidx.mediarouter.app.MediaRouteButton;
import com.google.android.gms.cast.*;
import com.google.android.gms.cast.framework.*;
import com.google.android.gms.cast.framework.media.RemoteMediaClient;
import org.json.*;
public class PlayerActivity extends AppCompatActivity {
 ExoPlayer player; PlayerView view; LinearLayout bar; String url; CastContext cast;
 @Override public void onCreate(Bundle b){super.onCreate(b);url=getIntent().getStringExtra("url");if(url==null||!MainActivity.valid(url)){finish();return;}LinearLayout l=new LinearLayout(this);l.setOrientation(1);bar=new LinearLayout(this);Button back=new Button(this);back.setText("Back");back.setOnClickListener(v->finish());bar.addView(back);Button pip=new Button(this);pip.setText("PiP");pip.setOnClickListener(v->pip());bar.addView(pip);Button send=new Button(this);send.setText("Cast video");send.setOnClickListener(v->send());bar.addView(send);try{cast=CastContext.getSharedInstance(this);MediaRouteButton route=new MediaRouteButton(this);CastButtonFactory.setUpMediaRouteButton(this,route);bar.addView(route,new LinearLayout.LayoutParams(56,56));}catch(Exception e){send.setEnabled(false);}l.addView(bar);view=new PlayerView(this);l.addView(view,new LinearLayout.LayoutParams(-1,0,1));setContentView(l);player=new ExoPlayer.Builder(this).build();view.setPlayer(player);view.setShowSubtitleButton(true);view.setShowNextButton(false);view.setShowPreviousButton(false);player.setMediaItem(MediaItem.fromUri(url));player.seekTo(position());player.prepare();player.play();player.addListener(new Player.Listener(){@Override public void onPlayerError(PlaybackException e){Toast.makeText(PlayerActivity.this,"Native playback unavailable: "+e.getErrorCodeName(),Toast.LENGTH_LONG).show();}});}
 long position(){try{JSONArray a=new JSONArray(getSharedPreferences("history",0).getString("items","[]"));for(int i=0;i<a.length();i++){JSONObject o=a.getJSONObject(i);if(url.equals(o.getString("url")))return o.optLong("position");}}catch(Exception e){}return 0;}
 void save(){if(player==null)return;try{JSONArray old=new JSONArray(getSharedPreferences("history",0).getString("items","[]")),a=new JSONArray();a.put(new JSONObject().put("url",url).put("position",player.getPlaybackState()==Player.STATE_ENDED?0:player.getCurrentPosition()));for(int i=0;i<old.length()&&a.length()<100;i++)if(!url.equals(old.getJSONObject(i).getString("url")))a.put(old.getJSONObject(i));getSharedPreferences("history",0).edit().putString("items",a.toString()).apply();}catch(Exception e){}}
 void pip(){if(player!=null&&getPackageManager().hasSystemFeature("android.software.picture_in_picture"))enterPictureInPictureMode(new PictureInPictureParams.Builder().setAspectRatio(new Rational(16,9)).build());}
 @Override public void onPictureInPictureModeChanged(boolean in,Configuration c){super.onPictureInPictureModeChanged(in,c);bar.setVisibility(in?android.view.View.GONE:android.view.View.VISIBLE);view.setUseController(!in);}
 void send(){if(cast==null||player==null)return;CastSession s=cast.getSessionManager().getCurrentCastSession();if(s==null||!s.isConnected()){Toast.makeText(this,"Select a Chromecast using the Cast icon first",0).show();return;}RemoteMediaClient r=s.getRemoteMediaClient();if(r==null)return;String p=android.net.Uri.parse(url).getPath();p=p==null?"":p.toLowerCase(java.util.Locale.ROOT);String type=p.endsWith(".m3u8")?"application/x-mpegURL":p.endsWith(".mpd")?"application/dash+xml":p.endsWith(".webm")?"video/webm":"video/mp4";MediaInfo info=new MediaInfo.Builder(url).setContentType(type).setStreamType(MediaInfo.STREAM_TYPE_BUFFERED).build();r.load(new MediaLoadRequestData.Builder().setMediaInfo(info).setCurrentTime(player.getCurrentPosition()).setAutoplay(true).build()).setResultCallback(result->{if(result.getStatus().isSuccess()&&player!=null){save();player.pause();}else Toast.makeText(this,"Cast load failed",0).show();});}
 @Override protected void onStop(){save();if(player!=null&&!isInPictureInPictureMode())player.pause();super.onStop();}
 @Override protected void onDestroy(){save();if(player!=null){player.release();player=null;}super.onDestroy();}
}
