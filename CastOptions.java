package com.kadir.player;
import android.content.Context;
import com.google.android.gms.cast.CastMediaControlIntent;
import com.google.android.gms.cast.framework.*;
import java.util.List;
public class CastOptions implements OptionsProvider {
 public CastOptions getDummy(){return this;}
 @Override public com.google.android.gms.cast.framework.CastOptions getCastOptions(Context c){return new com.google.android.gms.cast.framework.CastOptions.Builder().setReceiverApplicationId(CastMediaControlIntent.DEFAULT_MEDIA_RECEIVER_APPLICATION_ID).build();}
 @Override public List<SessionProvider> getAdditionalSessionProviders(Context c){return null;}
}
