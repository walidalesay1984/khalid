package com.khalid.english

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.widget.*
import android.graphics.Color
import android.graphics.Typeface
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

data class Word(val en:String, val ar:String, val emoji:String)

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var tts: TextToSpeech
    private var ttsReady = false
    private val prefs by lazy { getSharedPreferences("khalid_local_db", Context.MODE_PRIVATE) }
    private val navy = Color.rgb(23,62,112)
    private val gold = Color.rgb(198,164,92)
    private val words = mutableListOf<Word>()
    private var index = 0
    private var count = 0
    private lateinit var root: LinearLayout
    private lateinit var counter: TextView
    private lateinit var progress: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadWords()
        index = prefs.getInt("current_index", 0).coerceIn(0, words.lastIndex.coerceAtLeast(0))
        count = prefs.getInt("repeat_count", 0).coerceIn(0,5)
        tts = TextToSpeech(this, this)
        buildUi()
    }

    private fun loadWords() {
        val defaults = listOf(
            Word("Teacher","معلّم","👨‍🏫"), Word("School","مدرسة","🏫"),
            Word("Housewife","ربة منزل","🏠"), Word("Engineer","مهندس","👷"),
            Word("Architect","مهندس معماري","📐"), Word("Doctor","طبيب","🩺"),
            Word("Nurse","ممرض / ممرضة","👩‍⚕️"), Word("Hospital","مستشفى","🏥"),
            Word("Pilot","طيار","✈️"), Word("Airport","مطار","🛫"),
            Word("Cook","طباخ","👨‍🍳"), Word("Labor","عامل / عمل","🧰"),
            Word("Restaurant","مطعم","🍽️")
        )
        words.addAll(defaults)
        val saved = prefs.getString("extra_words", "[]") ?: "[]"
        try {
            val arr = JSONArray(saved)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                words.add(Word(o.getString("en"),o.getString("ar"),o.optString("emoji","📘")))
            }
        } catch (_: Exception) {}
    }

    private fun buildUi() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(24,28,24,24)
            setBackgroundColor(Color.rgb(245,247,250))
        }
        val title = TextView(this).apply {
            text = "خالد يتعلم الإنجليزية"
            textSize = 25f; setTextColor(navy); typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER; setPadding(0,8,0,20)
        }
        root.addView(title, matchWrap())
        progress = text("",16,navy,true).also { root.addView(it, matchWrap()) }
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            setPadding(18,28,18,24); setBackgroundColor(Color.WHITE)
        }
        val emoji = text("",64,navy,false).also { card.addView(it, matchWrap()) }
        val english = text("",34,navy,true).also { card.addView(it, matchWrap()) }
        val arabic = text("",22,Color.DKGRAY,false).also { card.addView(it, matchWrap()) }
        counter = text("",24,Color.rgb(20,130,75),true).also { card.addView(it, matchWrap()) }
        root.addView(card, LinearLayout.LayoutParams(-1,0,1f).apply { setMargins(0,22,0,18) })
        val listen = button("🔊 استمع إلى الكلمة", navy) { speak() }
        root.addView(listen, matchWrap())
        val repeat = button("⭐ خالد نطقها بشكل صحيح", Color.rgb(25,130,75)) { markRepeat() }
        root.addView(repeat, matchWrap())
        root.addView(button("إعادة المحاولة", Color.DKGRAY) { count=0; save(); refresh() }, matchWrap())
        root.addView(button("الكلمة التالية", gold) { nextWord() }, matchWrap())
        root.addView(button("＋ إضافة كلمة جديدة", Color.rgb(90,90,110)) { addWordDialog() }, matchWrap())
        setContentView(root)
        root.tag = listOf(emoji,english,arabic)
        refresh()
    }

    private fun text(s:String,size:Float,color:Int,bold:Boolean) = TextView(this).apply {
        text=s; textSize=size; setTextColor(color); gravity=Gravity.CENTER
        if (bold) typeface=Typeface.DEFAULT_BOLD
        setPadding(4,9,4,9)
    }
    private fun matchWrap() = LinearLayout.LayoutParams(-1,-2).apply { setMargins(0,5,0,5) }
    private fun button(label:String,color:Int, action:()->Unit) = Button(this).apply {
        text=label; textSize=17f; setTextColor(Color.WHITE); setBackgroundTintList(android.content.res.ColorStateList.valueOf(color))
        setOnClickListener { action() }
    }

    private fun refresh() {
        if (words.isEmpty()) return
        val w=words[index]
        val views=root.tag as List<*>
        (views[0] as TextView).text=w.emoji
        (views[1] as TextView).text=w.en
        (views[2] as TextView).text=w.ar
        progress.text="الكلمة ${index+1} من ${words.size}"
        counter.text="التكرار الصحيح: $count / 5"
        prefs.edit().putInt("current_index",index).putInt("repeat_count",count).apply()
    }
    private fun speak() {
        if (ttsReady) tts.speak(words[index].en,TextToSpeech.QUEUE_FLUSH,null,"khalid_word")
        else Toast.makeText(this,"الصوت غير جاهز بعد",Toast.LENGTH_SHORT).show()
    }
    private fun markRepeat() {
        if (count<5) count++
        refresh()
        if (count==5) Toast.makeText(this,"أحسنت يا خالد! ⭐",Toast.LENGTH_LONG).show()
    }
    private fun nextWord() {
        if (count<5) { Toast.makeText(this,"أكمل خمس مرات صحيحة أولاً",Toast.LENGTH_SHORT).show(); return }
        if (index<words.lastIndex) { index++; count=0; refresh(); speak() }
        else Toast.makeText(this,"ممتاز! أنهيت كل الكلمات 🏆",Toast.LENGTH_LONG).show()
    }
    private fun addWordDialog() {
        val box=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(24,8,24,8) }
        val en=EditText(this).apply { hint="English word" }
        val ar=EditText(this).apply { hint="المعنى بالعربية" }
        box.addView(en); box.addView(ar)
        AlertDialog.Builder(this).setTitle("إضافة كلمة").setView(box)
            .setPositiveButton("حفظ") { _,_ ->
                val e=en.text.toString().trim(); val a=ar.text.toString().trim()
                if(e.isNotEmpty() && a.isNotEmpty()) {
                    words.add(Word(e,a,"📘"))
                    val arr=JSONArray()
                    words.drop(13).forEach { w -> arr.put(JSONObject().put("en",w.en).put("ar",w.ar).put("emoji",w.emoji)) }
                    prefs.edit().putString("extra_words",arr.toString()).apply()
                    Toast.makeText(this,"تم حفظ الكلمة على هذا الجهاز",Toast.LENGTH_SHORT).show()
                    refresh()
                }
            }.setNegativeButton("إلغاء",null).show()
    }
    private fun save() { prefs.edit().putInt("repeat_count",count).apply() }
    override fun onInit(status:Int) {
        if(status==TextToSpeech.SUCCESS) {
            val result=tts.setLanguage(Locale.US)
            ttsReady=result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED
            if(!ttsReady) Toast.makeText(this,"ثبّت بيانات الصوت الإنجليزي على الجهاز لاستخدام النطق دون إنترنت",Toast.LENGTH_LONG).show()
        }
    }
    override fun onDestroy() { if(::tts.isInitialized) { tts.stop(); tts.shutdown() }; super.onDestroy() }
}
