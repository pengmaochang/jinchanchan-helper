package local.jcc.probe;
import android.app.Instrumentation;
import android.content.*;
import android.os.Bundle;
import android.graphics.*;
import org.json.*;
import java.io.*;
import java.util.*;
public class SeasonChecks extends Instrumentation {
 public void onCreate(Bundle b){super.onCreate(b);start();}
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 public void onStart(){Bundle result=new Bundle();Context real=getTargetContext();
 Context fake=new ContextWrapper(real){public SharedPreferences getSharedPreferences(String name,int mode){return real.getSharedPreferences("season_check_"+name,mode);}};
 try{
  for(String n:new String[]{"probe","decks_s19","decks_s16"})fake.getSharedPreferences(n,0).edit().clear().commit();
  check(SeasonCatalog.current(fake)==19,"Latest default");
  for(int season:SeasonCatalog.IDS){
   fake.getSharedPreferences("probe",0).edit().putInt("season",season).commit();
   JSONArray rows;try(InputStream in=real.getAssets().open(SeasonCatalog.catalog(fake))){rows=new JSONObject(new String(in.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8)).getJSONArray("champions");}
   check(rows.length()>40,"Season catalog populated");Set<String> names=new HashSet<>();
   for(int i=0;i<rows.length();i++){JSONObject row=rows.getJSONObject(i);check(names.add(row.getString("name")),"Unique names");check(row.getInt("price")>=1&&row.getInt("price")<=5,"Cost range");
    try(InputStream in=real.getAssets().open(SeasonCatalog.portrait(fake,row.getString("id")))){Bitmap b=BitmapFactory.decodeStream(in);check(b!=null,"Portrait decode");b.recycle();}
   }
   DeckStore store=new DeckStore(fake);DeckStore.Deck initial=store.current();check(initial.targets.isEmpty(),"No other season targets inherited");store.save(initial.id,"season"+season,rows.getJSONObject(0).getString("name"));
   result.putString("s"+season,rows.length()+" heroes/portraits passed");
  }
  for(int season:SeasonCatalog.IDS){fake.getSharedPreferences("probe",0).edit().putInt("season",season).commit();check(new DeckStore(fake).current().name.equals("season"+season),"Remember isolated season profiles");}
  File live=new File(real.getFilesDir(),"season-live.png");
  if(live.isFile()){
   fake.getSharedPreferences("probe",0).edit().putInt("season",19).commit();
   Bitmap image=BitmapFactory.decodeFile(live.getAbsolutePath());StringBuilder log=new StringBuilder();
   try(ShopOcr ocr=new ShopOcr(fake)){
    for(int i=0;i<6;i++){ocr.requestRecovery();long at=android.os.SystemClock.elapsedRealtime();BuyPolicy.Frame f=ocr.analyze(image);
     log.append("ms=").append(android.os.SystemClock.elapsedRealtime()-at).append(" shop=").append(f.shopOpen).append(" readable=").append(f.readable).append(" ").append(f.summary()).append(" costs=").append(Arrays.toString(f.costs)).append("; ");
     check(f.shopOpen&&f.readable,"Live S19 shop must be readable");
    }
   }finally{image.recycle();}
   result.putString("live_s19",log.toString());
  }
  result.putString("result","PASS");finish(-1,result);
 }catch(Throwable e){result.putString("error",e.toString());finish(0,result);}
 finally{for(String n:new String[]{"probe","decks_s19","decks_s16"})fake.getSharedPreferences(n,0).edit().clear().commit();}
 }
}