package cl.duoc.pizzagestion

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Base64
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class Client(val id: Long, val name: String, val phone: String, val address: String, val preferences: String)
data class Order(val id: Long, val clientId: Long, val client: String, val pizza: String, val ingredients: String, val size: String, val delivery: String, val driver: String, val status: String)

class Store(context: Context) : SQLiteOpenHelper(context, "pizzeria.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE users(username TEXT PRIMARY KEY, salt TEXT NOT NULL, hash TEXT NOT NULL)")
        db.execSQL("CREATE TABLE clients(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, phone TEXT NOT NULL, address TEXT NOT NULL, preferences TEXT NOT NULL)")
        db.execSQL("CREATE TABLE orders(id INTEGER PRIMARY KEY AUTOINCREMENT, client_id INTEGER NOT NULL, pizza TEXT NOT NULL, ingredients TEXT NOT NULL, size TEXT NOT NULL, delivery TEXT NOT NULL, driver TEXT NOT NULL, status TEXT NOT NULL, FOREIGN KEY(client_id) REFERENCES clients(id) ON DELETE CASCADE)")
        db.execSQL("CREATE TABLE events(id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER NOT NULL, description TEXT NOT NULL, created_at TEXT NOT NULL DEFAULT (datetime('now','localtime')), FOREIGN KEY(order_id) REFERENCES orders(id) ON DELETE CASCADE)")
        savePassword(db, "admin", "Pizza123")
    }
    override fun onConfigure(db: SQLiteDatabase) { db.setForeignKeyConstraintsEnabled(true) }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
    private fun hash(password: String, salt: ByteArray): String {
        val spec = PBEKeySpec(password.toCharArray(), salt, 100000, 256)
        return try { Base64.encodeToString(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded, Base64.NO_WRAP) } finally { spec.clearPassword() }
    }
    private fun savePassword(db: SQLiteDatabase, user: String, password: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        db.insertWithOnConflict("users", null, ContentValues().apply { put("username", user); put("salt", Base64.encodeToString(salt, Base64.NO_WRAP)); put("hash", hash(password, salt)) }, SQLiteDatabase.CONFLICT_REPLACE)
    }
    fun login(user: String, password: String): Boolean = readableDatabase.rawQuery("SELECT salt, hash FROM users WHERE username=?", arrayOf(user)).use { c ->
        c.moveToFirst() && java.security.MessageDigest.isEqual(hash(password, Base64.decode(c.getString(0), Base64.NO_WRAP)).toByteArray(), c.getString(1).toByteArray())
    }
    fun changePassword(old: String, new: String): Boolean { if (!login("admin", old)) return false; savePassword(writableDatabase, "admin", new); return true }
    fun clients(): List<Client> = readableDatabase.rawQuery("SELECT id,name,phone,address,preferences FROM clients ORDER BY name COLLATE NOCASE", null).use { c -> buildList { while(c.moveToNext()) add(Client(c.getLong(0), c.getString(1), c.getString(2), c.getString(3), c.getString(4))) } }
    fun saveClient(id: Long?, name: String, phone: String, address: String, preferences: String) {
        val v = ContentValues().apply { put("name",name); put("phone",phone); put("address",address); put("preferences",preferences) }
        if(id == null) writableDatabase.insertOrThrow("clients",null,v) else writableDatabase.update("clients",v,"id=?", arrayOf(id.toString()))
    }
    fun deleteClient(id: Long) { writableDatabase.delete("clients","id=?", arrayOf(id.toString())) }
    fun orders(): List<Order> = readableDatabase.rawQuery("SELECT o.id,c.id,c.name,o.pizza,o.ingredients,o.size,o.delivery,o.driver,o.status FROM orders o JOIN clients c ON c.id=o.client_id ORDER BY o.id DESC",null).use { c -> buildList { while(c.moveToNext()) add(Order(c.getLong(0),c.getLong(1),c.getString(2),c.getString(3),c.getString(4),c.getString(5),c.getString(6),c.getString(7),c.getString(8))) } }
    fun saveOrder(id: Long?, clientId: Long, pizza: String, ingredients: String, size: String, delivery: String, driver: String, status: String) {
        val db = writableDatabase; db.beginTransaction()
        try {
            val v = ContentValues().apply { put("client_id",clientId); put("pizza",pizza); put("ingredients",ingredients); put("size",size); put("delivery",delivery); put("driver",driver); put("status",status) }
            val orderId = if(id == null) db.insertOrThrow("orders",null,v) else { db.update("orders",v,"id=?", arrayOf(id.toString())); id }
            db.insertOrThrow("events",null,ContentValues().apply { put("order_id",orderId); put("description", if(id == null) "Pedido creado · $status" else "Pedido actualizado · $status · Repartidor: ${driver.ifBlank { "sin asignar" }}") })
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
    }
    fun deleteOrder(id: Long) { writableDatabase.delete("orders","id=?", arrayOf(id.toString())) }
    fun history(id: Long): List<String> = readableDatabase.rawQuery("SELECT created_at,description FROM events WHERE order_id=? ORDER BY id DESC", arrayOf(id.toString())).use { c -> buildList { while(c.moveToNext()) add("${c.getString(0)}  ·  ${c.getString(1)}") } }
}
