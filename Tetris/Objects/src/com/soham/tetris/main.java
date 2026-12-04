package com.soham.tetris;


import anywheresoftware.b4a.B4AMenuItem;
import android.app.Activity;
import android.os.Bundle;
import anywheresoftware.b4a.BA;
import anywheresoftware.b4a.BALayout;
import anywheresoftware.b4a.B4AActivity;
import anywheresoftware.b4a.ObjectWrapper;
import anywheresoftware.b4a.objects.ActivityWrapper;
import java.lang.reflect.InvocationTargetException;
import anywheresoftware.b4a.B4AUncaughtException;
import anywheresoftware.b4a.debug.*;
import java.lang.ref.WeakReference;

public class main extends Activity implements B4AActivity{
	public static main mostCurrent;
	static boolean afterFirstLayout;
	static boolean isFirst = true;
    private static boolean processGlobalsRun = false;
	BALayout layout;
	public static BA processBA;
	BA activityBA;
    ActivityWrapper _activity;
    java.util.ArrayList<B4AMenuItem> menuItems;
	public static final boolean fullScreen = true;
	public static final boolean includeTitle = false;
    public static WeakReference<Activity> previousOne;

	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
        mostCurrent = this;
		if (processBA == null) {
			processBA = new BA(this.getApplicationContext(), null, null, "com.soham.tetris", "com.soham.tetris.main");
			processBA.loadHtSubs(this.getClass());
	        float deviceScale = getApplicationContext().getResources().getDisplayMetrics().density;
	        BALayout.setDeviceScale(deviceScale);
            
		}
		else if (previousOne != null) {
			Activity p = previousOne.get();
			if (p != null && p != this) {
                BA.LogInfo("Killing previous instance (main).");
				p.finish();
			}
		}
        processBA.setActivityPaused(true);
        processBA.runHook("oncreate", this, null);
		if (!includeTitle) {
        	this.getWindow().requestFeature(android.view.Window.FEATURE_NO_TITLE);
        }
        if (fullScreen) {
        	getWindow().setFlags(android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN,   
        			android.view.WindowManager.LayoutParams.FLAG_FULLSCREEN);
        }
		
        processBA.sharedProcessBA.activityBA = null;
		layout = new BALayout(this);
		setContentView(layout);
		afterFirstLayout = false;
        WaitForLayout wl = new WaitForLayout();
        if (anywheresoftware.b4a.objects.ServiceHelper.StarterHelper.startFromActivity(this, processBA, wl, false))
		    BA.handler.postDelayed(wl, 5);

	}
	static class WaitForLayout implements Runnable {
		public void run() {
			if (afterFirstLayout)
				return;
			if (mostCurrent == null)
				return;
            
			if (mostCurrent.layout.getWidth() == 0) {
				BA.handler.postDelayed(this, 5);
				return;
			}
			mostCurrent.layout.getLayoutParams().height = mostCurrent.layout.getHeight();
			mostCurrent.layout.getLayoutParams().width = mostCurrent.layout.getWidth();
			afterFirstLayout = true;
			mostCurrent.afterFirstLayout();
		}
	}
	private void afterFirstLayout() {
        if (this != mostCurrent)
			return;
		activityBA = new BA(this, layout, processBA, "com.soham.tetris", "com.soham.tetris.main");
        
        processBA.sharedProcessBA.activityBA = new java.lang.ref.WeakReference<BA>(activityBA);
        anywheresoftware.b4a.objects.ViewWrapper.lastId = 0;
        _activity = new ActivityWrapper(activityBA, "activity");
        anywheresoftware.b4a.Msgbox.isDismissing = false;
        if (BA.isShellModeRuntimeCheck(processBA)) {
			if (isFirst)
				processBA.raiseEvent2(null, true, "SHELL", false);
			processBA.raiseEvent2(null, true, "CREATE", true, "com.soham.tetris.main", processBA, activityBA, _activity, anywheresoftware.b4a.keywords.Common.Density, mostCurrent);
			_activity.reinitializeForShell(activityBA, "activity");
		}
        initializeProcessGlobals();		
        initializeGlobals();
        
        BA.LogInfo("** Activity (main) Create, isFirst = " + isFirst + " **");
        processBA.raiseEvent2(null, true, "activity_create", false, isFirst);
		isFirst = false;
		if (this != mostCurrent)
			return;
        processBA.setActivityPaused(false);
        BA.LogInfo("** Activity (main) Resume **");
        processBA.raiseEvent(null, "activity_resume");
        if (android.os.Build.VERSION.SDK_INT >= 11) {
			try {
				android.app.Activity.class.getMethod("invalidateOptionsMenu").invoke(this,(Object[]) null);
			} catch (Exception e) {
				e.printStackTrace();
			}
		}

	}
	public void addMenuItem(B4AMenuItem item) {
		if (menuItems == null)
			menuItems = new java.util.ArrayList<B4AMenuItem>();
		menuItems.add(item);
	}
	@Override
	public boolean onCreateOptionsMenu(android.view.Menu menu) {
		super.onCreateOptionsMenu(menu);
        try {
            if (processBA.subExists("activity_actionbarhomeclick")) {
                Class.forName("android.app.ActionBar").getMethod("setHomeButtonEnabled", boolean.class).invoke(
                    getClass().getMethod("getActionBar").invoke(this), true);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (processBA.runHook("oncreateoptionsmenu", this, new Object[] {menu}))
            return true;
		if (menuItems == null)
			return false;
		for (B4AMenuItem bmi : menuItems) {
			android.view.MenuItem mi = menu.add(bmi.title);
			if (bmi.drawable != null)
				mi.setIcon(bmi.drawable);
            if (android.os.Build.VERSION.SDK_INT >= 11) {
				try {
                    if (bmi.addToBar) {
				        android.view.MenuItem.class.getMethod("setShowAsAction", int.class).invoke(mi, 1);
                    }
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			mi.setOnMenuItemClickListener(new B4AMenuItemsClickListener(bmi.eventName.toLowerCase(BA.cul)));
		}
        
		return true;
	}   
 @Override
 public boolean onOptionsItemSelected(android.view.MenuItem item) {
    if (item.getItemId() == 16908332) {
        processBA.raiseEvent(null, "activity_actionbarhomeclick");
        return true;
    }
    else
        return super.onOptionsItemSelected(item); 
}
@Override
 public boolean onPrepareOptionsMenu(android.view.Menu menu) {
    super.onPrepareOptionsMenu(menu);
    processBA.runHook("onprepareoptionsmenu", this, new Object[] {menu});
    return true;
    
 }
 protected void onStart() {
    super.onStart();
    processBA.runHook("onstart", this, null);
}
 protected void onStop() {
    super.onStop();
    processBA.runHook("onstop", this, null);
}
    public void onWindowFocusChanged(boolean hasFocus) {
       super.onWindowFocusChanged(hasFocus);
       if (processBA.subExists("activity_windowfocuschanged"))
           processBA.raiseEvent2(null, true, "activity_windowfocuschanged", false, hasFocus);
    }
	private class B4AMenuItemsClickListener implements android.view.MenuItem.OnMenuItemClickListener {
		private final String eventName;
		public B4AMenuItemsClickListener(String eventName) {
			this.eventName = eventName;
		}
		public boolean onMenuItemClick(android.view.MenuItem item) {
			processBA.raiseEventFromUI(item.getTitle(), eventName + "_click");
			return true;
		}
	}
    public static Class<?> getObject() {
		return main.class;
	}
    private Boolean onKeySubExist = null;
    private Boolean onKeyUpSubExist = null;
	@Override
	public boolean onKeyDown(int keyCode, android.view.KeyEvent event) {
        if (processBA.runHook("onkeydown", this, new Object[] {keyCode, event}))
            return true;
		if (onKeySubExist == null)
			onKeySubExist = processBA.subExists("activity_keypress");
		if (onKeySubExist) {
			if (keyCode == anywheresoftware.b4a.keywords.constants.KeyCodes.KEYCODE_BACK &&
					android.os.Build.VERSION.SDK_INT >= 18) {
				HandleKeyDelayed hk = new HandleKeyDelayed();
				hk.kc = keyCode;
				BA.handler.post(hk);
				return true;
			}
			else {
				boolean res = new HandleKeyDelayed().runDirectly(keyCode);
				if (res)
					return true;
			}
		}
		return super.onKeyDown(keyCode, event);
	}
	private class HandleKeyDelayed implements Runnable {
		int kc;
		public void run() {
			runDirectly(kc);
		}
		public boolean runDirectly(int keyCode) {
			Boolean res =  (Boolean)processBA.raiseEvent2(_activity, false, "activity_keypress", false, keyCode);
			if (res == null || res == true) {
                return true;
            }
            else if (keyCode == anywheresoftware.b4a.keywords.constants.KeyCodes.KEYCODE_BACK) {
				finish();
				return true;
			}
            return false;
		}
		
	}
    @Override
	public boolean onKeyUp(int keyCode, android.view.KeyEvent event) {
        if (processBA.runHook("onkeyup", this, new Object[] {keyCode, event}))
            return true;
		if (onKeyUpSubExist == null)
			onKeyUpSubExist = processBA.subExists("activity_keyup");
		if (onKeyUpSubExist) {
			Boolean res =  (Boolean)processBA.raiseEvent2(_activity, false, "activity_keyup", false, keyCode);
			if (res == null || res == true)
				return true;
		}
		return super.onKeyUp(keyCode, event);
	}
	@Override
	public void onNewIntent(android.content.Intent intent) {
        super.onNewIntent(intent);
		this.setIntent(intent);
        processBA.runHook("onnewintent", this, new Object[] {intent});
	}
    @Override 
	public void onPause() {
		super.onPause();
        if (_activity == null)
            return;
        if (this != mostCurrent)
			return;
		anywheresoftware.b4a.Msgbox.dismiss(true);
        BA.LogInfo("** Activity (main) Pause, UserClosed = " + activityBA.activity.isFinishing() + " **");
        if (mostCurrent != null)
            processBA.raiseEvent2(_activity, true, "activity_pause", false, activityBA.activity.isFinishing());		
        processBA.setActivityPaused(true);
        mostCurrent = null;
        if (!activityBA.activity.isFinishing())
			previousOne = new WeakReference<Activity>(this);
        anywheresoftware.b4a.Msgbox.isDismissing = false;
        processBA.runHook("onpause", this, null);
	}

	@Override
	public void onDestroy() {
        super.onDestroy();
		previousOne = null;
        processBA.runHook("ondestroy", this, null);
	}
    @Override 
	public void onResume() {
		super.onResume();
        mostCurrent = this;
        anywheresoftware.b4a.Msgbox.isDismissing = false;
        if (activityBA != null) { //will be null during activity create (which waits for AfterLayout).
        	ResumeMessage rm = new ResumeMessage(mostCurrent);
        	BA.handler.post(rm);
        }
        processBA.runHook("onresume", this, null);
	}
    private static class ResumeMessage implements Runnable {
    	private final WeakReference<Activity> activity;
    	public ResumeMessage(Activity activity) {
    		this.activity = new WeakReference<Activity>(activity);
    	}
		public void run() {
            main mc = mostCurrent;
			if (mc == null || mc != activity.get())
				return;
			processBA.setActivityPaused(false);
            BA.LogInfo("** Activity (main) Resume **");
            if (mc != mostCurrent)
                return;
		    processBA.raiseEvent(mc._activity, "activity_resume", (Object[])null);
		}
    }
	@Override
	protected void onActivityResult(int requestCode, int resultCode,
	      android.content.Intent data) {
		processBA.onActivityResult(requestCode, resultCode, data);
        processBA.runHook("onactivityresult", this, new Object[] {requestCode, resultCode});
	}
	private static void initializeGlobals() {
		processBA.raiseEvent2(null, true, "globals", false, (Object[])null);
	}
    public void onRequestPermissionsResult(int requestCode,
        String permissions[], int[] grantResults) {
        for (int i = 0;i < permissions.length;i++) {
            Object[] o = new Object[] {permissions[i], grantResults[i] == 0};
            processBA.raiseEventFromDifferentThread(null,null, 0, "activity_permissionresult", true, o);
        }
            
    }

public anywheresoftware.b4a.keywords.Common __c = null;
public static anywheresoftware.b4a.objects.Timer _v5 = null;
public static anywheresoftware.b4a.objects.Timer _v6 = null;
public static b4a.example3.keyvaluestore _v7 = null;
public static anywheresoftware.b4a.objects.MediaPlayerWrapper _v0 = null;
public static anywheresoftware.b4a.audio.SoundPoolWrapper _vv1 = null;
public static boolean _vv2 = false;
public static int _vv3 = 0;
public static int _vv4 = 0;
public static int _vv5 = 0;
public static int _vv6 = 0;
public static int _vv7 = 0;
public static int _vv0 = 0;
public static int _vvv1 = 0;
public static int _vvv2 = 0;
public static int _vvv3 = 0;
public static float _target_fps = 0f;
public static float _delta_time = 0f;
public static int _vvvvvvvv5 = 0;
public static boolean _vvvv4 = false;
public static boolean _vvvvvvv6 = false;
public anywheresoftware.b4a.objects.PanelWrapper _stagetouch = null;
public static int _vvvvvvvvv5 = 0;
public static int _vvvvvvvvv6 = 0;
public static int _vvvvvvvvv7 = 0;
public static int _vvvvvvvvv0 = 0;
public anywheresoftware.b4a.objects.PanelWrapper _stage = null;
public anywheresoftware.b4a.objects.LabelWrapper[] _vvv6 = null;
public anywheresoftware.b4a.objects.LabelWrapper[] _vvvvvvv1 = null;
public anywheresoftware.b4a.objects.LabelWrapper[] _vvvvvv0 = null;
public anywheresoftware.b4a.objects.LabelWrapper[] _vvv4 = null;
public static byte _vvvvvvvvv2 = (byte)0;
public anywheresoftware.b4a.objects.collections.List _vvvvvvvv0 = null;
public static byte _vvvvvvvvvv1 = (byte)0;
public static byte _vvvvvvvvvv2 = (byte)0;
public static short[] _vvvvvvvvvv3 = null;
public static short[] _vvv5 = null;
public static short[] _vvv0 = null;
public static byte _vvvv1 = (byte)0;
public static byte _vvvv6 = (byte)0;
public static byte _vvvvvvvv7 = (byte)0;
public static byte _vvvvv6 = (byte)0;
public static byte _vvvvvvv3 = (byte)0;
public anywheresoftware.b4a.objects.ButtonWrapper _home = null;
public anywheresoftware.b4a.objects.ButtonWrapper _pause = null;
public anywheresoftware.b4a.objects.PanelWrapper _preview = null;
public anywheresoftware.b4a.objects.LabelWrapper _best = null;
public anywheresoftware.b4a.objects.LabelWrapper _score = null;
public anywheresoftware.b4a.objects.ButtonWrapper _play = null;
public anywheresoftware.b4a.objects.PanelWrapper _menupanel = null;
public anywheresoftware.b4a.objects.LabelWrapper _label2 = null;
public anywheresoftware.b4a.objects.ButtonWrapper _aboutbutton = null;
public anywheresoftware.b4a.objects.ButtonWrapper _music = null;
public anywheresoftware.b4a.objects.ButtonWrapper _ok = null;
public anywheresoftware.b4a.objects.ButtonWrapper _notok = null;
public anywheresoftware.b4a.objects.LabelWrapper _label1 = null;
public anywheresoftware.b4a.objects.PanelWrapper _msgpanel = null;
public anywheresoftware.b4a.objects.LabelWrapper _bestscore = null;
public anywheresoftware.b4a.objects.LabelWrapper _banner = null;
public anywheresoftware.b4a.objects.ImageViewWrapper _image = null;
public anywheresoftware.b4a.objects.AnimationWrapper[] _vvvvv7 = null;
public anywheresoftware.b4a.objects.LabelWrapper _name = null;
public anywheresoftware.b4a.objects.LabelWrapper _title = null;
public anywheresoftware.b4a.objects.drawable.CanvasWrapper.BitmapWrapper[] _vvv7 = null;
public static boolean _vvvvvvvvvv4 = false;
public static boolean _vvvvvvvvvv5 = false;
public static boolean _vvvvvvvv4 = false;
public static int _vvvvv2 = 0;
public static int _vvvvv3 = 0;
public anywheresoftware.b4a.objects.PanelWrapper _holdpreview = null;
public static long _vvvvvvvv2 = 0L;
public com.soham.tetris.starter _vvvvvvvvvv6 = null;
public com.soham.tetris.about _vvvvv1 = null;
public com.soham.tetris.instructions _vvvvvvvvvv7 = null;

public static boolean isAnyActivityVisible() {
    boolean vis = false;
vis = vis | (main.mostCurrent != null);
vis = vis | (about.mostCurrent != null);
vis = vis | (instructions.mostCurrent != null);
return vis;}
public static String  _a_animationend() throws Exception{
short _i = (short)0;
int _j = 0;
 //BA.debugLineNum = 1001;BA.debugLine="Sub a_AnimationEnd";
 //BA.debugLineNum = 1002;BA.debugLine="Dim i As Short";
_i = (short)0;
 //BA.debugLineNum = 1004;BA.debugLine="For j=3 To 0 Step-1";
{
final int step2 = -1;
final int limit2 = (int) (0);
_j = (int) (3) ;
for (;_j >= limit2 ;_j = _j + step2 ) {
 //BA.debugLineNum = 1005;BA.debugLine="RotateBox(j).Visible=False";
mostCurrent._vvv4[_j].setVisible(anywheresoftware.b4a.keywords.Common.False);
 }
};
 //BA.debugLineNum = 1007;BA.debugLine="For j=3 To 0 Step-1";
{
final int step5 = -1;
final int limit5 = (int) (0);
_j = (int) (3) ;
for (;_j >= limit5 ;_j = _j + step5 ) {
 //BA.debugLineNum = 1008;BA.debugLine="i=Tetromino(j)";
_i = _vvv5[_j];
 //BA.debugLineNum = 1009;BA.debugLine="If i>=0 Then";
if (_i>=0) { 
 //BA.debugLineNum = 1010;BA.debugLine="Box(i).Tag=7";
mostCurrent._vvv6[(int) (_i)].setTag((Object)(7));
 //BA.debugLineNum = 1011;BA.debugLine="Box(i).setbackgroundimage( color(Box(i).Tag))";
mostCurrent._vvv6[(int) (_i)].SetBackgroundImageNew((android.graphics.Bitmap)(mostCurrent._vvv7[(int)(BA.ObjectToNumber(mostCurrent._vvv6[(int) (_i)].getTag()))].getObject()));
 };
 }
};
 //BA.debugLineNum = 1016;BA.debugLine="For j =3 To 0 Step-1";
{
final int step12 = -1;
final int limit12 = (int) (0);
_j = (int) (3) ;
for (;_j >= limit12 ;_j = _j + step12 ) {
 //BA.debugLineNum = 1017;BA.debugLine="Tetromino(j)=NewMino(j)";
_vvv5[_j] = _vvv0[_j];
 //BA.debugLineNum = 1018;BA.debugLine="i=Tetromino(j)";
_i = _vvv5[_j];
 //BA.debugLineNum = 1019;BA.debugLine="If i>=0 Then";
if (_i>=0) { 
 //BA.debugLineNum = 1020;BA.debugLine="Box(i).Tag=tempColor";
mostCurrent._vvv6[(int) (_i)].setTag((Object)(_vvvv1));
 //BA.debugLineNum = 1021;BA.debugLine="Box(i).setbackgroundimage(color(Box(i).Tag))";
mostCurrent._vvv6[(int) (_i)].SetBackgroundImageNew((android.graphics.Bitmap)(mostCurrent._vvv7[(int)(BA.ObjectToNumber(mostCurrent._vvv6[(int) (_i)].getTag()))].getObject()));
 };
 }
};
 //BA.debugLineNum = 1025;BA.debugLine="If HasLanded Then";
if (_vvvv2()) { 
 //BA.debugLineNum = 1026;BA.debugLine="PlaySound(soundthud)";
_vvvv3(_vvv2);
 //BA.debugLineNum = 1027;BA.debugLine="LandComplete=True";
_vvvv4 = anywheresoftware.b4a.keywords.Common.True;
 //BA.debugLineNum = 1028;BA.debugLine="TetroFade";
_vvvv5();
 //BA.debugLineNum = 1029;BA.debugLine="Tetrofall=99";
_vvvv6 = (byte) (99);
 }else if(_vvvv7()) { 
 //BA.debugLineNum = 1031;BA.debugLine="GravityFall";
_vvvv0();
 };
 //BA.debugLineNum = 1033;BA.debugLine="End Sub";
return "";
}
public static String  _aboutbutton_click() throws Exception{
 //BA.debugLineNum = 1223;BA.debugLine="Sub aboutbutton_Click";
 //BA.debugLineNum = 1224;BA.debugLine="PlaySound(soundbutton)";
_vvvv3(_vv0);
 //BA.debugLineNum = 1225;BA.debugLine="StartActivity(About)";
anywheresoftware.b4a.keywords.Common.StartActivity(processBA,(Object)(mostCurrent._vvvvv1.getObject()));
 //BA.debugLineNum = 1226;BA.debugLine="End Sub";
return "";
}
public static String  _activity_create(boolean _firsttime) throws Exception{
int _maxw = 0;
int _maxh = 0;
 //BA.debugLineNum = 106;BA.debugLine="Sub Activity_Create(FirstTime As Boolean)";
 //BA.debugLineNum = 109;BA.debugLine="Activity.LoadLayout(\"main\")";
mostCurrent._activity.LoadLayout("main",mostCurrent.activityBA);
 //BA.debugLineNum = 110;BA.debugLine="stagetouch.Left=stage.Left";
mostCurrent._stagetouch.setLeft(mostCurrent._stage.getLeft());
 //BA.debugLineNum = 111;BA.debugLine="stagetouch.Top=stage.Top";
mostCurrent._stagetouch.setTop(mostCurrent._stage.getTop());
 //BA.debugLineNum = 112;BA.debugLine="stagetouch.Width=stage.Width";
mostCurrent._stagetouch.setWidth(mostCurrent._stage.getWidth());
 //BA.debugLineNum = 113;BA.debugLine="stagetouch.Height=stage.Height";
mostCurrent._stagetouch.setHeight(mostCurrent._stage.getHeight());
 //BA.debugLineNum = 114;BA.debugLine="stagetouch.Color=Colors.Transparent";
mostCurrent._stagetouch.setColor(anywheresoftware.b4a.keywords.Common.Colors.Transparent);
 //BA.debugLineNum = 115;BA.debugLine="stagetouch.Visible=False";
mostCurrent._stagetouch.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 117;BA.debugLine="menupanel.LoadLayout(\"menu\")";
mostCurrent._menupanel.LoadLayout("menu",mostCurrent.activityBA);
 //BA.debugLineNum = 118;BA.debugLine="msgpanel.LoadLayout(\"msg\")";
mostCurrent._msgpanel.LoadLayout("msg",mostCurrent.activityBA);
 //BA.debugLineNum = 120;BA.debugLine="KVS.Initialize(File.DirInternal,\"info\")";
_v7._initialize(processBA,anywheresoftware.b4a.keywords.Common.File.getDirInternal(),"info");
 //BA.debugLineNum = 121;BA.debugLine="If KVS.ContainsKey(\"best\") Then";
if (_v7._containskey("best")) { 
 //BA.debugLineNum = 122;BA.debugLine="best.Text=\"Best\" & CRLF & KVS.Get(\"best\")";
mostCurrent._best.setText(BA.ObjectToCharSequence("Best"+anywheresoftware.b4a.keywords.Common.CRLF+BA.ObjectToString(_v7._get("best"))));
 //BA.debugLineNum = 123;BA.debugLine="bestscore.Text=\"Best: \" & KVS.Get(\"best\")";
mostCurrent._bestscore.setText(BA.ObjectToCharSequence("Best: "+BA.ObjectToString(_v7._get("best"))));
 }else {
 //BA.debugLineNum = 125;BA.debugLine="KVS.Put(\"best\",0)";
_v7._put("best",(Object)(0));
 //BA.debugLineNum = 126;BA.debugLine="best.Text=\"Best\" & CRLF & \"0\"";
mostCurrent._best.setText(BA.ObjectToCharSequence("Best"+anywheresoftware.b4a.keywords.Common.CRLF+"0"));
 //BA.debugLineNum = 127;BA.debugLine="bestscore.Text=\"Best: \" & \"0\"";
mostCurrent._bestscore.setText(BA.ObjectToCharSequence("Best: "+"0"));
 };
 //BA.debugLineNum = 130;BA.debugLine="If KVS.ContainsKey(\"music\") Then";
if (_v7._containskey("music")) { 
 //BA.debugLineNum = 131;BA.debugLine="MusicSwitch=KVS.Get(\"music\")";
_vv2 = BA.ObjectToBoolean(_v7._get("music"));
 //BA.debugLineNum = 132;BA.debugLine="If MusicSwitch=False Then";
if (_vv2==anywheresoftware.b4a.keywords.Common.False) { 
 //BA.debugLineNum = 133;BA.debugLine="music.Text=\"\"";
mostCurrent._music.setText(BA.ObjectToCharSequence(""));
 }else {
 //BA.debugLineNum = 135;BA.debugLine="music.Text=\"\"";
mostCurrent._music.setText(BA.ObjectToCharSequence(""));
 };
 }else {
 //BA.debugLineNum = 138;BA.debugLine="KVS.Put(\"music\",True)";
_v7._put("music",(Object)(anywheresoftware.b4a.keywords.Common.True));
 //BA.debugLineNum = 139;BA.debugLine="MusicSwitch=True";
_vv2 = anywheresoftware.b4a.keywords.Common.True;
 //BA.debugLineNum = 140;BA.debugLine="music.Text=\"\"";
mostCurrent._music.setText(BA.ObjectToCharSequence(""));
 };
 //BA.debugLineNum = 143;BA.debugLine="pause.Visible=False";
mostCurrent._pause.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 144;BA.debugLine="home.Visible=False";
mostCurrent._home.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 145;BA.debugLine="stagetouch.BringToFront";
mostCurrent._stagetouch.BringToFront();
 //BA.debugLineNum = 146;BA.debugLine="banner.BringToFront";
mostCurrent._banner.BringToFront();
 //BA.debugLineNum = 148;BA.debugLine="menupanel.BringToFront";
mostCurrent._menupanel.BringToFront();
 //BA.debugLineNum = 149;BA.debugLine="OKButtonTop=ok.top";
_vvvvv2 = mostCurrent._ok.getTop();
 //BA.debugLineNum = 150;BA.debugLine="NotOKButtonTop=notok.Top";
_vvvvv3 = mostCurrent._notok.getTop();
 //BA.debugLineNum = 152;BA.debugLine="If FirstTime Then";
if (_firsttime) { 
 //BA.debugLineNum = 153;BA.debugLine="audio.Initialize()";
_v0.Initialize();
 //BA.debugLineNum = 154;BA.debugLine="audio.Load(File.DirAssets,\"oogway.mp3\")";
_v0.Load(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"oogway.mp3");
 //BA.debugLineNum = 155;BA.debugLine="audio.Looping=True";
_v0.setLooping(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 157;BA.debugLine="sound.Initialize(4)";
_vv1.Initialize((int) (4));
 //BA.debugLineNum = 158;BA.debugLine="soundzap=sound.Load(File.DirAssets,\"zap.mp3\")";
_vv3 = _vv1.Load(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"zap.mp3");
 //BA.debugLineNum = 159;BA.debugLine="sounddrop=sound.Load(File.DirAssets,\"click.mp3\")";
_vv6 = _vv1.Load(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"click.mp3");
 //BA.debugLineNum = 160;BA.debugLine="soundgameover=sound.Load(File.DirAssets,\"gameove";
_vv7 = _vv1.Load(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"gameover.wav");
 //BA.debugLineNum = 161;BA.debugLine="soundrotate=sound.Load(File.DirAssets,\"hiss.wav\"";
_vv4 = _vv1.Load(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"hiss.wav");
 //BA.debugLineNum = 162;BA.debugLine="soundmove=sound.Load(File.DirAssets,\"swoosh.wav\"";
_vv5 = _vv1.Load(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"swoosh.wav");
 //BA.debugLineNum = 163;BA.debugLine="soundbutton=sound.Load(File.DirAssets,\"button.wa";
_vv0 = _vv1.Load(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"button.wav");
 //BA.debugLineNum = 164;BA.debugLine="soundexcellent=sound.Load(File.DirAssets,\"excell";
_vvv1 = _vv1.Load(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"excellent.wav");
 //BA.debugLineNum = 165;BA.debugLine="soundthud=sound.Load(File.DirAssets,\"thud.wav\")";
_vvv2 = _vv1.Load(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"thud.wav");
 //BA.debugLineNum = 166;BA.debugLine="soundhold=sound.Load(File.DirAssets,\"hold.wav\")";
_vvv3 = _vv1.Load(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"hold.wav");
 //BA.debugLineNum = 168;BA.debugLine="Dim maxW,maxH As Int";
_maxw = 0;
_maxh = 0;
 //BA.debugLineNum = 169;BA.debugLine="maxW=stage.Width/10";
_maxw = (int) (mostCurrent._stage.getWidth()/(double)10);
 //BA.debugLineNum = 170;BA.debugLine="maxH=stage.Height/10";
_maxh = (int) (mostCurrent._stage.getHeight()/(double)10);
 //BA.debugLineNum = 171;BA.debugLine="color(0).InitializeSample(File.DirAssets,\"cyan.p";
mostCurrent._vvv7[(int) (0)].InitializeSample(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"cyan.png",_maxw,_maxh);
 //BA.debugLineNum = 172;BA.debugLine="color(1).Initializesample(File.DirAssets,\"blue.p";
mostCurrent._vvv7[(int) (1)].InitializeSample(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"blue.png",_maxw,_maxh);
 //BA.debugLineNum = 173;BA.debugLine="color(2).Initializesample(File.DirAssets,\"orange";
mostCurrent._vvv7[(int) (2)].InitializeSample(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"orange.png",_maxw,_maxh);
 //BA.debugLineNum = 174;BA.debugLine="color(3).Initializesample(File.DirAssets,\"yellow";
mostCurrent._vvv7[(int) (3)].InitializeSample(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"yellow.png",_maxw,_maxh);
 //BA.debugLineNum = 175;BA.debugLine="color(4).Initializesample(File.DirAssets,\"green.";
mostCurrent._vvv7[(int) (4)].InitializeSample(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"green.png",_maxw,_maxh);
 //BA.debugLineNum = 176;BA.debugLine="color(5).Initializesample(File.DirAssets,\"indigo";
mostCurrent._vvv7[(int) (5)].InitializeSample(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"indigo.png",_maxw,_maxh);
 //BA.debugLineNum = 177;BA.debugLine="color(6).Initializesample(File.DirAssets,\"red.pn";
mostCurrent._vvv7[(int) (6)].InitializeSample(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"red.png",_maxw,_maxh);
 //BA.debugLineNum = 178;BA.debugLine="color(7).Initializesample(File.DirAssets,\"transp";
mostCurrent._vvv7[(int) (7)].InitializeSample(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"transparent.png",_maxw,_maxh);
 //BA.debugLineNum = 179;BA.debugLine="color(8).Initializesample(File.DirAssets,\"brick.";
mostCurrent._vvv7[(int) (8)].InitializeSample(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),"brick.png",_maxw,_maxh);
 };
 //BA.debugLineNum = 181;BA.debugLine="CreateBoxes";
_vvvvv4();
 //BA.debugLineNum = 183;BA.debugLine="End Sub";
return "";
}
public static boolean  _activity_keypress(int _keycode) throws Exception{
 //BA.debugLineNum = 200;BA.debugLine="Sub Activity_KeyPress (KeyCode As Int) As Boolean";
 //BA.debugLineNum = 201;BA.debugLine="Return KeyCode=KeyCodes.KEYCODE_BACK";
if (true) return _keycode==anywheresoftware.b4a.keywords.Common.KeyCodes.KEYCODE_BACK;
 //BA.debugLineNum = 202;BA.debugLine="End Sub";
return false;
}
public static String  _activity_pause(boolean _userclosed) throws Exception{
 //BA.debugLineNum = 193;BA.debugLine="Sub Activity_Pause (UserClosed As Boolean)";
 //BA.debugLineNum = 194;BA.debugLine="Timer.Enabled=False";
_v5.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 195;BA.debugLine="pause.text=\"\"";
mostCurrent._pause.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 196;BA.debugLine="audio.Pause";
_v0.Pause();
 //BA.debugLineNum = 197;BA.debugLine="stagetouch.Enabled=False";
mostCurrent._stagetouch.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 198;BA.debugLine="End Sub";
return "";
}
public static String  _activity_resume() throws Exception{
 //BA.debugLineNum = 185;BA.debugLine="Sub Activity_Resume";
 //BA.debugLineNum = 186;BA.debugLine="If MusicSwitch Then";
if (_vv2) { 
 //BA.debugLineNum = 187;BA.debugLine="audio.Play";
_v0.Play();
 };
 //BA.debugLineNum = 189;BA.debugLine="AniTimer.Initialize(\"Animate\",2000)";
_v6.Initialize(processBA,"Animate",(long) (2000));
 //BA.debugLineNum = 190;BA.debugLine="AniTimer.Enabled=menupanel.Visible";
_v6.setEnabled(mostCurrent._menupanel.getVisible());
 //BA.debugLineNum = 191;BA.debugLine="End Sub";
return "";
}
public static String  _animate_tick() throws Exception{
 //BA.debugLineNum = 1317;BA.debugLine="Sub Animate_Tick";
 //BA.debugLineNum = 1318;BA.debugLine="AniTimer.Enabled= menupanel.Visible";
_v6.setEnabled(mostCurrent._menupanel.getVisible());
 //BA.debugLineNum = 1319;BA.debugLine="RndSeed(DateTime.Now)";
anywheresoftware.b4a.keywords.Common.RndSeed(anywheresoftware.b4a.keywords.Common.DateTime.getNow());
 //BA.debugLineNum = 1320;BA.debugLine="name.SetTextColorAnimated(2000,Colors.RGB(Rnd(1,2";
mostCurrent._name.SetTextColorAnimated((int) (2000),anywheresoftware.b4a.keywords.Common.Colors.RGB(anywheresoftware.b4a.keywords.Common.Rnd((int) (1),(int) (256)),anywheresoftware.b4a.keywords.Common.Rnd((int) (1),(int) (256)),anywheresoftware.b4a.keywords.Common.Rnd((int) (1),(int) (256))));
 //BA.debugLineNum = 1321;BA.debugLine="title.SetTextColorAnimated(2000,Colors.RGB(Rnd(1,";
mostCurrent._title.SetTextColorAnimated((int) (2000),anywheresoftware.b4a.keywords.Common.Colors.RGB(anywheresoftware.b4a.keywords.Common.Rnd((int) (1),(int) (256)),anywheresoftware.b4a.keywords.Common.Rnd((int) (1),(int) (256)),anywheresoftware.b4a.keywords.Common.Rnd((int) (1),(int) (256))));
 //BA.debugLineNum = 1322;BA.debugLine="bestscore.SetTextColorAnimated(2000,Colors.RGB(Rn";
mostCurrent._bestscore.SetTextColorAnimated((int) (2000),anywheresoftware.b4a.keywords.Common.Colors.RGB(anywheresoftware.b4a.keywords.Common.Rnd((int) (1),(int) (256)),anywheresoftware.b4a.keywords.Common.Rnd((int) (1),(int) (256)),anywheresoftware.b4a.keywords.Common.Rnd((int) (1),(int) (256))));
 //BA.debugLineNum = 1323;BA.debugLine="End Sub";
return "";
}
public static String  _vvvvv5() throws Exception{
int _j = 0;
 //BA.debugLineNum = 1079;BA.debugLine="Sub AnimateNewMino";
 //BA.debugLineNum = 1081;BA.debugLine="For j=0 To 3";
{
final int step1 = 1;
final int limit1 = (int) (3);
_j = (int) (0) ;
for (;_j <= limit1 ;_j = _j + step1 ) {
 //BA.debugLineNum = 1082;BA.debugLine="RotateBox(j).Left=Box(Tetromino(j)).Left";
mostCurrent._vvv4[_j].setLeft(mostCurrent._vvv6[(int) (_vvv5[_j])].getLeft());
 //BA.debugLineNum = 1083;BA.debugLine="RotateBox(j).top=Box(Tetromino(j)).top";
mostCurrent._vvv4[_j].setTop(mostCurrent._vvv6[(int) (_vvv5[_j])].getTop());
 //BA.debugLineNum = 1084;BA.debugLine="RotateBox(j).setbackgroundimage(color(TetrominoC";
mostCurrent._vvv4[_j].SetBackgroundImageNew((android.graphics.Bitmap)(mostCurrent._vvv7[(int) (_vvvvv6)].getObject()));
 //BA.debugLineNum = 1085;BA.debugLine="RotateBox(j).visible=True";
mostCurrent._vvv4[_j].setVisible(anywheresoftware.b4a.keywords.Common.True);
 }
};
 //BA.debugLineNum = 1088;BA.debugLine="For j=0 To 3";
{
final int step7 = 1;
final int limit7 = (int) (3);
_j = (int) (0) ;
for (;_j <= limit7 ;_j = _j + step7 ) {
 //BA.debugLineNum = 1089;BA.debugLine="a(j).InitializeTranslate(\"a\",0,0,Box(NewMino(j))";
mostCurrent._vvvvv7[_j].InitializeTranslate(mostCurrent.activityBA,"a",(float) (0),(float) (0),(float) (mostCurrent._vvv6[(int) (_vvv0[_j])].getLeft()-mostCurrent._vvv4[_j].getLeft()),(float) (mostCurrent._vvv6[(int) (_vvv0[_j])].getTop()-mostCurrent._vvv4[_j].getTop()));
 //BA.debugLineNum = 1090;BA.debugLine="a(j).Duration=50";
mostCurrent._vvvvv7[_j].setDuration((long) (50));
 //BA.debugLineNum = 1091;BA.debugLine="a(j).Start(RotateBox(j))";
mostCurrent._vvvvv7[_j].Start((android.view.View)(mostCurrent._vvv4[_j].getObject()));
 }
};
 //BA.debugLineNum = 1093;BA.debugLine="End Sub";
return "";
}
public static boolean  _vvvvv0() throws Exception{
int _i = 0;
 //BA.debugLineNum = 403;BA.debugLine="Sub CanMoveLeft() As Boolean";
 //BA.debugLineNum = 404;BA.debugLine="For i = 3 To 0 Step -1";
{
final int step1 = -1;
final int limit1 = (int) (0);
_i = (int) (3) ;
for (;_i >= limit1 ;_i = _i + step1 ) {
 //BA.debugLineNum = 405;BA.debugLine="If (Tetromino(i) Mod 10)>0 Then";
if ((_vvv5[_i]%10)>0) { 
 //BA.debugLineNum = 406;BA.debugLine="If Box(Tetromino(i)-1).Tag<>7 And Not(IsTetromi";
if ((mostCurrent._vvv6[(int) (_vvv5[_i]-1)].getTag()).equals((Object)(7)) == false && anywheresoftware.b4a.keywords.Common.Not(_vvvvvv1((short) (_vvv5[_i]-1)))) { 
 //BA.debugLineNum = 407;BA.debugLine="Return False";
if (true) return anywheresoftware.b4a.keywords.Common.False;
 };
 }else {
 //BA.debugLineNum = 410;BA.debugLine="Return False";
if (true) return anywheresoftware.b4a.keywords.Common.False;
 };
 }
};
 //BA.debugLineNum = 413;BA.debugLine="Return True";
if (true) return anywheresoftware.b4a.keywords.Common.True;
 //BA.debugLineNum = 414;BA.debugLine="End Sub";
return false;
}
public static boolean  _vvvvvv2() throws Exception{
int _i = 0;
 //BA.debugLineNum = 377;BA.debugLine="Sub CanMoveLeftDouble() As Boolean";
 //BA.debugLineNum = 378;BA.debugLine="For i = 3 To 0 Step -1";
{
final int step1 = -1;
final int limit1 = (int) (0);
_i = (int) (3) ;
for (;_i >= limit1 ;_i = _i + step1 ) {
 //BA.debugLineNum = 379;BA.debugLine="If (Tetromino(i) Mod 10)>1 Then";
if ((_vvv5[_i]%10)>1) { 
 //BA.debugLineNum = 380;BA.debugLine="If Box(Tetromino(i)-2).Tag<>7 And Not(IsTetromi";
if ((mostCurrent._vvv6[(int) (_vvv5[_i]-2)].getTag()).equals((Object)(7)) == false && anywheresoftware.b4a.keywords.Common.Not(_vvvvvv1((short) (_vvv5[_i]-2)))) { 
 //BA.debugLineNum = 381;BA.debugLine="Return False";
if (true) return anywheresoftware.b4a.keywords.Common.False;
 };
 }else {
 //BA.debugLineNum = 384;BA.debugLine="Return False";
if (true) return anywheresoftware.b4a.keywords.Common.False;
 };
 }
};
 //BA.debugLineNum = 387;BA.debugLine="Return True";
if (true) return anywheresoftware.b4a.keywords.Common.True;
 //BA.debugLineNum = 388;BA.debugLine="End Sub";
return false;
}
public static boolean  _vvvvvv3() throws Exception{
int _i = 0;
 //BA.debugLineNum = 416;BA.debugLine="Sub CanMoveRight() As Boolean";
 //BA.debugLineNum = 417;BA.debugLine="For i = 3 To 0 Step -1";
{
final int step1 = -1;
final int limit1 = (int) (0);
_i = (int) (3) ;
for (;_i >= limit1 ;_i = _i + step1 ) {
 //BA.debugLineNum = 418;BA.debugLine="If (Tetromino(i) Mod 10)<10-1 Then";
if ((_vvv5[_i]%10)<10-1) { 
 //BA.debugLineNum = 419;BA.debugLine="If Box(Tetromino(i)+1).Tag<>7 And Not(IsTetromi";
if ((mostCurrent._vvv6[(int) (_vvv5[_i]+1)].getTag()).equals((Object)(7)) == false && anywheresoftware.b4a.keywords.Common.Not(_vvvvvv1((short) (_vvv5[_i]+1)))) { 
 //BA.debugLineNum = 420;BA.debugLine="Return False";
if (true) return anywheresoftware.b4a.keywords.Common.False;
 };
 }else {
 //BA.debugLineNum = 423;BA.debugLine="Return False";
if (true) return anywheresoftware.b4a.keywords.Common.False;
 };
 }
};
 //BA.debugLineNum = 426;BA.debugLine="Return True";
if (true) return anywheresoftware.b4a.keywords.Common.True;
 //BA.debugLineNum = 427;BA.debugLine="End Sub";
return false;
}
public static boolean  _vvvvvv4() throws Exception{
int _i = 0;
 //BA.debugLineNum = 390;BA.debugLine="Sub CanMoveRightDouble() As Boolean";
 //BA.debugLineNum = 391;BA.debugLine="For i = 3 To 0 Step -1";
{
final int step1 = -1;
final int limit1 = (int) (0);
_i = (int) (3) ;
for (;_i >= limit1 ;_i = _i + step1 ) {
 //BA.debugLineNum = 392;BA.debugLine="If (Tetromino(i) Mod 10)<10-2 Then";
if ((_vvv5[_i]%10)<10-2) { 
 //BA.debugLineNum = 393;BA.debugLine="If Box(Tetromino(i)+2).Tag<>7 And Not(IsTetromi";
if ((mostCurrent._vvv6[(int) (_vvv5[_i]+2)].getTag()).equals((Object)(7)) == false && anywheresoftware.b4a.keywords.Common.Not(_vvvvvv1((short) (_vvv5[_i]+2)))) { 
 //BA.debugLineNum = 394;BA.debugLine="Return False";
if (true) return anywheresoftware.b4a.keywords.Common.False;
 };
 }else {
 //BA.debugLineNum = 397;BA.debugLine="Return False";
if (true) return anywheresoftware.b4a.keywords.Common.False;
 };
 }
};
 //BA.debugLineNum = 400;BA.debugLine="Return True";
if (true) return anywheresoftware.b4a.keywords.Common.True;
 //BA.debugLineNum = 401;BA.debugLine="End Sub";
return false;
}
public static String  _vvvvvv5() throws Exception{
int _i = 0;
 //BA.debugLineNum = 226;BA.debugLine="Sub ClearBoxes";
 //BA.debugLineNum = 227;BA.debugLine="For i=0 To 10*22-1";
{
final int step1 = 1;
final int limit1 = (int) (10*22-1);
_i = (int) (0) ;
for (;_i <= limit1 ;_i = _i + step1 ) {
 //BA.debugLineNum = 228;BA.debugLine="Box(i).Tag=7";
mostCurrent._vvv6[_i].setTag((Object)(7));
 //BA.debugLineNum = 230;BA.debugLine="Box(i).setbackgroundimage(color(Box(i).Tag))";
mostCurrent._vvv6[_i].SetBackgroundImageNew((android.graphics.Bitmap)(mostCurrent._vvv7[(int)(BA.ObjectToNumber(mostCurrent._vvv6[_i].getTag()))].getObject()));
 }
};
 //BA.debugLineNum = 232;BA.debugLine="ClearPreview";
_vvvvvv6();
 //BA.debugLineNum = 233;BA.debugLine="ClearHold";
_vvvvvv7();
 //BA.debugLineNum = 234;BA.debugLine="End Sub";
return "";
}
public static String  _vvvvvv7() throws Exception{
int _i = 0;
 //BA.debugLineNum = 243;BA.debugLine="Sub ClearHold";
 //BA.debugLineNum = 244;BA.debugLine="For i=0 To 16-1";
{
final int step1 = 1;
final int limit1 = (int) (16-1);
_i = (int) (0) ;
for (;_i <= limit1 ;_i = _i + step1 ) {
 //BA.debugLineNum = 246;BA.debugLine="HoldBox(i).setbackgroundimage(color(7))";
mostCurrent._vvvvvv0[_i].SetBackgroundImageNew((android.graphics.Bitmap)(mostCurrent._vvv7[(int) (7)].getObject()));
 }
};
 //BA.debugLineNum = 248;BA.debugLine="End Sub";
return "";
}
public static String  _vvvvvv6() throws Exception{
int _i = 0;
 //BA.debugLineNum = 236;BA.debugLine="Sub ClearPreview";
 //BA.debugLineNum = 237;BA.debugLine="For i=0 To 16-1";
{
final int step1 = 1;
final int limit1 = (int) (16-1);
_i = (int) (0) ;
for (;_i <= limit1 ;_i = _i + step1 ) {
 //BA.debugLineNum = 239;BA.debugLine="NextBox(i).setbackgroundimage(color(7))";
mostCurrent._vvvvvvv1[_i].SetBackgroundImageNew((android.graphics.Bitmap)(mostCurrent._vvv7[(int) (7)].getObject()));
 }
};
 //BA.debugLineNum = 241;BA.debugLine="End Sub";
return "";
}
public static String  _vvvvv4() throws Exception{
int _i = 0;
 //BA.debugLineNum = 204;BA.debugLine="Sub CreateBoxes";
 //BA.debugLineNum = 205;BA.debugLine="For i=0 To 10*22-1";
{
final int step1 = 1;
final int limit1 = (int) (10*22-1);
_i = (int) (0) ;
for (;_i <= limit1 ;_i = _i + step1 ) {
 //BA.debugLineNum = 206;BA.debugLine="Box(i).Initialize(\"\")";
mostCurrent._vvv6[_i].Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 207;BA.debugLine="Box(i).Tag=7";
mostCurrent._vvv6[_i].setTag((Object)(7));
 //BA.debugLineNum = 208;BA.debugLine="Box(i).setbackgroundimage( color(Box(i).Tag))";
mostCurrent._vvv6[_i].SetBackgroundImageNew((android.graphics.Bitmap)(mostCurrent._vvv7[(int)(BA.ObjectToNumber(mostCurrent._vvv6[_i].getTag()))].getObject()));
 //BA.debugLineNum = 209;BA.debugLine="stage.AddView(Box(i),(i Mod 10)*(stage.Width/10)";
mostCurrent._stage.AddView((android.view.View)(mostCurrent._vvv6[_i].getObject()),(int) ((_i%10)*(mostCurrent._stage.getWidth()/(double)10)),(int) (anywheresoftware.b4a.keywords.Common.Floor(_i/(double)10)*(mostCurrent._stage.getHeight()/(double)22)),(int) (mostCurrent._stage.getWidth()/(double)10),(int) (mostCurrent._stage.getHeight()/(double)22));
 }
};
 //BA.debugLineNum = 212;BA.debugLine="For i=0 To 16-1";
{
final int step7 = 1;
final int limit7 = (int) (16-1);
_i = (int) (0) ;
for (;_i <= limit7 ;_i = _i + step7 ) {
 //BA.debugLineNum = 213;BA.debugLine="NextBox(i).Initialize(\"\")";
mostCurrent._vvvvvvv1[_i].Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 214;BA.debugLine="preview.AddView(NextBox(i),5dip+(i Mod 4)*((prev";
mostCurrent._preview.AddView((android.view.View)(mostCurrent._vvvvvvv1[_i].getObject()),(int) (anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (5))+(_i%4)*((mostCurrent._preview.getWidth()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (5)))/(double)4)),(int) (anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (5))+anywheresoftware.b4a.keywords.Common.Floor(_i/(double)4)*((mostCurrent._preview.getHeight()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (5)))/(double)4)),(int) ((mostCurrent._preview.getWidth()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (5)))/(double)4),(int) ((mostCurrent._preview.getHeight()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (5)))/(double)4));
 //BA.debugLineNum = 215;BA.debugLine="HoldBox(i).Initialize(\"\")";
mostCurrent._vvvvvv0[_i].Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 216;BA.debugLine="holdpreview.AddView(HoldBox(i),5dip+(i Mod 4)*((";
mostCurrent._holdpreview.AddView((android.view.View)(mostCurrent._vvvvvv0[_i].getObject()),(int) (anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (5))+(_i%4)*((mostCurrent._holdpreview.getWidth()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (5)))/(double)4)),(int) (anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (5))+anywheresoftware.b4a.keywords.Common.Floor(_i/(double)4)*((mostCurrent._holdpreview.getHeight()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (5)))/(double)4)),(int) ((mostCurrent._holdpreview.getWidth()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (5)))/(double)4),(int) ((mostCurrent._holdpreview.getHeight()-anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (5)))/(double)4));
 }
};
 //BA.debugLineNum = 219;BA.debugLine="For i=0 To 3";
{
final int step13 = 1;
final int limit13 = (int) (3);
_i = (int) (0) ;
for (;_i <= limit13 ;_i = _i + step13 ) {
 //BA.debugLineNum = 220;BA.debugLine="RotateBox(i).Initialize(\"\")";
mostCurrent._vvv4[_i].Initialize(mostCurrent.activityBA,"");
 //BA.debugLineNum = 221;BA.debugLine="RotateBox(i).Visible=False";
mostCurrent._vvv4[_i].setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 222;BA.debugLine="stage.AddView(RotateBox(i),0,0,stage.Width/10,st";
mostCurrent._stage.AddView((android.view.View)(mostCurrent._vvv4[_i].getObject()),(int) (0),(int) (0),(int) (mostCurrent._stage.getWidth()/(double)10),(int) (mostCurrent._stage.getHeight()/(double)22));
 }
};
 //BA.debugLineNum = 224;BA.debugLine="End Sub";
return "";
}
public static String  _vvvvvvv2() throws Exception{
short _dot = (short)0;
 //BA.debugLineNum = 477;BA.debugLine="Sub CreateTetromino";
 //BA.debugLineNum = 478;BA.debugLine="Tetrofall=0";
_vvvv6 = (byte) (0);
 //BA.debugLineNum = 479;BA.debugLine="LandComplete=False";
_vvvv4 = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 480;BA.debugLine="TetrominoPhase=1";
_vvvvvvv3 = (byte) (1);
 //BA.debugLineNum = 482;BA.debugLine="GetNextTetromino";
_vvvvvvv4();
 //BA.debugLineNum = 484;BA.debugLine="Tetromino=GetNewMino(TetrominoColor,TetrominoPhas";
_vvv5 = _vvvvvvv5(_vvvvv6,_vvvvvvv3);
 //BA.debugLineNum = 486;BA.debugLine="For Each dot As Short In Tetromino";
{
final short[] group6 = _vvv5;
final int groupLen6 = group6.length
;int index6 = 0;
;
for (; index6 < groupLen6;index6++){
_dot = group6[index6];
 //BA.debugLineNum = 487;BA.debugLine="If dot>=0 Then";
if (_dot>=0) { 
 //BA.debugLineNum = 488;BA.debugLine="Box(dot).Visible=False";
mostCurrent._vvv6[(int) (_dot)].setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 489;BA.debugLine="Box(dot).Tag=TetrominoColor";
mostCurrent._vvv6[(int) (_dot)].setTag((Object)(_vvvvv6));
 //BA.debugLineNum = 490;BA.debugLine="Box(dot).setbackgroundimage(color(Box(dot).Tag)";
mostCurrent._vvv6[(int) (_dot)].SetBackgroundImageNew((android.graphics.Bitmap)(mostCurrent._vvv7[(int)(BA.ObjectToNumber(mostCurrent._vvv6[(int) (_dot)].getTag()))].getObject()));
 //BA.debugLineNum = 491;BA.debugLine="Box(dot).SetVisibleAnimated(500,True)";
mostCurrent._vvv6[(int) (_dot)].SetVisibleAnimated((int) (500),anywheresoftware.b4a.keywords.Common.True);
 };
 }
};
 //BA.debugLineNum = 495;BA.debugLine="If HoldLock Then UnlockHold";
if (_vvvvvvv6) { 
_vvvvvvv7();};
 //BA.debugLineNum = 497;BA.debugLine="stagetouch.Enabled=True";
mostCurrent._stagetouch.setEnabled(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 498;BA.debugLine="stagetouch.Visible=True";
mostCurrent._stagetouch.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 499;BA.debugLine="End Sub";
return "";
}
public static String  _vvvvvvv0() throws Exception{
int _j = 0;
 //BA.debugLineNum = 1072;BA.debugLine="Sub FallHeightNewMino";
 //BA.debugLineNum = 1074;BA.debugLine="For j=0 To 3";
{
final int step1 = 1;
final int limit1 = (int) (3);
_j = (int) (0) ;
for (;_j <= limit1 ;_j = _j + step1 ) {
 //BA.debugLineNum = 1075;BA.debugLine="NewMino(j)=NewMino(j)+(Tetrofall-1)*10";
_vvv0[_j] = (short) (_vvv0[_j]+(_vvvv6-1)*10);
 }
};
 //BA.debugLineNum = 1077;BA.debugLine="End Sub";
return "";
}
public static String  _vvvvvvvv1() throws Exception{
 //BA.debugLineNum = 271;BA.debugLine="Sub FallingDown";
 //BA.debugLineNum = 272;BA.debugLine="If Tetrofall=99 Then";
if (_vvvv6==99) { 
 //BA.debugLineNum = 273;BA.debugLine="CreateTetromino";
_vvvvvvv2();
 //BA.debugLineNum = 274;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 276;BA.debugLine="If Not(HasLanded) Then";
if (anywheresoftware.b4a.keywords.Common.Not(_vvvv2())) { 
 //BA.debugLineNum = 277;BA.debugLine="GravityFall";
_vvvv0();
 }else {
 //BA.debugLineNum = 279;BA.debugLine="PlaySound(soundthud)";
_vvvv3(_vvv2);
 //BA.debugLineNum = 280;BA.debugLine="LandComplete=True";
_vvvv4 = anywheresoftware.b4a.keywords.Common.True;
 //BA.debugLineNum = 281;BA.debugLine="TetroFade";
_vvvv5();
 //BA.debugLineNum = 282;BA.debugLine="Tetrofall=99";
_vvvv6 = (byte) (99);
 };
 //BA.debugLineNum = 284;BA.debugLine="End Sub";
return "";
}
public static String  _gameloop_tick() throws Exception{
 //BA.debugLineNum = 638;BA.debugLine="Sub GameLoop_Tick";
 //BA.debugLineNum = 639;BA.debugLine="FallingDown";
_vvvvvvvv1();
 //BA.debugLineNum = 640;BA.debugLine="LastTouch=0";
_vvvvvvvv2 = (long) (0);
 //BA.debugLineNum = 641;BA.debugLine="End Sub";
return "";
}
public static String  _vvvvvvvv3() throws Exception{
int _i = 0;
int _bestscore2 = 0;
 //BA.debugLineNum = 602;BA.debugLine="Sub GameOver";
 //BA.debugLineNum = 603;BA.debugLine="If AlreadyGameOver Then Return";
if (_vvvvvvvv4) { 
if (true) return "";};
 //BA.debugLineNum = 604;BA.debugLine="AlreadyGameOver=True";
_vvvvvvvv4 = anywheresoftware.b4a.keywords.Common.True;
 //BA.debugLineNum = 605;BA.debugLine="Timer.Enabled=False";
_v5.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 606;BA.debugLine="PlaySound(soundgameover)";
_vvvv3(_vv7);
 //BA.debugLineNum = 607;BA.debugLine="For i=0 To 22*10-1";
{
final int step5 = 1;
final int limit5 = (int) (22*10-1);
_i = (int) (0) ;
for (;_i <= limit5 ;_i = _i + step5 ) {
 //BA.debugLineNum = 608;BA.debugLine="DoEvents";
anywheresoftware.b4a.keywords.Common.DoEvents();
 //BA.debugLineNum = 609;BA.debugLine="If Box(i).Tag<>7 Then";
if ((mostCurrent._vvv6[_i].getTag()).equals((Object)(7)) == false) { 
 //BA.debugLineNum = 610;BA.debugLine="Box(i).setbackgroundimage(color(8))";
mostCurrent._vvv6[_i].SetBackgroundImageNew((android.graphics.Bitmap)(mostCurrent._vvv7[(int) (8)].getObject()));
 };
 }
};
 //BA.debugLineNum = 614;BA.debugLine="If KVS.ContainsKey(\"best\") Then";
if (_v7._containskey("best")) { 
 //BA.debugLineNum = 615;BA.debugLine="Dim bestscore2 As Int";
_bestscore2 = 0;
 //BA.debugLineNum = 616;BA.debugLine="bestscore2=KVS.Get(\"best\")";
_bestscore2 = (int)(BA.ObjectToNumber(_v7._get("best")));
 //BA.debugLineNum = 617;BA.debugLine="If bestscore2<ScoreCount Then";
if (_bestscore2<_vvvvvvvv5) { 
 //BA.debugLineNum = 618;BA.debugLine="PlaySound(soundexcellent)";
_vvvv3(_vvv1);
 //BA.debugLineNum = 619;BA.debugLine="NewMsgBox(\"🎖 A new high score! 🏆\"& CRLF & \"Co";
_vvvvvvvv6("🎖 A new high score! 🏆"+anywheresoftware.b4a.keywords.Common.CRLF+"Congrats!"+anywheresoftware.b4a.keywords.Common.CRLF+anywheresoftware.b4a.keywords.Common.CRLF+"Score : "+BA.NumberToString(_vvvvvvvv5),"Game over!",anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 620;BA.debugLine="ok.Tag=\"gameover\"";
mostCurrent._ok.setTag((Object)("gameover"));
 //BA.debugLineNum = 621;BA.debugLine="KVS.Put(\"best\",ScoreCount)";
_v7._put("best",(Object)(_vvvvvvvv5));
 //BA.debugLineNum = 622;BA.debugLine="best.Text=\"Best\" & CRLF & ScoreCount";
mostCurrent._best.setText(BA.ObjectToCharSequence("Best"+anywheresoftware.b4a.keywords.Common.CRLF+BA.NumberToString(_vvvvvvvv5)));
 //BA.debugLineNum = 623;BA.debugLine="bestscore.Text=\"Best: \" & ScoreCount";
mostCurrent._bestscore.setText(BA.ObjectToCharSequence("Best: "+BA.NumberToString(_vvvvvvvv5)));
 }else {
 //BA.debugLineNum = 625;BA.debugLine="NewMsgBox(\"Game over! 😢\" & CRLF & CRLF & \"Scor";
_vvvvvvvv6("Game over! 😢"+anywheresoftware.b4a.keywords.Common.CRLF+anywheresoftware.b4a.keywords.Common.CRLF+"Score : "+BA.NumberToString(_vvvvvvvv5),"Aww!",anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 626;BA.debugLine="ok.Tag=\"gameover\"";
mostCurrent._ok.setTag((Object)("gameover"));
 };
 }else {
 //BA.debugLineNum = 629;BA.debugLine="PlaySound(soundexcellent)";
_vvvv3(_vvv1);
 //BA.debugLineNum = 630;BA.debugLine="NewMsgBox(\"🎖 A new high score! 🏆\"& CRLF & \"Con";
_vvvvvvvv6("🎖 A new high score! 🏆"+anywheresoftware.b4a.keywords.Common.CRLF+"Congrats!"+anywheresoftware.b4a.keywords.Common.CRLF+anywheresoftware.b4a.keywords.Common.CRLF+"Score : "+BA.NumberToString(_vvvvvvvv5),"Game over!",anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 631;BA.debugLine="ok.Tag=\"loseprogress\"";
mostCurrent._ok.setTag((Object)("loseprogress"));
 //BA.debugLineNum = 632;BA.debugLine="KVS.Put(\"best\",ScoreCount)";
_v7._put("best",(Object)(_vvvvvvvv5));
 //BA.debugLineNum = 633;BA.debugLine="best.Text=\"Best\" & CRLF & ScoreCount";
mostCurrent._best.setText(BA.ObjectToCharSequence("Best"+anywheresoftware.b4a.keywords.Common.CRLF+BA.NumberToString(_vvvvvvvv5)));
 //BA.debugLineNum = 634;BA.debugLine="bestscore.Text=\"Best: \" & ScoreCount";
mostCurrent._bestscore.setText(BA.ObjectToCharSequence("Best: "+BA.NumberToString(_vvvvvvvv5)));
 };
 //BA.debugLineNum = 636;BA.debugLine="End Sub";
return "";
}
public static short[]  _vvvvvvv5(byte _color2,byte _phase) throws Exception{
 //BA.debugLineNum = 859;BA.debugLine="Sub GetNewMino(color2 As Byte,phase As Byte) As Sh";
 //BA.debugLineNum = 860;BA.debugLine="Dim NewMino() As Short";
_vvv0 = new short[(int) (0)];
;
 //BA.debugLineNum = 862;BA.debugLine="Select color2+1";
switch (BA.switchObjectToInt(_color2+1,1,2,3,4,5,6,7)) {
case 0: {
 //BA.debugLineNum = 864;BA.debugLine="Select phase";
switch (BA.switchObjectToInt(_phase,(byte) (4),(byte) (1),(byte) (2),(byte) (3))) {
case 0: {
 //BA.debugLineNum = 866;BA.debugLine="TetroCenter=3";
_vvvvvvvv7 = (byte) (3);
 //BA.debugLineNum = 867;BA.debugLine="NewMino=Array As Short(5,5+10,5+10*2,5+10*3)";
_vvv0 = new short[]{(short) (5),(short) (5+10),(short) (5+10*2),(short) (5+10*3)};
 break; }
case 1: {
 //BA.debugLineNum = 869;BA.debugLine="TetroCenter=2";
_vvvvvvvv7 = (byte) (2);
 //BA.debugLineNum = 870;BA.debugLine="NewMino=Array As Short(4+10,5+10,6+10,7+10)";
_vvv0 = new short[]{(short) (4+10),(short) (5+10),(short) (6+10),(short) (7+10)};
 break; }
case 2: {
 //BA.debugLineNum = 872;BA.debugLine="TetroCenter=2";
_vvvvvvvv7 = (byte) (2);
 //BA.debugLineNum = 873;BA.debugLine="NewMino=Array As Short(6,6+10,6+10*2,6+10*3)";
_vvv0 = new short[]{(short) (6),(short) (6+10),(short) (6+10*2),(short) (6+10*3)};
 break; }
case 3: {
 //BA.debugLineNum = 875;BA.debugLine="TetroCenter=3";
_vvvvvvvv7 = (byte) (3);
 //BA.debugLineNum = 876;BA.debugLine="NewMino=Array As Short(4+10*2,5+10*2,6+10*2,7";
_vvv0 = new short[]{(short) (4+10*2),(short) (5+10*2),(short) (6+10*2),(short) (7+10*2)};
 break; }
}
;
 break; }
case 1: {
 //BA.debugLineNum = 879;BA.debugLine="TetroCenter=1";
_vvvvvvvv7 = (byte) (1);
 //BA.debugLineNum = 880;BA.debugLine="NewMino=Array As Short(5,6,5+10,6+10)";
_vvv0 = new short[]{(short) (5),(short) (6),(short) (5+10),(short) (6+10)};
 break; }
case 2: {
 //BA.debugLineNum = 882;BA.debugLine="TetroCenter=2";
_vvvvvvvv7 = (byte) (2);
 //BA.debugLineNum = 883;BA.debugLine="Select phase";
switch (BA.switchObjectToInt(_phase,(byte) (2),(byte) (3),(byte) (4),(byte) (1))) {
case 0: {
 //BA.debugLineNum = 885;BA.debugLine="NewMino=Array As Short(4,4+10,4+10*2,5+10*2)";
_vvv0 = new short[]{(short) (4),(short) (4+10),(short) (4+10*2),(short) (5+10*2)};
 break; }
case 1: {
 //BA.debugLineNum = 887;BA.debugLine="NewMino=Array As Short(6,5,4,4+10)";
_vvv0 = new short[]{(short) (6),(short) (5),(short) (4),(short) (4+10)};
 break; }
case 2: {
 //BA.debugLineNum = 889;BA.debugLine="NewMino=Array As Short(5+10*2,5+10,5,4)";
_vvv0 = new short[]{(short) (5+10*2),(short) (5+10),(short) (5),(short) (4)};
 break; }
case 3: {
 //BA.debugLineNum = 891;BA.debugLine="NewMino=Array As Short(4+10,5+10,6+10,6)";
_vvv0 = new short[]{(short) (4+10),(short) (5+10),(short) (6+10),(short) (6)};
 break; }
}
;
 break; }
case 3: {
 //BA.debugLineNum = 894;BA.debugLine="TetroCenter=2";
_vvvvvvvv7 = (byte) (2);
 //BA.debugLineNum = 895;BA.debugLine="Select phase";
switch (BA.switchObjectToInt(_phase,(byte) (2),(byte) (3),(byte) (4),(byte) (1))) {
case 0: {
 //BA.debugLineNum = 897;BA.debugLine="NewMino=Array As Short(5,5+10,5+10*2,4+10*2)";
_vvv0 = new short[]{(short) (5),(short) (5+10),(short) (5+10*2),(short) (4+10*2)};
 break; }
case 1: {
 //BA.debugLineNum = 899;BA.debugLine="NewMino=Array As Short(6+10,5+10,4+10,4)";
_vvv0 = new short[]{(short) (6+10),(short) (5+10),(short) (4+10),(short) (4)};
 break; }
case 2: {
 //BA.debugLineNum = 901;BA.debugLine="NewMino=Array As Short(4+10*2,4+10,4,5)";
_vvv0 = new short[]{(short) (4+10*2),(short) (4+10),(short) (4),(short) (5)};
 break; }
case 3: {
 //BA.debugLineNum = 903;BA.debugLine="NewMino=Array As Short(4,5,6,6+10)";
_vvv0 = new short[]{(short) (4),(short) (5),(short) (6),(short) (6+10)};
 break; }
}
;
 break; }
case 4: {
 //BA.debugLineNum = 906;BA.debugLine="TetroCenter=1";
_vvvvvvvv7 = (byte) (1);
 //BA.debugLineNum = 907;BA.debugLine="Select phase";
switch (BA.switchObjectToInt(_phase,(byte) (3),(byte) (4),(byte) (1),(byte) (2))) {
case 0: {
 //BA.debugLineNum = 909;BA.debugLine="NewMino=Array As Short(5+10,4,5,6)";
_vvv0 = new short[]{(short) (5+10),(short) (4),(short) (5),(short) (6)};
 break; }
case 1: {
 //BA.debugLineNum = 911;BA.debugLine="NewMino=Array As Short(4+10,5,5+10,5+10*2)";
_vvv0 = new short[]{(short) (4+10),(short) (5),(short) (5+10),(short) (5+10*2)};
 break; }
case 2: {
 //BA.debugLineNum = 913;BA.debugLine="NewMino=Array As Short(5,4+10,5+10,6+10)";
_vvv0 = new short[]{(short) (5),(short) (4+10),(short) (5+10),(short) (6+10)};
 break; }
case 3: {
 //BA.debugLineNum = 915;BA.debugLine="NewMino=Array As Short(5+10,4,4+10,4+10*2)";
_vvv0 = new short[]{(short) (5+10),(short) (4),(short) (4+10),(short) (4+10*2)};
 break; }
}
;
 break; }
case 5: {
 //BA.debugLineNum = 918;BA.debugLine="TetroCenter=2";
_vvvvvvvv7 = (byte) (2);
 //BA.debugLineNum = 919;BA.debugLine="Select phase";
switch (BA.switchObjectToInt(_phase,(byte) (4),(byte) (1),(byte) (2),(byte) (3))) {
case 0: {
 //BA.debugLineNum = 921;BA.debugLine="NewMino=Array As Short(5+10*2,5+10,4+10,4)";
_vvv0 = new short[]{(short) (5+10*2),(short) (5+10),(short) (4+10),(short) (4)};
 break; }
case 1: {
 //BA.debugLineNum = 923;BA.debugLine="NewMino=Array As Short(4+10,5+10,5,6)";
_vvv0 = new short[]{(short) (4+10),(short) (5+10),(short) (5),(short) (6)};
 break; }
case 2: {
 //BA.debugLineNum = 925;BA.debugLine="NewMino=Array As Short(4,4+10,5+10,5+10*2)";
_vvv0 = new short[]{(short) (4),(short) (4+10),(short) (5+10),(short) (5+10*2)};
 break; }
case 3: {
 //BA.debugLineNum = 927;BA.debugLine="NewMino=Array As Short(6+10,5+10,5+10*2,4+10*";
_vvv0 = new short[]{(short) (6+10),(short) (5+10),(short) (5+10*2),(short) (4+10*2)};
 break; }
}
;
 break; }
case 6: {
 //BA.debugLineNum = 930;BA.debugLine="TetroCenter=3";
_vvvvvvvv7 = (byte) (3);
 //BA.debugLineNum = 931;BA.debugLine="Select phase";
switch (BA.switchObjectToInt(_phase,(byte) (4),(byte) (1),(byte) (2),(byte) (3))) {
case 0: {
 //BA.debugLineNum = 933;BA.debugLine="NewMino=Array As Short(4+10*2,4+10,5+10,5)";
_vvv0 = new short[]{(short) (4+10*2),(short) (4+10),(short) (5+10),(short) (5)};
 break; }
case 1: {
 //BA.debugLineNum = 935;BA.debugLine="NewMino=Array As Short(4,5,5+10,6+10)";
_vvv0 = new short[]{(short) (4),(short) (5),(short) (5+10),(short) (6+10)};
 break; }
case 2: {
 //BA.debugLineNum = 937;BA.debugLine="NewMino=Array As Short(5,5+10,4+10,4+10*2)";
_vvv0 = new short[]{(short) (5),(short) (5+10),(short) (4+10),(short) (4+10*2)};
 break; }
case 3: {
 //BA.debugLineNum = 939;BA.debugLine="NewMino=Array As Short(6+10*2,5+10*2,5+10,4+1";
_vvv0 = new short[]{(short) (6+10*2),(short) (5+10*2),(short) (5+10),(short) (4+10)};
 break; }
}
;
 break; }
default: {
 //BA.debugLineNum = 942;BA.debugLine="TetroCenter=1";
_vvvvvvvv7 = (byte) (1);
 //BA.debugLineNum = 943;BA.debugLine="NewMino=Array As Short(5,6,5+10,6+10)";
_vvv0 = new short[]{(short) (5),(short) (6),(short) (5+10),(short) (6+10)};
 break; }
}
;
 //BA.debugLineNum = 946;BA.debugLine="TetroCenter=TetroCenter-1";
_vvvvvvvv7 = (byte) (_vvvvvvvv7-1);
 //BA.debugLineNum = 947;BA.debugLine="Return NewMino";
if (true) return _vvv0;
 //BA.debugLineNum = 948;BA.debugLine="End Sub";
return null;
}
public static String  _vvvvvvv4() throws Exception{
 //BA.debugLineNum = 467;BA.debugLine="Sub GetNextTetromino";
 //BA.debugLineNum = 468;BA.debugLine="If RandomBag.Size=0 Then RandomizeBag";
if (mostCurrent._vvvvvvvv0.getSize()==0) { 
_vvvvvvvvv1();};
 //BA.debugLineNum = 470;BA.debugLine="TetrominoColor=NextPiece-1";
_vvvvv6 = (byte) (_vvvvvvvvv2-1);
 //BA.debugLineNum = 471;BA.debugLine="NextPiece=RandomBag.Get(0)";
_vvvvvvvvv2 = (byte)(BA.ObjectToNumber(mostCurrent._vvvvvvvv0.Get((int) (0))));
 //BA.debugLineNum = 472;BA.debugLine="RandomBag.RemoveAt(0)";
mostCurrent._vvvvvvvv0.RemoveAt((int) (0));
 //BA.debugLineNum = 474;BA.debugLine="UpdateNextBox(GetNewMino(NextPiece-1,TetrominoPha";
_vvvvvvvvv3(_vvvvvvv5((byte) (_vvvvvvvvv2-1),_vvvvvvv3));
 //BA.debugLineNum = 475;BA.debugLine="End Sub";
return "";
}
public static int  _vvvvvvvvv4(byte _x) throws Exception{
 //BA.debugLineNum = 250;BA.debugLine="Sub GetTetrominoColor(x As Byte) As Int";
 //BA.debugLineNum = 251;BA.debugLine="Select x";
switch (BA.switchObjectToInt(_x,(byte) (1),(byte) (2),(byte) (3),(byte) (4),(byte) (5),(byte) (6),(byte) (7))) {
case 0: {
 //BA.debugLineNum = 253;BA.debugLine="Return Colors.RGB(0,255,255)'cyan";
if (true) return anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (0),(int) (255),(int) (255));
 break; }
case 1: {
 //BA.debugLineNum = 255;BA.debugLine="Return Colors.RGB(255,255,0)'yellow";
if (true) return anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (255),(int) (255),(int) (0));
 break; }
case 2: {
 //BA.debugLineNum = 257;BA.debugLine="Return Colors.RGB(255,165,0)'orange";
if (true) return anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (255),(int) (165),(int) (0));
 break; }
case 3: {
 //BA.debugLineNum = 259;BA.debugLine="Return Colors.RGB(0,0,255)'blue";
if (true) return anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (0),(int) (0),(int) (255));
 break; }
case 4: {
 //BA.debugLineNum = 261;BA.debugLine="Return Colors.RGB(128,0,128)'purple";
if (true) return anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (128),(int) (0),(int) (128));
 break; }
case 5: {
 //BA.debugLineNum = 263;BA.debugLine="Return Colors.RGB(0,255,0)'green";
if (true) return anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (0),(int) (255),(int) (0));
 break; }
case 6: {
 //BA.debugLineNum = 265;BA.debugLine="Return Colors.RGB(255, 0, 0)'red";
if (true) return anywheresoftware.b4a.keywords.Common.Colors.RGB((int) (255),(int) (0),(int) (0));
 break; }
default: {
 //BA.debugLineNum = 267;BA.debugLine="Return Colors.Transparent";
if (true) return anywheresoftware.b4a.keywords.Common.Colors.Transparent;
 break; }
}
;
 //BA.debugLineNum = 269;BA.debugLine="End Sub";
return 0;
}
public static String  _globals() throws Exception{
 //BA.debugLineNum = 33;BA.debugLine="Sub Globals";
 //BA.debugLineNum = 37;BA.debugLine="Dim Target_FPS = 1 As Float";
_target_fps = (float) (1);
 //BA.debugLineNum = 38;BA.debugLine="Dim Delta_Time = 1 / Target_FPS As Float";
_delta_time = (float) (1/(double)_target_fps);
 //BA.debugLineNum = 40;BA.debugLine="Dim ScoreCount As Int=0";
_vvvvvvvv5 = (int) (0);
 //BA.debugLineNum = 41;BA.debugLine="Dim LandComplete As Boolean";
_vvvv4 = false;
 //BA.debugLineNum = 42;BA.debugLine="Dim HoldLock As Boolean";
_vvvvvvv6 = false;
 //BA.debugLineNum = 44;BA.debugLine="Private stagetouch As Panel";
mostCurrent._stagetouch = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 45;BA.debugLine="Dim StartX As Int";
_vvvvvvvvv5 = 0;
 //BA.debugLineNum = 46;BA.debugLine="Dim StartY As Int";
_vvvvvvvvv6 = 0;
 //BA.debugLineNum = 47;BA.debugLine="Dim StartX2 As Int";
_vvvvvvvvv7 = 0;
 //BA.debugLineNum = 48;BA.debugLine="Dim StartY2 As Int";
_vvvvvvvvv0 = 0;
 //BA.debugLineNum = 50;BA.debugLine="Private stage As Panel";
mostCurrent._stage = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 51;BA.debugLine="Dim Box(10*22) As Label";
mostCurrent._vvv6 = new anywheresoftware.b4a.objects.LabelWrapper[(int) (10*22)];
{
int d0 = mostCurrent._vvv6.length;
for (int i0 = 0;i0 < d0;i0++) {
mostCurrent._vvv6[i0] = new anywheresoftware.b4a.objects.LabelWrapper();
}
}
;
 //BA.debugLineNum = 52;BA.debugLine="Dim NextBox(4*4) As Label";
mostCurrent._vvvvvvv1 = new anywheresoftware.b4a.objects.LabelWrapper[(int) (4*4)];
{
int d0 = mostCurrent._vvvvvvv1.length;
for (int i0 = 0;i0 < d0;i0++) {
mostCurrent._vvvvvvv1[i0] = new anywheresoftware.b4a.objects.LabelWrapper();
}
}
;
 //BA.debugLineNum = 53;BA.debugLine="Dim HoldBox(4*4) As Label";
mostCurrent._vvvvvv0 = new anywheresoftware.b4a.objects.LabelWrapper[(int) (4*4)];
{
int d0 = mostCurrent._vvvvvv0.length;
for (int i0 = 0;i0 < d0;i0++) {
mostCurrent._vvvvvv0[i0] = new anywheresoftware.b4a.objects.LabelWrapper();
}
}
;
 //BA.debugLineNum = 54;BA.debugLine="Dim RotateBox(4) As Label";
mostCurrent._vvv4 = new anywheresoftware.b4a.objects.LabelWrapper[(int) (4)];
{
int d0 = mostCurrent._vvv4.length;
for (int i0 = 0;i0 < d0;i0++) {
mostCurrent._vvv4[i0] = new anywheresoftware.b4a.objects.LabelWrapper();
}
}
;
 //BA.debugLineNum = 56;BA.debugLine="Dim NextPiece As Byte=99";
_vvvvvvvvv2 = (byte) (99);
 //BA.debugLineNum = 57;BA.debugLine="Dim RandomBag As List";
mostCurrent._vvvvvvvv0 = new anywheresoftware.b4a.objects.collections.List();
 //BA.debugLineNum = 59;BA.debugLine="Dim HoldColor As Byte=99";
_vvvvvvvvvv1 = (byte) (99);
 //BA.debugLineNum = 60;BA.debugLine="Dim HoldPhase As Byte";
_vvvvvvvvvv2 = (byte)0;
 //BA.debugLineNum = 62;BA.debugLine="Dim HoldPiece(4) As Short";
_vvvvvvvvvv3 = new short[(int) (4)];
;
 //BA.debugLineNum = 63;BA.debugLine="Dim Tetromino(4) As Short";
_vvv5 = new short[(int) (4)];
;
 //BA.debugLineNum = 64;BA.debugLine="Dim NewMino(4) As Short";
_vvv0 = new short[(int) (4)];
;
 //BA.debugLineNum = 65;BA.debugLine="Dim tempColor As Byte";
_vvvv1 = (byte)0;
 //BA.debugLineNum = 67;BA.debugLine="Dim Tetrofall,TetroCenter As Byte";
_vvvv6 = (byte)0;
_vvvvvvvv7 = (byte)0;
 //BA.debugLineNum = 68;BA.debugLine="Dim TetrominoColor As Byte";
_vvvvv6 = (byte)0;
 //BA.debugLineNum = 69;BA.debugLine="Dim TetrominoPhase As Byte";
_vvvvvvv3 = (byte)0;
 //BA.debugLineNum = 70;BA.debugLine="Private home As Button";
mostCurrent._home = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 71;BA.debugLine="Private pause As Button";
mostCurrent._pause = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 73;BA.debugLine="Private preview As Panel";
mostCurrent._preview = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 74;BA.debugLine="Private best As Label";
mostCurrent._best = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 75;BA.debugLine="Private score As Label";
mostCurrent._score = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 77;BA.debugLine="Private play As Button";
mostCurrent._play = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 79;BA.debugLine="Dim menupanel As Panel";
mostCurrent._menupanel = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 80;BA.debugLine="Private Label2 As Label";
mostCurrent._label2 = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 81;BA.debugLine="Private aboutbutton As Button";
mostCurrent._aboutbutton = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 82;BA.debugLine="Private music As Button";
mostCurrent._music = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 83;BA.debugLine="Private ok As Button";
mostCurrent._ok = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 84;BA.debugLine="Private notok As Button";
mostCurrent._notok = new anywheresoftware.b4a.objects.ButtonWrapper();
 //BA.debugLineNum = 85;BA.debugLine="Private Label1 As Label";
mostCurrent._label1 = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 86;BA.debugLine="Private msgpanel As Panel";
mostCurrent._msgpanel = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 87;BA.debugLine="Private bestscore As Label";
mostCurrent._bestscore = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 88;BA.debugLine="Private banner As Label";
mostCurrent._banner = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 89;BA.debugLine="Private image As ImageView";
mostCurrent._image = new anywheresoftware.b4a.objects.ImageViewWrapper();
 //BA.debugLineNum = 91;BA.debugLine="Dim a(4) As Animation";
mostCurrent._vvvvv7 = new anywheresoftware.b4a.objects.AnimationWrapper[(int) (4)];
{
int d0 = mostCurrent._vvvvv7.length;
for (int i0 = 0;i0 < d0;i0++) {
mostCurrent._vvvvv7[i0] = new anywheresoftware.b4a.objects.AnimationWrapper();
}
}
;
 //BA.debugLineNum = 92;BA.debugLine="Private name As Label";
mostCurrent._name = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 93;BA.debugLine="Private title As Label";
mostCurrent._title = new anywheresoftware.b4a.objects.LabelWrapper();
 //BA.debugLineNum = 95;BA.debugLine="Dim color(9) As Bitmap";
mostCurrent._vvv7 = new anywheresoftware.b4a.objects.drawable.CanvasWrapper.BitmapWrapper[(int) (9)];
{
int d0 = mostCurrent._vvv7.length;
for (int i0 = 0;i0 < d0;i0++) {
mostCurrent._vvv7[i0] = new anywheresoftware.b4a.objects.drawable.CanvasWrapper.BitmapWrapper();
}
}
;
 //BA.debugLineNum = 97;BA.debugLine="Dim HighScoreAnnounced As Boolean";
_vvvvvvvvvv4 = false;
 //BA.debugLineNum = 98;BA.debugLine="Dim Countdowning As Boolean";
_vvvvvvvvvv5 = false;
 //BA.debugLineNum = 99;BA.debugLine="Dim AlreadyGameOver As Boolean";
_vvvvvvvv4 = false;
 //BA.debugLineNum = 100;BA.debugLine="Dim OKButtonTop,NotOKButtonTop As Int";
_vvvvv2 = 0;
_vvvvv3 = 0;
 //BA.debugLineNum = 101;BA.debugLine="Private holdpreview As Panel";
mostCurrent._holdpreview = new anywheresoftware.b4a.objects.PanelWrapper();
 //BA.debugLineNum = 103;BA.debugLine="Dim LastTouch As Long=0";
_vvvvvvvv2 = (long) (0);
 //BA.debugLineNum = 104;BA.debugLine="End Sub";
return "";
}
public static String  _vvvv0() throws Exception{
short _i = (short)0;
byte _count = (byte)0;
int _j = 0;
 //BA.debugLineNum = 286;BA.debugLine="Sub GravityFall";
 //BA.debugLineNum = 287;BA.debugLine="Dim i As Short";
_i = (short)0;
 //BA.debugLineNum = 288;BA.debugLine="Dim count As Byte=0";
_count = (byte) (0);
 //BA.debugLineNum = 289;BA.debugLine="Do Until count=4";
while (!(_count==4)) {
 //BA.debugLineNum = 290;BA.debugLine="For j=3 To 0 Step-1";
{
final int step4 = -1;
final int limit4 = (int) (0);
_j = (int) (3) ;
for (;_j >= limit4 ;_j = _j + step4 ) {
 //BA.debugLineNum = 291;BA.debugLine="i=Tetromino(j)";
_i = _vvv5[_j];
 //BA.debugLineNum = 292;BA.debugLine="If i<10*21 And i>=0 Then";
if (_i<10*21 && _i>=0) { 
 //BA.debugLineNum = 293;BA.debugLine="If Box(i+10).Tag=7  Then";
if ((mostCurrent._vvv6[(int) (_i+10)].getTag()).equals((Object)(7))) { 
 //BA.debugLineNum = 294;BA.debugLine="Box(i+10).Tag=Box(i).Tag";
mostCurrent._vvv6[(int) (_i+10)].setTag(mostCurrent._vvv6[(int) (_i)].getTag());
 //BA.debugLineNum = 295;BA.debugLine="Box(i+10).setbackgroundimage(color(Box(i+10).";
mostCurrent._vvv6[(int) (_i+10)].SetBackgroundImageNew((android.graphics.Bitmap)(mostCurrent._vvv7[(int)(BA.ObjectToNumber(mostCurrent._vvv6[(int) (_i+10)].getTag()))].getObject()));
 //BA.debugLineNum = 297;BA.debugLine="Box(i).Tag=7";
mostCurrent._vvv6[(int) (_i)].setTag((Object)(7));
 //BA.debugLineNum = 298;BA.debugLine="Box(i).setbackgroundimage(color(Box(i).Tag))";
mostCurrent._vvv6[(int) (_i)].SetBackgroundImageNew((android.graphics.Bitmap)(mostCurrent._vvv7[(int)(BA.ObjectToNumber(mostCurrent._vvv6[(int) (_i)].getTag()))].getObject()));
 //BA.debugLineNum = 299;BA.debugLine="count=count+1";
_count = (byte) (_count+1);
 };
 };
 }
};
 }
;
 //BA.debugLineNum = 304;BA.debugLine="For  j =0 To 3";
{
final int step17 = 1;
final int limit17 = (int) (3);
_j = (int) (0) ;
for (;_j <= limit17 ;_j = _j + step17 ) {
 //BA.debugLineNum = 305;BA.debugLine="Tetromino(j)=Tetromino(j)+10";
_vvv5[_j] = (short) (_vvv5[_j]+10);
 }
};
 //BA.debugLineNum = 307;BA.debugLine="Tetrofall=Tetrofall+1";
_vvvv6 = (byte) (_vvvv6+1);
 //BA.debugLineNum = 308;BA.debugLine="End Sub";
return "";
}
public static boolean  _vvvv2() throws Exception{
int _i = 0;
 //BA.debugLineNum = 341;BA.debugLine="Sub HasLanded() As Boolean";
 //BA.debugLineNum = 342;BA.debugLine="Try";
try { //BA.debugLineNum = 343;BA.debugLine="For i = 3 To 0 Step -1";
{
final int step2 = -1;
final int limit2 = (int) (0);
_i = (int) (3) ;
for (;_i >= limit2 ;_i = _i + step2 ) {
 //BA.debugLineNum = 344;BA.debugLine="If Tetromino(i)<10*21 Then";
if (_vvv5[_i]<10*21) { 
 //BA.debugLineNum = 345;BA.debugLine="If Box(Tetromino(i)+10).Tag<>7 And Not(IsTetrom";
if ((mostCurrent._vvv6[(int) (_vvv5[_i]+10)].getTag()).equals((Object)(7)) == false && anywheresoftware.b4a.keywords.Common.Not(_vvvvvv1((short) (_vvv5[_i]+10)))) { 
 //BA.debugLineNum = 346;BA.debugLine="Return True";
if (true) return anywheresoftware.b4a.keywords.Common.True;
 };
 }else {
 //BA.debugLineNum = 349;BA.debugLine="Return True";
if (true) return anywheresoftware.b4a.keywords.Common.True;
 };
 }
};
 //BA.debugLineNum = 352;BA.debugLine="Return False";
if (true) return anywheresoftware.b4a.keywords.Common.False;
 } 
       catch (Exception e13) {
			processBA.setLastException(e13); //BA.debugLineNum = 354;BA.debugLine="Log(LastException.message)";
anywheresoftware.b4a.keywords.Common.LogImpl("5983053",anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage(),0);
 //BA.debugLineNum = 355;BA.debugLine="Return False";
if (true) return anywheresoftware.b4a.keywords.Common.False;
 };
 //BA.debugLineNum = 357;BA.debugLine="End Sub";
return false;
}
public static boolean  _vvvv7() throws Exception{
int _i = 0;
 //BA.debugLineNum = 359;BA.debugLine="Sub HasNotYetLanded() As Boolean";
 //BA.debugLineNum = 360;BA.debugLine="Try";
try { //BA.debugLineNum = 361;BA.debugLine="For i = 3 To 0 Step -1";
{
final int step2 = -1;
final int limit2 = (int) (0);
_i = (int) (3) ;
for (;_i >= limit2 ;_i = _i + step2 ) {
 //BA.debugLineNum = 362;BA.debugLine="If Tetromino(i)<10*20 Then";
if (_vvv5[_i]<10*20) { 
 //BA.debugLineNum = 363;BA.debugLine="If Box(Tetromino(i)+20).Tag<>7 And Not(IsTetrom";
if ((mostCurrent._vvv6[(int) (_vvv5[_i]+20)].getTag()).equals((Object)(7)) == false && anywheresoftware.b4a.keywords.Common.Not(_vvvvvv1((short) (_vvv5[_i]+20)))) { 
 //BA.debugLineNum = 364;BA.debugLine="Return True";
if (true) return anywheresoftware.b4a.keywords.Common.True;
 };
 }else {
 //BA.debugLineNum = 367;BA.debugLine="Return True";
if (true) return anywheresoftware.b4a.keywords.Common.True;
 };
 }
};
 //BA.debugLineNum = 370;BA.debugLine="Return False";
if (true) return anywheresoftware.b4a.keywords.Common.False;
 } 
       catch (Exception e13) {
			processBA.setLastException(e13); //BA.debugLineNum = 372;BA.debugLine="Log(LastException.message)";
anywheresoftware.b4a.keywords.Common.LogImpl("51048589",anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage(),0);
 //BA.debugLineNum = 373;BA.debugLine="Return False";
if (true) return anywheresoftware.b4a.keywords.Common.False;
 };
 //BA.debugLineNum = 375;BA.debugLine="End Sub";
return false;
}
public static String  _help_click() throws Exception{
 //BA.debugLineNum = 1344;BA.debugLine="Sub help_Click";
 //BA.debugLineNum = 1345;BA.debugLine="PlaySound(soundbutton)";
_vvvv3(_vv0);
 //BA.debugLineNum = 1346;BA.debugLine="StartActivity(Instructions)";
anywheresoftware.b4a.keywords.Common.StartActivity(processBA,(Object)(mostCurrent._vvvvvvvvvv7.getObject()));
 //BA.debugLineNum = 1347;BA.debugLine="End Sub";
return "";
}
public static String  _vvvvvvvvvv0() throws Exception{
short _i = (short)0;
short[] _oldpiece = null;
byte _oldcolor = (byte)0;
byte _oldphase = (byte)0;
byte _oldtetrocenter = (byte)0;
int _j = 0;
byte _tempmod = (byte)0;
short _dot = (short)0;
 //BA.debugLineNum = 726;BA.debugLine="Sub HoldTetromino";
 //BA.debugLineNum = 727;BA.debugLine="If HoldLock Then Return";
if (_vvvvvvv6) { 
if (true) return "";};
 //BA.debugLineNum = 728;BA.debugLine="If LandComplete Then Return";
if (_vvvv4) { 
if (true) return "";};
 //BA.debugLineNum = 729;BA.debugLine="Timer.Enabled=False";
_v5.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 730;BA.debugLine="Dim i As Short";
_i = (short)0;
 //BA.debugLineNum = 731;BA.debugLine="Dim oldpiece() As Short=HoldPiece";
_oldpiece = _vvvvvvvvvv3;
 //BA.debugLineNum = 732;BA.debugLine="Dim oldcolor As Byte=HoldColor";
_oldcolor = _vvvvvvvvvv1;
 //BA.debugLineNum = 733;BA.debugLine="Dim oldphase As Byte=HoldPhase";
_oldphase = _vvvvvvvvvv2;
 //BA.debugLineNum = 734;BA.debugLine="Dim OldTetroCenter As Byte=TetroCenter";
_oldtetrocenter = _vvvvvvvv7;
 //BA.debugLineNum = 736;BA.debugLine="For j=0 To 3";
{
final int step9 = 1;
final int limit9 = (int) (3);
_j = (int) (0) ;
for (;_j <= limit9 ;_j = _j + step9 ) {
 //BA.debugLineNum = 737;BA.debugLine="i=Tetromino(j)";
_i = _vvv5[_j];
 //BA.debugLineNum = 738;BA.debugLine="If i>=0 Then";
if (_i>=0) { 
 //BA.debugLineNum = 739;BA.debugLine="Box(i).Visible=False";
mostCurrent._vvv6[(int) (_i)].setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 740;BA.debugLine="Box(i).Tag=7";
mostCurrent._vvv6[(int) (_i)].setTag((Object)(7));
 //BA.debugLineNum = 741;BA.debugLine="Box(i).setbackgroundimage(color(Box(i).Tag))";
mostCurrent._vvv6[(int) (_i)].SetBackgroundImageNew((android.graphics.Bitmap)(mostCurrent._vvv7[(int)(BA.ObjectToNumber(mostCurrent._vvv6[(int) (_i)].getTag()))].getObject()));
 //BA.debugLineNum = 742;BA.debugLine="Box(i).SetVisibleAnimated(500,True)";
mostCurrent._vvv6[(int) (_i)].SetVisibleAnimated((int) (500),anywheresoftware.b4a.keywords.Common.True);
 };
 }
};
 //BA.debugLineNum = 746;BA.debugLine="If HoldColor=99 Then";
if (_vvvvvvvvvv1==99) { 
 //BA.debugLineNum = 747;BA.debugLine="HoldPiece=Tetromino";
_vvvvvvvvvv3 = _vvv5;
 //BA.debugLineNum = 748;BA.debugLine="HoldColor=TetrominoColor";
_vvvvvvvvvv1 = _vvvvv6;
 //BA.debugLineNum = 749;BA.debugLine="HoldPhase=TetrominoPhase";
_vvvvvvvvvv2 = _vvvvvvv3;
 //BA.debugLineNum = 750;BA.debugLine="GetNextTetromino";
_vvvvvvv4();
 }else {
 //BA.debugLineNum = 752;BA.debugLine="HoldPiece=Tetromino";
_vvvvvvvvvv3 = _vvv5;
 //BA.debugLineNum = 753;BA.debugLine="HoldColor=TetrominoColor";
_vvvvvvvvvv1 = _vvvvv6;
 //BA.debugLineNum = 754;BA.debugLine="HoldPhase=TetrominoPhase";
_vvvvvvvvvv2 = _vvvvvvv3;
 //BA.debugLineNum = 755;BA.debugLine="TetrominoColor=oldcolor";
_vvvvv6 = _oldcolor;
 //BA.debugLineNum = 756;BA.debugLine="TetrominoPhase=oldphase";
_vvvvvvv3 = _oldphase;
 };
 //BA.debugLineNum = 759;BA.debugLine="NewMino=GetNewMino(TetrominoColor,TetrominoPhase)";
_vvv0 = _vvvvvvv5(_vvvvv6,_vvvvvvv3);
 //BA.debugLineNum = 760;BA.debugLine="FallHeightNewMino";
_vvvvvvv0();
 //BA.debugLineNum = 761;BA.debugLine="SlideNewMino(OldTetroCenter)";
_vvvvvvvvvvv1(_oldtetrocenter);
 //BA.debugLineNum = 762;BA.debugLine="KickNewMino";
_vvvvvvvvvvv2();
 //BA.debugLineNum = 763;BA.debugLine="Tetromino=NewMino";
_vvv5 = _vvv0;
 //BA.debugLineNum = 766;BA.debugLine="For j=0 To 3";
{
final int step35 = 1;
final int limit35 = (int) (3);
_j = (int) (0) ;
for (;_j <= limit35 ;_j = _j + step35 ) {
 //BA.debugLineNum = 767;BA.debugLine="If NewMino(j)>220 Or Not(Box(NewMino(j)).tag=7)";
if (_vvv0[_j]>220 || anywheresoftware.b4a.keywords.Common.Not((mostCurrent._vvv6[(int) (_vvv0[_j])].getTag()).equals((Object)(7)))) { 
 //BA.debugLineNum = 768;BA.debugLine="ToastMessageShow(\"Hold-swap cancelled!\",False)";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Hold-swap cancelled!"),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 769;BA.debugLine="Tetromino=HoldPiece";
_vvv5 = _vvvvvvvvvv3;
 //BA.debugLineNum = 770;BA.debugLine="TetrominoColor=HoldColor";
_vvvvv6 = _vvvvvvvvvv1;
 //BA.debugLineNum = 771;BA.debugLine="TetrominoPhase=HoldPhase";
_vvvvvvv3 = _vvvvvvvvvv2;
 //BA.debugLineNum = 772;BA.debugLine="HoldPhase=oldphase";
_vvvvvvvvvv2 = _oldphase;
 //BA.debugLineNum = 773;BA.debugLine="HoldColor=oldcolor";
_vvvvvvvvvv1 = _oldcolor;
 //BA.debugLineNum = 774;BA.debugLine="HoldPiece=oldpiece";
_vvvvvvvvvv3 = _oldpiece;
 //BA.debugLineNum = 775;BA.debugLine="For j=0 To 3";
{
final int step44 = 1;
final int limit44 = (int) (3);
_j = (int) (0) ;
for (;_j <= limit44 ;_j = _j + step44 ) {
 //BA.debugLineNum = 776;BA.debugLine="Box(Tetromino(j)).Tag=TetrominoColor";
mostCurrent._vvv6[(int) (_vvv5[_j])].setTag((Object)(_vvvvv6));
 //BA.debugLineNum = 777;BA.debugLine="Box(Tetromino(j)).setbackgroundimage(Box(Tetro";
mostCurrent._vvv6[(int) (_vvv5[_j])].SetBackgroundImageNew((android.graphics.Bitmap)(mostCurrent._vvv6[(int) (_vvv5[_j])].getTag()));
 }
};
 //BA.debugLineNum = 779;BA.debugLine="Timer.Enabled=True";
_v5.setEnabled(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 780;BA.debugLine="Return";
if (true) return "";
 };
 }
};
 //BA.debugLineNum = 785;BA.debugLine="For j =3 To 0 Step-1";
{
final int step52 = -1;
final int limit52 = (int) (0);
_j = (int) (3) ;
for (;_j >= limit52 ;_j = _j + step52 ) {
 //BA.debugLineNum = 786;BA.debugLine="i=Tetromino(j)";
_i = _vvv5[_j];
 //BA.debugLineNum = 787;BA.debugLine="If i>=0 Then";
if (_i>=0) { 
 //BA.debugLineNum = 788;BA.debugLine="Box(i).Tag=TetrominoColor";
mostCurrent._vvv6[(int) (_i)].setTag((Object)(_vvvvv6));
 //BA.debugLineNum = 789;BA.debugLine="Box(i).setbackgroundimage(color(Box(i).Tag))";
mostCurrent._vvv6[(int) (_i)].SetBackgroundImageNew((android.graphics.Bitmap)(mostCurrent._vvv7[(int)(BA.ObjectToNumber(mostCurrent._vvv6[(int) (_i)].getTag()))].getObject()));
 };
 }
};
 //BA.debugLineNum = 793;BA.debugLine="ClearHold";
_vvvvvv7();
 //BA.debugLineNum = 794;BA.debugLine="Dim tempmod As Byte";
_tempmod = (byte)0;
 //BA.debugLineNum = 795;BA.debugLine="For Each dot As Short In GetNewMino(HoldColor,Hol";
{
final short[] group61 = _vvvvvvv5(_vvvvvvvvvv1,_vvvvvvvvvv2);
final int groupLen61 = group61.length
;int index61 = 0;
;
for (; index61 < groupLen61;index61++){
_dot = group61[index61];
 //BA.debugLineNum = 796;BA.debugLine="tempmod=(dot Mod 10)+(Floor(dot/10)-1)*4";
_tempmod = (byte) ((_dot%10)+(anywheresoftware.b4a.keywords.Common.Floor(_dot/(double)10)-1)*4);
 //BA.debugLineNum = 797;BA.debugLine="If tempmod>16 Then";
if (_tempmod>16) { 
 //BA.debugLineNum = 798;BA.debugLine="Log(tempmod)";
anywheresoftware.b4a.keywords.Common.LogImpl("52097224",BA.NumberToString(_tempmod),0);
 }else {
 //BA.debugLineNum = 800;BA.debugLine="HoldBox(tempmod).Visible=False";
mostCurrent._vvvvvv0[(int) (_tempmod)].setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 801;BA.debugLine="HoldBox(tempmod).setbackgroundimage(color(8))";
mostCurrent._vvvvvv0[(int) (_tempmod)].SetBackgroundImageNew((android.graphics.Bitmap)(mostCurrent._vvv7[(int) (8)].getObject()));
 //BA.debugLineNum = 802;BA.debugLine="HoldBox(tempmod).SetVisibleAnimated(500,True)";
mostCurrent._vvvvvv0[(int) (_tempmod)].SetVisibleAnimated((int) (500),anywheresoftware.b4a.keywords.Common.True);
 };
 }
};
 //BA.debugLineNum = 805;BA.debugLine="HoldLock=True";
_vvvvvvv6 = anywheresoftware.b4a.keywords.Common.True;
 //BA.debugLineNum = 806;BA.debugLine="Timer.Enabled=True";
_v5.setEnabled(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 807;BA.debugLine="End Sub";
return "";
}
public static String  _home_click() throws Exception{
 //BA.debugLineNum = 1197;BA.debugLine="Sub home_Click";
 //BA.debugLineNum = 1198;BA.debugLine="If Countdowning Then Return";
if (_vvvvvvvvvv5) { 
if (true) return "";};
 //BA.debugLineNum = 1199;BA.debugLine="PlaySound(soundbutton)";
_vvvv3(_vv0);
 //BA.debugLineNum = 1200;BA.debugLine="Timer.Enabled=False";
_v5.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1201;BA.debugLine="pause.text=\"\"";
mostCurrent._pause.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 1202;BA.debugLine="ok.Tag=\"loseprogress\"";
mostCurrent._ok.setTag((Object)("loseprogress"));
 //BA.debugLineNum = 1203;BA.debugLine="NewMsgBox(\"Your progress will be lost!\", \"Leaving";
_vvvvvvvv6("Your progress will be lost!","Leaving?",anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 1204;BA.debugLine="End Sub";
return "";
}
public static boolean  _vvvvvv1(short _x) throws Exception{
short _i = (short)0;
 //BA.debugLineNum = 332;BA.debugLine="Sub IsTetromino(x As Short) As Boolean";
 //BA.debugLineNum = 333;BA.debugLine="For Each i As Short In Tetromino";
{
final short[] group1 = _vvv5;
final int groupLen1 = group1.length
;int index1 = 0;
;
for (; index1 < groupLen1;index1++){
_i = group1[index1];
 //BA.debugLineNum = 334;BA.debugLine="If i=x Then";
if (_i==_x) { 
 //BA.debugLineNum = 335;BA.debugLine="Return True";
if (true) return anywheresoftware.b4a.keywords.Common.True;
 };
 }
};
 //BA.debugLineNum = 338;BA.debugLine="Return False";
if (true) return anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 339;BA.debugLine="End Sub";
return false;
}
public static String  _vvvvvvvvvvv2() throws Exception{
int _j = 0;
 //BA.debugLineNum = 1095;BA.debugLine="Sub KickNewMino";
 //BA.debugLineNum = 1097;BA.debugLine="If NewMino(TetroCenter)Mod 10=9 Then";
if (_vvv0[(int) (_vvvvvvvv7)]%10==9) { 
 //BA.debugLineNum = 1098;BA.debugLine="For j=0 To 3";
{
final int step2 = 1;
final int limit2 = (int) (3);
_j = (int) (0) ;
for (;_j <= limit2 ;_j = _j + step2 ) {
 //BA.debugLineNum = 1099;BA.debugLine="NewMino(j)=NewMino(j)-1";
_vvv0[_j] = (short) (_vvv0[_j]-1);
 }
};
 //BA.debugLineNum = 1101;BA.debugLine="Log(\"kicked left 1\")";
anywheresoftware.b4a.keywords.Common.LogImpl("52686982","kicked left 1",0);
 }else if(_vvv0[(int) (_vvvvvvvv7)]%10==0) { 
 //BA.debugLineNum = 1103;BA.debugLine="For j=0 To 3";
{
final int step7 = 1;
final int limit7 = (int) (3);
_j = (int) (0) ;
for (;_j <= limit7 ;_j = _j + step7 ) {
 //BA.debugLineNum = 1104;BA.debugLine="NewMino(j)=NewMino(j)+1";
_vvv0[_j] = (short) (_vvv0[_j]+1);
 }
};
 //BA.debugLineNum = 1106;BA.debugLine="Log(\"kicked right 1\")";
anywheresoftware.b4a.keywords.Common.LogImpl("52686987","kicked right 1",0);
 }else if(_vvv0[(int) (_vvvvvvvv7)]>=10*20) { 
 //BA.debugLineNum = 1108;BA.debugLine="For j=0 To 3";
{
final int step12 = 1;
final int limit12 = (int) (3);
_j = (int) (0) ;
for (;_j <= limit12 ;_j = _j + step12 ) {
 //BA.debugLineNum = 1109;BA.debugLine="NewMino(j)=NewMino(j)-10";
_vvv0[_j] = (short) (_vvv0[_j]-10);
 }
};
 //BA.debugLineNum = 1111;BA.debugLine="Log(\"kicked up 1\")";
anywheresoftware.b4a.keywords.Common.LogImpl("52686992","kicked up 1",0);
 }else if(_vvv0[(int) (_vvvvvvvv7)]<10) { 
 //BA.debugLineNum = 1113;BA.debugLine="For j=0 To 3";
{
final int step17 = 1;
final int limit17 = (int) (3);
_j = (int) (0) ;
for (;_j <= limit17 ;_j = _j + step17 ) {
 //BA.debugLineNum = 1114;BA.debugLine="NewMino(j)=NewMino(j)+10";
_vvv0[_j] = (short) (_vvv0[_j]+10);
 }
};
 //BA.debugLineNum = 1116;BA.debugLine="Log(\"kicked down 1\")";
anywheresoftware.b4a.keywords.Common.LogImpl("52686997","kicked down 1",0);
 };
 //BA.debugLineNum = 1120;BA.debugLine="If TetrominoColor=0 Then";
if (_vvvvv6==0) { 
 //BA.debugLineNum = 1121;BA.debugLine="If NewMino(TetroCenter)Mod 10=8 And (TetrominoPh";
if (_vvv0[(int) (_vvvvvvvv7)]%10==8 && (_vvvvvvv3==1 || _vvvvvvv3==2)) { 
 //BA.debugLineNum = 1122;BA.debugLine="For j=0 To 3";
{
final int step24 = 1;
final int limit24 = (int) (3);
_j = (int) (0) ;
for (;_j <= limit24 ;_j = _j + step24 ) {
 //BA.debugLineNum = 1123;BA.debugLine="NewMino(j)=NewMino(j)-1";
_vvv0[_j] = (short) (_vvv0[_j]-1);
 }
};
 //BA.debugLineNum = 1125;BA.debugLine="Log(\"kicked stick left 1\")";
anywheresoftware.b4a.keywords.Common.LogImpl("52687006","kicked stick left 1",0);
 }else if(_vvv0[(int) (_vvvvvvvv7)]%10==1 && (_vvvvvvv3==3 || _vvvvvvv3==4)) { 
 //BA.debugLineNum = 1127;BA.debugLine="For j=0 To 3";
{
final int step29 = 1;
final int limit29 = (int) (3);
_j = (int) (0) ;
for (;_j <= limit29 ;_j = _j + step29 ) {
 //BA.debugLineNum = 1128;BA.debugLine="NewMino(j)=NewMino(j)+1";
_vvv0[_j] = (short) (_vvv0[_j]+1);
 }
};
 //BA.debugLineNum = 1130;BA.debugLine="Log(\"kicked stick right 1\")";
anywheresoftware.b4a.keywords.Common.LogImpl("52687011","kicked stick right 1",0);
 }else if(_vvv0[(int) (_vvvvvvvv7)]>=10*21) { 
 //BA.debugLineNum = 1132;BA.debugLine="For j=0 To 3";
{
final int step34 = 1;
final int limit34 = (int) (3);
_j = (int) (0) ;
for (;_j <= limit34 ;_j = _j + step34 ) {
 //BA.debugLineNum = 1133;BA.debugLine="NewMino(j)=NewMino(j)-10";
_vvv0[_j] = (short) (_vvv0[_j]-10);
 }
};
 //BA.debugLineNum = 1135;BA.debugLine="Log(\"kicked stick up 1\")";
anywheresoftware.b4a.keywords.Common.LogImpl("52687016","kicked stick up 1",0);
 }else if(_vvv0[(int) (_vvvvvvvv7)]<10) { 
 //BA.debugLineNum = 1137;BA.debugLine="For j=0 To 3";
{
final int step39 = 1;
final int limit39 = (int) (3);
_j = (int) (0) ;
for (;_j <= limit39 ;_j = _j + step39 ) {
 //BA.debugLineNum = 1138;BA.debugLine="NewMino(j)=NewMino(j)+10";
_vvv0[_j] = (short) (_vvv0[_j]+10);
 }
};
 //BA.debugLineNum = 1140;BA.debugLine="Log(\"kicked down 1\")";
anywheresoftware.b4a.keywords.Common.LogImpl("52687021","kicked down 1",0);
 };
 };
 //BA.debugLineNum = 1143;BA.debugLine="End Sub";
return "";
}
public static String  _music_click() throws Exception{
 //BA.debugLineNum = 1228;BA.debugLine="Sub music_Click";
 //BA.debugLineNum = 1229;BA.debugLine="If music.Text=\"\" Then";
if ((mostCurrent._music.getText()).equals("")) { 
 //BA.debugLineNum = 1230;BA.debugLine="MusicSwitch=False";
_vv2 = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 1231;BA.debugLine="music.Text=\"\"";
mostCurrent._music.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 1232;BA.debugLine="audio.Pause";
_v0.Pause();
 //BA.debugLineNum = 1233;BA.debugLine="KVS.Put(\"music\",False)";
_v7._put("music",(Object)(anywheresoftware.b4a.keywords.Common.False));
 }else {
 //BA.debugLineNum = 1235;BA.debugLine="sound.Play(soundbutton,1,1,1,0,1)";
_vv1.Play(_vv0,(float) (1),(float) (1),(int) (1),(int) (0),(float) (1));
 //BA.debugLineNum = 1236;BA.debugLine="music.Text=\"\"";
mostCurrent._music.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 1237;BA.debugLine="MusicSwitch=True";
_vv2 = anywheresoftware.b4a.keywords.Common.True;
 //BA.debugLineNum = 1238;BA.debugLine="audio.Play";
_v0.Play();
 //BA.debugLineNum = 1239;BA.debugLine="KVS.Put(\"music\",True)";
_v7._put("music",(Object)(anywheresoftware.b4a.keywords.Common.True));
 };
 //BA.debugLineNum = 1241;BA.debugLine="End Sub";
return "";
}
public static String  _vvvvvvvv6(String _content,String _title2,boolean _cancel) throws Exception{
 //BA.debugLineNum = 1292;BA.debugLine="Sub NewMsgBox(content As String, title2 As String,";
 //BA.debugLineNum = 1293;BA.debugLine="pause.SetVisibleAnimated(100,False)";
mostCurrent._pause.SetVisibleAnimated((int) (100),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1294;BA.debugLine="home.SetVisibleAnimated(100,False)";
mostCurrent._home.SetVisibleAnimated((int) (100),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1296;BA.debugLine="msgpanel.SetVisibleAnimated(100,True)";
mostCurrent._msgpanel.SetVisibleAnimated((int) (100),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 1297;BA.debugLine="msgpanel.BringToFront";
mostCurrent._msgpanel.BringToFront();
 //BA.debugLineNum = 1299;BA.debugLine="Label1.Text=content";
mostCurrent._label1.setText(BA.ObjectToCharSequence(_content));
 //BA.debugLineNum = 1300;BA.debugLine="Label2.Text=title2";
mostCurrent._label2.setText(BA.ObjectToCharSequence(_title2));
 //BA.debugLineNum = 1302;BA.debugLine="ok.Visible=False";
mostCurrent._ok.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1303;BA.debugLine="notok.Visible=False";
mostCurrent._notok.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1305;BA.debugLine="If ok.Tag=\"loseprogress\" Then";
if ((mostCurrent._ok.getTag()).equals((Object)("loseprogress"))) { 
 //BA.debugLineNum = 1306;BA.debugLine="ok.Top=NotOKButtonTop";
mostCurrent._ok.setTop(_vvvvv3);
 //BA.debugLineNum = 1307;BA.debugLine="notok.Top=OKButtonTop";
mostCurrent._notok.setTop(_vvvvv2);
 }else {
 //BA.debugLineNum = 1309;BA.debugLine="ok.Top=OKButtonTop";
mostCurrent._ok.setTop(_vvvvv2);
 //BA.debugLineNum = 1310;BA.debugLine="notok.Top=NotOKButtonTop";
mostCurrent._notok.setTop(_vvvvv3);
 };
 //BA.debugLineNum = 1313;BA.debugLine="ok.SetVisibleAnimated(100,True)";
mostCurrent._ok.SetVisibleAnimated((int) (100),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 1314;BA.debugLine="notok.SetVisibleAnimated(100,cancel)";
mostCurrent._notok.SetVisibleAnimated((int) (100),_cancel);
 //BA.debugLineNum = 1315;BA.debugLine="End Sub";
return "";
}
public static String  _notok_click() throws Exception{
boolean _temp = false;
 //BA.debugLineNum = 1250;BA.debugLine="Sub notok_Click";
 //BA.debugLineNum = 1251;BA.debugLine="PlaySound(soundbutton)";
_vvvv3(_vv0);
 //BA.debugLineNum = 1252;BA.debugLine="If ok.Tag=\"loseprogress\" Then";
if ((mostCurrent._ok.getTag()).equals((Object)("loseprogress"))) { 
 //BA.debugLineNum = 1253;BA.debugLine="msgpanel.SetVisibleAnimated(100,False)";
mostCurrent._msgpanel.SetVisibleAnimated((int) (100),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1254;BA.debugLine="pause.SetVisibleAnimated(100,True)";
mostCurrent._pause.SetVisibleAnimated((int) (100),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 1255;BA.debugLine="home.SetVisibleAnimated(100,True)";
mostCurrent._home.SetVisibleAnimated((int) (100),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 1256;BA.debugLine="Dim temp As Boolean=MusicSwitch";
_temp = _vv2;
 //BA.debugLineNum = 1257;BA.debugLine="MusicSwitch=False";
_vv2 = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 1258;BA.debugLine="Timer.Enabled=False";
_v5.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1259;BA.debugLine="stagetouch.Enabled=False";
mostCurrent._stagetouch.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1260;BA.debugLine="pause_Click";
_pause_click();
 //BA.debugLineNum = 1261;BA.debugLine="MusicSwitch=temp";
_vv2 = _temp;
 }else if((mostCurrent._ok.getTag()).equals((Object)("pause"))) { 
 //BA.debugLineNum = 1263;BA.debugLine="ok.Tag=\"loseprogress\"";
mostCurrent._ok.setTag((Object)("loseprogress"));
 //BA.debugLineNum = 1264;BA.debugLine="NewMsgBox(\"Your progress will be lost!\", \"Leavin";
_vvvvvvvv6("Your progress will be lost!","Leaving?",anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 1265;BA.debugLine="Return";
if (true) return "";
 };
 //BA.debugLineNum = 1267;BA.debugLine="ok.Tag=\"\"";
mostCurrent._ok.setTag((Object)(""));
 //BA.debugLineNum = 1268;BA.debugLine="End Sub";
return "";
}
public static String  _ok_click() throws Exception{
boolean _temp2 = false;
 //BA.debugLineNum = 1270;BA.debugLine="Sub ok_Click";
 //BA.debugLineNum = 1271;BA.debugLine="PlaySound(soundbutton)";
_vvvv3(_vv0);
 //BA.debugLineNum = 1272;BA.debugLine="msgpanel.SetVisibleAnimated(100,False)";
mostCurrent._msgpanel.SetVisibleAnimated((int) (100),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1273;BA.debugLine="If ok.tag=\"loseprogress\" Or ok.Tag=\"gameover\"  Th";
if ((mostCurrent._ok.getTag()).equals((Object)("loseprogress")) || (mostCurrent._ok.getTag()).equals((Object)("gameover"))) { 
 //BA.debugLineNum = 1274;BA.debugLine="menupanel.SetVisibleAnimated(100,True)";
mostCurrent._menupanel.SetVisibleAnimated((int) (100),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 1275;BA.debugLine="AniTimer.Enabled=True";
_v6.setEnabled(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 1276;BA.debugLine="pause.SetVisibleAnimated(100,False)";
mostCurrent._pause.SetVisibleAnimated((int) (100),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1277;BA.debugLine="home.SetVisibleAnimated(100,False)";
mostCurrent._home.SetVisibleAnimated((int) (100),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1278;BA.debugLine="pause.SetVisibleAnimated(100,False)";
mostCurrent._pause.SetVisibleAnimated((int) (100),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1279;BA.debugLine="stagetouch.Visible=False";
mostCurrent._stagetouch.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1280;BA.debugLine="Timer.Enabled=False";
_v5.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 }else if((mostCurrent._ok.getTag()).equals((Object)("pause"))) { 
 //BA.debugLineNum = 1282;BA.debugLine="pause.SetVisibleAnimated(100,True)";
mostCurrent._pause.SetVisibleAnimated((int) (100),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 1283;BA.debugLine="home.SetVisibleAnimated(100,True)";
mostCurrent._home.SetVisibleAnimated((int) (100),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 1284;BA.debugLine="Dim temp2 As Boolean=MusicSwitch";
_temp2 = _vv2;
 //BA.debugLineNum = 1285;BA.debugLine="MusicSwitch=False";
_vv2 = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 1286;BA.debugLine="pause_Click";
_pause_click();
 //BA.debugLineNum = 1287;BA.debugLine="MusicSwitch=temp2";
_vv2 = _temp2;
 };
 //BA.debugLineNum = 1289;BA.debugLine="ok.Tag=\"\"";
mostCurrent._ok.setTag((Object)(""));
 //BA.debugLineNum = 1290;BA.debugLine="End Sub";
return "";
}
public static void  _pause_click() throws Exception{
ResumableSub_pause_Click rsub = new ResumableSub_pause_Click(null);
rsub.resume(processBA, null);
}
public static class ResumableSub_pause_Click extends BA.ResumableSub {
public ResumableSub_pause_Click(com.soham.tetris.main parent) {
this.parent = parent;
}
com.soham.tetris.main parent;

@Override
public void resume(BA ba, Object[] result) throws Exception{

    while (true) {
        switch (state) {
            case -1:
return;

case 0:
//C
this.state = 1;
 //BA.debugLineNum = 1154;BA.debugLine="If Countdowning Then Return";
if (true) break;

case 1:
//if
this.state = 6;
if (parent._vvvvvvvvvv5) { 
this.state = 3;
;}if (true) break;

case 3:
//C
this.state = 6;
if (true) return ;
if (true) break;

case 6:
//C
this.state = 7;
;
 //BA.debugLineNum = 1155;BA.debugLine="PlaySound(soundbutton)";
_vvvv3(parent._vv0);
 //BA.debugLineNum = 1156;BA.debugLine="If pause.text=\"\" Then";
if (true) break;

case 7:
//if
this.state = 16;
if ((parent.mostCurrent._pause.getText()).equals("")) { 
this.state = 9;
}else {
this.state = 11;
}if (true) break;

case 9:
//C
this.state = 16;
 //BA.debugLineNum = 1157;BA.debugLine="ok.Tag=\"pause\"";
parent.mostCurrent._ok.setTag((Object)("pause"));
 //BA.debugLineNum = 1158;BA.debugLine="NewMsgBox(\"Game Paused\" & CRLF & CRLF & \"Continue";
_vvvvvvvv6("Game Paused"+anywheresoftware.b4a.keywords.Common.CRLF+anywheresoftware.b4a.keywords.Common.CRLF+"Continue?","Tetris",anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 1159;BA.debugLine="pause.text=\"\"";
parent.mostCurrent._pause.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 1160;BA.debugLine="Timer.Enabled=False";
parent._v5.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1161;BA.debugLine="audio.Pause";
parent._v0.Pause();
 //BA.debugLineNum = 1162;BA.debugLine="stagetouch.Enabled=False";
parent.mostCurrent._stagetouch.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 if (true) break;

case 11:
//C
this.state = 12;
 //BA.debugLineNum = 1164;BA.debugLine="Countdowning=True";
parent._vvvvvvvvvv5 = anywheresoftware.b4a.keywords.Common.True;
 //BA.debugLineNum = 1165;BA.debugLine="pause.Enabled=False";
parent.mostCurrent._pause.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1166;BA.debugLine="home.Enabled=False";
parent.mostCurrent._home.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1167;BA.debugLine="banner.TextSize=60";
parent.mostCurrent._banner.setTextSize((float) (60));
 //BA.debugLineNum = 1168;BA.debugLine="banner.Text=\"3\"";
parent.mostCurrent._banner.setText(BA.ObjectToCharSequence("3"));
 //BA.debugLineNum = 1169;BA.debugLine="banner.Visible=True";
parent.mostCurrent._banner.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 1170;BA.debugLine="Sleep(1000)";
anywheresoftware.b4a.keywords.Common.Sleep(mostCurrent.activityBA,this,(int) (1000));
this.state = 17;
return;
case 17:
//C
this.state = 12;
;
 //BA.debugLineNum = 1171;BA.debugLine="banner.Visible=False";
parent.mostCurrent._banner.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1172;BA.debugLine="banner.Text=\"2\"";
parent.mostCurrent._banner.setText(BA.ObjectToCharSequence("2"));
 //BA.debugLineNum = 1173;BA.debugLine="banner.Visible=True";
parent.mostCurrent._banner.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 1174;BA.debugLine="Sleep(1000)";
anywheresoftware.b4a.keywords.Common.Sleep(mostCurrent.activityBA,this,(int) (1000));
this.state = 18;
return;
case 18:
//C
this.state = 12;
;
 //BA.debugLineNum = 1175;BA.debugLine="banner.Visible=False";
parent.mostCurrent._banner.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1176;BA.debugLine="banner.Text=\"1\"";
parent.mostCurrent._banner.setText(BA.ObjectToCharSequence("1"));
 //BA.debugLineNum = 1177;BA.debugLine="banner.Visible=True";
parent.mostCurrent._banner.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 1178;BA.debugLine="Sleep(1000)";
anywheresoftware.b4a.keywords.Common.Sleep(mostCurrent.activityBA,this,(int) (1000));
this.state = 19;
return;
case 19:
//C
this.state = 12;
;
 //BA.debugLineNum = 1179;BA.debugLine="banner.Visible=False";
parent.mostCurrent._banner.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1180;BA.debugLine="banner.Text=\"Go\"";
parent.mostCurrent._banner.setText(BA.ObjectToCharSequence("Go"));
 //BA.debugLineNum = 1181;BA.debugLine="banner.Visible=True";
parent.mostCurrent._banner.setVisible(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 1182;BA.debugLine="pause.text=\"\"";
parent.mostCurrent._pause.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 1183;BA.debugLine="Timer.Enabled=True";
parent._v5.setEnabled(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 1184;BA.debugLine="If MusicSwitch Then";
if (true) break;

case 12:
//if
this.state = 15;
if (parent._vv2) { 
this.state = 14;
}if (true) break;

case 14:
//C
this.state = 15;
 //BA.debugLineNum = 1185;BA.debugLine="audio.Play";
parent._v0.Play();
 if (true) break;

case 15:
//C
this.state = 16;
;
 //BA.debugLineNum = 1187;BA.debugLine="stagetouch.Enabled=True";
parent.mostCurrent._stagetouch.setEnabled(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 1188;BA.debugLine="Sleep(1000)";
anywheresoftware.b4a.keywords.Common.Sleep(mostCurrent.activityBA,this,(int) (1000));
this.state = 20;
return;
case 20:
//C
this.state = 16;
;
 //BA.debugLineNum = 1189;BA.debugLine="banner.TextSize=30";
parent.mostCurrent._banner.setTextSize((float) (30));
 //BA.debugLineNum = 1190;BA.debugLine="banner.Visible=False";
parent.mostCurrent._banner.setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1191;BA.debugLine="Countdowning=False";
parent._vvvvvvvvvv5 = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 1192;BA.debugLine="pause.Enabled=True";
parent.mostCurrent._pause.setEnabled(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 1193;BA.debugLine="home.Enabled=True";
parent.mostCurrent._home.setEnabled(anywheresoftware.b4a.keywords.Common.True);
 if (true) break;

case 16:
//C
this.state = -1;
;
 //BA.debugLineNum = 1195;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public static String  _vvvvvvvvvvv3(String _prefix,String _str,int _maxlen) throws Exception{
int _i = 0;
 //BA.debugLineNum = 429;BA.debugLine="Sub permutate(prefix As String, str As String,maxl";
 //BA.debugLineNum = 430;BA.debugLine="If RandomBag.Size=maxlen Then Return";
if (mostCurrent._vvvvvvvv0.getSize()==_maxlen) { 
if (true) return "";};
 //BA.debugLineNum = 431;BA.debugLine="If str.Length=0 Then RandomBag.Add(prefix)";
if (_str.length()==0) { 
mostCurrent._vvvvvvvv0.Add((Object)(_prefix));};
 //BA.debugLineNum = 432;BA.debugLine="For i = 0 To str.Length-1";
{
final int step3 = 1;
final int limit3 = (int) (_str.length()-1);
_i = (int) (0) ;
for (;_i <= limit3 ;_i = _i + step3 ) {
 //BA.debugLineNum = 433;BA.debugLine="permutate( prefix & str.charAt(i), str.substring";
_vvvvvvvvvvv3(_prefix+BA.ObjectToString(_str.charAt(_i)),_str.substring((int) (0),_i)+_str.substring((int) (_i+1),_str.length()),_maxlen);
 }
};
 //BA.debugLineNum = 435;BA.debugLine="End Sub";
return "";
}
public static String  _play_click() throws Exception{
 //BA.debugLineNum = 1213;BA.debugLine="Sub play_Click";
 //BA.debugLineNum = 1214;BA.debugLine="PlaySound(soundbutton)";
_vvvv3(_vv0);
 //BA.debugLineNum = 1215;BA.debugLine="menupanel.SetVisibleAnimated(100,False)";
mostCurrent._menupanel.SetVisibleAnimated((int) (100),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1216;BA.debugLine="pause.SetVisibleAnimated(100,True)";
mostCurrent._pause.SetVisibleAnimated((int) (100),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 1217;BA.debugLine="home.SetVisibleAnimated(100,True)";
mostCurrent._home.SetVisibleAnimated((int) (100),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 1218;BA.debugLine="AniTimer.Enabled=False";
_v6.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1219;BA.debugLine="ClearBoxes";
_vvvvvv5();
 //BA.debugLineNum = 1220;BA.debugLine="StartGame";
_vvvvvvvvvvv4();
 //BA.debugLineNum = 1221;BA.debugLine="End Sub";
return "";
}
public static String  _vvvv3(int _x) throws Exception{
 //BA.debugLineNum = 1243;BA.debugLine="Sub PlaySound(x As Int)";
 //BA.debugLineNum = 1244;BA.debugLine="If MusicSwitch Then";
if (_vv2) { 
 //BA.debugLineNum = 1245;BA.debugLine="sound.Play(x,1,1,1,0,1)";
_vv1.Play(_x,(float) (1),(float) (1),(int) (1),(int) (0),(float) (1));
 };
 //BA.debugLineNum = 1247;BA.debugLine="End Sub";
return "";
}

public static void initializeProcessGlobals() {
    
    if (main.processGlobalsRun == false) {
	    main.processGlobalsRun = true;
		try {
		        main._process_globals();
starter._process_globals();
about._process_globals();
instructions._process_globals();
		
        } catch (Exception e) {
			throw new RuntimeException(e);
		}
    }
}public static String  _process_globals() throws Exception{
 //BA.debugLineNum = 16;BA.debugLine="Sub Process_Globals";
 //BA.debugLineNum = 19;BA.debugLine="Dim Timer As Timer";
_v5 = new anywheresoftware.b4a.objects.Timer();
 //BA.debugLineNum = 20;BA.debugLine="Dim AniTimer As Timer";
_v6 = new anywheresoftware.b4a.objects.Timer();
 //BA.debugLineNum = 23;BA.debugLine="Dim KVS As KeyValueStore";
_v7 = new b4a.example3.keyvaluestore();
 //BA.debugLineNum = 25;BA.debugLine="Dim audio As MediaPlayer";
_v0 = new anywheresoftware.b4a.objects.MediaPlayerWrapper();
 //BA.debugLineNum = 26;BA.debugLine="Dim sound As SoundPool";
_vv1 = new anywheresoftware.b4a.audio.SoundPoolWrapper();
 //BA.debugLineNum = 28;BA.debugLine="Dim MusicSwitch As Boolean";
_vv2 = false;
 //BA.debugLineNum = 30;BA.debugLine="Dim soundzap,soundrotate,soundmove,sounddrop,soun";
_vv3 = 0;
_vv4 = 0;
_vv5 = 0;
_vv6 = 0;
_vv7 = 0;
_vv0 = 0;
_vvv1 = 0;
_vvv2 = 0;
_vvv3 = 0;
 //BA.debugLineNum = 31;BA.debugLine="End Sub";
return "";
}
public static void  _quit_click() throws Exception{
ResumableSub_quit_Click rsub = new ResumableSub_quit_Click(null);
rsub.resume(processBA, null);
}
public static class ResumableSub_quit_Click extends BA.ResumableSub {
public ResumableSub_quit_Click(com.soham.tetris.main parent) {
this.parent = parent;
}
com.soham.tetris.main parent;

@Override
public void resume(BA ba, Object[] result) throws Exception{

    while (true) {
        switch (state) {
            case -1:
return;

case 0:
//C
this.state = -1;
 //BA.debugLineNum = 1207;BA.debugLine="PlaySound(soundbutton)";
_vvvv3(parent._vv0);
 //BA.debugLineNum = 1209;BA.debugLine="Sleep(100)";
anywheresoftware.b4a.keywords.Common.Sleep(mostCurrent.activityBA,this,(int) (100));
this.state = 1;
return;
case 1:
//C
this.state = -1;
;
 //BA.debugLineNum = 1210;BA.debugLine="ExitApplication";
anywheresoftware.b4a.keywords.Common.ExitApplication();
 //BA.debugLineNum = 1211;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public static String  _vvvvvvvvv1() throws Exception{
String _rand = "";
anywheresoftware.b4a.keywords.StringBuilderWrapper _mynumbers = null;
 //BA.debugLineNum = 437;BA.debugLine="Sub RandomizeBag";
 //BA.debugLineNum = 438;BA.debugLine="Dim rand As String";
_rand = "";
 //BA.debugLineNum = 439;BA.debugLine="RandomBag.Clear";
mostCurrent._vvvvvvvv0.Clear();
 //BA.debugLineNum = 441;BA.debugLine="RndSeed(DateTime.Now)";
anywheresoftware.b4a.keywords.Common.RndSeed(anywheresoftware.b4a.keywords.Common.DateTime.getNow());
 //BA.debugLineNum = 442;BA.debugLine="Dim mynumbers As StringBuilder";
_mynumbers = new anywheresoftware.b4a.keywords.StringBuilderWrapper();
 //BA.debugLineNum = 443;BA.debugLine="mynumbers.Initialize";
_mynumbers.Initialize();
 //BA.debugLineNum = 444;BA.debugLine="mynumbers.Append(\"1234567\")";
_mynumbers.Append("1234567");
 //BA.debugLineNum = 445;BA.debugLine="Do Until mynumbers.Length=0";
while (!(_mynumbers.getLength()==0)) {
 //BA.debugLineNum = 446;BA.debugLine="rand=Rnd(0,mynumbers.Length)";
_rand = BA.NumberToString(anywheresoftware.b4a.keywords.Common.Rnd((int) (0),_mynumbers.getLength()));
 //BA.debugLineNum = 447;BA.debugLine="RandomBag.Add(mynumbers.ToString.SubString2(rand";
mostCurrent._vvvvvvvv0.Add((Object)(_mynumbers.ToString().substring((int)(Double.parseDouble(_rand)),(int) ((double)(Double.parseDouble(_rand))+1))));
 //BA.debugLineNum = 448;BA.debugLine="mynumbers.Remove(rand,rand+1)";
_mynumbers.Remove((int)(Double.parseDouble(_rand)),(int) ((double)(Double.parseDouble(_rand))+1));
 }
;
 //BA.debugLineNum = 450;BA.debugLine="If NextPiece=99 Then";
if (_vvvvvvvvv2==99) { 
 //BA.debugLineNum = 451;BA.debugLine="NextPiece=RandomBag.Get(0)";
_vvvvvvvvv2 = (byte)(BA.ObjectToNumber(mostCurrent._vvvvvvvv0.Get((int) (0))));
 //BA.debugLineNum = 452;BA.debugLine="RandomBag.RemoveAt(0)";
mostCurrent._vvvvvvvv0.RemoveAt((int) (0));
 };
 //BA.debugLineNum = 454;BA.debugLine="End Sub";
return "";
}
public static void  _vvvvvvvvvvv5(String _msg) throws Exception{
ResumableSub_ShowBanner rsub = new ResumableSub_ShowBanner(null,_msg);
rsub.resume(processBA, null);
}
public static class ResumableSub_ShowBanner extends BA.ResumableSub {
public ResumableSub_ShowBanner(com.soham.tetris.main parent,String _msg) {
this.parent = parent;
this._msg = _msg;
}
com.soham.tetris.main parent;
String _msg;

@Override
public void resume(BA ba, Object[] result) throws Exception{

    while (true) {
        switch (state) {
            case -1:
return;

case 0:
//C
this.state = -1;
 //BA.debugLineNum = 1326;BA.debugLine="banner.Text=msg";
parent.mostCurrent._banner.setText(BA.ObjectToCharSequence(_msg));
 //BA.debugLineNum = 1327;BA.debugLine="banner.SetVisibleAnimated(100,True)";
parent.mostCurrent._banner.SetVisibleAnimated((int) (100),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 1329;BA.debugLine="Sleep(2000)";
anywheresoftware.b4a.keywords.Common.Sleep(mostCurrent.activityBA,this,(int) (2000));
this.state = 1;
return;
case 1:
//C
this.state = -1;
;
 //BA.debugLineNum = 1330;BA.debugLine="banner.SetVisibleAnimated(100,False)";
parent.mostCurrent._banner.SetVisibleAnimated((int) (100),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1332;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public static void  _vvvvvvvvvvv6(String _icon) throws Exception{
ResumableSub_ShowImage rsub = new ResumableSub_ShowImage(null,_icon);
rsub.resume(processBA, null);
}
public static class ResumableSub_ShowImage extends BA.ResumableSub {
public ResumableSub_ShowImage(com.soham.tetris.main parent,String _icon) {
this.parent = parent;
this._icon = _icon;
}
com.soham.tetris.main parent;
String _icon;

@Override
public void resume(BA ba, Object[] result) throws Exception{

    while (true) {
        switch (state) {
            case -1:
return;

case 0:
//C
this.state = -1;
 //BA.debugLineNum = 1337;BA.debugLine="image.Bitmap=LoadBitmapResize(File.DirAssets,icon";
parent.mostCurrent._image.setBitmap((android.graphics.Bitmap)(anywheresoftware.b4a.keywords.Common.LoadBitmapResize(anywheresoftware.b4a.keywords.Common.File.getDirAssets(),_icon+".png",anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (100)),anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (100)),anywheresoftware.b4a.keywords.Common.True).getObject()));
 //BA.debugLineNum = 1338;BA.debugLine="image.SetVisibleAnimated(100,True)";
parent.mostCurrent._image.SetVisibleAnimated((int) (100),anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 1339;BA.debugLine="Sleep(200)";
anywheresoftware.b4a.keywords.Common.Sleep(mostCurrent.activityBA,this,(int) (200));
this.state = 1;
return;
case 1:
//C
this.state = -1;
;
 //BA.debugLineNum = 1340;BA.debugLine="image.SetVisibleAnimated(100,False)";
parent.mostCurrent._image.SetVisibleAnimated((int) (100),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 1342;BA.debugLine="End Sub";
if (true) break;

            }
        }
    }
}
public static String  _vvvvvvvvvvv1(byte _oldtetrocenter) throws Exception{
int _j = 0;
 //BA.debugLineNum = 1035;BA.debugLine="Sub SlideNewMino(OldTetroCenter As Byte)";
 //BA.debugLineNum = 1037;BA.debugLine="Do Until NewMino(TetroCenter)Mod 10=Tetromino(Old";
while (!(_vvv0[(int) (_vvvvvvvv7)]%10==_vvv5[(int) (_oldtetrocenter)]%10)) {
 //BA.debugLineNum = 1038;BA.debugLine="If NewMino(TetroCenter)<Tetromino(OldTetroCenter";
if (_vvv0[(int) (_vvvvvvvv7)]<_vvv5[(int) (_oldtetrocenter)]) { 
 //BA.debugLineNum = 1039;BA.debugLine="For j=0 To 3";
{
final int step3 = 1;
final int limit3 = (int) (3);
_j = (int) (0) ;
for (;_j <= limit3 ;_j = _j + step3 ) {
 //BA.debugLineNum = 1040;BA.debugLine="NewMino(j)=NewMino(j)+1";
_vvv0[_j] = (short) (_vvv0[_j]+1);
 }
};
 }else {
 //BA.debugLineNum = 1043;BA.debugLine="For j=0 To 3";
{
final int step7 = 1;
final int limit7 = (int) (3);
_j = (int) (0) ;
for (;_j <= limit7 ;_j = _j + step7 ) {
 //BA.debugLineNum = 1044;BA.debugLine="NewMino(j)=NewMino(j)-1";
_vvv0[_j] = (short) (_vvv0[_j]-1);
 }
};
 };
 }
;
 //BA.debugLineNum = 1050;BA.debugLine="If TetrominoColor=0 Then";
if (_vvvvv6==0) { 
 //BA.debugLineNum = 1051;BA.debugLine="Select TetrominoPhase";
switch (BA.switchObjectToInt(_vvvvvvv3,(byte) (2),(byte) (3),(byte) (4),(byte) (1))) {
case 0: {
 //BA.debugLineNum = 1053;BA.debugLine="For j=0 To 3";
{
final int step15 = 1;
final int limit15 = (int) (3);
_j = (int) (0) ;
for (;_j <= limit15 ;_j = _j + step15 ) {
 //BA.debugLineNum = 1054;BA.debugLine="NewMino(j)=NewMino(j)+1";
_vvv0[_j] = (short) (_vvv0[_j]+1);
 }
};
 break; }
case 1: {
 //BA.debugLineNum = 1057;BA.debugLine="For j=0 To 3";
{
final int step19 = 1;
final int limit19 = (int) (3);
_j = (int) (0) ;
for (;_j <= limit19 ;_j = _j + step19 ) {
 //BA.debugLineNum = 1058;BA.debugLine="NewMino(j)=NewMino(j)+10";
_vvv0[_j] = (short) (_vvv0[_j]+10);
 }
};
 break; }
case 2: {
 //BA.debugLineNum = 1061;BA.debugLine="For j=0 To 3";
{
final int step23 = 1;
final int limit23 = (int) (3);
_j = (int) (0) ;
for (;_j <= limit23 ;_j = _j + step23 ) {
 //BA.debugLineNum = 1062;BA.debugLine="NewMino(j)=NewMino(j)-1";
_vvv0[_j] = (short) (_vvv0[_j]-1);
 }
};
 break; }
case 3: {
 //BA.debugLineNum = 1065;BA.debugLine="For j=0 To 3";
{
final int step27 = 1;
final int limit27 = (int) (3);
_j = (int) (0) ;
for (;_j <= limit27 ;_j = _j + step27 ) {
 //BA.debugLineNum = 1066;BA.debugLine="NewMino(j)=NewMino(j)-10";
_vvv0[_j] = (short) (_vvv0[_j]-10);
 }
};
 break; }
}
;
 };
 //BA.debugLineNum = 1070;BA.debugLine="End Sub";
return "";
}
public static String  _stagetouch_touch(int _action,float _x,float _y) throws Exception{
long _newtouch = 0L;
 //BA.debugLineNum = 643;BA.debugLine="Sub stagetouch_Touch (Action As Int, X As Float, Y";
 //BA.debugLineNum = 644;BA.debugLine="Dim NewTouch As Long=DateTime.Now";
_newtouch = anywheresoftware.b4a.keywords.Common.DateTime.getNow();
 //BA.debugLineNum = 646;BA.debugLine="Select Action";
switch (BA.switchObjectToInt(_action,mostCurrent._activity.ACTION_DOWN,mostCurrent._activity.ACTION_MOVE,mostCurrent._activity.ACTION_UP)) {
case 0: {
 //BA.debugLineNum = 648;BA.debugLine="StartX=X";
_vvvvvvvvv5 = (int) (_x);
 //BA.debugLineNum = 649;BA.debugLine="StartY=y";
_vvvvvvvvv6 = (int) (_y);
 //BA.debugLineNum = 650;BA.debugLine="StartX2=X";
_vvvvvvvvv7 = (int) (_x);
 //BA.debugLineNum = 651;BA.debugLine="StartY2=y";
_vvvvvvvvv0 = (int) (_y);
 break; }
case 1: {
 //BA.debugLineNum = 654;BA.debugLine="If  Abs(X - StartX2)> Abs(y - StartY2) Then";
if (anywheresoftware.b4a.keywords.Common.Abs(_x-_vvvvvvvvv7)>anywheresoftware.b4a.keywords.Common.Abs(_y-_vvvvvvvvv0)) { 
 //BA.debugLineNum = 655;BA.debugLine="If Abs(X - StartX) > 80dip Then";
if (anywheresoftware.b4a.keywords.Common.Abs(_x-_vvvvvvvvv5)>anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (80))) { 
 //BA.debugLineNum = 656;BA.debugLine="LastTouch=0";
_vvvvvvvv2 = (long) (0);
 //BA.debugLineNum = 657;BA.debugLine="If X<StartX2 Then";
if (_x<_vvvvvvvvv7) { 
 //BA.debugLineNum = 658;BA.debugLine="ShowImage(\"leftend\")";
_vvvvvvvvvvv6("leftend");
 }else {
 //BA.debugLineNum = 660;BA.debugLine="ShowImage(\"rightend\")";
_vvvvvvvvvvv6("rightend");
 };
 }else if(anywheresoftware.b4a.keywords.Common.Abs(_x-_vvvvvvvvv5)>anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (40))) { 
 //BA.debugLineNum = 663;BA.debugLine="LastTouch=0";
_vvvvvvvv2 = (long) (0);
 //BA.debugLineNum = 664;BA.debugLine="PlaySound(soundmove)";
_vvvv3(_vv5);
 //BA.debugLineNum = 665;BA.debugLine="ShowImage(\"slide\")";
_vvvvvvvvvvv6("slide");
 //BA.debugLineNum = 666;BA.debugLine="TetrominoSlide(X<StartX)";
_vvvvvvvvvvv7(_x<_vvvvvvvvv5);
 //BA.debugLineNum = 667;BA.debugLine="StartX=x";
_vvvvvvvvv5 = (int) (_x);
 //BA.debugLineNum = 668;BA.debugLine="StartX2=x";
_vvvvvvvvv7 = (int) (_x);
 //BA.debugLineNum = 669;BA.debugLine="StartY2=y";
_vvvvvvvvv0 = (int) (_y);
 //BA.debugLineNum = 670;BA.debugLine="StartY=y";
_vvvvvvvvv6 = (int) (_y);
 };
 }else {
 //BA.debugLineNum = 673;BA.debugLine="If y-StartY > 60dip Then";
if (_y-_vvvvvvvvv6>anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (60))) { 
 //BA.debugLineNum = 674;BA.debugLine="LastTouch=0";
_vvvvvvvv2 = (long) (0);
 //BA.debugLineNum = 675;BA.debugLine="ShowImage(\"drop\")";
_vvvvvvvvvvv6("drop");
 }else if(_vvvvvvvvv0-_y>anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (100))) { 
 //BA.debugLineNum = 677;BA.debugLine="LastTouch=0";
_vvvvvvvv2 = (long) (0);
 //BA.debugLineNum = 678;BA.debugLine="PlaySound(soundrotate)";
_vvvv3(_vv4);
 //BA.debugLineNum = 679;BA.debugLine="If x>stagetouch.Width/2 Then";
if (_x>mostCurrent._stagetouch.getWidth()/(double)2) { 
 //BA.debugLineNum = 680;BA.debugLine="ShowImage(\"rotateleft\")";
_vvvvvvvvvvv6("rotateleft");
 }else {
 //BA.debugLineNum = 682;BA.debugLine="ShowImage(\"rotateright\")";
_vvvvvvvvvvv6("rotateright");
 };
 //BA.debugLineNum = 684;BA.debugLine="TetrominoRotate(x>stagetouch.Width/2)";
_vvvvvvvvvvv0(_x>mostCurrent._stagetouch.getWidth()/(double)2);
 //BA.debugLineNum = 685;BA.debugLine="StartY2=y";
_vvvvvvvvv0 = (int) (_y);
 //BA.debugLineNum = 686;BA.debugLine="StartY=y";
_vvvvvvvvv6 = (int) (_y);
 }else if(_y-_vvvvvvvvv6>anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (40))) { 
 //BA.debugLineNum = 688;BA.debugLine="LastTouch=0";
_vvvvvvvv2 = (long) (0);
 //BA.debugLineNum = 689;BA.debugLine="ShowImage(\"down\")";
_vvvvvvvvvvv6("down");
 //BA.debugLineNum = 690;BA.debugLine="FallingDown";
_vvvvvvvv1();
 //BA.debugLineNum = 691;BA.debugLine="StartY2=y";
_vvvvvvvvv0 = (int) (_y);
 //BA.debugLineNum = 692;BA.debugLine="StartY=y";
_vvvvvvvvv6 = (int) (_y);
 };
 };
 break; }
case 2: {
 //BA.debugLineNum = 697;BA.debugLine="If Abs(X - StartX2) > 80dip Or Abs(y - StartY2)";
if (anywheresoftware.b4a.keywords.Common.Abs(_x-_vvvvvvvvv7)>anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (80)) || anywheresoftware.b4a.keywords.Common.Abs(_y-_vvvvvvvvv0)>anywheresoftware.b4a.keywords.Common.DipToCurrent((int) (60))) { 
 //BA.debugLineNum = 698;BA.debugLine="LastTouch=0";
_vvvvvvvv2 = (long) (0);
 //BA.debugLineNum = 699;BA.debugLine="StartX=X";
_vvvvvvvvv5 = (int) (_x);
 //BA.debugLineNum = 700;BA.debugLine="StartY=y";
_vvvvvvvvv6 = (int) (_y);
 //BA.debugLineNum = 701;BA.debugLine="If  Abs(X - StartX2)> Abs(y - StartY2) Then";
if (anywheresoftware.b4a.keywords.Common.Abs(_x-_vvvvvvvvv7)>anywheresoftware.b4a.keywords.Common.Abs(_y-_vvvvvvvvv0)) { 
 //BA.debugLineNum = 702;BA.debugLine="PlaySound(soundmove)";
_vvvv3(_vv5);
 //BA.debugLineNum = 703;BA.debugLine="TetrominoSlideEnd(X<StartX2)";
_vvvvvvvvvvvv1(_x<_vvvvvvvvv7);
 }else {
 //BA.debugLineNum = 705;BA.debugLine="If Y>StartY2 Then";
if (_y>_vvvvvvvvv0) { 
 //BA.debugLineNum = 706;BA.debugLine="PlaySound(sounddrop)";
_vvvv3(_vv6);
 //BA.debugLineNum = 707;BA.debugLine="TetrominoPull";
_vvvvvvvvvvvv2();
 };
 };
 }else {
 //BA.debugLineNum = 711;BA.debugLine="If LastTouch<>0 And NewTouch - LastTouch < Dat";
if (_vvvvvvvv2!=0 && _newtouch-_vvvvvvvv2<anywheresoftware.b4a.keywords.Common.DateTime.TicksPerSecond/(double)2) { 
 //BA.debugLineNum = 712;BA.debugLine="LastTouch=0";
_vvvvvvvv2 = (long) (0);
 //BA.debugLineNum = 713;BA.debugLine="If Not(HoldLock) Then";
if (anywheresoftware.b4a.keywords.Common.Not(_vvvvvvv6)) { 
 //BA.debugLineNum = 714;BA.debugLine="PlaySound(soundhold)";
_vvvv3(_vvv3);
 //BA.debugLineNum = 715;BA.debugLine="ShowImage(\"hold\")";
_vvvvvvvvvvv6("hold");
 //BA.debugLineNum = 716;BA.debugLine="HoldTetromino";
_vvvvvvvvvv0();
 };
 }else {
 //BA.debugLineNum = 719;BA.debugLine="LastTouch=NewTouch";
_vvvvvvvv2 = _newtouch;
 };
 };
 break; }
}
;
 //BA.debugLineNum = 724;BA.debugLine="End Sub";
return "";
}
public static String  _vvvvvvvvvvv4() throws Exception{
 //BA.debugLineNum = 582;BA.debugLine="Sub StartGame";
 //BA.debugLineNum = 583;BA.debugLine="AlreadyGameOver=False";
_vvvvvvvv4 = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 584;BA.debugLine="Tetrofall=99";
_vvvv6 = (byte) (99);
 //BA.debugLineNum = 585;BA.debugLine="NextPiece=99";
_vvvvvvvvv2 = (byte) (99);
 //BA.debugLineNum = 586;BA.debugLine="HoldColor=99";
_vvvvvvvvvv1 = (byte) (99);
 //BA.debugLineNum = 587;BA.debugLine="HoldPhase=0";
_vvvvvvvvvv2 = (byte) (0);
 //BA.debugLineNum = 588;BA.debugLine="ScoreCount=0";
_vvvvvvvv5 = (int) (0);
 //BA.debugLineNum = 589;BA.debugLine="HighScoreAnnounced=False";
_vvvvvvvvvv4 = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 590;BA.debugLine="score.Text=\"Score\" & CRLF & ScoreCount";
mostCurrent._score.setText(BA.ObjectToCharSequence("Score"+anywheresoftware.b4a.keywords.Common.CRLF+BA.NumberToString(_vvvvvvvv5)));
 //BA.debugLineNum = 591;BA.debugLine="RandomBag.Initialize";
mostCurrent._vvvvvvvv0.Initialize();
 //BA.debugLineNum = 593;BA.debugLine="Target_FPS=1";
_target_fps = (float) (1);
 //BA.debugLineNum = 594;BA.debugLine="Delta_Time = 1 / Target_FPS";
_delta_time = (float) (1/(double)_target_fps);
 //BA.debugLineNum = 595;BA.debugLine="Timer.Initialize(\"GameLoop\", Delta_Time * 1000)";
_v5.Initialize(processBA,"GameLoop",(long) (_delta_time*1000));
 //BA.debugLineNum = 596;BA.debugLine="Timer.Enabled=True";
_v5.setEnabled(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 597;BA.debugLine="pause.text=\"\"";
mostCurrent._pause.setText(BA.ObjectToCharSequence(""));
 //BA.debugLineNum = 600;BA.debugLine="End Sub";
return "";
}
public static String  _vvvv5() throws Exception{
short[] _tempz = null;
int _j = 0;
Object _i = null;
 //BA.debugLineNum = 310;BA.debugLine="Sub TetroFade";
 //BA.debugLineNum = 311;BA.debugLine="Dim tempz() As Short=Tetromino";
_tempz = _vvv5;
 //BA.debugLineNum = 312;BA.debugLine="For j=1 To 2";
{
final int step2 = 1;
final int limit2 = (int) (2);
_j = (int) (1) ;
for (;_j <= limit2 ;_j = _j + step2 ) {
 //BA.debugLineNum = 313;BA.debugLine="For Each i In tempz";
{
final short[] group3 = _tempz;
final int groupLen3 = group3.length
;int index3 = 0;
;
for (; index3 < groupLen3;index3++){
_i = (Object)(group3[index3]);
 //BA.debugLineNum = 314;BA.debugLine="If i>=0 Then Box(i).setbackgroundimage(color(8)";
if ((double)(BA.ObjectToNumber(_i))>=0) { 
mostCurrent._vvv6[(int)(BA.ObjectToNumber(_i))].SetBackgroundImageNew((android.graphics.Bitmap)(mostCurrent._vvv7[(int) (8)].getObject()));};
 }
};
 //BA.debugLineNum = 316;BA.debugLine="DoEvents";
anywheresoftware.b4a.keywords.Common.DoEvents();
 //BA.debugLineNum = 317;BA.debugLine="For Each i In tempz";
{
final short[] group7 = _tempz;
final int groupLen7 = group7.length
;int index7 = 0;
;
for (; index7 < groupLen7;index7++){
_i = (Object)(group7[index7]);
 //BA.debugLineNum = 318;BA.debugLine="If i>=0 Then Box(i).setbackgroundimage(color(Bo";
if ((double)(BA.ObjectToNumber(_i))>=0) { 
mostCurrent._vvv6[(int)(BA.ObjectToNumber(_i))].SetBackgroundImageNew((android.graphics.Bitmap)(mostCurrent._vvv7[(int)(BA.ObjectToNumber(mostCurrent._vvv6[(int)(BA.ObjectToNumber(_i))].getTag()))].getObject()));};
 }
};
 }
};
 //BA.debugLineNum = 322;BA.debugLine="Zap";
_vvvvvvvvvvvv3();
 //BA.debugLineNum = 324;BA.debugLine="For j=0 To 10-1";
{
final int step12 = 1;
final int limit12 = (int) (10-1);
_j = (int) (0) ;
for (;_j <= limit12 ;_j = _j + step12 ) {
 //BA.debugLineNum = 325;BA.debugLine="If IsTetromino(j) Then";
if (_vvvvvv1((short) (_j))) { 
 //BA.debugLineNum = 326;BA.debugLine="GameOver";
_vvvvvvvv3();
 //BA.debugLineNum = 327;BA.debugLine="Return";
if (true) return "";
 };
 }
};
 //BA.debugLineNum = 330;BA.debugLine="End Sub";
return "";
}
public static String  _vvvvvvvvvvvv2() throws Exception{
 //BA.debugLineNum = 1144;BA.debugLine="Sub TetrominoPull";
 //BA.debugLineNum = 1145;BA.debugLine="If LandComplete Then Return";
if (_vvvv4) { 
if (true) return "";};
 //BA.debugLineNum = 1146;BA.debugLine="Do Until HasLanded";
while (!(_vvvv2())) {
 //BA.debugLineNum = 1147;BA.debugLine="DoEvents";
anywheresoftware.b4a.keywords.Common.DoEvents();
 //BA.debugLineNum = 1148;BA.debugLine="FallingDown";
_vvvvvvvv1();
 }
;
 //BA.debugLineNum = 1150;BA.debugLine="FallingDown";
_vvvvvvvv1();
 //BA.debugLineNum = 1151;BA.debugLine="End Sub";
return "";
}
public static String  _vvvvvvvvvvv0(boolean _left) throws Exception{
byte _oldtetrocenter = (byte)0;
int _j = 0;
 //BA.debugLineNum = 950;BA.debugLine="Sub TetrominoRotate(left As Boolean)";
 //BA.debugLineNum = 951;BA.debugLine="If LandComplete Then Return";
if (_vvvv4) { 
if (true) return "";};
 //BA.debugLineNum = 952;BA.debugLine="If TetrominoColor=1 Then Return 'box";
if (_vvvvv6==1) { 
if (true) return "";};
 //BA.debugLineNum = 953;BA.debugLine="If left Then";
if (_left) { 
 //BA.debugLineNum = 954;BA.debugLine="TetrominoPhase=TetrominoPhase-1";
_vvvvvvv3 = (byte) (_vvvvvvv3-1);
 }else {
 //BA.debugLineNum = 956;BA.debugLine="TetrominoPhase=TetrominoPhase+1";
_vvvvvvv3 = (byte) (_vvvvvvv3+1);
 };
 //BA.debugLineNum = 958;BA.debugLine="If TetrominoPhase=5 Then TetrominoPhase=1";
if (_vvvvvvv3==5) { 
_vvvvvvv3 = (byte) (1);};
 //BA.debugLineNum = 959;BA.debugLine="If TetrominoPhase=0 Then TetrominoPhase=4";
if (_vvvvvvv3==0) { 
_vvvvvvv3 = (byte) (4);};
 //BA.debugLineNum = 961;BA.debugLine="Dim OldTetroCenter As Byte=TetroCenter";
_oldtetrocenter = _vvvvvvvv7;
 //BA.debugLineNum = 963;BA.debugLine="For j=0 To 3";
{
final int step11 = 1;
final int limit11 = (int) (3);
_j = (int) (0) ;
for (;_j <= limit11 ;_j = _j + step11 ) {
 //BA.debugLineNum = 965;BA.debugLine="Box(Tetromino(j)).setbackgroundimage(color(7))";
mostCurrent._vvv6[(int) (_vvv5[_j])].SetBackgroundImageNew((android.graphics.Bitmap)(mostCurrent._vvv7[(int) (7)].getObject()));
 }
};
 //BA.debugLineNum = 968;BA.debugLine="NewMino=GetNewMino(TetrominoColor,TetrominoPhase)";
_vvv0 = _vvvvvvv5(_vvvvv6,_vvvvvvv3);
 //BA.debugLineNum = 970;BA.debugLine="tempColor=TetrominoColor";
_vvvv1 = _vvvvv6;
 //BA.debugLineNum = 972;BA.debugLine="Try";
try { //BA.debugLineNum = 974;BA.debugLine="FallHeightNewMino";
_vvvvvvv0();
 //BA.debugLineNum = 975;BA.debugLine="SlideNewMino(OldTetroCenter)";
_vvvvvvvvvvv1(_oldtetrocenter);
 //BA.debugLineNum = 976;BA.debugLine="KickNewMino";
_vvvvvvvvvvv2();
 //BA.debugLineNum = 979;BA.debugLine="For j=0 To 3";
{
final int step20 = 1;
final int limit20 = (int) (3);
_j = (int) (0) ;
for (;_j <= limit20 ;_j = _j + step20 ) {
 //BA.debugLineNum = 980;BA.debugLine="If Not(Box(NewMino(j)).tag=7 Or IsTetromino(New";
if (anywheresoftware.b4a.keywords.Common.Not((mostCurrent._vvv6[(int) (_vvv0[_j])].getTag()).equals((Object)(7)) || _vvvvvv1(_vvv0[_j]))) { 
 //BA.debugLineNum = 981;BA.debugLine="ToastMessageShow(\"Rotation cancelled!\",False)";
anywheresoftware.b4a.keywords.Common.ToastMessageShow(BA.ObjectToCharSequence("Rotation cancelled!"),anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 982;BA.debugLine="For j=0 To 3";
{
final int step23 = 1;
final int limit23 = (int) (3);
_j = (int) (0) ;
for (;_j <= limit23 ;_j = _j + step23 ) {
 //BA.debugLineNum = 983;BA.debugLine="Box(Tetromino(j)).Tag=tempColor";
mostCurrent._vvv6[(int) (_vvv5[_j])].setTag((Object)(_vvvv1));
 //BA.debugLineNum = 984;BA.debugLine="Box(Tetromino(j)).setbackgroundimage(Box(Tetr";
mostCurrent._vvv6[(int) (_vvv5[_j])].SetBackgroundImageNew((android.graphics.Bitmap)(mostCurrent._vvv6[(int) (_vvv5[_j])].getTag()));
 }
};
 //BA.debugLineNum = 986;BA.debugLine="Return";
if (true) return "";
 };
 }
};
 //BA.debugLineNum = 990;BA.debugLine="AnimateNewMino";
_vvvvv5();
 } 
       catch (Exception e32) {
			processBA.setLastException(e32); //BA.debugLineNum = 993;BA.debugLine="For j=0 To 3";
{
final int step32 = 1;
final int limit32 = (int) (3);
_j = (int) (0) ;
for (;_j <= limit32 ;_j = _j + step32 ) {
 //BA.debugLineNum = 994;BA.debugLine="Box(Tetromino(j)).tag=tempColor";
mostCurrent._vvv6[(int) (_vvv5[_j])].setTag((Object)(_vvvv1));
 //BA.debugLineNum = 995;BA.debugLine="Box(Tetromino(j)).setbackgroundimage(color(Box(";
mostCurrent._vvv6[(int) (_vvv5[_j])].SetBackgroundImageNew((android.graphics.Bitmap)(mostCurrent._vvv7[(int)(BA.ObjectToNumber(mostCurrent._vvv6[(int) (_vvv5[_j])].getTag()))].getObject()));
 }
};
 //BA.debugLineNum = 997;BA.debugLine="Log(LastException.message)";
anywheresoftware.b4a.keywords.Common.LogImpl("52359343",anywheresoftware.b4a.keywords.Common.LastException(mostCurrent.activityBA).getMessage(),0);
 };
 //BA.debugLineNum = 999;BA.debugLine="End Sub";
return "";
}
public static String  _vvvvvvvvvvv7(boolean _left) throws Exception{
byte _diff = (byte)0;
short _i = (short)0;
byte _count = (byte)0;
int _j = 0;
 //BA.debugLineNum = 823;BA.debugLine="Sub TetrominoSlide(left As Boolean)";
 //BA.debugLineNum = 824;BA.debugLine="If LandComplete Then Return";
if (_vvvv4) { 
if (true) return "";};
 //BA.debugLineNum = 825;BA.debugLine="Dim diff As Byte";
_diff = (byte)0;
 //BA.debugLineNum = 826;BA.debugLine="Dim i As Short";
_i = (short)0;
 //BA.debugLineNum = 828;BA.debugLine="diff=0";
_diff = (byte) (0);
 //BA.debugLineNum = 829;BA.debugLine="If left And CanMoveLeft Then diff=-1";
if (_left && _vvvvv0()) { 
_diff = (byte) (-1);};
 //BA.debugLineNum = 830;BA.debugLine="If Not(left) And CanMoveRight Then diff=1";
if (anywheresoftware.b4a.keywords.Common.Not(_left) && _vvvvvv3()) { 
_diff = (byte) (1);};
 //BA.debugLineNum = 832;BA.debugLine="Dim count As Byte";
_count = (byte)0;
 //BA.debugLineNum = 834;BA.debugLine="If diff<>0 Then";
if (_diff!=0) { 
 //BA.debugLineNum = 835;BA.debugLine="count=0";
_count = (byte) (0);
 //BA.debugLineNum = 836;BA.debugLine="Do Until count=4";
while (!(_count==4)) {
 //BA.debugLineNum = 837;BA.debugLine="For j=3 To 0 Step-1";
{
final int step11 = -1;
final int limit11 = (int) (0);
_j = (int) (3) ;
for (;_j >= limit11 ;_j = _j + step11 ) {
 //BA.debugLineNum = 838;BA.debugLine="i=Tetromino(j)";
_i = _vvv5[_j];
 //BA.debugLineNum = 839;BA.debugLine="If (((i Mod 10)>0 And diff=-1 ) Or ((i Mod 10)";
if ((((_i%10)>0 && _diff==-1) || ((_i%10)<10-1 && _diff==1)) && _i>=0) { 
 //BA.debugLineNum = 840;BA.debugLine="If Box(i+diff).Tag=7 Then";
if ((mostCurrent._vvv6[(int) (_i+_diff)].getTag()).equals((Object)(7))) { 
 //BA.debugLineNum = 841;BA.debugLine="Box(i+diff).Tag=Box(i).Tag";
mostCurrent._vvv6[(int) (_i+_diff)].setTag(mostCurrent._vvv6[(int) (_i)].getTag());
 //BA.debugLineNum = 843;BA.debugLine="Box(i+diff).setbackgroundimage(color(Box(i+d";
mostCurrent._vvv6[(int) (_i+_diff)].SetBackgroundImageNew((android.graphics.Bitmap)(mostCurrent._vvv7[(int)(BA.ObjectToNumber(mostCurrent._vvv6[(int) (_i+_diff)].getTag()))].getObject()));
 //BA.debugLineNum = 844;BA.debugLine="Box(i).Tag=7";
mostCurrent._vvv6[(int) (_i)].setTag((Object)(7));
 //BA.debugLineNum = 846;BA.debugLine="Box(i).setbackgroundimage(color(Box(i).Tag))";
mostCurrent._vvv6[(int) (_i)].SetBackgroundImageNew((android.graphics.Bitmap)(mostCurrent._vvv7[(int)(BA.ObjectToNumber(mostCurrent._vvv6[(int) (_i)].getTag()))].getObject()));
 //BA.debugLineNum = 847;BA.debugLine="count=count+1";
_count = (byte) (_count+1);
 };
 };
 }
};
 }
;
 //BA.debugLineNum = 853;BA.debugLine="For  j =0 To 3";
{
final int step24 = 1;
final int limit24 = (int) (3);
_j = (int) (0) ;
for (;_j <= limit24 ;_j = _j + step24 ) {
 //BA.debugLineNum = 854;BA.debugLine="Tetromino(j)=Tetromino(j)+diff";
_vvv5[_j] = (short) (_vvv5[_j]+_diff);
 }
};
 };
 //BA.debugLineNum = 857;BA.debugLine="End Sub";
return "";
}
public static String  _vvvvvvvvvvvv1(boolean _left) throws Exception{
 //BA.debugLineNum = 809;BA.debugLine="Sub TetrominoSlideEnd(left As Boolean)";
 //BA.debugLineNum = 810;BA.debugLine="If left Then";
if (_left) { 
 //BA.debugLineNum = 811;BA.debugLine="Do While CanMoveLeft";
while (_vvvvv0()) {
 //BA.debugLineNum = 812;BA.debugLine="TetrominoSlide(True)";
_vvvvvvvvvvv7(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 813;BA.debugLine="DoEvents";
anywheresoftware.b4a.keywords.Common.DoEvents();
 }
;
 }else {
 //BA.debugLineNum = 816;BA.debugLine="Do While CanMoveRight";
while (_vvvvvv3()) {
 //BA.debugLineNum = 817;BA.debugLine="TetrominoSlide(False)";
_vvvvvvvvvvv7(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 818;BA.debugLine="DoEvents";
anywheresoftware.b4a.keywords.Common.DoEvents();
 }
;
 };
 //BA.debugLineNum = 821;BA.debugLine="End Sub";
return "";
}
public static String  _vvvvvvv7() throws Exception{
byte _tempmod = (byte)0;
short _dot = (short)0;
 //BA.debugLineNum = 501;BA.debugLine="Sub UnlockHold";
 //BA.debugLineNum = 502;BA.debugLine="HoldLock=False";
_vvvvvvv6 = anywheresoftware.b4a.keywords.Common.False;
 //BA.debugLineNum = 503;BA.debugLine="If HoldColor=99 Then Return";
if (_vvvvvvvvvv1==99) { 
if (true) return "";};
 //BA.debugLineNum = 504;BA.debugLine="ClearHold";
_vvvvvv7();
 //BA.debugLineNum = 505;BA.debugLine="Dim tempmod As Byte";
_tempmod = (byte)0;
 //BA.debugLineNum = 506;BA.debugLine="For Each dot As Short In GetNewMino(HoldColor,Hol";
{
final short[] group5 = _vvvvvvv5(_vvvvvvvvvv1,_vvvvvvvvvv2);
final int groupLen5 = group5.length
;int index5 = 0;
;
for (; index5 < groupLen5;index5++){
_dot = group5[index5];
 //BA.debugLineNum = 507;BA.debugLine="tempmod=(dot Mod 10)+(Floor(dot/10)-1)*4";
_tempmod = (byte) ((_dot%10)+(anywheresoftware.b4a.keywords.Common.Floor(_dot/(double)10)-1)*4);
 //BA.debugLineNum = 508;BA.debugLine="If tempmod>16 Then";
if (_tempmod>16) { 
 //BA.debugLineNum = 509;BA.debugLine="Log(tempmod)";
anywheresoftware.b4a.keywords.Common.LogImpl("51703944",BA.NumberToString(_tempmod),0);
 }else {
 //BA.debugLineNum = 511;BA.debugLine="HoldBox(tempmod).Visible=False";
mostCurrent._vvvvvv0[(int) (_tempmod)].setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 512;BA.debugLine="HoldBox(tempmod).setbackgroundimage(color(HoldC";
mostCurrent._vvvvvv0[(int) (_tempmod)].SetBackgroundImageNew((android.graphics.Bitmap)(mostCurrent._vvv7[(int) (_vvvvvvvvvv1)].getObject()));
 //BA.debugLineNum = 513;BA.debugLine="HoldBox(tempmod).SetVisibleAnimated(500,True)";
mostCurrent._vvvvvv0[(int) (_tempmod)].SetVisibleAnimated((int) (500),anywheresoftware.b4a.keywords.Common.True);
 };
 }
};
 //BA.debugLineNum = 516;BA.debugLine="End Sub";
return "";
}
public static String  _vvvvvvvvv3(short[] _temp) throws Exception{
byte _tempmod = (byte)0;
short _dot = (short)0;
 //BA.debugLineNum = 456;BA.debugLine="Sub UpdateNextBox(temp() As Short)";
 //BA.debugLineNum = 457;BA.debugLine="ClearPreview";
_vvvvvv6();
 //BA.debugLineNum = 458;BA.debugLine="Dim tempmod As Byte";
_tempmod = (byte)0;
 //BA.debugLineNum = 459;BA.debugLine="For Each dot As Short In temp";
{
final short[] group3 = _temp;
final int groupLen3 = group3.length
;int index3 = 0;
;
for (; index3 < groupLen3;index3++){
_dot = group3[index3];
 //BA.debugLineNum = 460;BA.debugLine="tempmod=(dot Mod 10)+Floor(dot/10)*4";
_tempmod = (byte) ((_dot%10)+anywheresoftware.b4a.keywords.Common.Floor(_dot/(double)10)*4);
 //BA.debugLineNum = 461;BA.debugLine="NextBox(tempmod).Visible=False";
mostCurrent._vvvvvvv1[(int) (_tempmod)].setVisible(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 462;BA.debugLine="NextBox(tempmod).setbackgroundimage(color(NextPi";
mostCurrent._vvvvvvv1[(int) (_tempmod)].SetBackgroundImageNew((android.graphics.Bitmap)(mostCurrent._vvv7[(int) (_vvvvvvvvv2-1)].getObject()));
 //BA.debugLineNum = 463;BA.debugLine="NextBox(tempmod).SetVisibleAnimated(500,True)";
mostCurrent._vvvvvvv1[(int) (_tempmod)].SetVisibleAnimated((int) (500),anywheresoftware.b4a.keywords.Common.True);
 }
};
 //BA.debugLineNum = 465;BA.debugLine="End Sub";
return "";
}
public static String  _vvvvvvvvvvvv3() throws Exception{
byte _count = (byte)0;
byte _zapcount = (byte)0;
Object _x = null;
int _i = 0;
int _j = 0;
int _k = 0;
int _bestscore2 = 0;
 //BA.debugLineNum = 518;BA.debugLine="Sub Zap";
 //BA.debugLineNum = 519;BA.debugLine="Dim count As Byte=0";
_count = (byte) (0);
 //BA.debugLineNum = 520;BA.debugLine="Dim zapcount As Byte=0";
_zapcount = (byte) (0);
 //BA.debugLineNum = 521;BA.debugLine="Dim x As Object";
_x = new Object();
 //BA.debugLineNum = 522;BA.debugLine="For i=0 To 22-1";
{
final int step4 = 1;
final int limit4 = (int) (22-1);
_i = (int) (0) ;
for (;_i <= limit4 ;_i = _i + step4 ) {
 //BA.debugLineNum = 523;BA.debugLine="count=0";
_count = (byte) (0);
 //BA.debugLineNum = 524;BA.debugLine="For j=i*10+0 To i*10+10-1";
{
final int step6 = 1;
final int limit6 = (int) (_i*10+10-1);
_j = (int) (_i*10+0) ;
for (;_j <= limit6 ;_j = _j + step6 ) {
 //BA.debugLineNum = 525;BA.debugLine="x=Box(j).Tag";
_x = mostCurrent._vvv6[_j].getTag();
 //BA.debugLineNum = 526;BA.debugLine="If x<>7 Then";
if ((_x).equals((Object)(7)) == false) { 
 //BA.debugLineNum = 527;BA.debugLine="count=count+1";
_count = (byte) (_count+1);
 };
 }
};
 //BA.debugLineNum = 530;BA.debugLine="If count=10 Then";
if (_count==10) { 
 //BA.debugLineNum = 531;BA.debugLine="PlaySound(soundzap)";
_vvvv3(_vv3);
 //BA.debugLineNum = 532;BA.debugLine="zapcount=zapcount+1";
_zapcount = (byte) (_zapcount+1);
 //BA.debugLineNum = 533;BA.debugLine="Timer.Enabled=False";
_v5.setEnabled(anywheresoftware.b4a.keywords.Common.False);
 //BA.debugLineNum = 534;BA.debugLine="For j=i*10+0 To i*10+10-1";
{
final int step16 = 1;
final int limit16 = (int) (_i*10+10-1);
_j = (int) (_i*10+0) ;
for (;_j <= limit16 ;_j = _j + step16 ) {
 //BA.debugLineNum = 535;BA.debugLine="Box(j).setbackgroundimage(color(8))";
mostCurrent._vvv6[_j].SetBackgroundImageNew((android.graphics.Bitmap)(mostCurrent._vvv7[(int) (8)].getObject()));
 //BA.debugLineNum = 536;BA.debugLine="For k=1 To 5";
{
final int step18 = 1;
final int limit18 = (int) (5);
_k = (int) (1) ;
for (;_k <= limit18 ;_k = _k + step18 ) {
 //BA.debugLineNum = 537;BA.debugLine="DoEvents";
anywheresoftware.b4a.keywords.Common.DoEvents();
 }
};
 //BA.debugLineNum = 539;BA.debugLine="Box(j).Tag=7";
mostCurrent._vvv6[_j].setTag((Object)(7));
 //BA.debugLineNum = 540;BA.debugLine="Box(j).setbackgroundimage(color(Box(j).Tag))";
mostCurrent._vvv6[_j].SetBackgroundImageNew((android.graphics.Bitmap)(mostCurrent._vvv7[(int)(BA.ObjectToNumber(mostCurrent._vvv6[_j].getTag()))].getObject()));
 }
};
 //BA.debugLineNum = 542;BA.debugLine="Timer.Enabled=True";
_v5.setEnabled(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 543;BA.debugLine="For j=i*10-1 To 0 Step -1";
{
final int step25 = -1;
final int limit25 = (int) (0);
_j = (int) (_i*10-1) ;
for (;_j >= limit25 ;_j = _j + step25 ) {
 //BA.debugLineNum = 544;BA.debugLine="Box(j+10).Tag=Box(j).Tag";
mostCurrent._vvv6[(int) (_j+10)].setTag(mostCurrent._vvv6[_j].getTag());
 //BA.debugLineNum = 545;BA.debugLine="Box(j).Tag=7";
mostCurrent._vvv6[_j].setTag((Object)(7));
 //BA.debugLineNum = 546;BA.debugLine="Box(j+10).setbackgroundimage(color(Box(j+10).T";
mostCurrent._vvv6[(int) (_j+10)].SetBackgroundImageNew((android.graphics.Bitmap)(mostCurrent._vvv7[(int)(BA.ObjectToNumber(mostCurrent._vvv6[(int) (_j+10)].getTag()))].getObject()));
 }
};
 //BA.debugLineNum = 549;BA.debugLine="ScoreCount=ScoreCount+1";
_vvvvvvvv5 = (int) (_vvvvvvvv5+1);
 };
 }
};
 //BA.debugLineNum = 552;BA.debugLine="Select zapcount";
switch (BA.switchObjectToInt(_zapcount,(byte) (2),(byte) (3),(byte) (4))) {
case 0: {
 //BA.debugLineNum = 554;BA.debugLine="ShowBanner(\"Wow!\" & CRLF & \"+1\")";
_vvvvvvvvvvv5("Wow!"+anywheresoftware.b4a.keywords.Common.CRLF+"+1");
 //BA.debugLineNum = 555;BA.debugLine="ScoreCount=ScoreCount+1";
_vvvvvvvv5 = (int) (_vvvvvvvv5+1);
 break; }
case 1: {
 //BA.debugLineNum = 557;BA.debugLine="ShowBanner(\"Superb!\" & CRLF & \"+2\")";
_vvvvvvvvvvv5("Superb!"+anywheresoftware.b4a.keywords.Common.CRLF+"+2");
 //BA.debugLineNum = 558;BA.debugLine="ScoreCount=ScoreCount+2";
_vvvvvvvv5 = (int) (_vvvvvvvv5+2);
 break; }
case 2: {
 //BA.debugLineNum = 560;BA.debugLine="ShowBanner(\"Tetris!\" & CRLF & \"+4\")";
_vvvvvvvvvvv5("Tetris!"+anywheresoftware.b4a.keywords.Common.CRLF+"+4");
 //BA.debugLineNum = 561;BA.debugLine="ScoreCount=ScoreCount+4";
_vvvvvvvv5 = (int) (_vvvvvvvv5+4);
 break; }
}
;
 //BA.debugLineNum = 563;BA.debugLine="If KVS.ContainsKey(\"best\") Then";
if (_v7._containskey("best")) { 
 //BA.debugLineNum = 564;BA.debugLine="Dim bestscore2 As Int";
_bestscore2 = 0;
 //BA.debugLineNum = 565;BA.debugLine="bestscore2=KVS.Get(\"best\")";
_bestscore2 = (int)(BA.ObjectToNumber(_v7._get("best")));
 //BA.debugLineNum = 566;BA.debugLine="If bestscore2<ScoreCount And Not(HighScoreAnnoun";
if (_bestscore2<_vvvvvvvv5 && anywheresoftware.b4a.keywords.Common.Not(_vvvvvvvvvv4)) { 
 //BA.debugLineNum = 567;BA.debugLine="PlaySound(soundexcellent)";
_vvvv3(_vvv1);
 //BA.debugLineNum = 568;BA.debugLine="ShowBanner(\"New Record\")";
_vvvvvvvvvvv5("New Record");
 //BA.debugLineNum = 569;BA.debugLine="HighScoreAnnounced=True";
_vvvvvvvvvv4 = anywheresoftware.b4a.keywords.Common.True;
 };
 };
 //BA.debugLineNum = 572;BA.debugLine="score.Text=\"Score\" & CRLF & ScoreCount";
mostCurrent._score.setText(BA.ObjectToCharSequence("Score"+anywheresoftware.b4a.keywords.Common.CRLF+BA.NumberToString(_vvvvvvvv5)));
 //BA.debugLineNum = 576;BA.debugLine="Delta_Time=1000-9*ScoreCount";
_delta_time = (float) (1000-9*_vvvvvvvv5);
 //BA.debugLineNum = 577;BA.debugLine="If Delta_Time<100 Then Delta_Time=100";
if (_delta_time<100) { 
_delta_time = (float) (100);};
 //BA.debugLineNum = 578;BA.debugLine="Timer.Initialize(\"GameLoop\", Delta_Time)' * 1000)";
_v5.Initialize(processBA,"GameLoop",(long) (_delta_time));
 //BA.debugLineNum = 579;BA.debugLine="Timer.Enabled=True";
_v5.setEnabled(anywheresoftware.b4a.keywords.Common.True);
 //BA.debugLineNum = 580;BA.debugLine="End Sub";
return "";
}
}
