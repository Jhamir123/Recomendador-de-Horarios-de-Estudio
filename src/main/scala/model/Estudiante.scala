package utp.recomendador.model

case class Estudiante(
                       nombre: String,
                       cursos: List[Curso],
                       horarios: List[Horario]
                     )