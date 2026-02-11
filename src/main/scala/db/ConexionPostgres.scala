package utp.recomendador.db

import java.sql.{Connection, DriverManager}

object ConexionPostgres {

  private val url =
    "jdbc:postgresql://localhost:5432/recomendador_db"

  private val user = "postgres"
  private val password = "1234"

  def getConnection(): Connection = {
    DriverManager.getConnection(url, user, password)
  }
}
