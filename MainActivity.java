package ir.hamed.kelas3;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.*;
import android.view.View;
import java.util.*;

public class MainActivity extends Activity {
    private final String[] books = {"فارسی", "ریاضی", "علوم تجربی", "مطالعات اجتماعی", "هدیه‌های آسمانی", "قرآن"};
    private final int[] colors = {0xFFF7E4E0,0xFFE6ECFA,0xFFE5F1E5,0xFFFFF0D9,0xFFF0E8F7,0xFFE4F1F1};
    private SharedPreferences prefs;
    private LinearLayout page;
    private boolean musicOn = true;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("kelas3_progress", MODE_PRIVATE);
        musicOn = prefs.getBoolean("music", true);
        showHome();
    }

    private TextView text(String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.CENTER); t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setPadding(18,16,18,16);
        t.setTextDirection(View.TEXT_DIRECTION_RTL);
        return t;
    }

    private void base(String title) {
        ScrollView scroll = new ScrollView(this);
        page = new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(18,20,18,24); page.setBackgroundColor(0xFFFFFAF4);
        scroll.addView(page);
        setContentView(scroll);
        page.addView(text(title,25,0xFF725A68));
    }

    private Button button(String label, int color, Runnable action) {
        Button b = new Button(this); b.setText(label); b.setTextColor(0xFF554A52);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color));
        b.setAllCaps(false); b.setTextSize(17); b.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1,-2); lp.setMargins(0,8,0,8);
        page.addView(b,lp); return b;
    }

    private void showHome() {
        base("🌸 بازی آموزشی کلاس سوم 🌸");
        page.addView(text("به باغ یادگیری خوش آمدی!",18,0xFF9A7B83));
        button("📚 کتاب‌ها",0xFFF4DFD8, this::showBooks);
        button("🎮 بازی و آزمون",0xFFE4EAF8, () -> showQuiz("تمرین نمونه"));
        button("🏅 گزارش پیشرفت",0xFFE3F0E2, this::showProgress);
        button(musicOn ? "🎵 موسیقی: روشن" : "🔇 موسیقی: خاموش",0xFFFFEFCF, () -> {
            musicOn = !musicOn; prefs.edit().putBoolean("music",musicOn).apply(); showHome();
        });
        page.addView(text("نسخه آغازین پروژه؛ محتوای رسمی درس‌ها پس از دریافت منابع معتبر افزوده می‌شود.",13,0xFF887C80));
        page.addView(text("بازی آموزشی کلاس سوم\nتهیه و گردآوری: حامد گلستانی\nتمامی حقوق این مجموعه محفوظ است",14,0xFF806C75));
    }

    private void showBooks() {
        base("📚 کتاب‌ها");
        page.addView(text("با انتخاب کتاب، فصل‌ها و درس‌های آن را ببین.",15,0xFF8A7880));
        for (int i=0;i<books.length;i++) {
            final int idx=i;
            button(books[i],colors[i],()->showChapters(idx));
        }
        button("بازگشت به خانه",0xFFEDE5E8,this::showHome);
    }

    private void showChapters(int index) {
        base("کتاب "+books[index]);
        // فصل‌ها عمداً نمونه/جای‌نگهدار هستند تا نام فصل‌های نسخه رسمی حدس زده نشود.
        for(int i=1;i<=8;i++){
            final int n=i;
            button("فصل "+fa(i),0xFFECE7F4,()->showLessons(index,n));
        }
        button("بازگشت به کتاب‌ها",0xFFEDE5E8,this::showBooks);
    }

    private void showLessons(int book, int chapter) {
        base("فصل "+fa(chapter)+" ـ "+books[book]);
        for(int i=1;i<=5;i++){
            final int lesson=i;
            button("درس "+fa(i),0xFFE5F0E9,()->showLesson(book,chapter,lesson));
        }
        button("بازگشت به فصل‌ها",0xFFEDE5E8,()->showChapters(book));
    }

    private void showLesson(int book,int chapter,int lesson) {
        base("درس "+fa(lesson));
        page.addView(text("محتوای این درس پس از تطبیق با کتاب رسمی پایه سوم وارد می‌شود.",16,0xFF75656E));
        button("آزمون تمرینی نمونه",0xFFE5EAF8,()->showQuiz(books[book]+" ـ فصل "+fa(chapter)+" ـ درس "+fa(lesson)));
        button("بازگشت به درس‌ها",0xFFEDE5E8,()->showLessons(book,chapter));
    }

    private void showQuiz(String label) {
        base("آزمون: "+label);
        page.addView(text("عدد ۷ به‌علاوه ۵ چند می‌شود؟",20,0xFF62536A));
        String[] opts={"۱۰","۱۱","۱۲","۱۳"};
        for(String o:opts) button(o,0xFFE8EAF8,()->{
            boolean correct=o.equals("۱۲");
            int score=prefs.getInt("score",0)+(correct?10:0);
            int right=prefs.getInt("right",0)+(correct?1:0);
            int wrong=prefs.getInt("wrong",0)+(correct?0:1);
            prefs.edit().putInt("score",score).putInt("right",right).putInt("wrong",wrong).apply();
            base("نتیجه آزمون");
            page.addView(text(correct?"آفرین! پاسخ درست است 🌟":"تلاش خوبی بود! پاسخ درست: ۱۲",19,0xFF687C66));
            page.addView(text("۱۰ امتیاز برای پاسخ صحیح",14,0xFF806C75));
            button("گزارش پیشرفت",0xFFE3F0E2,this::showProgress);
            button("صفحه اصلی",0xFFEDE5E8,this::showHome);
        });
        button("بازگشت",0xFFEDE5E8,this::showHome);
    }

    private void showProgress() {
        base("🏅 گزارش پیشرفت");
        page.addView(text("امتیاز کل: "+fa(prefs.getInt("score",0)),20,0xFF6D7D65));
        page.addView(text("پاسخ‌های صحیح: "+fa(prefs.getInt("right",0)),18,0xFF6D7D65));
        page.addView(text("پاسخ‌های نادرست: "+fa(prefs.getInt("wrong",0)),18,0xFF9A706E));
        button("بازگشت به خانه",0xFFEDE5E8,this::showHome);
    }

    private String fa(int n) {
        String s=String.valueOf(n), out="";
        String[] d={"۰","۱","۲","۳","۴","۵","۶","۷","۸","۹"};
        for(char c:s.toCharArray()) out += (c>='0'&&c<='9')?d[c-'0']:c;
        return out;
    }
}
