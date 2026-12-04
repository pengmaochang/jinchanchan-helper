package local.jcc.probe;
public class ActionGateCheck {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 public static void main(String[] args){
  for(int sample=0;sample<1000;sample++){
   ShopActionGate g=new ShopActionGate();long first=g.begin(BuyPolicy.Kind.REFRESH,1000);
   long wait=g.refreshDelay(1000);check(wait>=180&&wait<=220,"Random refresh floor");
   check(g.delay(5000)==-1,"Gesture serial lock");check(g.finish(first,1030),"Finish refresh");
   check(g.delay(1030)==0,"No redundant post-refresh sleep");
   boolean rejected=false;try{g.begin(BuyPolicy.Kind.REFRESH,1179);}catch(IllegalStateException e){rejected=true;}check(rejected,"Never refresh before minimum");
   long buy=g.begin(BuyPolicy.Kind.BUY,1040);check(!g.finish(first,1045),"Ignore stale callback");check(g.finish(buy,1060),"Buy callback");
   check(g.delay(1075)==1&&g.delay(1076)==0,"Short buy settle");
   long next=g.begin(BuyPolicy.Kind.REFRESH,1000+wait);check(g.finish(next,1300),"Refresh at sampled deadline");
  }
  System.out.println("Action gate checks passed: 1000 random intervals, purchases and stale callbacks.");
 }
}