package uy.com.ahorrobhu

import android.app.*
import android.appwidget.AppWidgetManager
import android.content.*
import android.os.Build
import android.widget.RemoteViews
import java.time.*
import java.time.format.DateTimeFormatter

object Savings {
 fun prefs(c: Context) = c.getSharedPreferences("savings", Context.MODE_PRIVATE)
 fun day(c: Context) = prefs(c).getInt("day", 15)
 fun hour(c: Context) = prefs(c).getInt("hour", 9)
 fun paid(c: Context): Boolean = prefs(c).getString("paid", "") == YearMonth.now().toString()
 fun next(c: Context): LocalDateTime {
  val now = LocalDateTime.now(); val ym = YearMonth.from(now)
  val current = ym.atDay(minOf(day(c), ym.lengthOfMonth())).atTime(hour(c), 0)
  val target = if (current.isAfter(now) && !paid(c)) current else {
   val next = ym.plusMonths(1); next.atDay(minOf(day(c), next.lengthOfMonth())).atTime(hour(c), 0)
  }
  return target
 }
 fun schedule(c: Context) {
  val am = c.getSystemService(AlarmManager::class.java)
  val pi = PendingIntent.getBroadcast(c, 1, Intent(c, ReminderReceiver::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
  am.cancel(pi)
  val epoch = next(c).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
  am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, epoch, pi)
  updateWidget(c)
 }
 fun updateWidget(c: Context) {
  val manager = AppWidgetManager.getInstance(c)
  val ids = manager.getAppWidgetIds(ComponentName(c, SavingsWidget::class.java))
  val rv = RemoteViews(c.packageName, R.layout.widget)
  rv.setTextViewText(R.id.widgetStatus, if (paid(c)) "Este mes: depositado ✓" else "Próximo: ${next(c).format(DateTimeFormatter.ofPattern("dd/MM HH:mm"))}")
  val ui = prefs(c).getString("ui_value", "") ?: ""
  val date = prefs(c).getString("ui_date", "") ?: ""
  rv.setTextViewText(R.id.widgetUi, if (ui.isBlank()) "UI: consultar en la app" else "UI: $ui ($date)")
  val intent = PendingIntent.getActivity(c, 0, Intent(c, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
  rv.setOnClickPendingIntent(R.id.widgetStatus, intent)
  manager.updateAppWidget(ids, rv)
 }
}
class ReminderReceiver : android.content.BroadcastReceiver() {
 override fun onReceive(context: Context, intent: Intent) {
  if (!Savings.paid(context)) {
   val manager = context.getSystemService(NotificationManager::class.java)
   manager.createNotificationChannel(NotificationChannel("deposit", "Depósitos BHU", NotificationManager.IMPORTANCE_HIGH))
   val pi = PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
   val n = Notification.Builder(context, "deposit").setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Depósito mensual BHU").setContentText("Recordá depositar tu ahorro. Abrí la app para marcarlo como realizado.").setContentIntent(pi).setAutoCancel(true).build()
   try { manager.notify(15, n) } catch (_: SecurityException) {}
  }
  Savings.schedule(context)
 }
}
class BootReceiver : android.content.BroadcastReceiver() { override fun onReceive(context: Context, intent: Intent) { Savings.schedule(context) } }
class SavingsWidget : android.appwidget.AppWidgetProvider() { override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) { Savings.updateWidget(context) } }
