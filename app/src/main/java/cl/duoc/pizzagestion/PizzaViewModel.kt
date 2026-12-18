package cl.duoc.pizzagestion

import android.app.Application
import androidx.lifecycle.AndroidViewModel

class PizzaViewModel(application: Application) : AndroidViewModel(application) {
    val store = Store(application)
    var authenticated = false
    fun filteredOrders(query: String, status: String): List<Order> = store.orders().filter {
        (status == "Todos" || it.status == status) && listOf(it.client, it.pizza, it.driver, it.id.toString()).any { value -> value.contains(query.trim(), ignoreCase = true) }
    }
    override fun onCleared() { store.close() }
}
