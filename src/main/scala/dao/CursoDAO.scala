package utp.recomendador.dao

import utp.recomendador.model.Curso
import utp.recomendador.db.ConexionPostgres

object CursoDAO {

  // ===== GUARDAR CURSO =====
  def guardar(curso: Curso): Unit = {
    val conn = ConexionPostgres.getConnection()
    val sql = "INSERT INTO curso (nombre, dificultad) VALUES (?, ?)"

    val stmt = conn.prepareStatement(sql)
    stmt.setString(1, curso.nombre)
    stmt.setInt(2, curso.dificultad)

    stmt.executeUpdate()
    stmt.close()
    conn.close()
  }

  // ===== LISTAR CURSOS (CLAVE PARA RECOMENDACIÓN) =====
  def listar(): List[Curso] = {
    val conn = ConexionPostgres.getConnection()
    val stmt = conn.prepareStatement(
      "SELECT nombre, dificultad FROM curso"
    )

    val rs = stmt.executeQuery()

    val cursos = Iterator
      .continually(rs)
      .takeWhile(_.next())
      .map { r =>
        Curso(
          r.getString("nombre"),
          r.getInt("dificultad")
        )
      }
      .toList

    rs.close()
    stmt.close()
    conn.close()

    cursos
  }

  // ===== ELIMINAR CURSO =====
  def eliminar(nombre: String): Unit = {
    val conn = ConexionPostgres.getConnection()
    val sql = "DELETE FROM curso WHERE nombre = ?"

    val stmt = conn.prepareStatement(sql)
    stmt.setString(1, nombre)

    stmt.executeUpdate()
    stmt.close()
    conn.close()
  }

  // ===== ACTUALIZAR CURSO =====
  def actualizar(nombreOriginal: String, nuevaDificultad: Int): Unit = {
    val conn = ConexionPostgres.getConnection()
    val sql = "UPDATE curso SET dificultad = ? WHERE nombre = ?"

    val stmt = conn.prepareStatement(sql)
    stmt.setInt(1, nuevaDificultad)
    stmt.setString(2, nombreOriginal)

    stmt.executeUpdate()
    stmt.close()
    conn.close()
  }

  // ===== ELIMINAR TODOS LOS CURSOS =====
  def eliminarTodos(): Unit = {
    val conn = ConexionPostgres.getConnection()
    val sql = "DELETE FROM curso"

    val stmt = conn.prepareStatement(sql)
    stmt.executeUpdate()
    stmt.close()
    conn.close()
  }
}