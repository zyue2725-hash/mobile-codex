package dev.mobilecodex.app;

import android.app.Application;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import dev.mobilecodex.app.core.Texts;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk=29, application=Application.class, qualifiers="en")
public class AppLanguageTest {
    @Before public void setup(){RuntimeEnvironment.getApplication().getSharedPreferences("appearance",0).edit().clear().commit();}
    @After public void cleanup(){
        RuntimeEnvironment.getApplication().getSharedPreferences("appearance",0).edit().clear().commit();
        Texts.configure(true,java.util.Map.of());
    }
    @Test public void simplifiedChineseCatalogLoadsAndPreservesUnknownText()throws Exception{
        var context=RuntimeEnvironment.getApplication();AppLanguage.initialize(context);
        AppLanguage.set(context,"zh-Hans");
        assertEquals("设置",Texts.t("설정"));
        assertEquals("user content",Texts.t("user content"));
        AppLanguage.initialize(context);
        assertEquals("zh-Hans",AppLanguage.choice(context));
        assertEquals("设置",Texts.t("설정"));
    }
    @Test public void deviceDefaultAndExplicitChoiceAreAppliedAndPersisted()throws Exception{
        var context=RuntimeEnvironment.getApplication();AppLanguage.initialize(context);
        assertEquals("Settings",Texts.t("설정"));AppLanguage.set(context,"ko");assertEquals("설정",Texts.t("설정"));
        AppLanguage.initialize(context);assertEquals("ko",AppLanguage.choice(context));
        AppLanguage.set(context,"en");assertEquals("Settings",Texts.t("설정"));assertEquals("user content",Texts.t("user content"));
        assertThrows(IllegalArgumentException.class,()->AppLanguage.set(context,"unsupported"));
    }
}
