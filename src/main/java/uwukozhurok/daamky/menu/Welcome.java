package uwukozhurok.daamky.menu;

import daamky.ua.newyear.CosmeticSync;
import net.fabricmc.loader.api.FabricLoader;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.font.FontStyle;
import java.nio.file.*;

public final class Welcome {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("daamky/welcome-v1.done");
    private static final String[][] PAGES = {
        {"Главное меню", "Одиночная игра открывает твои миры. Сетевая игра", "показывает список серверов. Кнопка продолжения", "возвращает в последний мир или на сервер.", "Тренировка запускает дуэль с ботом на арене."},
        {"Профиль и настройки", "Аккаунт меняет ник. Нажми на персонажа,", "чтобы открыть гардероб и выбрать косметику.", "Шестерёнка открывает настройки, сетка — список", "модов, если установлен Mod Menu."},
        {"Быстрый доступ", "Нажми на карточку сервера для входа.", "Многоточие открывает язык, доступность, Realms,", "титры и обычное меню. Кнопка выхода закрывает", "игру. Список серверов доступен и внизу меню."},
        {"Первый модуль", "В мире нажми правый Shift, чтобы открыть GUI.", "Левая кнопка мыши включает и выключает модуль.", "Правая открывает его настройки.", "В разделе Combat найди Aura."},
        {"Пресеты Aura", "Выбери Preset в настройках Aura и нажми Load Config.", "Советуем начать с пресета нужного сервера.", "Он применит согласованные настройки только к Aura", "и заменит её текущие значения. Проверь их на арене."},
        {"Как назначить клавишу", "Введи в чат команду для нужного модуля.", ".bind set Aura R", "Теперь R переключает Aura. Команда .bind list", "покажет привязки, а .bind remove Aura удалит эту."},
        {"Как поставить метку", "На сервере введи команду в чат на месте базы.", ".way add Base", "Для точных координат введи .way add Base 10 70 20", "Список меток — .way list, удалить — .way remove Base"}
    };
    private static long begin, changed, success, exit;
    private static boolean done, error;
    private static int page=-1;
    public static boolean active() { return !done; }
    private static long now() { return System.nanoTime()/1_000_000; }
    private static float smooth(float v) { v=Math.clamp(v,0f,1f); return v*v*(3-2*v); }

    private static void connect() {
        changed=begin=now();
        success=0;
        error=false;
        CosmeticSync.menuLogin();
    }

    private static void next() {
        if (exit!=0) return;
        error=false;
        changed=now();
        if (page<0 && Files.exists(FILE)) {exit=changed;return;}
        if (page+1<PAGES.length) {page++;return;}
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE,"1");
        } catch(java.io.IOException e) {com.mojang.logging.LogUtils.getLogger().warn("Could not save welcome progress",e);}
        exit=changed;
    }

    static void key(int key) {
        if (exit!=0 || now()-changed<220) return;
        if (key==257 || key==335 || key==262) {
            if (error) connect();
            else if (page>=0) next();
        }
        if(key==263 && page>0) {page--;changed=now();}
    }

    static void draw(Canvas c,ServerListModel hit) {
        if(begin==0) connect();
        long time=now();
        if(page<0 && exit==0 && !CosmeticSync.loginPending()) {
            if(CosmeticSync.menuReady()) {
                if(success==0) success=time;
                if(time-begin>=5000 && time-success>=1400) next();
            } else if(time-begin>=1200) error=true;
        }
        float opacity=exit==0?1:1-smooth((time-exit)/430f);
        if(opacity<=0) {done=true;return;}
        var g=c.a_method108();
        g.nextStratum();
        if(opacity>0.15f) g.blurBeforeThisStratum();
        float s=c.d(1),mid=c.r()/2f;
        float slide=exit==0?smooth((time-changed)/320f):1;
        float x=mid-254*s, y=c.e()/2f-(page<0?109:147)*s+(1-slide)*12*s;
        float h=(page<0?218:294)*s;
        int accent=ThemeColors.nh;
        c.a(0,0,c.r(),c.e(),0,Canvas.a(0x94050B19,opacity),Canvas.a(0xB9071020,opacity),0,false);
        c.a(x,y,508*s,h,24*s,Canvas.a(0xF41A2944,opacity),Canvas.a(0xF70D1424,opacity),30,false);
        c.a(x,y,508*s,h,24*s,s,Canvas.a(0x508EB7FF,opacity));
        float a=slide*opacity;
        center(c,MenuTypography.ek,page<0?"DAAMKY":"DAAMKY    /    "+(page+1)+"  из  "+PAGES.length,mid,y+30*s,ThemeColors.ws,a);
        if(page<0) {
            long elapsed=time-begin;
            boolean ok=success>0;
            String title=error?"Нет связи с сервером косметики":ok && elapsed>2900?"Вы успешно подключились к серверу косметики":
                elapsed<1400?"Подготовка интерфейса":elapsed<2900?"Загрузка музыки и профиля":"Подключение к серверу косметики";
            String sub=error?"Повтори попытку или продолжи без косметики":ok && elapsed>2900?
                (CosmeticSync.selfVisible()?"Другие игроки Daamky видят твою косметику":"Косметика скрыта. Проверь ник аккаунта"):
                "Подготавливаем главное меню";
            center(c,MenuTypography.bn,title,mid,y+78*s,0xFFF4F8FF,a);
            center(c,MenuTypography.z,sub,mid,y+110*s,0xFFB5C6E3,a);
            if(error) {
                button(c,hit,"offline","Без косметики",x+26*s,y+148*s,222*s,false,Welcome::next,a);
                button(c,hit,"retry","Повторить",x+260*s,y+148*s,222*s,true,Welcome::connect,a);
            } else {
                float progress=Math.min(ok?1f:0.91f,smooth(elapsed/5000f));
                bar(c,x+42*s,y+163*s,424*s,progress,accent,a);
                for(int i=0;i<3;i++) {
                    float wave=(float)Math.sin(time/240.0-i*0.9);
                    c.a(mid+(i-1)*11*s,y+(190+wave*2)*s,2.4f*s,Canvas.a(accent,a),Canvas.a(ThemeColors.ws,a),0);
                }
            }
        } else {
            var text=PAGES[page];
            center(c,MenuTypography.bn,text[0],mid,y+64*s,0xFFF4F8FF,a);
            var commands=daamky.ua.api.command.CommandManager.getInstance();
            String prefix=commands==null?".":commands.getPrefix();
            for(int i=1;i<text.length;i++) {
                float f=exit!=0?1:smooth((time-changed-40*i)/260f);
                String line=text[i];
                if(page>=5) line=line.replace(".bind",prefix+"bind")
                    .replace(".way",prefix+"way");
                center(c,MenuTypography.ea,line,mid,y+(82+i*23+5*(1-f))*s,
                    text[i].startsWith(".")?ThemeColors.ws:0xFFD8E2F3,f*opacity);
            }
            bar(c,x+26*s,y+202*s,456*s,(page+slide)/PAGES.length,accent,opacity);
            if(page>0) button(c,hit,"prev","Назад",x+26*s,y+228*s,154*s,false,()->{page--;changed=now();},a);
            button(c,hit,"next",page==PAGES.length-1?"В главное меню":"Далее",x+(page>0?192:26)*s,y+228*s,(page>0?290:456)*s,true,Welcome::next,a);
        }
        if(slide<0.7f || exit!=0) hit.ia();
    }

    private static void center(Canvas c,FontStyle f,String text,float x,float y,int color,float a) {
        if(c.b(f,text)>c.d(466)) f=MenuTypography.eb;
        c.a(f,text,x-c.b(f,text)/2,c.a(f,y),Canvas.a(color,a));
    }

    private static void bar(Canvas c,float x,float y,float w,float progress,int accent,float a) {
        float s=c.d(1);
        c.a(x,y,w,4*s,2*s,Canvas.a(0x30FFFFFF,a),Canvas.a(0x30FFFFFF,a),0,false);
        if(progress>0.01f)c.a(x,y,w*progress,4*s,2*s,Canvas.a(accent,a),Canvas.a(ThemeColors.ws,a),0,false);
    }

    private static void button(Canvas c,ServerListModel hit,String id,String label,float x,float y,float w,boolean primary,Runnable action,float a) {
        float s=c.d(1);
        MenuDrawing.a(c,hit,"start."+id,x,y,w,42*s,13*s,a,action);
        if(primary)c.a(x,y,w,42*s,13*s,Canvas.a(MenuDrawing.f(ThemeColors.nh,145),a),Canvas.a(MenuDrawing.f(ThemeColors.nh,86),a),0,false);
        center(c,MenuTypography.ea,label,x+w/2,y+21*s,-788999,a);
    }
}
