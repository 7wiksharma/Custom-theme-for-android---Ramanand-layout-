package in.satwik.rama;

import android.graphics.*;
import java.util.Locale;

final class Glyph {
    static boolean draw(Canvas c,Paint p,String app){
        String a=app.toLowerCase(Locale.ROOT);
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(6);
        p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
        if(a.contains("instagram")||a.contains("camera")){
            c.drawRoundRect(47,51,133,127,19,19,p);
            c.drawCircle(90,89,21,p);c.drawPoint(117,68,p);
            if(!a.contains("instagram"))c.drawLine(75,41,105,41,p);
        }else if(a.contains("whatsapp")||a.contains("messag")||a.contains("telegram")){
            Path chat=new Path();chat.moveTo(54,111);chat.cubicTo(15,17,170,25,129,104);
            chat.quadTo(114,134,74,123);chat.lineTo(49,133);chat.close();c.drawPath(chat,p);
            if(a.contains("whatsapp")){c.save();c.scale(.55f,.55f,90,90);phone(c,p);c.restore();}
            else for(int i=0;i<3;i++)c.drawPoint(72+i*18,88,p);
        }else if(a.contains("dialer")||a.contains("phone"))phone(c,p);
        else if(a.contains("chrome")||a.contains("browser")||a.contains("firefox")){
            c.drawCircle(90,90,43,p);c.drawOval(70,47,110,133,p);c.drawLine(47,90,133,90,p);
        }else if(a.contains("youtube")){
            c.drawRoundRect(42,58,138,122,18,18,p);Path play=new Path();
            play.moveTo(80,76);play.lineTo(103,90);play.lineTo(80,104);play.close();c.drawPath(play,p);
        }else if(a.contains("gmail")||a.contains("mail")||a.contains("google.android.gm/")){
            c.drawRoundRect(43,58,137,122,9,9,p);c.drawLine(45,62,90,97,p);c.drawLine(90,97,135,62,p);
        }else if(a.contains("jap")||a.contains("satwik.rama")){
            Path u=new Path();u.moveTo(60,48);u.lineTo(60,93);u.quadTo(60,115,90,133);
            u.quadTo(120,115,120,93);u.lineTo(120,48);c.drawPath(u,p);c.drawLine(90,48,90,92,p);
        }else return false;
        return true;
    }
    static void phone(Canvas c,Paint p){
        Path q=new Path();q.moveTo(50,50);q.cubicTo(34,85,95,147,128,127);
        q.lineTo(133,108);q.lineTo(106,98);q.lineTo(96,109);q.quadTo(79,100,70,82);
        q.lineTo(81,72);q.lineTo(70,46);q.close();c.drawPath(q,p);
    }
}
