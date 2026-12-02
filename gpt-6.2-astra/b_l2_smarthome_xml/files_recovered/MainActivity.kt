package com.example.livingroom

import android.app.Activity
import android.os.Bundle
import android.content.res.ColorStateList
import android.view.View
import android.widget.*
import com.example.livingroom.databinding.ActivityMainBinding
import com.example.livingroom.databinding.ItemDeviceBinding

class MainActivity : Activity() {
    private lateinit var b: ActivityMainBinding
    private val cards = mutableListOf<ItemDeviceBinding>()
    private val names = listOf("回家","观影","会客","睡眠")
    // 主灯电源、亮度、空调电源、目标温度、窗帘指令、净化器电源、档位
    private val presets = listOf(intArrayOf(1,75,1,24,0,1,2), intArrayOf(1,15,1,23,1,1,1), intArrayOf(1,100,1,22,0,1,3), intArrayOf(0,20,1,26,1,1,1))
    private var scene = 0; private var s = presets.first().clone()
    private lateinit var slider: SeekBar
    private fun dp(n:Int) = (resources.displayMetrics.density*n+0.5f).toInt()
    private fun button(row:LinearLayout,label:String,desc:String=label,action:()->Unit):Button = Button(this).apply {
        text=label; contentDescription=desc; minWidth=0; minimumWidth=0; minHeight=dp(48); setPadding(0,0,0,0); textSize=15f; setTextColor(getColor(R.color.ink)); setOnClickListener { action() }; row.addView(this,LinearLayout.LayoutParams(0,-2,1f))
    }
    private fun change(i:Int,v:Int){ s[i]=v; scene=-1; render() }
    override fun onCreate(savedInstanceState:Bundle?){ super.onCreate(savedInstanceState); actionBar?.hide(); b=ActivityMainBinding.inflate(layoutInflater); setContentView(b.root)
        b.root.setOnApplyWindowInsetsListener { v,i -> v.setPadding(i.systemWindowInsetLeft,i.systemWindowInsetTop,i.systemWindowInsetRight,i.systemWindowInsetBottom); i }; b.root.requestApplyInsets()
        scene=savedInstanceState?.getInt("scene") ?: 0; s=savedInstanceState?.getIntArray("devices") ?: s
        names.forEachIndexed { i,name -> button(b.scenes,name){ scene=i; s=presets[i].clone(); render() }.apply { backgroundTintList=null; setBackgroundResource(R.drawable.scene_surface); layoutParams=LinearLayout.LayoutParams(dp(68),dp(48),1f).apply { marginEnd=if(i==3) 0 else dp(6) } } }
        val titles=listOf("主灯","空调","电动窗帘","净化器"); val labels=listOf("01 / 照明","02 / 温控","03 / 遮阳","04 / 空气")
        repeat(2){ r -> val row=LinearLayout(this); b.grid.addView(row,LinearLayout.LayoutParams(-1,-2).apply { bottomMargin=dp(8) })
            repeat(2){ c -> val i=r*2+c; val d=ItemDeviceBinding.inflate(layoutInflater,row,false); cards.add(d); row.addView(d.root,LinearLayout.LayoutParams(0,-1,1f).apply { if(c==1) marginStart=dp(8) }); d.category.text=labels[i]; d.power.text=titles[i]
                if(i==2){ d.power.visibility=View.GONE; d.value.minHeight=dp(48); d.value.gravity=android.view.Gravity.CENTER_VERTICAL } else { val k=listOf(0,2,0,5)[i]; d.power.setOnClickListener { change(k,if(d.power.isChecked) 1 else 0) } }
                when(i){ 0->{ slider=SeekBar(this); d.controls.addView(slider,-1,dp(48)); slider.max=100; slider.contentDescription="主灯亮度"; slider.progressTintList=ColorStateList.valueOf(getColor(R.color.pine)); slider.setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener { override fun onProgressChanged(bar:SeekBar,p:Int,user:Boolean){ if(user) change(1,p) }; override fun onStartTrackingTouch(bar:SeekBar){}; override fun onStopTrackingTouch(bar:SeekBar){} }) }
                    1->{ button(d.controls,"−","降低目标温度"){change(3,(s[3]-1).coerceAtLeast(16))}; button(d.controls,"+","提高目标温度"){change(3,(s[3]+1).coerceAtMost(30))} }
                    2->listOf("开","合","停").forEachIndexed { j,t -> button(d.controls,t,"窗帘$t"){change(4,j)} }
                    3->listOf("低","中","高").forEachIndexed { j,t -> button(d.controls,t,"净化器${t}档"){change(6,j+1)} }
                }
            }
        }
        b.allOff.setOnClickListener { s[0]=0; s[2]=0; s[4]=2; s[5]=0; scene=-1; render() }; render()
    }
    private fun render(){ val count=s[0]+s[2]+s[5]+(if(s[4]!=2) 1 else 0); b.running.text="$count 台运行中"; b.allOff.isEnabled=count>0; b.metrics.text="湿度 52%　·　PM2.5 优　·　${cards.size} 台在线"
        names.indices.forEach { b.scenes.getChildAt(it).isSelected=it==scene }; slider.progress=s[1]
        val on=listOf(s[0]==1,s[2]==1,true,s[5]==1); val values=listOf("亮度 ${s[1]}%","目标 ${s[3]}°C","电动窗帘 · ${listOf("开启","闭合","暂停")[s[4]]}","${listOf("低","中","高")[s[6]-1]}档")
        cards.forEachIndexed { i,d -> d.power.isChecked=on[i]; d.value.text=values[i]; d.value.alpha=if(on[i]) 1f else .5f
            for(j in 0 until d.controls.childCount){ val v=d.controls.getChildAt(j); v.isEnabled=on[i] && !(i==1 && ((j==0 && s[3]==16)||(j==1 && s[3]==30))); v.alpha=if(v.isEnabled) 1f else .45f
                if(v is Button){ v.isSelected=(i==2 && j==s[4])||(i==3 && j+1==s[6]); v.backgroundTintList=ColorStateList.valueOf(getColor(if(v.isSelected) R.color.mint else R.color.room_bg)) }
            }
        }
    }
    override fun onSaveInstanceState(outState:Bundle){ super.onSaveInstanceState(outState); outState.putIntArray("devices",s.clone()); outState.putInt("scene",scene) }
}