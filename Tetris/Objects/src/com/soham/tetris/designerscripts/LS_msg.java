package com.soham.tetris.designerscripts;
import anywheresoftware.b4a.objects.TextViewWrapper;
import anywheresoftware.b4a.objects.ImageViewWrapper;
import anywheresoftware.b4a.BA;


public class LS_msg{

public static void LS_general(java.util.LinkedHashMap<String, anywheresoftware.b4a.keywords.LayoutBuilder.ViewWrapperAndAnchor> views, int width, int height, float scale) {
anywheresoftware.b4a.keywords.LayoutBuilder.setScaleRate(0.3);
anywheresoftware.b4a.keywords.LayoutBuilder.scaleAll(views);
views.get("label1").vw.setLeft((int)((0d / 100 * width)));
views.get("label1").vw.setWidth((int)((100d / 100 * width) - ((0d / 100 * width))));
views.get("label1").vw.setTop((int)((20d / 100 * height)));
views.get("label1").vw.setHeight((int)((60d / 100 * height) - ((20d / 100 * height))));
views.get("label2").vw.setLeft((int)((0d / 100 * width)));
views.get("label2").vw.setWidth((int)((100d / 100 * width) - ((0d / 100 * width))));
views.get("label2").vw.setTop((int)((5d / 100 * height)));
views.get("label2").vw.setHeight((int)((20d / 100 * height) - ((5d / 100 * height))));
views.get("ok").vw.setTop((int)((70d / 100 * height) - (views.get("ok").vw.getHeight() / 2)));
views.get("notok").vw.setTop((int)((85d / 100 * height) - (views.get("notok").vw.getHeight() / 2)));
views.get("ok").vw.setWidth((int)((70d / 100 * width)));
views.get("notok").vw.setWidth((int)((70d / 100 * width)));
views.get("ok").vw.setLeft((int)((50d / 100 * width) - (views.get("ok").vw.getWidth() / 2)));
views.get("notok").vw.setLeft((int)((50d / 100 * width) - (views.get("notok").vw.getWidth() / 2)));

}
}