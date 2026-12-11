package com.xlm.pinkwidget;
import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.widget.RemoteViews;
public class StickerWidget extends AppWidgetProvider{
 private final int img; private final String label; private final String[] pkgs;
 protected StickerWidget(int img,String label,String pkgs){this.img=img;this.label=label;this.pkgs=pkgs.split(",");}
 public StickerWidget(){this(R.drawable.sticker_wechat,"贴纸","");}
 @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){
  for(int id:ids){
   RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget_sticker);
   v.setImageViewResource(R.id.stickerImg,img);
   v.setTextViewText(R.id.stickerLabel,label.replace("贴纸",""));
   Intent open=null;
   for(String p:pkgs){open=c.getPackageManager().getLaunchIntentForPackage(p);if(open!=null)break;}
   if(open==null)open=new Intent(c,MainActivity.class);
   open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);
   PendingIntent pi=PendingIntent.getActivity(c,id,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
   v.setOnClickPendingIntent(R.id.stickerRoot,pi);
   m.updateAppWidget(id,v);
  }
 }
 public static class Wechat extends StickerWidget{public Wechat(){super(R.drawable.sticker_wechat,"微信贴纸","com.tencent.mm");}}
 public static class Qq extends StickerWidget{public Qq(){super(R.drawable.sticker_qq,"QQ贴纸","com.tencent.mobileqq");}}
 public static class Alipay extends StickerWidget{public Alipay(){super(R.drawable.sticker_alipay,"支付宝贴纸","com.eg.android.AlipayGphone");}}
 public static class Amap extends StickerWidget{public Amap(){super(R.drawable.sticker_amap,"高德贴纸","com.autonavi.minimap");}}
 public static class Douyin extends StickerWidget{public Douyin(){super(R.drawable.sticker_douyin,"抖音贴纸","com.ss.android.ugc.aweme");}}
 public static class Camera extends StickerWidget{public Camera(){super(R.drawable.sticker_camera,"相机贴纸","com.sec.android.app.camera,com.android.camera2");}}
 public static class Gallery extends StickerWidget{public Gallery(){super(R.drawable.sticker_gallery,"相册贴纸","com.sec.android.gallery3d,com.google.android.apps.photos");}}
 public static class Calendar extends StickerWidget{public Calendar(){super(R.drawable.sticker_calendar,"日历贴纸","com.samsung.android.calendar,com.xlm.calendar");}}
 public static class Calculator extends StickerWidget{public Calculator(){super(R.drawable.sticker_calculator,"计算器贴纸","com.sec.android.app.popupcalculator,com.xlm.calculator");}}
}
