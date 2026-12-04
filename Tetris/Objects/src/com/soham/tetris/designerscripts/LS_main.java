package com.soham.tetris.designerscripts;
import anywheresoftware.b4a.objects.TextViewWrapper;
import anywheresoftware.b4a.objects.ImageViewWrapper;
import anywheresoftware.b4a.BA;


public class LS_main{

public static void LS_general(java.util.LinkedHashMap<String, anywheresoftware.b4a.keywords.LayoutBuilder.ViewWrapperAndAnchor> views, int width, int height, float scale) {
anywheresoftware.b4a.keywords.LayoutBuilder.setScaleRate(0.3);
anywheresoftware.b4a.keywords.LayoutBuilder.scaleAll(views);
views.get("stage").vw.setLeft((int)((0d / 100 * width)));
views.get("stage").vw.setWidth((int)((75d / 100 * width) - ((0d / 100 * width))));
views.get("stage").vw.setTop((int)((0d / 100 * height)));
views.get("stage").vw.setHeight((int)((100d / 100 * height) - ((0d / 100 * height))));
views.get("stagetouch").vw.setLeft((int)((0d / 100 * width)));
views.get("stagetouch").vw.setWidth((int)((75d / 100 * width) - ((0d / 100 * width))));
views.get("stagetouch").vw.setTop((int)((0d / 100 * height)));
views.get("stagetouch").vw.setHeight((int)((100d / 100 * height) - ((0d / 100 * height))));
views.get("label2").vw.setLeft((int)((74d / 100 * width)));
views.get("label2").vw.setWidth((int)((100d / 100 * width) - ((74d / 100 * width))));
//BA.debugLineNum = 9;BA.debugLine="holdpreview.SetLeftAndRight(74%x,100%x)"[main/General script]
views.get("holdpreview").vw.setLeft((int)((74d / 100 * width)));
views.get("holdpreview").vw.setWidth((int)((100d / 100 * width) - ((74d / 100 * width))));
//BA.debugLineNum = 10;BA.debugLine="Label1.SetLeftAndRight(74%x,100%x)"[main/General script]
views.get("label1").vw.setLeft((int)((74d / 100 * width)));
views.get("label1").vw.setWidth((int)((100d / 100 * width) - ((74d / 100 * width))));
//BA.debugLineNum = 11;BA.debugLine="preview.SetLeftAndRight(74%x,100%x)"[main/General script]
views.get("preview").vw.setLeft((int)((74d / 100 * width)));
views.get("preview").vw.setWidth((int)((100d / 100 * width) - ((74d / 100 * width))));
//BA.debugLineNum = 12;BA.debugLine="score.SetLeftAndRight(74%x,100%x)"[main/General script]
views.get("score").vw.setLeft((int)((74d / 100 * width)));
views.get("score").vw.setWidth((int)((100d / 100 * width) - ((74d / 100 * width))));
//BA.debugLineNum = 13;BA.debugLine="best.SetLeftAndRight(74%x,100%x)"[main/General script]
views.get("best").vw.setLeft((int)((74d / 100 * width)));
views.get("best").vw.setWidth((int)((100d / 100 * width) - ((74d / 100 * width))));
//BA.debugLineNum = 14;BA.debugLine="pause.SetLeftAndRight(76%x,100%x)"[main/General script]
views.get("pause").vw.setLeft((int)((76d / 100 * width)));
views.get("pause").vw.setWidth((int)((100d / 100 * width) - ((76d / 100 * width))));
//BA.debugLineNum = 15;BA.debugLine="home.SetLeftAndRight(76%x,100%x)"[main/General script]
views.get("home").vw.setLeft((int)((76d / 100 * width)));
views.get("home").vw.setWidth((int)((100d / 100 * width) - ((76d / 100 * width))));
//BA.debugLineNum = 17;BA.debugLine="Label1.SetTopAndBottom(0%y,7%y)"[main/General script]
views.get("label1").vw.setTop((int)((0d / 100 * height)));
views.get("label1").vw.setHeight((int)((7d / 100 * height) - ((0d / 100 * height))));
//BA.debugLineNum = 18;BA.debugLine="preview.SetTopAndBottom(6%y,22%y)"[main/General script]
views.get("preview").vw.setTop((int)((6d / 100 * height)));
views.get("preview").vw.setHeight((int)((22d / 100 * height) - ((6d / 100 * height))));
//BA.debugLineNum = 19;BA.debugLine="Label2.Settopandbottom(21%y,28%y)"[main/General script]
views.get("label2").vw.setTop((int)((21d / 100 * height)));
views.get("label2").vw.setHeight((int)((28d / 100 * height) - ((21d / 100 * height))));
//BA.debugLineNum = 20;BA.debugLine="holdpreview.SetTopAndBottom(27%y,43%y)"[main/General script]
views.get("holdpreview").vw.setTop((int)((27d / 100 * height)));
views.get("holdpreview").vw.setHeight((int)((43d / 100 * height) - ((27d / 100 * height))));
//BA.debugLineNum = 21;BA.debugLine="score.SetTopAndBottom(42%y,56%y)"[main/General script]
views.get("score").vw.setTop((int)((42d / 100 * height)));
views.get("score").vw.setHeight((int)((56d / 100 * height) - ((42d / 100 * height))));
//BA.debugLineNum = 22;BA.debugLine="best.SetTopAndBottom(55%y,71%y)"[main/General script]
views.get("best").vw.setTop((int)((55d / 100 * height)));
views.get("best").vw.setHeight((int)((71d / 100 * height) - ((55d / 100 * height))));
//BA.debugLineNum = 23;BA.debugLine="pause.SetTopAndBottom(72%y,85%y)"[main/General script]
views.get("pause").vw.setTop((int)((72d / 100 * height)));
views.get("pause").vw.setHeight((int)((85d / 100 * height) - ((72d / 100 * height))));
//BA.debugLineNum = 24;BA.debugLine="home.SetTopAndBottom(87%y,100%y)"[main/General script]
views.get("home").vw.setTop((int)((87d / 100 * height)));
views.get("home").vw.setHeight((int)((100d / 100 * height) - ((87d / 100 * height))));
//BA.debugLineNum = 26;BA.debugLine="menupanel.SetLeftAndRight(0%x,100%x)"[main/General script]
views.get("menupanel").vw.setLeft((int)((0d / 100 * width)));
views.get("menupanel").vw.setWidth((int)((100d / 100 * width) - ((0d / 100 * width))));
//BA.debugLineNum = 27;BA.debugLine="menupanel.SetTopAndBottom(0%y,100%y)"[main/General script]
views.get("menupanel").vw.setTop((int)((0d / 100 * height)));
views.get("menupanel").vw.setHeight((int)((100d / 100 * height) - ((0d / 100 * height))));
//BA.debugLineNum = 28;BA.debugLine="msgpanel.SetLeftAndRight(0%x,100%x)"[main/General script]
views.get("msgpanel").vw.setLeft((int)((0d / 100 * width)));
views.get("msgpanel").vw.setWidth((int)((100d / 100 * width) - ((0d / 100 * width))));
//BA.debugLineNum = 29;BA.debugLine="msgpanel.SetTopAndBottom(0%y,100%y)"[main/General script]
views.get("msgpanel").vw.setTop((int)((0d / 100 * height)));
views.get("msgpanel").vw.setHeight((int)((100d / 100 * height) - ((0d / 100 * height))));
//BA.debugLineNum = 31;BA.debugLine="banner.SetLeftAndRight(0%x,75%x)"[main/General script]
views.get("banner").vw.setLeft((int)((0d / 100 * width)));
views.get("banner").vw.setWidth((int)((75d / 100 * width) - ((0d / 100 * width))));
//BA.debugLineNum = 32;BA.debugLine="banner.SetTopAndBottom(holdpreview.Top,best.Bottom)"[main/General script]
views.get("banner").vw.setTop((int)((views.get("holdpreview").vw.getTop())));
views.get("banner").vw.setHeight((int)((views.get("best").vw.getTop() + views.get("best").vw.getHeight()) - ((views.get("holdpreview").vw.getTop()))));
//BA.debugLineNum = 34;BA.debugLine="image.Left=stage.Left"[main/General script]
views.get("image").vw.setLeft((int)((views.get("stage").vw.getLeft())));
//BA.debugLineNum = 35;BA.debugLine="image.Width=stage.Width"[main/General script]
views.get("image").vw.setWidth((int)((views.get("stage").vw.getWidth())));
//BA.debugLineNum = 36;BA.debugLine="image.Height=image.Width"[main/General script]
views.get("image").vw.setHeight((int)((views.get("image").vw.getWidth())));
//BA.debugLineNum = 37;BA.debugLine="image.top=stage.top"[main/General script]
views.get("image").vw.setTop((int)((views.get("stage").vw.getTop())));

}
}