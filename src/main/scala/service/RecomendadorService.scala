package utp.recomendador.service

import utp.recomendador.model.{Curso, Horario}
import utp.recomendador.dao.{CursoDAO, HorarioDAO}

object RecomendadorService {

  // ====== HISTORIA: Registrar curso ======
  def agregarCurso(nombre: String, dificultad: Int): Unit = {
    val curso = Curso(nombre, dificultad)
    CursoDAO.guardar(curso)
  }

  // ====== HISTORIA: Registrar horario ======
  def agregarHorario(
                      dia: String,
                      horaInicio: Int,
                      horaFin: Int,
                      energia: Int
                    ): Unit = {

    val horario = Horario(
      dia = dia,
      horaInicio = horaInicio,
      horaFin = horaFin,
      energia = energia
    )

    HorarioDAO.guardar(horario)
  }

  // ====== HISTORIA: Generar recomendación ======
  def recomendar(
                  cursos: List[Curso],
                  horarios: List[Horario]
                ): List[(Curso, Horario)] = {

    val combinaciones =
      for {
        curso <- cursos
        horario <- horarios
      } yield {
        val puntuacion = curso.dificultad + horario.energia
        (curso, horario, puntuacion)
      }

    combinaciones
      .sortBy(-_._3)
      .map { case (c, h, _) => (c, h) }
  }

  // ====== USADO POR EL BOTÓN "GENERAR RECOMENDACIÓN" ======
  def generarRecomendacionTexto(): String = {
    val cursos = CursoDAO.listar()
    val horarios = HorarioDAO.listar()

    if (cursos.isEmpty || horarios.isEmpty)
      return "No hay suficientes datos para generar una recomendación."

    recomendar(cursos, horarios)
      .map {
        case (curso, horario) =>
          s"${curso.nombre} → ${horario.dia} ${horario.horaInicio}-${horario.horaFin}"
      }
      .mkString("\n")
  }
}
