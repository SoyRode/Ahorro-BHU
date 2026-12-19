package uy.com.ahorrobhu

import android.Manifest
import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.graphics.Color
import android.view.ViewGroup
import android.widget.*
import java.time.*

class MainActivity : Activity() {
 private lateinit var root: LinearLayout
 private fun label(t: String, size: Float = 17f): TextView = TextView(this).apply { text=t; textSize=size; setTextColor(Color.rgb(22,45,70)); setPadding(0,12,0,8) }
 private fun field(v: String, hint: String): EditText = EditText(this).apply { setText(v); this.hint=hint; setSingleLine(true) }
 private fun button(t: String, action: ()->Unit) { root.addView(Button(this).apply { text=t; setOnClickListener { action() } }) }
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); render(); if (Build.VERSION.SDK_INT>=33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 10); Savings.schedule(this) }
 private fun render() {
  root = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(30,30,30,30); setBackgroundColor(Color.WHITE) }
  val scroll = ScrollView(this); scroll.addView(root); setContentView(scroll)
  root.addView(label("AHORRO BHU", 27f))
  root.addView(label(if (Savings.paid(this)) "✓ Depósito de este mes realizado" else "Depósito pendiente este mes", 19f))
  root.addView(label("Próximo aviso: ${Savings.next(this).toLocalDate()} a las ${Savings.hour(this)}:00"))
  val p = Savings.prefs(this)
  val amount = field(p.getString("amount", "") ?: "", "Monto mensual en pesos (opcional)"); root.addView(label("Monto mensual ($ UYU)")); root.addView(amount)
  val day = field(Savings.day(this).toString(), "Día del mes (1-28)"); root.addView(label("Día del recordatorio")); root.addView(day)
  val hour = field(Savings.hour(this).toString(), "Hora (0-23)"); root.addView(label("Hora del recordatorio")); root.addView(hour)
  button("Guardar configuración") {
   val d=day.text.toString().toIntOrNull(); val h=hour.text.toString().toIntOrNull()
   if (d==null || d !in 1..28 || h==null || h !in 0..23) Toast.makeText(this,"Día 1-28 y hora 0-23",Toast.LENGTH_LONG).show()
   else { p.edit().putInt("day",d).putInt("hour",h).putString("amount",amount.text.toString()).apply(); Savings.schedule(this); render() }
  }
  button("✓ Marcar depósito como realizado") { p.edit().putString("paid",YearMonth.now().toString()).apply(); Savings.schedule(this); render() }
  button("Desmarcar depósito de este mes") { p.edit().remove("paid").apply(); Savings.schedule(this); render() }
  root.addView(label("Unidad Indexada (UI)",22f))
  root.addView(label("La consulta oficial automática aún no está integrada. Podés guardar manualmente el valor publicado por el INE; se mostrará en el widget con su fecha.",14f))
  val ui=field(p.getString("ui_value","")?:"","Valor UI en pesos (ej.: 6,75)"); root.addView(ui)
  val date=field(p.getString("ui_date",LocalDate.now().toString())?:"", "Fecha del valor (AAAA-MM-DD)"); root.addView(date)
  button("Guardar valor de UI") {
   val value=ui.text.toString().replace(',','.').toDoubleOrNull()
   val validDate=runCatching { LocalDate.parse(date.text.toString()) }.isSuccess
   if (value==null || value<=0 || !validDate) Toast.makeText(this,"Ingresá un valor positivo y fecha AAAA-MM-DD",Toast.LENGTH_LONG).show()
   else { p.edit().putString("ui_value",ui.text.toString()).putString("ui_date",date.text.toString()).apply(); Savings.updateWidget(this); render() }
  }
  button("Consultar UI en sitio oficial del INE") { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.gub.uy/instituto-nacional-estadistica/"))) }
  val amountValue=amount.text.toString().replace(',','.').toDoubleOrNull()
  val uiValue=(p.getString("ui_value","")?:"").replace(',','.').toDoubleOrNull()
  if (amountValue!=null && uiValue!=null && uiValue>0) root.addView(label("Equivalente aproximado: %.2f UI".format(java.util.Locale.US, amountValue/uiValue)))
  root.addView(label("Los avisos de Android pueden demorarse por restricciones de batería. Activá las notificaciones para esta aplicación.",13f))
 }
}
