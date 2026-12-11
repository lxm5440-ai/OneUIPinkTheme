package com.xlm.pinkwidget;
import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.net.URLEncoder;
import java.util.*;
public class MainActivity extends Activity{
 TextView weatherTv;
 Handler handler=new Handler(Looper.getMainLooper());
 int dp(int v){return (int)(v*getResources().getDisplayMetrics().density);}
 GradientDrawable bg(int c,int r){GradientDrawable g=new GradientDrawable();g.setColor(c);g.setCornerRadius(dp(r));return g;}

 @Override protected void onCreate(Bundle b){
  super.onCreate(b);
  ScrollView sv=new ScrollView(this);
  LinearLayout root=new LinearLayout(this);
  root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(20),dp(28),dp(20),dp(28));
  root.setBackgroundColor(0xFFFFF3F6);
  sv.addView(root);setContentView(sv);

  root.addView(text("粉色主题 · One UI 版",24,0xFF4A2E3A,true));
  root.addView(text("不用换桌面：壁纸 + 小组件直接加到三星主屏幕。",14,0xFF8A5A6E,false));

  // preview card
  LinearLayout card=new LinearLayout(this);
  card.setOrientation(LinearLayout.HORIZONTAL);card.setPadding(dp(18),dp(14),dp(18),dp(14));
  card.setBackground(bg(0xFFFFFFFF,28));
  LinearLayout.LayoutParams clp=new LinearLayout.LayoutParams(-1,-2);
  clp.setMargins(0,dp(16),0,dp(16));card.setLayoutParams(clp);
  LinearLayout left=new LinearLayout(this);left.setOrientation(LinearLayout.VERTICAL);
  left.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1.35f));
  Calendar cal=Calendar.getInstance();Date now=cal.getTime();
  String f=Cal.festival(now);
  left.addView(text("♥",14,0xFFF27CA7,false));
  left.addView(text(String.format(Locale.CHINA,"%02d:%02d",cal.get(Calendar.HOUR_OF_DAY),cal.get(Calendar.MINUTE)),42,0xFF4A2E3A,true));
  left.addView(text((cal.get(Calendar.MONTH)+1)+"月"+cal.get(Calendar.DATE)+"日 "+Cal.WEEK[cal.get(Calendar.DAY_OF_WEEK)-1],13,0xFF8A5A6E,false));
  left.addView(text("农历"+Cal.lunarFull(now)+(f!=null?" · "+f:""),12,0xFF8A5A6E,false));
  card.addView(left);
  weatherTv=text("⛅ --°C\n罗甸县",20,0xFF4A2E3A,true);
  weatherTv.setGravity(Gravity.CENTER);
  weatherTv.setLayoutParams(new LinearLayout.LayoutParams(0,-1,1f));
  card.addView(weatherTv);
  root.addView(card);

  root.addView(btn("① 一键设为壁纸",v->setWallpaper()));
  root.addView(btn("② 添加小组件到主屏幕",v->pinWidget()));
  root.addView(btn("保存壁纸到相册",v->saveWallpaper()));
  root.addView(btn("改天气城市（默认罗甸县）",v->changeCity()));
  root.addView(btn("立即刷新天气",v->{loadWeather(true);PinkWidget.refreshAll(this,true);}));

  root.addView(text("\n手动添加小组件：One UI 主屏幕长按空白 → 小组件 → 粉色时钟天气 → 拖到桌面，可拉伸大小。天气每小时自动刷新，先显示缓存不耗电；点小组件打开本页。",14,0xFF6B4556,false));
  root.addView(text("\n图标包（Theme Park）：\n1. 打开 Good Lock → Theme Park（没有就在 Galaxy Store 装 Good Lock；移植包找不到就跳过，壁纸+小组件已够用）\n2. Theme Park → 图标 → 创建新图标包 → 选粉色/奶油色底、圆角拉大\n3. 应用后回主屏幕，图标变粉色圆角，和壁纸小组件成套\n4. 想还原：Theme Park 里删掉该图标包，或设置→主题→恢复默认图标",14,0xFF6B4556,false));
  root.addView(text("\n桌面整理小贴士：长按图标拖到另一个上建文件夹，改名「社交」「工具」；常用 4 个放底部 Dock。",14,0xFF6B4556,false));

  loadWeather(false);
 }
 TextView text(String s,int sp,int color,boolean bold){
  TextView t=new TextView(this);t.setText(s);t.setTextSize(sp);t.setTextColor(color);
  if(bold)t.setTypeface(Typeface.DEFAULT_BOLD);
  t.setPadding(0,dp(3),0,dp(3));return t;
 }
 Button btn(String s,View.OnClickListener l){
  Button b=new Button(this);b.setText(s);b.setTextSize(16);b.setTextColor(0xFFFFFFFF);
  b.setBackground(bg(0xFFF27CA7,24));b.setOnClickListener(l);
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(52));
  lp.setMargins(0,dp(6),0,dp(6));b.setLayoutParams(lp);return b;
 }
 void loadWeather(boolean force){
  new Thread(()->{
   String[] w=Weather.get(this,force);
   handler.post(()->weatherTv.setText(w[0]+" "+w[1]+"\n"+w[2]));
  }).start();
 }
 Bitmap wallpaperBitmap()throws Exception{
  try(InputStream in=getAssets().open("wallpaper.png")){
   return BitmapFactory.decodeStream(in);
  }
 }
 void setWallpaper(){
  new Thread(()->{
   try{
    Bitmap bm=wallpaperBitmap();
    WallpaperManager.getInstance(this).setBitmap(bm);
    handler.post(()->Toast.makeText(this,"壁纸已设置，回主屏幕看看",Toast.LENGTH_SHORT).show());
   }catch(Exception e){
    handler.post(()->Toast.makeText(this,"设置失败，可先保存到相册再手动设",Toast.LENGTH_LONG).show());
   }
  }).start();
 }
 void saveWallpaper(){
  new Thread(()->{
   try{
    ContentValues cv=new ContentValues();
    cv.put(MediaStore.Images.Media.DISPLAY_NAME,"pink-wallpaper.png");
    cv.put(MediaStore.Images.Media.MIME_TYPE,"image/png");
    cv.put(MediaStore.Images.Media.RELATIVE_PATH,"Pictures/PinkTheme");
    Uri uri=getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,cv);
    if(uri==null)throw new Exception("insert null");
    try(InputStream in=getAssets().open("wallpaper.png");
        OutputStream out=getContentResolver().openOutputStream(uri)){
     byte[] buf=new byte[8192];int n;
     while((n=in.read(buf))>0)out.write(buf,0,n);
    }
    handler.post(()->Toast.makeText(this,"已保存到相册 Pictures/PinkTheme",Toast.LENGTH_SHORT).show());
   }catch(Exception e){
    handler.post(()->Toast.makeText(this,"保存失败",Toast.LENGTH_SHORT).show());
   }
  }).start();
 }
 void pinWidget(){
  AppWidgetManager m=AppWidgetManager.getInstance(this);
  if(m.isRequestPinAppWidgetSupported()){
   ComponentName cn=new ComponentName(this,PinkWidget.class);
   boolean ok=m.requestPinAppWidget(cn,null,null);
   if(!ok)toastManual();
  }else toastManual();
 }
 void toastManual(){
  Toast.makeText(this,"长按主屏幕空白 → 小组件 → 粉色时钟天气",Toast.LENGTH_LONG).show();
 }
 void changeCity(){
  EditText et=new EditText(this);et.setHint("输入城市名，如 罗甸县");et.setSingleLine(true);
  new AlertDialog.Builder(this).setTitle("天气城市").setView(et)
   .setPositiveButton("保存",(d,w)->{
    String name=et.getText().toString().trim();if(name.isEmpty())return;
    new Thread(()->{
     try{
      String s=Weather.httpGet("https://geocoding-api.open-meteo.com/v1/search?count=1&language=zh&name="
       +URLEncoder.encode(name,"UTF-8"));
      double la=Weather.numAfter(s,"\"latitude\":");double lo=Weather.numAfter(s,"\"longitude\":");
      if(Double.isNaN(la))throw new Exception("not found");
      Weather.prefs(this).edit().putString("city",name).putString("lat",String.valueOf(la))
       .putString("lon",String.valueOf(lo)).remove("weatherCache").putLong("weatherAt",0).apply();
      handler.post(()->{loadWeather(true);PinkWidget.refreshAll(this,true);});
     }catch(Exception e){
      handler.post(()->Toast.makeText(this,"找不到这个城市",Toast.LENGTH_SHORT).show());
     }
    }).start();
   }).setNegativeButton("取消",null).show();
 }
}
