package local.jcc.probe;
import android.content.Context;
final class SeasonCatalog {
    static final int[] IDS={19,18,16};
    static boolean valid(int id){for(int n:IDS)if(n==id)return true;return false;}
    static int current(Context c){int id=c.getSharedPreferences("probe",0).getInt("season",19);return valid(id)?id:19;}
    static String title(int id){return id==19?"S19 棱彩音乐盛典":id==18?"S18 自然之力":"S16";}
    static String catalog(Context c){return "champions_s"+current(c)+".json";}
    static String portrait(Context c,String id){int season=current(c);return "portraits/"+(season==18?"":"s"+season+"/")+id+".png";}
    static String preferences(Context c){int season=current(c);return season==18?"probe":"decks_s"+season;}
}