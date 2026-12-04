package com.soham.tetris.designerscripts;
import anywheresoftware.b4a.objects.TextViewWrapper;
import anywheresoftware.b4a.objects.ImageViewWrapper;
import anywheresoftware.b4a.BA;


public class LS_menu{

public static void LS_general(java.util.LinkedHashMap<String, anywheresoftware.b4a.keywords.LayoutBuilder.ViewWrapperAndAnchor> views, int width, int height, float scale) {
anywheresoftware.b4a.keywords.LayoutBuilder.setScaleRate(0.3);
anywheresoftware.b4a.keywords.LayoutBuilder.scaleAll(views);
views.get("play").vw.setLeft((int)((10d / 100 * width)));
views.get("play").vw.setWidth((int)((90d / 100 * width) - ((10d / 100 * width))));
views.get("quit").vw.setLeft((int)((30d / 100 * width)));
views.get("quit").vw.setWidth((int)((87d / 100 * width) - ((30d / 100 * width))));
views.get("help").vw.setLeft((int)((30d / 100 * width)));
views.get("help").vw.setWidth((int)((87d / 100 * width) - ((30d / 100 * width))));
views.get("play").vw.setTop((int)((40d / 100 * height)));
views.get("play").vw.setHeight((int)((55d / 100 * height) - ((40d / 100 * height))));
views.get("quit").vw.setTop((int)((56d / 100 * height)));
views.get("quit").vw.setHeight((int)((66d / 100 * height) - ((56d / 100 * height))));
views.get("help").vw.setTop((int)((67d / 100 * height)));
views.get("help").vw.setHeight((int)((77d / 100 * height) - ((67d / 100 * height))));
views.get("title").vw.setLeft((int)((0d / 100 * width)));
views.get("title").vw.setWidth((int)((100d / 100 * width) - ((0d / 100 * width))));
views.get("title").vw.setLeft((int)((50d / 100 * width) - (views.get("title").vw.getWidth() / 2)));
views.get("title").vw.setTop((int)((20d / 100 * height) - (views.get("title").vw.getHeight() / 2)));
views.get("bestscore").vw.setLeft((int)((0d / 100 * width)));
views.get("bestscore").vw.setWidth((int)((100d / 100 * width) - ((0d / 100 * width))));
views.get("bestscore").vw.setTop((int)((82d / 100 * height) - (views.get("bestscore").vw.getHeight() / 2)));
views.get("aboutbutton").vw.setTop((int)((67d / 100 * height)));
views.get("aboutbutton").vw.setLeft((int)((13d / 100 * width)));
views.get("music").vw.setLeft((int)((13d / 100 * width)));
views.get("music").vw.setTop((int)((56d / 100 * height)));
views.get("name").vw.setTop((int)((10d / 100 * height) - (views.get("name").vw.getHeight() / 2)));
views.get("name").vw.setLeft((int)((50d / 100 * width) - (views.get("name").vw.getWidth() / 2)));

}
}