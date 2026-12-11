package com.xlm.pinkwidget;
import android.content.*;
import java.io.*;
import java.net.*;
public class Weather{
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("pink",Context.MODE_PRIVATE);}
 // returns {icon,temp,sub} from cache, fetching first if cache older than 1h (or force)
 static String[] get(Context c,boolean force){
  SharedPreferences p=prefs(c);
  String city=p.getString("city","罗甸县");
  String cached=p.getString("weatherCache","");
  long at=p.getLong("weatherAt",0);
  boolean fresh=System.currentTimeMillis()-at<3600_000L;
  if(!force&&fresh&&!cached.isEmpty())return cached.split("\\|",3);
  try{
   double lat=Double.parseDouble(p.getString("lat","25.43"));
   double lon=Double.parseDouble(p.getString("lon","106.75"));
   String url="https://api.open-meteo.com/v1/forecast?latitude="+lat+"&longitude="+lon
    +"&current=temperature_2m,weather_code&timezone=Asia%2FShanghai";
   String s=httpGet(url);
   String cur=s.substring(Math.max(0,s.indexOf("\"current\":{")));
   double temp=numAfter(cur,"\"temperature_2m\":");
   int code=(int)numAfter(cur,"\"weather_code\":");
   if(Double.isNaN(temp))throw new Exception("no temp");
   String wn=name(code);int sp=wn.indexOf(' ');
   String icon=sp>0?wn.substring(0,sp):"⛅";
   String cond=sp>0?wn.substring(sp+1):wn;
   String[] r={icon,Math.round(temp)+"°C",city+" · "+cond};
   p.edit().putString("weatherCache",r[0]+"|"+r[1]+"|"+r[2])
    .putLong("weatherAt",System.currentTimeMillis()).apply();
   return r;
  }catch(Exception e){
   if(!cached.isEmpty())return cached.split("\\|",3);
   return new String[]{"⛅","--°C",city+" · 点我刷新"};
  }
 }
 static String name(int c){
  if(c==0)return "☀️ 晴";if(c<=2)return "⛅ 多云";if(c==3)return "☁️ 阴";
  if(c==45||c==48)return "🌫️ 雾";if(c>=51&&c<=57)return "🌦️ 毛毛雨";
  if(c>=61&&c<=67)return "🌧️ 雨";if(c>=71&&c<=77)return "🌨️ 雪";
  if(c>=80&&c<=82)return "🌧️ 阵雨";if(c>=95)return "⛈️ 雷雨";return "⛅ 天气";
 }
 static String httpGet(String url)throws Exception{
  HttpURLConnection conn=(HttpURLConnection)new URL(url).openConnection();
  conn.setConnectTimeout(8000);conn.setReadTimeout(8000);
  try(InputStream in=conn.getInputStream()){
   ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buf=new byte[4096];int n;
   while((n=in.read(buf))>0)out.write(buf,0,n);
   return out.toString("UTF-8");
  }finally{conn.disconnect();}
 }
 static double numAfter(String s,String key){
  int i=s.indexOf(key);if(i<0)return Double.NaN;i+=key.length();
  int j=i;while(j<s.length()&&"-0123456789.".indexOf(s.charAt(j))>=0)j++;
  try{return Double.parseDouble(s.substring(i,j));}catch(Exception e){return Double.NaN;}
 }
}
