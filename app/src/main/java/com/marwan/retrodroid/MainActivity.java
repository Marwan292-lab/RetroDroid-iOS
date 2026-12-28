package com.marwan.retrodroid;
import android.app.*;import android.os.*;import android.content.*;import android.net.Uri;import android.provider.OpenableColumns;import android.database.Cursor;import android.graphics.Color;import android.view.*;import android.widget.*;
public class MainActivity extends Activity {
 TextView status; Spinner version; String selected="No firmware selected"; static final int PICK=40;
 TextView text(String s,int size){TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(Color.rgb(24,35,55));v.setPadding(0,10,0,10);return v;}
 Button button(String s){Button b=new Button(this);b.setText(s);return b;}
 public void onCreate(Bundle b){super.onCreate(b); ScrollView scroll=new ScrollView(this); LinearLayout col=new LinearLayout(this);col.setOrientation(1);col.setPadding(24,30,24,24);scroll.addView(col);
 col.addView(text("RetroDroid iOS",28));col.addView(text("Experimental older-iOS firmware workspace • v0.1",15));
 col.addView(text("Select target version",18));version=new Spinner(this);String[] choices={"iOS 15 (research target)","iOS 16 (research target)"};ArrayAdapter<String> a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,choices);version.setAdapter(a);col.addView(version);
 Button pick=button("Choose local IPSW");col.addView(pick);pick.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,PICK);});
 Button check=button("Check Android device");col.addView(check);check.setOnClickListener(v->{ActivityManager am=(ActivityManager)getSystemService(ACTIVITY_SERVICE);ActivityManager.MemoryInfo m=new ActivityManager.MemoryInfo();am.getMemoryInfo(m);long gb=m.totalMem/(1024L*1024*1024);status.setText("CPU: "+android.os.Build.SUPPORTED_ABIS[0]+"\nRAM: approximately "+gb+" GiB\nAndroid: "+Build.VERSION.RELEASE+"\nFirmware: "+selected+"\nStatus: compatibility not validated for real iOS execution.");});
 status=text("No firmware selected. No iOS runtime is implemented.",15);col.addView(status);
 col.addView(text("Safety: this app does not flash Android, modify boot partitions, download Apple firmware, or run iOS. Selecting an IPSW only records its filename.",14));
 setContentView(scroll);}
 @Override protected void onActivityResult(int r,int c,Intent data){super.onActivityResult(r,c,data);if(r==PICK&&c==RESULT_OK&&data!=null){Uri u=data.getData();String name="Selected file";try(Cursor cursor=getContentResolver().query(u,null,null,null,null)){if(cursor!=null&&cursor.moveToFirst()){int ix=cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);if(ix>=0)name=cursor.getString(ix);}}selected=name;status.setText("Selected: "+name+"\nTarget: "+version.getSelectedItem()+"\nFirmware parsing and boot are not implemented.");}}
}
