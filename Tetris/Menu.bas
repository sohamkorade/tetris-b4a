B4A=true
Group=Default Group
ModulesStructureVersion=1
Type=Activity
Version=9.801
@EndOfDesignText@
#Region  Activity Attributes 
	#FullScreen: False
	#IncludeTitle: True
#End Region

Sub Process_Globals
	'These global variables will be declared once when the application starts.
	'These variables can be accessed from all modules.

End Sub

Sub Globals
	'These global variables will be redeclared each time the activity is created.
	'These variables can only be accessed from this module.
	Private GifPlayer1 As GifPlayer
	Private play As Button
End Sub

Sub Activity_Create(FirstTime As Boolean)
	'Do not forget to load the layout file created with the visual designer. For example:
	Activity.LoadLayout("menu")
File.Copy(File.DirAssets,"unnamed.gif",File.DirInternalCache,"unnamed.gif")
GifPlayer1.SetGifPath(File.DirInternalCache & "/unnamed.gif")
GifPlayer1.Play
End Sub

Sub Activity_Resume

End Sub

Sub Activity_Pause (UserClosed As Boolean)

End Sub


Sub quit_Click
	ExitApplication
End Sub

Sub play_Click
	StartActivity(Main)
End Sub