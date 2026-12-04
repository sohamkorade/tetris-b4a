package com.soham.tetris.designerscripts;
import anywheresoftware.b4a.objects.TextViewWrapper;
import anywheresoftware.b4a.objects.ImageViewWrapper;
import anywheresoftware.b4a.BA;


public class LS_about{

public static void LS_general(java.util.LinkedHashMap<String, anywheresoftware.b4a.keywords.LayoutBuilder.ViewWrapperAndAnchor> views, int width, int height, float scale) {
anywheresoftware.b4a.keywords.LayoutBuilder.setScaleRate(0.3);
//BA.debugLineNum = 2;BA.debugLine="AutoScaleAll"[About/General script]
anywheresoftware.b4a.keywords.LayoutBuilder.scaleAll(views);
//BA.debugLineNum = 3;BA.debugLine="Label1.VerticalCenter=10%y"[About/General script]
views.get("label1").vw.setTop((int)((10d / 100 * height) - (views.get("label1").vw.getHeight() / 2)));
//BA.debugLineNum = 4;BA.debugLine="Label1.HorizontalCenter=30%x"[About/General script]
views.get("label1").vw.setLeft((int)((30d / 100 * width) - (views.get("label1").vw.getWidth() / 2)));
//BA.debugLineNum = 5;BA.debugLine="Label2.SetLeftAndRight(0%x,100%x)"[About/General script]
views.get("label2").vw.setLeft((int)((0d / 100 * width)));
views.get("label2").vw.setWidth((int)((100d / 100 * width) - ((0d / 100 * width))));
//BA.debugLineNum = 6;BA.debugLine="Label2.SetTopAndBottom(20%y,100%y)"[About/General script]
views.get("label2").vw.setTop((int)((20d / 100 * height)));
views.get("label2").vw.setHeight((int)((100d / 100 * height) - ((20d / 100 * height))));
//BA.debugLineNum = 7;BA.debugLine="home.Right=100%x"[About/General script]
views.get("home").vw.setLeft((int)((100d / 100 * width) - (views.get("home").vw.getWidth())));
//BA.debugLineNum = 8;BA.debugLine="home.top=0%y"[About/General script]
views.get("home").vw.setTop((int)((0d / 100 * height)));

}
}