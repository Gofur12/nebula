package dev.nebula.client.ui.pages;
import dev.nebula.client.config.NebulaConfig;
import dev.nebula.client.runtime.PremiumLicense;
import dev.nebula.client.ui.Ui;
import dev.nebula.client.ui.UiState;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/** Premium activation and license status page. */
public final class PremiumLicensePage {
    private static final DateTimeFormatter DATE=DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm").withZone(ZoneId.systemDefault());
    private PremiumLicensePage(){}
    public static void render(Ui ui,UiState st,int x,int y,int w,int h){
        String scroll="scroll:premium-license";int top=ui.beginScroll(scroll,x,y,w,h);
        int px=x+4,pw=w-14,cy=top+3;boolean active=PremiumLicense.isActive();
        ui.card(px,cy,pw,56,10,true);
        ui.text("NEBULA PREMIUM",px+9,cy+8,Ui.TEXT);
        ui.text(active?"License active":"Premium features locked",px+9,cy+25,active?Ui.OK:Ui.DIM);
        ui.chip(active?"ACTIVE":"LOCKED",px+pw-66,cy+8,active);cy+=64;
        cy=ui.section("License status",px,cy,pw);
        cy=ui.paragraph(PremiumLicense.status(),px+2,cy,pw-4,active?Ui.OK:Ui.DIM);
        if(active&&PremiumLicense.expiresAt()>0L)cy=info(ui,px,cy,pw,"Expires",DATE.format(Instant.ofEpochMilli(PremiumLicense.expiresAt())));
        cy=info(ui,px,cy,pw,"Device binding",deviceSuffix())+5;
        cy=ui.section("Activate license key",px,cy,pw);
        StringBuilder key=ui.textField("premium:key",px+2,cy,pw-4,22,"ZN-XXXX-XXXX-XXXX-XXXX");cy+=27;
        if(ui.button("premium:activate",px+2,cy,pw-4,22,"Activate Premium",true)){
            PremiumLicense.activate(key.toString());key.setLength(0);
        }cy+=27;
        if(ui.button("premium:validate",px+2,cy,pw-4,20,"Recheck license",false))PremiumLicense.validateNow();
        cy+=26;cy=ui.section("Premium features",px,cy,pw);
        cy=ui.paragraph("GOD MODE, Auto Farm, Aimbot, the Custom Sky preset and the Premium PNG sky library, and Sayap, Ekor, and Kepala cosmetics require an active license.",px+2,cy,pw-4,Ui.DIM);
        cy=ui.paragraph("Activation binds the key to this Nebula installation. The license is checked at startup and periodically while running.",px+2,cy+4,pw-4,Ui.DIM);
        ui.endScroll(scroll,x,y,w,h,cy+4);
    }
    private static int info(Ui ui,int x,int y,int w,String label,String value){
        ui.card(x,y,w,20,6,false);ui.text(label,x+7,y+6,Ui.DIM);ui.textRight(ui.fit(value,w/2),x+w-7,y+6,Ui.TEXT);return y+23;
    }
    private static String deviceSuffix(){
        String id=NebulaConfig.get().premiumDeviceId;
        return id==null||id.length()<8?"Not generated":"… "+id.substring(id.length()-8);
    }
}