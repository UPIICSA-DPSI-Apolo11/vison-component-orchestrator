package upiicsa.dev.ServicioLimbo.service;

import upiicsa.dev.ServicioLimbo.dto.*;
import java.util.List;

public interface LimboService {

    // ====== FLUJO 1: AS registra paciente, LIMBO busca Optometrista ======
    AsignarOptometristaResponseDTO asignarOptometrista(AsignarOptometristaRequestDTO request);

    // ====== FLUJO 2: OP finaliza examen, LIMBO busca AS ======
    AsignarAsesorResponseDTO procesarConsultaFinalizada(ConsultaFinalizadaRequestDTO request);

    // ====== FLUJO 3: AS finaliza venta, LIMBO crea orden para técnicos ======
    AsignarOrdenTallerResponseDTO procesarVentaFinalizada(VentaFinalizadaRequestDTO request);

    // ====== CONSULTAS DE HISTORIAL ======
    List<HistorialAsignacionDTO> obtenerHistorialPorPaciente(Long idPaciente);
    HistorialAsignacionDTO obtenerDetalleAsignacion(Long idHistorial);

    // ====== ESTADOS DE USUARIOS ======
    void actualizarEstadoUsuario(Integer idSujeto, String estado);
    String obtenerEstadoUsuario(Integer idSujeto);
}
