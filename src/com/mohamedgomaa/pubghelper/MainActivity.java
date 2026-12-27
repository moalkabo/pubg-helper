package com.mohamedgomaa.pubghelper;
import android.app.*;import android.content.*;import android.graphics.*;import android.net.Uri;import android.os.Bundle;import android.provider.Settings;import android.view.*;import android.widget.*;
import org.json.JSONObject;import java.io.*;import java.net.*;import java.nio.charset.StandardCharsets;import java.util.*;
public class MainActivity extends Activity{
 SharedPreferences sp; LinearLayout root,content; int tier=1,fingers=4,style=1; boolean gyro=true;
 String[] tiers={"ضعيف / قديم","متوسط","قوي","فلاجشيب / 90-120 فريم"};
 String[] styles={"هادي ودقيق","متوازن","سريع وهجومي","قناص"};
 int[][] vals; String[] labels={"كاميرا بدون سكوب","كاميرا نقطة حمراء","كاميرا ×2","كاميرا ×3","كاميرا ×4","كاميرا ×6","كاميرا ×8"};
 protected void onCreate(Bundle b){super.onCreate(b);sp=getSharedPreferences("pubg",MODE_PRIVATE);
  tier=sp.getInt("tier",1);fingers=sp.getInt("fingers",4);style=sp.getInt("style",1);gyro=sp.getBoolean("gyro",true);
  getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
  ScrollView sv=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(16),dp(16),dp(16),dp(24));root.setBackgroundColor(Color.rgb(13,17,23));sv.addView(root);setContentView(sv);
  TextView t=tv("مساعد ببجي الآمن",30,Color.rgb(245,197,66),true);root.addView(t);
  root.addView(tv("ظبط حساسية وجرافيك وتخطيط وتدريب — من إعدادات اللعبة نفسها، من غير أي خطر على حسابك.",15,Color.LTGRAY,false));
  LinearLayout warn=card(Color.rgb(58,38,8));warn.addView(tv("⚠️ تطبيق آمن 100%: لا يعدّل اللعبة، ولا يعمل داخلها، ولا يزوّد دمج أو سرعة، ولا يثبّت الإيم. هو بس بيحسب لك إعدادات تدخلها بنفسك في ببجي. أي تطبيق يدّعي غير كده هاك وبيجيب حظر.",15,Color.rgb(255,220,130),false));root.addView(warn);
  String[] nav={"الحساسية","الجرافيك","التخطيط","التدريب","نصائح","حول والتحديث"};
  for(int i=0;i<nav.length;i+=2){LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);
   for(int j=i;j<Math.min(i+2,nav.length);j++){final int k=j;Button btn=btn(nav[j]);btn.setLayoutParams(new LinearLayout.LayoutParams(0,dp(52),1));btn.setOnClickListener(v->show(k));row.addView(btn);}root.addView(row);}
  content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);root.addView(content);
  root.addView(tv("صنع بواسطة محمد جمعة",14,Color.GRAY,false));
  show(0);new Thread(()->checkUpdate(false)).start();}
 int dp(int x){return (int)(x*getResources().getDisplayMetrics().density);}
 TextView tv(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setPadding(0,dp(4),0,dp(4));if(bold)t.setTypeface(null,Typeface.BOLD);return t;}
 Button btn(String s){Button b=new Button(this);b.setText(s);b.setTextSize(16);b.setTextColor(Color.BLACK);b.setBackgroundColor(Color.rgb(245,197,66));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(52));p.setMargins(dp(4),dp(4),dp(4),dp(4));b.setLayoutParams(p);return b;}
 LinearLayout card(int bg){LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);c.setPadding(dp(14),dp(10),dp(14),dp(10));c.setBackgroundColor(bg);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(8),0,dp(8));c.setLayoutParams(p);return c;}
 void show(int k){content.removeAllViews();if(k==0)sens();else if(k==1)graphics();else if(k==2)layout();else if(k==3)training();else if(k==4)tips();else about();}
 Spinner spinner(String[] items,int sel){Spinner s=new Spinner(this);ArrayAdapter<String> a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,items);s.setAdapter(a);s.setSelection(sel);s.setBackgroundColor(Color.WHITE);return s;}
 void sens(){content.addView(tv("مولّد الحساسية",24,Color.WHITE,true));
  content.addView(tv("قوة هاتفك",16,Color.LTGRAY,true));Spinner st=spinner(tiers,tier);content.addView(st);
  content.addView(tv("عدد الأصابع",16,Color.LTGRAY,true));Spinner sf=spinner(new String[]{"إصبعين","3 أصابع","4 أصابع","5 أصابع"},fingers-2);content.addView(sf);
  content.addView(tv("أسلوب لعبك",16,Color.LTGRAY,true));Spinner ss=spinner(styles,style);content.addView(ss);
  CheckBox gy=new CheckBox(this);gy.setText("أستخدم الجيروسكوب");gy.setTextColor(Color.WHITE);gy.setChecked(gyro);content.addView(gy);
  LinearLayout out=new LinearLayout(this);out.setOrientation(LinearLayout.VERTICAL);content.addView(out);
  Button gen=btn("ولّد الحساسية");content.addView(gen);
  gen.setOnClickListener(v->{tier=st.getSelectedItemPosition();fingers=sf.getSelectedItemPosition()+2;style=ss.getSelectedItemPosition();gyro=gy.isChecked();
   sp.edit().putInt("tier",tier).putInt("fingers",fingers).putInt("style",style).putBoolean("gyro",gyro).apply();compute();renderSens(out);});
  compute();renderSens(out);}
 void compute(){int base=new int[]{105,120,135,150}[tier];int stAdj=new int[]{-18,0,22,-8}[style];int fAdj=(fingers-4)*6;
  int[] cam=new int[7],ads=new int[7],gy=new int[7];double[] mult={1.0,0.92,0.78,0.62,0.50,0.38,0.30};
  for(int i=0;i<7;i++){cam[i]=clamp((int)((base+stAdj+fAdj)*mult[i])+ (i==0?25:0));
   ads[i]=clamp((int)(cam[i]*0.82));
   gy[i]=gyro?clamp((int)((base+90+stAdj)*mult[i]*1.35)):0;}
  if(style==3){cam[5]=clamp(cam[5]-6);cam[6]=clamp(cam[6]-8);ads[5]=clamp(ads[5]-8);ads[6]=clamp(ads[6]-10);}
  vals=new int[][]{cam,ads,gy};}
 int clamp(int x){return Math.max(5,Math.min(300,x));}
 void renderSens(LinearLayout out){out.removeAllViews();
  String[] heads={"حساسية الكاميرا","حساسية ADS (التصويب)","حساسية الجيروسكوب"};
  for(int h=0;h<3;h++){if(h==2&&!gyro)continue;LinearLayout c=card(Color.rgb(27,34,45));c.addView(tv(heads[h],19,Color.rgb(245,197,66),true));
   for(int i=0;i<7;i++){LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);row.setGravity(Gravity.CENTER_VERTICAL);
    TextView l=tv(labels[i],15,Color.WHITE,false);l.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));row.addView(l);
    final int hh=h,ii=i;Button minus=small("-");TextView v=tv(String.valueOf(vals[h][i]),17,Color.WHITE,true);v.setMinWidth(dp(52));v.setGravity(Gravity.CENTER);Button plus=small("+");
    minus.setOnClickListener(x->{vals[hh][ii]=clamp(vals[hh][ii]-2);v.setText(String.valueOf(vals[hh][ii]));});
    plus.setOnClickListener(x->{vals[hh][ii]=clamp(vals[hh][ii]+2);v.setText(String.valueOf(vals[hh][ii]));});
    row.addView(minus);row.addView(v);row.addView(plus);c.addView(row);}out.addView(c);}
  Button copy=btn("انسخ كل القيم");copy.setOnClickListener(v->{StringBuilder s=new StringBuilder("حساسية مساعد ببجي الآمن\n");
   String[] heads2={"كاميرا","ADS","جيروسكوب"};for(int h=0;h<3;h++){if(h==2&&!gyro)continue;s.append(heads2[h]).append(": ");for(int i=0;i<7;i++)s.append(labels[i]).append("=").append(vals[h][i]).append("، ");s.append("\n");}
   ClipboardManager cm=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);cm.setPrimaryClip(ClipData.newPlainText("sens",s.toString()));toast("اتنسخت ✅ دخّلها في إعدادات الحساسية في ببجي");});out.addView(copy);
  Button save=btn("احفظ إعداداتي");save.setOnClickListener(v->{StringBuilder s=new StringBuilder();for(int h=0;h<3;h++)for(int i=0;i<7;i++)s.append(vals[h][i]).append(",");sp.edit().putString("savedSens",s.toString()).apply();toast("اتحفظت إعداداتك ✅");});out.addView(save);
  String saved=sp.getString("savedSens","");if(!saved.isEmpty()){Button load=btn("استرجع إعداداتي المحفوظة");load.setOnClickListener(v->{String[] p=saved.split(",");int idx=0;for(int h=0;h<3;h++)for(int i=0;i<7;i++)if(idx<p.length)vals[h][i]=Integer.parseInt(p[idx++]);renderSens(out);toast("رجعت إعداداتك ✅");});out.addView(load);}
  out.addView(tv("جرّبها في التدريب الأول، وعدّل ±2 كل مرة لحد ما الإيم يثبت معاك. الحساسية المناسبة بتختلف من لاعب للتاني.",14,Color.LTGRAY,false));}
 Button small(String s){Button b=new Button(this);b.setText(s);b.setTextSize(18);b.setLayoutParams(new LinearLayout.LayoutParams(dp(48),dp(44)));return b;}
 void graphics(){content.addView(tv("الجرافيك والسلاسة",24,Color.WHITE,true));
  Spinner st=spinner(tiers,tier);content.addView(st);LinearLayout out=new LinearLayout(this);out.setOrientation(LinearLayout.VERTICAL);content.addView(out);
  Runnable r=()->{out.removeAllViews();int t=st.getSelectedItemPosition();tier=t;sp.edit().putInt("tier",t).apply();
   String[][] g={{"ناعمة (Smooth)","منخفضة / متوسطة حسب ما يظهر","فعّل خيار تقليل التقطيع إن وجد، واقفل الظلال والمؤثرات العالية"},
    {"ناعمة (Smooth)","عالية / فائقة","الأولوية للفريمات مش للمنظر: ناعمة + أعلى فريمات متاحة"},
    {"ناعمة أو متوازنة","متطرفة (Extreme) إن ظهرت","لو الموبايل سخن، انزل درجة فريمات فوراً"},
    {"ناعمة (Smooth)","90 أو 120 فريم إن ظهرت","راقب الحرارة، السخونية بتقلل الأداء بعد دقائق"}};
   LinearLayout c=card(Color.rgb(27,34,45));
   c.addView(tv("الرسومات: "+g[t][0],17,Color.WHITE,true));c.addView(tv("معدل الإطارات: "+g[t][1],17,Color.WHITE,true));c.addView(tv(g[t][2],15,Color.LTGRAY,false));out.addView(c);
   String[] tips={"اقفل التطبيقات اللي في الخلفية قبل اللعب","العب والموبايل مش بيتشحن عشان الحرارة","قلل سطوع الشاشة شوية لو بيسخن","فعّل وضع اللعب (Game Mode) في موبايلك إن وجد","خلي مساحة فاضية في الذاكرة، الامتلاء بيسبب لاج","استخدم واي فاي ثابت أو بيانات قوية، البينج العالي بيبوّظ الإيم"};
   LinearLayout c2=card(Color.rgb(27,34,45));c2.addView(tv("نصائح سلاسة",19,Color.rgb(245,197,66),true));
   for(String x:tips)c2.addView(tv("• "+x,15,Color.WHITE,false));out.addView(c2);};
  st.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> p,View v,int i,long id){r.run();}public void onNothingSelected(AdapterView<?> p){}});r.run();}
 void layout(){content.addView(tv("تخطيطات الأزرار",24,Color.WHITE,true));
  content.addView(tv("دي رسوم توضيحية تنقلها بنفسك من إعدادات التحكم في ببجي (تخصيص التخطيط).",14,Color.LTGRAY,false));
  for(int f:new int[]{4,5}){content.addView(tv("تخطيط "+f+" أصابع",20,Color.rgb(245,197,66),true));
   LayoutView lv=new LayoutView(this,f);lv.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(220)));content.addView(lv);
   content.addView(tv(f==4?"السبابة الشمال للضرب، والسبابة اليمين للسكوب، والإبهامين للحركة والكاميرا. الانحناء والانبطاح قريب من إبهامك اليمين.":
    "زود إصبع خامس للانحناء السريع (Claw) مع الضرب والسكوب في نفس الوقت، محتاج تدريب أسبوع على الأقل.",15,Color.WHITE,false));}}
 class LayoutView extends View{int f;LayoutView(Context c,int f){super(c);this.f=f;}
  protected void onDraw(Canvas cv){super.onDraw(cv);int w=getWidth(),h=getHeight();Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
   p.setColor(Color.rgb(27,34,45));cv.drawRoundRect(0,0,w,h,30,30,p);p.setStyle(Paint.Style.STROKE);p.setColor(Color.GRAY);cv.drawRoundRect(4,4,w-4,h-4,30,30,p);p.setStyle(Paint.Style.FILL);
   Object[][] b={{0.10f,0.30f,"ضرب"},{0.90f,0.30f,"سكوب"},{0.14f,0.75f,"حركة"},{0.82f,0.72f,"كاميرا"},{0.68f,0.85f,"انحناء"},{0.55f,0.25f,"قفز"}};
   if(f==5)b=Arrays.copyOf(b,6);else b=Arrays.copyOf(b,5);
   p.setTextAlign(Paint.Align.CENTER);
   for(Object[] x:b){float cx=(Float)x[0]*w,cy=(Float)x[1]*h;p.setColor(Color.rgb(245,197,66));cv.drawCircle(cx,cy,42,p);p.setColor(Color.BLACK);p.setTextSize(30);cv.drawText((String)x[2],cx,cy+10,p);}}}
 void training(){content.addView(tv("خطة تدريب يومية (15 دقيقة)",24,Color.WHITE,true));
  String today=new java.text.SimpleDateFormat("yyyy-MM-dd").format(new Date());
  String[] tasks={"5 دقائق تدريب: رش على أهداف ثابتة من غير سكوب","5 دقائق: تتبّع هدف متحرك بنقطة حمراء","3 دقائق: ضرب + انحناء + حركة يمين وشمال","مباراة TDM واحدة: ركّز على التصويب على الرأس","راجع غلطاتك: مت وانت واقف؟ مت وانت بتلوّت؟"};
  for(int i=0;i<tasks.length;i++){CheckBox cb=new CheckBox(this);cb.setText(tasks[i]);cb.setTextColor(Color.WHITE);cb.setTextSize(16);
   String key="train_"+today+"_"+i;cb.setChecked(sp.getBoolean(key,false));
   cb.setOnCheckedChangeListener((v,checked)->sp.edit().putBoolean(key,checked).apply());content.addView(cb);}
  LinearLayout c=card(Color.rgb(27,34,45));c.addView(tv("في TDM",19,Color.rgb(245,197,66),true));
  c.addView(tv("• العب M416 أو AKM واتعلم ارتدادهم\n• ما تجريش في النص، امشِ جنب الحيطان\n• صوّب على مستوى الرأس دايماً\n• بعد كل موتة اسأل نفسك: غلطتي إيه؟",15,Color.WHITE,false));content.addView(c);}
 void tips(){content.addView(tv("نزول ولوت وروتيشن",24,Color.WHITE,true));
  String[][] s={{"النزول","انزل مكان فيه لوت كفاية بس مش زحمة لو مستواك لسه بيتبني. الزحمة بتعلّمك قتال، والهدوء بيعلّمك فوز — وازن بينهم."},
   {"اللوت","خد الأساسيات بسرعة: سلاحين، خوذة ودرع، علاجات، ذخيرة كفاية. ما تقضيش 5 دقائق في بيت واحد."},
   {"الروتيشن","اتحرك بدري قبل ما الزون يضغطك، وخليك على طرف الزون مش في قلبه في أول اللعبة."},
   {"القتال","استخدم الغطاء دايماً، وما تقفش ثابت وانت بتضرب. اسمع خطوات الأقدام وحدد الاتجاه قبل ما تطلع."},
   {"آخر الزون","العب على الفوز مش على الكيلات: خليك في غطاء، وسيب غيرك يتخانقوا، وادخل في الوقت الصح."}};
  for(String[] x:s){LinearLayout c=card(Color.rgb(27,34,45));c.addView(tv(x[0],19,Color.rgb(245,197,66),true));c.addView(tv(x[1],15,Color.WHITE,false));content.addView(c);}}
 void about(){content.addView(tv("حول التطبيق",24,Color.WHITE,true));
  LinearLayout c=card(Color.rgb(27,34,45));
  c.addView(tv("مساعد ببجي الآمن — الإصدار 1.0",17,Color.WHITE,true));
  c.addView(tv("تطبيق مساعد بالإعدادات والتدريب فقط. لا يعدّل لعبة ببجي موبايل ولا يتصل بها ولا يعمل داخلها، ولا يزوّد دمج أو سرعة ولا يثبّت الإيم. الحساسية والإعدادات مقترحات تدخلها بنفسك من إعدادات اللعبة الرسمية وتجربها وتعدلها على ذوقك.",15,Color.LTGRAY,false));
  c.addView(tv("صنع بواسطة محمد جمعة",15,Color.rgb(245,197,66),true));content.addView(c);
  Button up=btn("التحقق من التحديثات");up.setOnClickListener(v->new Thread(()->checkUpdate(true)).start());content.addView(up);}
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 void checkUpdate(boolean manual){try{HttpURLConnection c=(HttpURLConnection)new URL("https://moalkabo.github.io/pubg-helper/version.json").openConnection();c.setConnectTimeout(8000);
   String s=new String(readAll(c.getInputStream()),StandardCharsets.UTF_8);JSONObject j=new JSONObject(s);
   if(j.optInt("versionCode")>1){String url=j.optString("apk");runOnUiThread(()->new AlertDialog.Builder(this).setTitle("تحديث جديد "+j.optString("version")).setMessage("ينزّل ويتثبّت من داخل التطبيق بعدّاد.").setPositiveButton("حدّث الآن",(d,w)->downloadUpdate(url)).setNegativeButton("بعدين",null).show());}
   else if(manual)runOnUiThread(()->toast("أنت على أحدث نسخة ✅"));
  }catch(Exception e){if(manual)runOnUiThread(()->toast("تعذر التحقق من التحديث"));}}
 byte[] readAll(InputStream in)throws Exception{ByteArrayOutputStream o=new ByteArrayOutputStream();byte[] b=new byte[65536];int n;while((n=in.read(b))>0)o.write(b,0,n);return o.toByteArray();}
 void downloadUpdate(String url){ProgressDialog pd=new ProgressDialog(this);pd.setTitle("تحميل التحديث");pd.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);pd.setMax(100);pd.setCancelable(false);pd.show();
  new Thread(()->{try{HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();int len=c.getContentLength();File f=new File(getCacheDir(),"update.apk");
   try(InputStream in=c.getInputStream();OutputStream out=new FileOutputStream(f)){byte[] b=new byte[65536];int n,done=0;while((n=in.read(b))>0){out.write(b,0,n);done+=n;int p=len>0?done*100/len:0;String msg=p+"% — "+String.format("%.1f / %.1f ميجا",done/1048576.0,len/1048576.0);runOnUiThread(()->{pd.setProgress(p);pd.setMessage(msg);});}}
   runOnUiThread(()->{pd.dismiss();installApk(f);});}catch(Exception e){runOnUiThread(()->{pd.dismiss();toast("تعذر التحميل");});}}).start();}
 void installApk(File f){if(!getPackageManager().canRequestPackageInstalls()){toast("اسمح بالتثبيت من مساعد ببجي الآمن مرة واحدة");startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+getPackageName())));return;}
  try{android.content.pm.PackageInstaller pi=getPackageManager().getPackageInstaller();
   android.content.pm.PackageInstaller.SessionParams params=new android.content.pm.PackageInstaller.SessionParams(android.content.pm.PackageInstaller.SessionParams.MODE_FULL_INSTALL);
   int sid=pi.createSession(params);android.content.pm.PackageInstaller.Session sess=pi.openSession(sid);
   try(OutputStream out=sess.openWrite("apk",0,f.length());InputStream in=new FileInputStream(f)){byte[] b=new byte[65536];int n;while((n=in.read(b))>0)out.write(b,0,n);sess.fsync(out);}
   Intent cb=new Intent(this,InstallReceiver.class);PendingIntent pend=PendingIntent.getBroadcast(this,sid,cb,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_MUTABLE);
   sess.commit(pend.getIntentSender());sess.close();
  }catch(Exception e){toast("تعذر بدء التثبيت");}}
}
