package utp.recomendador.dao

import utp.recomendador.db.ConexionPostgres
import utp.recomendador.model.Horario

object HorarioDAO {

  // ===== GUARDAR HORARIO =====
  def guardar(horario: Horario): Unit = {
    val conn = ConexionPostgres.getConnection()

    val sql =
      "INSERT INTO horario (dia, hora_inicio, hora_fin, energia) VALUES (?, ?, ?, ?)"

    val stmt = conn.prepareStatement(sql)
    stmt.setString(1, horario.dia)
    stmt.setInt(2, horario.horaInicio)
    stmt.setInt(3, horario.horaFin)
    stmt.setInt(4, horario.energia)

    stmt.executeUpdate()
    stmt.close()
    conn.close()
  }

  // ===== LISTAR HORARIOS (CLAVE PARA RECOMENDACIÓN) =====
  def listar(): List[Horario] = {
    val conn = ConexionPostgres.getConnection()
    val stmt = conn.prepareStatement(
      "SELECT dia, hora_inicio, hora_fin, energia FROM horario"
    )

    val rs = stmt.executeQuery()

    val horarios = Iterator
      .continually(rs)
      .takeWhile(_.next())
      .map { r =>
        Horario(
          r.getString("dia"),
          r.getInt("hora_inicio"),
          r.getInt("hora_fin"),
          r.getInt("energia")
        )
      }
      .toList

    rs.close()
    stmt.close()
    conn.close()

    horarios
  }

  // ===== ELIMINAR HORARIO =====
  def eliminar(dia: String, horaInicio: Int, horaFin: Int): Unit = {
    val conn = ConexionPostgres.getConnection()
    val sql = "DELETE FROM horario WHERE dia = ? AND hora_inicio = ? AND hora_fin = ?"

    val stmt = conn.prepareStatement(sql)
    stmt.setString(1, dia)
    stmt.setInt(2, horaInicio)
    stmt.setInt(3, horaFin)

    stmt.executeUpdate()
    stmt.close()
    conn.close()
  }

  // ===== ACTUALIZAR HORARIO =====
  def actualizar(diaOriginal: String, horaInicioOriginal: Int, horaFinOriginal: Int,
                 nuevaEnergia: Int): Unit = {
    val conn = ConexionPostgres.getConnection()
    val sql = "UPDATE horario SET energia = ? WHERE dia = ? AND hora_inicio = ? AND hora_fin = ?"

    val stmt = conn.prepareStatement(sql)
    stmt.setInt(1, nuevaEnergia)
    stmt.setString(2, diaOriginal)
    stmt.setInt(3, horaInicioOriginal)
    stmt.setInt(4, horaFinOriginal)

    stmt.executeUpdate()
    stmt.close()
    conn.close()
  }

  // ===== ELIMINAR TODOS LOS HORARIOS =====
  def eliminarTodos(): Unit = {
    val conn = ConexionPostgres.getConnection()
    val sql = "DELETE FROM horario"

    val stmt = conn.prepareStatement(sql)
    stmt.executeUpdate()
    stmt.close()
    conn.close()
  }
}