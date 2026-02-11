package App

import utp.recomendador.db.ConexionPostgres

@main
def testConexion(): Unit = {
  val conn = ConexionPostgres.getConnection()
  println("✅ Conectado a PostgreSQL correctamente")
  conn.close()
}
