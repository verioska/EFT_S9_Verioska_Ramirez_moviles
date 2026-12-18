package cl.duoc.pizzagestion

import android.Manifest
import android.app.*
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.lifecycle.ViewModelProvider

class MainActivity : Activity() {
    private lateinit var vm: PizzaViewModel
    private lateinit var body: LinearLayout
    private val red = Color.rgb(174, 53, 31)
    private val statuses = listOf("En preparación", "En camino", "Entregado")
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        vm = ViewModelProvider.AndroidViewModelFactory.getInstance(application).create(PizzaViewModel::class.java)
        if (Build.VERSION.SDK_INT >= 26) getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel("pedidos", "Pedidos y promociones", NotificationManager.IMPORTANCE_DEFAULT))
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 10)
        loginScreen()
    }
    private fun text(value: String, size: Float = 16f, color: Int = Color.rgb(50,40,36)): TextView = TextView(this).apply { text = value; textSize = size; setTextColor(color); setPadding(0, 8, 0, 8) }
    private fun button(label: String, action: () -> Unit): Button = Button(this).apply { text = label; isAllCaps = false; setOnClickListener { safe(action) } }
    private fun input(hintText: String, initial: String = "", password: Boolean = false): EditText = EditText(this).apply { hint = hintText; setText(initial); setSingleLine(true); if(password) inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD }
    private fun column(): LinearLayout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(20, 12, 20, 12) }
    private fun screen(title: String, subtitle: String = "") {
        val scroll = ScrollView(this); body = column(); body.setPadding(28, 24, 28, 40); body.setBackgroundColor(Color.rgb(255,249,244)); scroll.addView(body); setContentView(scroll)
        body.addView(text("🍕  PIZZA GESTIÓN", 14f, red)); body.addView(text(title, 27f, Color.rgb(74,29,21)))
        if(subtitle.isNotEmpty()) body.addView(text(subtitle, 15f))
        body.alpha = 0f; body.animate().alpha(1f).setDuration(300).start()
    }
    private fun safe(action: () -> Unit) { try { action() } catch(e: Exception) { AlertDialog.Builder(this).setTitle("No se pudo completar").setMessage("Revisa los datos e inténtalo nuevamente. ${e.localizedMessage ?: ""}").setPositiveButton("Entendido", null).show() } }
    private fun alert(message: String) { Toast.makeText(this, message, Toast.LENGTH_LONG).show() }
    private fun field(parent: LinearLayout, label: String, value: String = "", password: Boolean = false): EditText { val f = input(label,value,password); parent.addView(f); return f }
    private fun spinner(parent: LinearLayout, values: List<String>, selected: String? = null): Spinner { val s = Spinner(this); s.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, values); if(selected != null) s.setSelection(values.indexOf(selected).coerceAtLeast(0)); parent.addView(s); return s }
    private fun dialog(title: String, content: LinearLayout, onSave: () -> Unit) {
        val scroll = ScrollView(this); scroll.addView(content)
        val d = AlertDialog.Builder(this).setTitle(title).setView(scroll).setNegativeButton("Cancelar",null).setPositiveButton("Guardar",null).create()
        d.setOnShowListener { d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener { safe { onSave(); d.dismiss() } } }; d.show()
    }
    private fun required(vararg values: String) { require(values.all { it.isNotBlank() }) { "Completa los campos obligatorios." } }
    private fun loginScreen() {
        vm.authenticated = false; screen("Bienvenido", "Administra pedidos, clientes y entregas desde un solo lugar.")
        val user = field(body,"Usuario"); val pass = field(body,"Contraseña", password = true)
        body.addView(button("Ingresar") { if(vm.store.login(user.text.toString().trim(),pass.text.toString())) { vm.authenticated = true; dashboard() } else alert("Usuario o contraseña incorrectos") })
        body.addView(button("Consultar mi pedido") { customerSearch() })
        body.addView(button("¿Olvidaste tu contraseña?") { AlertDialog.Builder(this).setTitle("Recuperación de contraseña").setMessage("Esta versión local no cuenta con correo ni servidor de recuperación. Para recuperar el acceso es necesario configurar un servicio de autenticación. Si aún conoces tu clave, puedes cambiarla dentro de la aplicación.").setPositiveButton("Entendido",null).show() })
        body.addView(text("Demostración local · usuario: admin · clave inicial: Pizza123", 13f))
    }
    private fun dashboard() {
        screen("Panel principal", "¿Qué necesitas gestionar hoy?")
        val orders = vm.store.orders(); val clients = vm.store.clients()
        body.addView(text("${orders.count { it.status != "Entregado" }} pedidos activos     ·     ${clients.size} clientes", 17f, red))
        body.addView(button("Pedidos y entregas") { ordersScreen() }); body.addView(button("Clientes") { clientsScreen() })
        body.addView(button("Crear aviso de promoción") { promotion() }); body.addView(button("Cambiar contraseña") { changePassword() }); body.addView(button("Cerrar sesión") { loginScreen() })
        body.addView(text("Los datos y avisos se guardan solo en este dispositivo.", 13f))
    }
    private fun changePassword() {
        val c=column(); val old=field(c,"Contraseña actual",password=true); val fresh=field(c,"Nueva contraseña (mínimo 8 caracteres)",password=true)
        dialog("Cambiar contraseña",c) { require(fresh.text.length >= 8) { "La nueva contraseña debe tener al menos 8 caracteres." }; require(vm.store.changePassword(old.text.toString(),fresh.text.toString())) { "La contraseña actual es incorrecta." }; alert("Contraseña actualizada") }
    }
    private fun clientsScreen(query: String = "") {
        screen("Clientes", "Busca, agrega y actualiza los datos de tus clientes.")
        val search=field(body,"Buscar por nombre o teléfono",query); body.addView(button("Buscar") { clientsScreen(search.text.toString()) }); body.addView(button("+ Nuevo cliente") { clientForm(null) })
        val list=vm.store.clients().filter { it.name.contains(query,true) || it.phone.contains(query,true) }
        if(list.isEmpty()) body.addView(text("No hay clientes para mostrar."))
        list.forEach { client ->
            val card=column(); card.setBackgroundColor(Color.WHITE); card.addView(text(client.name,20f,red)); card.addView(text("${client.phone} · ${client.address}\nPreferencias: ${client.preferences.ifBlank { "Sin registrar" }}",15f)); card.addView(button("Editar") { clientForm(client) }); card.addView(button("Eliminar") { confirm("Eliminar cliente", "También se eliminarán sus pedidos e historial.") { vm.store.deleteClient(client.id); clientsScreen() } }); body.addView(card)
        }
        body.addView(button("Volver al panel") { dashboard() })
    }
    private fun clientForm(client: Client?) {
        val c=column(); val name=field(c,"Nombre *",client?.name ?: ""); val phone=field(c,"Teléfono *",client?.phone ?: ""); phone.inputType=InputType.TYPE_CLASS_PHONE; val address=field(c,"Dirección *",client?.address ?: ""); val preferences=field(c,"Preferencias",client?.preferences ?: "")
        dialog(if(client==null) "Nuevo cliente" else "Editar cliente",c) { val n=name.text.toString().trim(); val p=phone.text.toString().trim(); val a=address.text.toString().trim(); required(n,p,a); vm.store.saveClient(client?.id,n,p,a,preferences.text.toString().trim()); clientsScreen() }
    }
    private fun ordersScreen(query: String = "", status: String = "Todos") {
        screen("Pedidos y entregas", "Filtra por estado o busca por cliente, pizza, número o repartidor.")
        val search=field(body,"Buscar pedido",query); val filter=spinner(body,listOf("Todos")+statuses,status); body.addView(button("Aplicar filtro") { ordersScreen(search.text.toString(),filter.selectedItem.toString()) }); body.addView(button("+ Nuevo pedido") { orderForm(null) })
        val orders=vm.filteredOrders(query,status); if(orders.isEmpty()) body.addView(text("No hay pedidos para mostrar."))
        orders.forEach { o ->
            val card=column(); card.setBackgroundColor(Color.WHITE); card.addView(text("#${o.id} · ${o.client}",20f,red)); card.addView(text("${o.pizza} · ${o.size}\nIngredientes: ${o.ingredients}\nEntrega: ${o.delivery}\nRepartidor: ${o.driver.ifBlank { "Sin asignar" }}\nEstado: ${o.status}",15f)); card.addView(button("Editar / actualizar estado") { orderForm(o) }); card.addView(button("Ver historial") { showHistory(o) }); card.addView(button("Eliminar") { confirm("Eliminar pedido #${o.id}","Se eliminará también su historial.") { vm.store.deleteOrder(o.id); ordersScreen() } }); body.addView(card)
        }
        body.addView(button("Volver al panel") { dashboard() })
    }
    private fun orderForm(order: Order?) {
        val clients=vm.store.clients(); if(clients.isEmpty()) { alert("Primero registra un cliente"); return }
        val c=column(); c.addView(text("Cliente *")); val client=spinner(c,clients.map { "${it.name} · ${it.phone}" }, order?.let { o -> clients.find { it.id == o.clientId }?.let { "${it.name} · ${it.phone}" } }); val pizza=field(c,"Tipo de pizza *",order?.pizza ?: ""); val ingredients=field(c,"Ingredientes *",order?.ingredients ?: ""); c.addView(text("Tamaño")); val size=spinner(c,listOf("Individual","Mediana","Familiar"),order?.size); val delivery=field(c,"Preferencias de entrega *",order?.delivery ?: ""); val driver=field(c,"Repartidor",order?.driver ?: ""); c.addView(text("Estado")); val status=spinner(c,statuses,order?.status)
        dialog(if(order==null) "Nuevo pedido" else "Editar pedido #${order.id}",c) {
            val p=pizza.text.toString().trim(); val i=ingredients.text.toString().trim(); val d=delivery.text.toString().trim(); required(p,i,d); val newStatus=status.selectedItem.toString(); val chosen=clients[client.selectedItemPosition]
            vm.store.saveOrder(order?.id,chosen.id,p,i,size.selectedItem.toString(),d,driver.text.toString().trim(),newStatus)
            if(order==null || order.status != newStatus) notifyLocal("Pedido de ${chosen.name}", if(newStatus=="En camino") "Tu pedido está en camino y se aproxima la entrega." else "Estado del pedido: $newStatus")
            ordersScreen()
        }
    }
    private fun showHistory(o: Order) { AlertDialog.Builder(this).setTitle("Historial del pedido #${o.id}").setMessage(vm.store.history(o.id).joinToString("\n\n").ifEmpty { "Sin movimientos" }).setPositiveButton("Cerrar",null).show() }
    private fun confirm(title: String, message: String, action: () -> Unit) { AlertDialog.Builder(this).setTitle(title).setMessage(message).setNegativeButton("Cancelar",null).setPositiveButton("Eliminar") { _,_-> safe(action) }.show() }
    private fun customerSearch() {
        screen("Consulta tu pedido", "Ingresa tu teléfono para consultar los pedidos registrados en este dispositivo.")
        val phone=field(body,"Teléfono"); body.addView(button("Consultar") { val p=phone.text.toString().trim(); required(p); val ids=vm.store.clients().filter { it.phone == p }.map { it.id }.toSet(); val orders=vm.store.orders().filter { it.clientId in ids }; val message=if(orders.isEmpty()) "No encontramos pedidos para ese teléfono." else orders.joinToString("\n\n") { "#${it.id} · ${it.pizza} (${it.size})\nEstado: ${it.status}\nEntrega: ${it.delivery}" }; AlertDialog.Builder(this).setTitle("Mis pedidos").setMessage(message).setPositiveButton("Cerrar",null).show() }); body.addView(button("Volver") { loginScreen() }); body.addView(text("Consulta de demostración local: no verifica la identidad del cliente.",13f))
    }
    private fun promotion() { val c=column(); val msg=field(c,"Mensaje de promoción *"); dialog("Aviso de promoción local",c) { val m=msg.text.toString().trim(); required(m); notifyLocal("Promoción de la pizzería",m); alert("Aviso generado en este dispositivo") } }
    private fun notifyLocal(title: String, message: String) {
        if(Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) { alert("Activa las notificaciones para ver los avisos locales"); return }
        val builder=if(Build.VERSION.SDK_INT>=26) Notification.Builder(this,"pedidos") else @Suppress("DEPRECATION") Notification.Builder(this)
        val notification=builder.setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle(title).setContentText(message).setStyle(Notification.BigTextStyle().bigText(message)).setAutoCancel(true).build()
        getSystemService(NotificationManager::class.java).notify((System.currentTimeMillis() % Int.MAX_VALUE).toInt(),notification)
    }
    override fun onBackPressed() { if(vm.authenticated) dashboard() else loginScreen() }
}
