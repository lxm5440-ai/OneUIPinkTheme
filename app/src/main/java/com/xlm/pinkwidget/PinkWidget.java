package com.xlm.pinkwidget;
import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.widget.RemoteViews;
import java.util.*;
public class PinkWidget extends AppWidgetProvider{
 public static final String ACTION_REFRESH="com.xlm.pinkwidget.REFRESH";
 @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){update(c,m,ids,false);}
 @Override public void onReceive(Context c,Intent i){
  super.onReceive(c,i);
  if(ACTION_REFRESH.equals(i.getAction())){
   AppWidgetManager m=AppWidgetManager.getInstance(c);
   int[] ids=m.getAppWidgetIds(new ComponentName(c,PinkWidget.class));
   update(c,m,ids,true);
  }
 }
 private void update(Context c,AppWidgetManager m,int[] ids,boolean force){
  if(ids==null||ids.length==0)return;
  final PendingResult pr=goAsync();
  final Context app=c.getApplicationContext();
  new Thread(()->{
   try{
    String[] w=Weather.get(app,force);
    for(int id:ids)m.updateAppWidget(id,build(app,w));
   }finally{pr.finish();}
  }).start();
 }
 static RemoteViews build(Context c,String[] w){
  RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget_pink);
  Calendar cal=Calendar.getInstance();Date now=cal.getTime();
  String date=(cal.get(Calendar.MONTH)+1)+"月"+cal.get(Calendar.DATE)+"日 "
   +Cal.WEEK[cal.get(Calendar.DAY_OF_WEEK)-1];
  String f=Cal.festival(now);
  String lunar="农历"+Cal.lunarFull(now)+(f!=null?" · "+f:"");
  v.setTextViewText(R.id.dateLine,date);
  v.setTextViewText(R.id.lunarLine,lunar);
  if(w!=null&&w.length==3){
   v.setTextViewText(R.id.weatherIcon,w[0]);
   v.setTextViewText(R.id.temp,w[1]);
   v.setTextViewText(R.id.weatherSub,w[2]);
  }
  Intent open=new Intent(c,MainActivity.class);
  open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);
  PendingIntent pi=PendingIntent.getActivity(c,0,open,
   PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  v.setOnClickPendingIntent(R.id.root,pi);
  return v;
 }
 static void refreshAll(Context c,boolean force){
  Intent i=new Intent(c,PinkWidget.class);
  i.setAction(force?ACTION_REFRESH:AppWidgetManager.ACTION_APPWIDGET_UPDATE);
  AppWidgetManager m=AppWidgetManager.getInstance(c);
  int[] ids=m.getAppWidgetIds(new ComponentName(c,PinkWidget.class));
  i.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS,ids);
  c.sendBroadcast(i);
 }
}
