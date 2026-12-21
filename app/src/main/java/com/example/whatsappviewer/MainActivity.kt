package com.example.whatsappviewer

import android.app.Activity
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import android.text.TextWatcher
import android.text.Editable
import android.content.Intent

data class Msg(val date:String,val time:String,val sender:String,val body:String)

class MainActivity:Activity(){
 private val msgs=mutableListOf<Msg>()
 private lateinit var chat:LinearLayout
 private lateinit var search:EditText
 private lateinit var status:TextView
 override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){
  super.onActivityResult(requestCode,resultCode,data)
  if(requestCode==1&&resultCode==RESULT_OK) data?.data?.let{load(it)}
 }
 override fun onCreate(savedInstanceState:Bundle?){
  super.onCreate(savedInstanceState)
  val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setBackgroundColor(Color.rgb(239,234,226))}
  val head=TextView(this).apply{text="Chat Export Viewer";textSize=21f;setTextColor(Color.WHITE);setPadding(18,20,18,20);setBackgroundColor(Color.rgb(7,94,84))}
  root.addView(head)
  val bar=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
  val btn=Button(this).apply{text="Import TXT";setOnClickListener{startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply{addCategory(Intent.CATEGORY_OPENABLE);type="*/*"},1)}}
  search=EditText(this).apply{hint="Search chat";maxLines=1;setSingleLine(true)}
  bar.addView(btn);bar.addView(search,LinearLayout.LayoutParams(0,-2,1f));root.addView(bar)
  status=TextView(this).apply{text="Import a WhatsApp exported chat (.txt)";setPadding(12,8,12,8)}
  root.addView(status)
  val scroll=ScrollView(this);chat=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(8,8,8,8)}
  scroll.addView(chat);root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
  search.addTextChangedListener(object:TextWatcher{override fun beforeTextChanged(s:CharSequence?,st:Int,c:Int,a:Int){};override fun onTextChanged(s:CharSequence?,st:Int,b:Int,c:Int){render(s.toString())};override fun afterTextChanged(e:Editable?){}})
  setContentView(root)
 }
 private fun load(uri:Uri){
  msgs.clear()
  try{
   val pattern=Regex("""^(\d{1,2}[./-]\d{1,2}[./-]\d{2,4}),?\s+(.+?)\s+-\s+([^:]+):\s?(.*)$""")
   var current:Msg?=null
   contentResolver.openInputStream(uri)!!.bufferedReader(Charsets.UTF_8).forEachLine{line->
    val m=pattern.matchEntire(line)
    if(m!=null){current?.let{msgs.add(it)};current=Msg(m.groupValues[1],m.groupValues[2],m.groupValues[3],m.groupValues[4])}
    else if(current!=null) current=current!!.copy(body=current!!.body+"\n"+line)
   }
   current?.let{msgs.add(it)}
   status.text="Loaded ${msgs.size} messages • Offline viewer"
   render("")
  }catch(e:Exception){status.text="Unable to parse this export. Try a WhatsApp TXT file."}
 }
 private fun render(q:String){
  chat.removeAllViews()
  val shown=msgs.filter{q.isBlank()||it.body.contains(q,true)||it.sender.contains(q,true)||it.date.contains(q,true)}
  shown.forEach{m->
   val bubble=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(13,9,13,9);setBackgroundColor(if(m.sender.equals("You",true))Color.rgb(211,245,202) else Color.WHITE);elevation=2f}
   bubble.addView(TextView(this).apply{text=m.sender;textSize=13f;setTextColor(Color.rgb(7,94,84));setTypeface(null,1)})
   bubble.addView(TextView(this).apply{text=m.body;textSize=16f;setTextColor(Color.DKGRAY);setPadding(0,5,0,5)})
   bubble.addView(TextView(this).apply{text="${m.date}  ${m.time}";textSize=10f;setTextColor(Color.GRAY);gravity=Gravity.END})
   val row=LinearLayout(this).apply{gravity=if(m.sender.equals("You",true))Gravity.END else Gravity.START;setPadding(0,3,0,8)}
   row.addView(bubble,LinearLayout.LayoutParams((resources.displayMetrics.widthPixels*.82).toInt(),-2));chat.addView(row)
  }
  if(shown.isEmpty()&&msgs.isNotEmpty())chat.addView(TextView(this).apply{text="No matching messages";setPadding(16,24,16,24)})
 }
}
