package utp.recomendador.App

import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.scene.control._
import scalafx.scene.layout._
import scalafx.geometry.{Insets, Pos}
import scalafx.collections.ObservableBuffer
import scalafx.Includes._
import javafx.beans.property.ReadOnlyObjectWrapper
import scalafx.stage.FileChooser
import java.io.{File, PrintWriter}

import utp.recomendador.model.{Curso, Horario}
import utp.recomendador.service.RecomendadorService
import utp.recomendador.dao.{CursoDAO, HorarioDAO}

object RecomendadorApp extends JFXApp3 {

  override def start(): Unit = {

    // Variables para filtros y ordenamiento
    var cursosFiltrados = ObservableBuffer[Curso]()
    var horariosOrdenados = ObservableBuffer[Horario]()

    // ================== FORMULARIO CURSO ==================
    val txtCurso = new TextField {
      promptText = "Nombre del curso"
      prefWidth = 300
    }

    val cbDificultad = new ComboBox[String](Seq("Baja", "Media", "Alta")) {
      promptText = "Seleccione dificultad"
      prefWidth = 300
    }

    val btnAgregarCurso = new Button("Agregar curso") {
      prefWidth = 150
      style = "-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold;"
    }

    btnAgregarCurso.onAction = _ => {
      // VALIDACIÓN: Datos completos
      if (txtCurso.text.value.trim.isEmpty || cbDificultad.value.value == null) {
        val alert = new Alert(Alert.AlertType.Warning) {
          title = "Datos incompletos"
          headerText = ""
          contentText = "Por favor complete todos los campos:\n- Nombre del curso\n- Dificultad"
        }
        alert.showAndWait()
      } else if (txtCurso.text.value.trim.length < 3) {
        // VALIDACIÓN: Nombre muy corto
        val alert = new Alert(Alert.AlertType.Error) {
          title = "Error de validación"
          headerText = ""
          contentText = "El nombre del curso debe tener al menos 3 caracteres."
        }
        alert.showAndWait()
      } else {
        val dificultad = cbDificultad.value.value match {
          case "Baja"  => 1
          case "Media" => 2
          case "Alta"  => 3
        }
        RecomendadorService.agregarCurso(txtCurso.text.value.trim, dificultad)
        txtCurso.clear()
        cbDificultad.value = null

        // CONFIRMACIÓN exitosa
        val alert = new Alert(Alert.AlertType.Information) {
          title = "Éxito"
          headerText = ""
          contentText = "✓ Curso agregado correctamente"
        }
        alert.showAndWait()
      }
    }

    // Panel de curso con mejor diseño
    val panelCurso = new VBox(15) {
      padding = Insets(20)
      style = "-fx-background-color: #f5f5f5; -fx-background-radius: 10;"
      children = Seq(
        new Label("📚 Registro de Cursos") {
          style = "-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #333;"
        },
        new VBox(10) {
          children = Seq(
            new Label("Nombre del curso:") {
              style = "-fx-font-weight: bold;"
            },
            txtCurso,
            new Label("Dificultad:") {
              style = "-fx-font-weight: bold;"
            },
            cbDificultad,
            new HBox(10) {
              alignment = Pos.Center
              children = Seq(btnAgregarCurso)
              padding = Insets(10, 0, 0, 0)
            }
          )
        }
      )
    }

    // ================== FORMULARIO HORARIO ==================
    val cbDia = new ComboBox[String](Seq("Lunes", "Martes", "Miércoles", "Jueves", "Viernes")) {
      promptText = "Seleccione día"
      prefWidth = 300
    }

    val txtInicio = new TextField {
      promptText = "Ej: 8 (hora en formato 24h)"
      prefWidth = 300
    }

    val txtFin = new TextField {
      promptText = "Ej: 10 (hora en formato 24h)"
      prefWidth = 300
    }

    val cbEnergia = new ComboBox[String](Seq("Baja", "Media", "Alta")) {
      promptText = "Seleccione nivel de energía"
      prefWidth = 300
    }

    val btnAgregarHorario = new Button("Agregar horario") {
      prefWidth = 150
      style = "-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-weight: bold;"
    }

    btnAgregarHorario.onAction = _ => {
      // VALIDACIÓN: Datos completos
      if (cbDia.value.value == null || txtInicio.text.value.trim.isEmpty ||
        txtFin.text.value.trim.isEmpty || cbEnergia.value.value == null) {
        val alert = new Alert(Alert.AlertType.Warning) {
          title = "Datos incompletos"
          headerText = ""
          contentText = "Por favor complete todos los campos:\n- Día\n- Hora de inicio\n- Hora de fin\n- Nivel de energía"
        }
        alert.showAndWait()
      } else {
        try {
          val inicio = txtInicio.text.value.toInt
          val fin = txtFin.text.value.toInt

          // VALIDACIÓN: Rango de horas válido
          if (inicio < 0 || inicio > 23 || fin < 0 || fin > 23) {
            val alert = new Alert(Alert.AlertType.Error) {
              title = "Error en Hora de inicio/fin"
              headerText = ""
              contentText = "Las horas deben estar entre 0 y 23."
            }
            alert.showAndWait()
          } else if (inicio >= fin) {
            // VALIDACIÓN: Hora de inicio antes que fin
            val alert = new Alert(Alert.AlertType.Error) {
              title = "Error en Hora de fin"
              headerText = ""
              contentText = "La hora de fin debe ser mayor que la hora de inicio."
            }
            alert.showAndWait()
          } else {
            val energia = cbEnergia.value.value match {
              case "Baja"  => 1
              case "Media" => 2
              case "Alta"  => 3
            }

            RecomendadorService.agregarHorario(
              cbDia.value.value,
              inicio,
              fin,
              energia
            )

            cbDia.value = null
            cbEnergia.value = null
            txtInicio.clear()
            txtFin.clear()

            // CONFIRMACIÓN exitosa
            val alert = new Alert(Alert.AlertType.Information) {
              title = "Éxito"
              headerText = ""
              contentText = "✓ Horario agregado correctamente"
            }
            alert.showAndWait()
          }
        } catch {
          case _: NumberFormatException =>
            // VALIDACIÓN: Formato numérico
            val alert = new Alert(Alert.AlertType.Error) {
              title = "Error en Hora de inicio/fin"
              headerText = ""
              contentText = "Las horas deben ser números enteros (ej: 8, 14, 20)."
            }
            alert.showAndWait()
        }
      }
    }

    // Panel de horario con mejor diseño
    val panelHorario = new VBox(15) {
      padding = Insets(20)
      style = "-fx-background-color: #f5f5f5; -fx-background-radius: 10;"
      children = Seq(
        new Label("🕐 Registro de Horarios") {
          style = "-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #333;"
        },
        new VBox(10) {
          children = Seq(
            new Label("Día:") {
              style = "-fx-font-weight: bold;"
            },
            cbDia,
            new Label("Hora de inicio:") {
              style = "-fx-font-weight: bold;"
            },
            txtInicio,
            new Label("Hora de fin:") {
              style = "-fx-font-weight: bold;"
            },
            txtFin,
            new Label("Nivel de energía:") {
              style = "-fx-font-weight: bold;"
            },
            cbEnergia,
            new HBox(10) {
              alignment = Pos.Center
              children = Seq(btnAgregarHorario)
              padding = Insets(10, 0, 0, 0)
            }
          )
        }
      )
    }

    // ================== TABLAS ==================
    val tablaCursos = new TableView[Curso]() {
      prefHeight = 200
      columnResizePolicy = TableView.ConstrainedResizePolicy
    }
    tablaCursos.columns ++= List(
      new TableColumn[Curso, String]("Curso") {
        cellValueFactory = c => new ReadOnlyObjectWrapper(c.value.nombre)
        prefWidth = 400
      },
      new TableColumn[Curso, Int]("Dificultad") {
        cellValueFactory = c => new ReadOnlyObjectWrapper(c.value.dificultad)
        prefWidth = 100
      }
    )

    // FILTRO de cursos por dificultad
    val cbFiltroDificultad = new ComboBox[String](Seq("Todos", "Baja", "Media", "Alta")) {
      value = "Todos"
      prefWidth = 200
    }

    cbFiltroDificultad.onAction = _ => {
      val todos = CursoDAO.listar()
      val filtrados = cbFiltroDificultad.value.value match {
        case "Todos" => todos
        case "Baja" => todos.filter(_.dificultad == 1)
        case "Media" => todos.filter(_.dificultad == 2)
        case "Alta" => todos.filter(_.dificultad == 3)
      }
      tablaCursos.items = ObservableBuffer.from(filtrados)
    }

    // Botón editar curso
    val btnEditarCurso = new Button("✏️ Editar") {
      prefWidth = 120
      style = "-fx-background-color: #FF9800; -fx-text-fill: white; -fx-font-weight: bold;"
    }

    btnEditarCurso.onAction = _ => {
      val cursoSeleccionado = tablaCursos.selectionModel().selectedItem.value
      if (cursoSeleccionado != null) {
        val dialog = new Dialog[String]() {
          initOwner(stage)
          title = "Editar Curso"
          headerText = s"Editando: ${cursoSeleccionado.nombre}"
        }

        dialog.dialogPane().buttonTypes = Seq(ButtonType.OK, ButtonType.Cancel)

        val cbNuevaDificultad = new ComboBox[String](Seq("Baja", "Media", "Alta")) {
          value = cursoSeleccionado.dificultad match {
            case 1 => "Baja"
            case 2 => "Media"
            case 3 => "Alta"
          }
          prefWidth = 200
        }

        val grid = new GridPane() {
          hgap = 10
          vgap = 10
          padding = Insets(20)
          add(new Label("Nueva dificultad:"), 0, 0)
          add(cbNuevaDificultad, 1, 0)
        }

        dialog.dialogPane().content = grid

        dialog.resultConverter = dialogButton => {
          if (dialogButton == ButtonType.OK) {
            cbNuevaDificultad.value.value
          } else {
            null
          }
        }

        val result = dialog.showAndWait()
        result match {
          case Some(nuevaDif) if nuevaDif != null =>
            val dificultad = nuevaDif match {
              case "Baja"  => 1
              case "Media" => 2
              case "Alta"  => 3
            }
            CursoDAO.actualizar(cursoSeleccionado.nombre, dificultad)
            // ACTUALIZACIÓN AUTOMÁTICA de tabla
            cbFiltroDificultad.value.value = "Todos"
            tablaCursos.items = ObservableBuffer.from(CursoDAO.listar())

            val alert = new Alert(Alert.AlertType.Information) {
              title = "Éxito"
              headerText = ""
              contentText = "✓ Curso actualizado correctamente"
            }
            alert.showAndWait()
          case _ =>
        }
      } else {
        val alert = new Alert(Alert.AlertType.Warning) {
          title = "Advertencia"
          headerText = ""
          contentText = "Por favor, seleccione un curso de la tabla"
        }
        alert.showAndWait()
      }
    }

    // Botón eliminar curso
    val btnEliminarCurso = new Button("🗑️ Eliminar") {
      prefWidth = 120
      style = "-fx-background-color: #f44336; -fx-text-fill: white; -fx-font-weight: bold;"
    }

    btnEliminarCurso.onAction = _ => {
      val cursoSeleccionado = tablaCursos.selectionModel().selectedItem.value
      if (cursoSeleccionado != null) {
        val confirmacion = new Alert(Alert.AlertType.Confirmation) {
          title = "Confirmar eliminación"
          headerText = ""
          contentText = s"¿Está seguro de eliminar el curso '${cursoSeleccionado.nombre}'?"
        }

        val resultado = confirmacion.showAndWait()
        if (resultado.contains(ButtonType.OK)) {
          CursoDAO.eliminar(cursoSeleccionado.nombre)
          // ACTUALIZACIÓN AUTOMÁTICA de tabla
          cbFiltroDificultad.value.value = "Todos"
          tablaCursos.items = ObservableBuffer.from(CursoDAO.listar())

          val alert = new Alert(Alert.AlertType.Information) {
            title = "Éxito"
            headerText = ""
            contentText = "✓ Curso eliminado correctamente"
          }
          alert.showAndWait()
        }
      } else {
        val alert = new Alert(Alert.AlertType.Warning) {
          title = "Advertencia"
          headerText = ""
          contentText = "Por favor, seleccione un curso de la tabla"
        }
        alert.showAndWait()
      }
    }

    val tablaHorarios = new TableView[Horario]() {
      prefHeight = 200
      columnResizePolicy = TableView.ConstrainedResizePolicy
    }
    tablaHorarios.columns ++= List(
      new TableColumn[Horario, String]("Día") {
        cellValueFactory = h => new ReadOnlyObjectWrapper(h.value.dia)
        prefWidth = 200
      },
      new TableColumn[Horario, String]("Horario") {
        cellValueFactory = h =>
          new ReadOnlyObjectWrapper(s"${h.value.horaInicio}:00 - ${h.value.horaFin}:00")
        prefWidth = 200
      },
      new TableColumn[Horario, String]("Energía") {
        cellValueFactory = h => {
          val energia = h.value.energia match {
            case 1 => "Baja"
            case 2 => "Media"
            case 3 => "Alta"
          }
          new ReadOnlyObjectWrapper(energia)
        }
        prefWidth = 100
      }
    )

    // ORDENAMIENTO por nivel de energía
    val btnOrdenarEnergia = new Button("⬆️ Ordenar por Energía") {
      prefWidth = 180
      style = "-fx-background-color: #673AB7; -fx-text-fill: white; -fx-font-weight: bold;"
    }

    btnOrdenarEnergia.onAction = _ => {
      val todos = HorarioDAO.listar()
      val ordenados = todos.sortBy(-_.energia) // Mayor a menor
      tablaHorarios.items = ObservableBuffer.from(ordenados)
    }

    // Botón editar horario
    val btnEditarHorario = new Button("✏️ Editar") {
      prefWidth = 120
      style = "-fx-background-color: #FF9800; -fx-text-fill: white; -fx-font-weight: bold;"
    }

    btnEditarHorario.onAction = _ => {
      val horarioSeleccionado = tablaHorarios.selectionModel().selectedItem.value
      if (horarioSeleccionado != null) {
        val dialog = new Dialog[String]() {
          initOwner(stage)
          title = "Editar Horario"
          headerText = s"Editando: ${horarioSeleccionado.dia} ${horarioSeleccionado.horaInicio}:00 - ${horarioSeleccionado.horaFin}:00"
        }

        dialog.dialogPane().buttonTypes = Seq(ButtonType.OK, ButtonType.Cancel)

        val cbNuevaEnergia = new ComboBox[String](Seq("Baja", "Media", "Alta")) {
          value = horarioSeleccionado.energia match {
            case 1 => "Baja"
            case 2 => "Media"
            case 3 => "Alta"
          }
          prefWidth = 200
        }

        val grid = new GridPane() {
          hgap = 10
          vgap = 10
          padding = Insets(20)
          add(new Label("Nuevo nivel de energía:"), 0, 0)
          add(cbNuevaEnergia, 1, 0)
        }

        dialog.dialogPane().content = grid

        dialog.resultConverter = dialogButton => {
          if (dialogButton == ButtonType.OK) {
            cbNuevaEnergia.value.value
          } else {
            null
          }
        }

        val result = dialog.showAndWait()
        result match {
          case Some(nuevaEn) if nuevaEn != null =>
            val energia = nuevaEn match {
              case "Baja"  => 1
              case "Media" => 2
              case "Alta"  => 3
            }
            HorarioDAO.actualizar(
              horarioSeleccionado.dia,
              horarioSeleccionado.horaInicio,
              horarioSeleccionado.horaFin,
              energia
            )
            // ACTUALIZACIÓN AUTOMÁTICA de tabla
            tablaHorarios.items = ObservableBuffer.from(HorarioDAO.listar())

            val alert = new Alert(Alert.AlertType.Information) {
              title = "Éxito"
              headerText = ""
              contentText = "✓ Horario actualizado correctamente"
            }
            alert.showAndWait()
          case _ =>
        }
      } else {
        val alert = new Alert(Alert.AlertType.Warning) {
          title = "Advertencia"
          headerText = ""
          contentText = "Por favor, seleccione un horario de la tabla"
        }
        alert.showAndWait()
      }
    }

    // Botón eliminar horario
    val btnEliminarHorario = new Button("🗑️Eliminar") {
      prefWidth = 120
      style = "-fx-background-color: #f44336; -fx-text-fill: white; -fx-font-weight: bold;"
    }

    btnEliminarHorario.onAction = _ => {
      val horarioSeleccionado = tablaHorarios.selectionModel().selectedItem.value
      if (horarioSeleccionado != null) {
        val confirmacion = new Alert(Alert.AlertType.Confirmation) {
          title = "Confirmar eliminación"
          headerText = ""
          contentText = s"¿Está seguro de eliminar el horario del ${horarioSeleccionado.dia}?"
        }

        val resultado = confirmacion.showAndWait()
        if (resultado.contains(ButtonType.OK)) {
          HorarioDAO.eliminar(
            horarioSeleccionado.dia,
            horarioSeleccionado.horaInicio,
            horarioSeleccionado.horaFin
          )
          // ACTUALIZACIÓN AUTOMÁTICA de tabla
          tablaHorarios.items = ObservableBuffer.from(HorarioDAO.listar())

          val alert = new Alert(Alert.AlertType.Information) {
            title = "Éxito"
            headerText = ""
            contentText = "✓ Horario eliminado correctamente"
          }
          alert.showAndWait()
        }
      } else {
        val alert = new Alert(Alert.AlertType.Warning) {
          title = "Advertencia"
          headerText = ""
          contentText = "Por favor, seleccione un horario de la tabla"
        }
        alert.showAndWait()
      }
    }

    val tablaRecomendaciones = new TableView[(Curso, Horario)]() {
      prefHeight = 250
      columnResizePolicy = TableView.ConstrainedResizePolicy
    }
    tablaRecomendaciones.columns ++= List(
      new TableColumn[(Curso, Horario), String]("Curso") {
        cellValueFactory = r => new ReadOnlyObjectWrapper(r.value._1.nombre)
        prefWidth = 300
      },
      new TableColumn[(Curso, Horario), String]("Día") {
        cellValueFactory = r => new ReadOnlyObjectWrapper(r.value._2.dia)
        prefWidth = 150
      },
      new TableColumn[(Curso, Horario), String]("Horario") {
        cellValueFactory = r =>
          new ReadOnlyObjectWrapper(
            s"${r.value._2.horaInicio}:00 - ${r.value._2.horaFin}:00"
          )
        prefWidth = 150
      }
    )

    // RESUMEN de planificación
    val lblResumen = new Label("") {
      style = "-fx-font-size: 13px; -fx-padding: 10px; -fx-background-color: #E3F2FD; -fx-border-color: #2196F3; -fx-border-radius: 5px; -fx-background-radius: 5px;"
      wrapText = true
    }

    def actualizarResumen(): Unit = {
      val cursos = CursoDAO.listar()
      val horarios = HorarioDAO.listar()
      val recomendaciones = tablaRecomendaciones.items.value.toList

      val totalCursos = cursos.size
      val totalHorarios = horarios.size
      val totalHoras = horarios.map(h => h.horaFin - h.horaInicio).sum
      val cursosAsignados = recomendaciones.size

      lblResumen.text = s"""📊 RESUMEN DE PLANIFICACIÓN
                           |• Total de cursos registrados: $totalCursos
                           |• Total de horarios disponibles: $totalHorarios
                           |• Horas semanales disponibles: $totalHoras horas
                           |• Cursos con horario asignado: $cursosAsignados
                           |""".stripMargin
    }

    // ================== BOTONES VISTAS ==================
    val btnVerRegistro = new Button("📝 Registrar datos") {
      prefWidth = 200
      prefHeight = 40
      style = "-fx-font-size: 14px; -fx-background-color: #FF9800; -fx-text-fill: white; -fx-font-weight: bold;"
    }

    val btnVerTablas = new Button("📊 Ver cursos y horarios") {
      prefWidth = 200
      prefHeight = 40
      style = "-fx-font-size: 14px; -fx-background-color: #9C27B0; -fx-text-fill: white; -fx-font-weight: bold;"
    }

    // GENERAR recomendaciones (recalcula cuando cambian datos)
    val btnGenerar = new Button("🔍 Generar recomendación") {
      prefWidth = 200
      prefHeight = 40
      style = "-fx-font-size: 14px; -fx-background-color: #F44336; -fx-text-fill: white; -fx-font-weight: bold;"
    }

    btnGenerar.onAction = _ => {
      val cursos = CursoDAO.listar()
      val horarios = HorarioDAO.listar()

      if (cursos.isEmpty || horarios.isEmpty) {
        val alert = new Alert(Alert.AlertType.Warning) {
          title = "Advertencia"
          headerText = ""
          contentText = "Debe tener al menos un curso y un horario registrados para generar recomendaciones."
        }
        alert.showAndWait()
      } else {
        tablaRecomendaciones.items = ObservableBuffer.from(
          RecomendadorService.recomendar(cursos, horarios)
        )
        actualizarResumen()

        val alert = new Alert(Alert.AlertType.Information) {
          title = "Éxito"
          headerText = ""
          contentText = "✓ Recomendaciones generadas correctamente"
        }
        alert.showAndWait()
      }
    }

    // EXPORTAR horario recomendado
    val btnExportar = new Button("💾 Exportar horario") {
      prefWidth = 180
      prefHeight = 35
      style = "-fx-background-color: #00897B; -fx-text-fill: white; -fx-font-weight: bold;"
    }

    btnExportar.onAction = _ => {
      if (tablaRecomendaciones.items.value.isEmpty) {
        val alert = new Alert(Alert.AlertType.Warning) {
          title = "Advertencia"
          headerText = ""
          contentText = "Primero debe generar recomendaciones para exportar."
        }
        alert.showAndWait()
      } else {
        val fileChooser = new FileChooser {
          title = "Guardar horario"
          extensionFilters += new FileChooser.ExtensionFilter("Archivo de texto", "*.txt")
          initialFileName = "mi_horario_estudio.txt"
        }

        val file = fileChooser.showSaveDialog(stage)
        if (file != null) {
          val writer = new PrintWriter(file)
          writer.println("=" * 60)
          writer.println("          MI HORARIO DE ESTUDIO RECOMENDADO")
          writer.println("=" * 60)
          writer.println()

          tablaRecomendaciones.items.value.foreach { case (curso, horario) =>
            writer.println(s"📚 Curso: ${curso.nombre}")
            writer.println(s"   Dificultad: ${curso.dificultad}")
            writer.println(s"   Día: ${horario.dia}")
            writer.println(s"   Horario: ${horario.horaInicio}:00 - ${horario.horaFin}:00")
            writer.println(s"   Nivel de energía: ${horario.energia}")
            writer.println("-" * 60)
          }

          writer.close()

          val alert = new Alert(Alert.AlertType.Information) {
            title = "Éxito"
            headerText = ""
            contentText = s"✓ Horario exportado exitosamente a:\n${file.getAbsolutePath}"
          }
          alert.showAndWait()
        }
      }
    }

    // LIMPIAR solo recomendaciones
    val btnLimpiarRecomendaciones = new Button("🧹 Limpiar recomendaciones") {
      prefWidth = 200
      prefHeight = 35
      style = "-fx-background-color: #607D8B; -fx-text-fill: white; -fx-font-weight: bold;"
    }

    btnLimpiarRecomendaciones.onAction = _ => {
      if (tablaRecomendaciones.items.value.isEmpty) {
        val alert = new Alert(Alert.AlertType.Information) {
          title = "Información"
          headerText = ""
          contentText = "No hay recomendaciones para limpiar."
        }
        alert.showAndWait()
      } else {
        val confirmacion = new Alert(Alert.AlertType.Confirmation) {
          title = "Confirmar limpieza"
          headerText = ""
          contentText = "¿Está seguro de que desea limpiar las recomendaciones generadas?\n\nLos cursos y horarios se mantendrán intactos."
        }

        val resultado = confirmacion.showAndWait()
        if (resultado.contains(ButtonType.OK)) {
          tablaRecomendaciones.items = ObservableBuffer.empty
          lblResumen.text = ""

          val alert = new Alert(Alert.AlertType.Information) {
            title = "Éxito"
            headerText = ""
            contentText = "✓ Recomendaciones limpiadas correctamente."
          }
          alert.showAndWait()
        }
      }
    }

    // RESTABLECER planificación (limpiar todo)
    val btnRestablecer = new Button("🔄 Restablecer planificación") {
      prefWidth = 200
      prefHeight = 35
      style = "-fx-background-color: #E91E63; -fx-text-fill: white; -fx-font-weight: bold;"
    }

    btnRestablecer.onAction = _ => {
      val confirmacion = new Alert(Alert.AlertType.Confirmation) {
        title = "Confirmar restablecimiento"
        headerText = ""
        contentText = "¿Está seguro de que desea eliminar TODOS los cursos, horarios y recomendaciones?\n\nEsta acción no se puede deshacer."
      }

      val resultado = confirmacion.showAndWait()
      if (resultado.contains(ButtonType.OK)) {
        CursoDAO.eliminarTodos()
        HorarioDAO.eliminarTodos()
        tablaCursos.items = ObservableBuffer.empty
        tablaHorarios.items = ObservableBuffer.empty
        tablaRecomendaciones.items = ObservableBuffer.empty
        lblResumen.text = ""

        val alert = new Alert(Alert.AlertType.Information) {
          title = "Éxito"
          headerText = ""
          contentText = "✓ Planificación restablecida correctamente.\nPuede comenzar a ingresar nuevos datos."
        }
        alert.showAndWait()
      }
    }

    // ================== PANELES ==================
    val panelRegistro = new VBox(20) {
      padding = Insets(20)
      children = Seq(
        panelCurso,
        panelHorario
      )
    }

    val panelTablas = new VBox(20) {
      padding = Insets(20)
      children = Seq(
        new VBox(10) {
          children = Seq(
            new HBox(10) {
              alignment = Pos.CenterLeft
              children = Seq(
                new Label("📚 Cursos Registrados") {
                  style = "-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #333;"
                },
                new Label("  Filtrar por:") {
                  style = "-fx-font-weight: bold;"
                },
                cbFiltroDificultad
              )
            },
            tablaCursos,
            new HBox(10) {
              alignment = Pos.Center
              padding = Insets(10, 0, 0, 0)
              children = Seq(btnEditarCurso, btnEliminarCurso)
            }
          )
        },
        new Separator(),
        new VBox(10) {
          children = Seq(
            new Label("🕐 Horarios Registrados") {
              style = "-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #333;"
            },
            tablaHorarios,
            new HBox(10) {
              alignment = Pos.Center
              padding = Insets(10, 0, 0, 0)
              children = Seq(btnOrdenarEnergia, btnEditarHorario, btnEliminarHorario)
            }
          )
        },
        new HBox(10) {
          alignment = Pos.Center
          padding = Insets(15, 0, 15, 0)
          children = Seq(btnGenerar)
        },
        new VBox(10) {
          children = Seq(
            new Label("✨ Recomendaciones Generadas") {
              style = "-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #333;"
            },
            tablaRecomendaciones,
            lblResumen,
            new HBox(15) {
              alignment = Pos.Center
              padding = Insets(10, 0, 0, 0)
              children = Seq(btnExportar, btnLimpiarRecomendaciones, btnRestablecer)
            }
          )
        }
      )
    }

    // Barra de navegación
    val barraNavegacion = new HBox(15) {
      padding = Insets(15)
      alignment = Pos.Center
      style = "-fx-background-color: #263238;"
      children = Seq(btnVerRegistro, btnVerTablas)
    }

    val root = new BorderPane() {
      top = barraNavegacion
      center = new ScrollPane() {
        content = panelRegistro
        fitToWidth = true
        style = "-fx-background: white;"
      }
    }

    // ================== EVENTOS ==================
    btnVerRegistro.onAction = _ => {
      root.center = new ScrollPane() {
        content = panelRegistro
        fitToWidth = true
        style = "-fx-background: white;"
      }
    }

    btnVerTablas.onAction = _ => {
      // ACTUALIZACIÓN AUTOMÁTICA al cambiar de vista
      cbFiltroDificultad.value.value = "Todos"
      tablaCursos.items = ObservableBuffer.from(CursoDAO.listar())
      tablaHorarios.items = ObservableBuffer.from(HorarioDAO.listar())
      root.center = new ScrollPane() {
        content = panelTablas
        fitToWidth = true
        style = "-fx-background: white;"
      }
    }

    // ================== STAGE ==================
    stage = new JFXApp3.PrimaryStage {
      title = "Recomendador Inteligente de Horarios"
      width = 1000
      height = 750
      scene = new Scene(root)
    }
  }
}