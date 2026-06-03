package upiicsa.dev.ServicioLimbo.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import upiicsa.dev.ServicioLimbo.client.OptometryClient;
import upiicsa.dev.ServicioLimbo.client.SalesClient;
import upiicsa.dev.ServicioLimbo.client.WorkshopClient;
import upiicsa.dev.ServicioLimbo.dto.*;
import upiicsa.dev.ServicioLimbo.entity.EstadoUsuario;
import upiicsa.dev.ServicioLimbo.entity.HistorialAsignacion;
import upiicsa.dev.ServicioLimbo.repository.EstadoUsuarioRepository;
import upiicsa.dev.ServicioLimbo.repository.HistorialAsignacionRepository;
import upiicsa.dev.ServicioLimbo.service.LimboService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
public class LimboServiceImpl implements LimboService {

    private final HistorialAsignacionRepository historialRepository;
    private final EstadoUsuarioRepository estadoUsuarioRepository;
    private final OptometryClient optometryClient;
    private final SalesClient salesClient;
    private final WorkshopClient workshopClient;

    public LimboServiceImpl(
            HistorialAsignacionRepository historialRepository,
            EstadoUsuarioRepository estadoUsuarioRepository,
            OptometryClient optometryClient,
            SalesClient salesClient,
            WorkshopClient workshopClient) {
        this.historialRepository = historialRepository;
        this.estadoUsuarioRepository = estadoUsuarioRepository;
        this.optometryClient = optometryClient;
        this.salesClient = salesClient;
        this.workshopClient = workshopClient;
    }

    /**
     * FLUJO 1: Asesor de Ventas registra paciente y presiona botón
     * LIMBO busca Optometrista disponible y lo asigna
     */
    @Override
    public AsignarOptometristaResponseDTO asignarOptometrista(AsignarOptometristaRequestDTO request) {
        try {
            log.info("LIMBO: Iniciando asignación de optometrista para paciente: {}", request.getIdPaciente());

            // 1. Llamar al servicio de Optometría para obtener optometrista disponible
            AsignarOptometristaResponseDTO response = optometryClient.asignarOptometrista(request);

            if (!response.getExito()) {
                log.warn("No hay optometrista disponible");
                return response;
            }

            // 2. Registrar en historial de asignaciones
            HistorialAsignacion historial = HistorialAsignacion.builder()
                .idPaciente(request.getIdPaciente().intValue())
                .idUsuarioAsignado(response.getIdOptometrista().intValue())
                .tipoAsignacion("OPTOMETRISTA")
                .estadoAsignacion("ACTIVA")
                .fechaAsignacion(request.getFechaAsignacion() != null ? 
                    request.getFechaAsignacion() : LocalDateTime.now())
                .rolUsuario("OPTOMETRISTA")
                .motivo(request.getMotivo() != null ? 
                    request.getMotivo() : "Asignación automática por LIMBO")
                .creadoPor(request.getCreadoPor())
                .fechaCreacion(LocalDateTime.now())
                .build();

            historialRepository.save(historial);
            log.info("Historial de asignación registrado: {}", historial.getIdHistorial());

            // 3. Actualizar estado del optometrista a OCUPADO
            actualizarEstadoUsuario(response.getIdOptometrista().intValue(), "OCUPADO");
            optometryClient.actualizarEstadoOptometrista(response.getIdOptometrista(), "OCUPADO");

            log.info("Optometrista {} asignado exitosamente", response.getIdOptometrista());
            return response;

        } catch (Exception e) {
            log.error("Error en asignación de optometrista", e);
            return AsignarOptometristaResponseDTO.builder()
                .exito(false)
                .mensaje("Error en la asignación: " + e.getMessage())
                .build();
        }
    }

    /**
     * FLUJO 2: Optometrista finaliza examen
     * LIMBO busca Asesor disponible y le asigna el paciente
     */
    @Override
    public AsignarAsesorResponseDTO procesarConsultaFinalizada(ConsultaFinalizadaRequestDTO request) {
        try {
            log.info("LIMBO: Procesando consulta finalizada para paciente: {}", request.getIdPaciente());

            // 1. Marcar asignación de optometrista como completada
            List<HistorialAsignacion> asignacionesOpto = historialRepository
                .findByIdPacienteAndTipoAsignacion(request.getIdPaciente(), "OPTOMETRISTA");
            
            if (!asignacionesOpto.isEmpty()) {
                HistorialAsignacion ultimaAsignacion = asignacionesOpto.get(asignacionesOpto.size() - 1);
                ultimaAsignacion.setEstadoAsignacion("COMPLETADA");
                ultimaAsignacion.setFechaFinalizacion(LocalDateTime.now());
                historialRepository.save(ultimaAsignacion);
                
                log.info("Asignación de optometrista marcada como completada");
                
                // Actualizar estado del optometrista a DISPONIBLE
                actualizarEstadoUsuario(ultimaAsignacion.getIdUsuarioAsignado().intValue(), "DISPONIBLE");
                optometryClient.actualizarEstadoOptometrista(ultimaAsignacion.getIdUsuarioAsignado().longValue(), "DISPONIBLE");
            }

            // 2. Buscar y asignar Asesor de Ventas disponible
            AsignarAsesorResponseDTO response = salesClient.asignarAsesor(
                request.getIdPaciente().longValue(), 
                request.getIdExamen().longValue()
            );

            if (!response.getExito()) {
                log.warn("No hay asesor de ventas disponible");
                return response;
            }

            // 3. Registrar en historial
            HistorialAsignacion historial = HistorialAsignacion.builder()
                .idPaciente(request.getIdPaciente().intValue())
                .idUsuarioAsignado(response.getIdAsesor().intValue())
                .tipoAsignacion("ASESOR")
                .estadoAsignacion("ACTIVA")
                .fechaAsignacion(request.getFechaConsulta() != null ? 
                    request.getFechaConsulta() : LocalDateTime.now())
                .rolUsuario("ASESOR_VENTAS")
                .motivo("Derivación después de examen completado")
                .notas("Examen finalizado por optometrista " + request.getIdOptometrista())
                .creadoPor(request.getCreadoPor())
                .fechaCreacion(LocalDateTime.now())
                .build();

            historialRepository.save(historial);
            log.info("Asesor {} asignado exitosamente", response.getIdAsesor());

            // 4. Actualizar estado del asesor a OCUPADO
            actualizarEstadoUsuario(response.getIdAsesor().intValue(), "OCUPADO");
            salesClient.actualizarEstadoAsesor(response.getIdAsesor(), "OCUPADO");

            return response;

        } catch (Exception e) {
            log.error("Error al procesar consulta finalizada", e);
            return AsignarAsesorResponseDTO.builder()
                .exito(false)
                .mensaje("Error en el procesamiento: " + e.getMessage())
                .build();
        }
    }

    /**
     * FLUJO 3: Asesor finaliza venta
     * LIMBO crea orden para todos los técnicos del taller
     */
    @Override
    public AsignarOrdenTallerResponseDTO procesarVentaFinalizada(VentaFinalizadaRequestDTO request) {
        try {
            log.info("LIMBO: Procesando venta finalizada para paciente: {}", request.getIdPaciente());

            // 1. Marcar asignación de asesor como completada
            List<HistorialAsignacion> asignacionesAsesor = historialRepository
                .findByIdPacienteAndTipoAsignacion(request.getIdPaciente(), "ASESOR");
            
            if (!asignacionesAsesor.isEmpty()) {
                HistorialAsignacion ultimaAsignacion = asignacionesAsesor.get(asignacionesAsesor.size() - 1);
                ultimaAsignacion.setEstadoAsignacion("COMPLETADA");
                ultimaAsignacion.setFechaFinalizacion(LocalDateTime.now());
                historialRepository.save(ultimaAsignacion);
                
                log.info("Asignación de asesor marcada como completada");
                
                // Actualizar estado del asesor a DISPONIBLE
                actualizarEstadoUsuario(ultimaAsignacion.getIdUsuarioAsignado().intValue(), "DISPONIBLE");
                salesClient.actualizarEstadoAsesor(ultimaAsignacion.getIdUsuarioAsignado().longValue(), "DISPONIBLE");
            }

            // 2. Crear orden para todos los técnicos del taller
            String especificaciones = "Venta ID: " + request.getIdVenta() + 
                                     " - Paciente ID: " + request.getIdPaciente() + 
                                     " - Total: $" + request.getTotalVenta();

            AsignarOrdenTallerResponseDTO response = workshopClient.asignarOrdenATodasLosTecnicos(
                request.getIdVenta().longValue(),
                request.getIdPaciente().longValue(), // ID del examen asociado
                especificaciones
            );

            if (!response.getExito()) {
                log.warn("No se pudo crear la orden para técnicos");
                return response;
            }

            // 3. Registrar en historial para cada técnico
            // (En la práctica, el workshop service manejará esto)
            HistorialAsignacion historial = HistorialAsignacion.builder()
                .idPaciente(request.getIdPaciente().intValue())
                .tipoAsignacion("ORDEN_TALLER")
                .estadoAsignacion("ACTIVA")
                .fechaAsignacion(LocalDateTime.now())
                .rolUsuario("TECNICO_TALLER")
                .motivo("Orden de fabricación generada por venta completada")
                .notas("Total técnicos asignados: " + response.getTotalTecnicos())
                .creadoPor(request.getCreadoPor())
                .fechaCreacion(LocalDateTime.now())
                .build();

            historialRepository.save(historial);
            log.info("Orden de taller {} creada para {} técnicos", 
                response.getIdOrden(), response.getTotalTecnicos());

            return response;

        } catch (Exception e) {
            log.error("Error al procesar venta finalizada", e);
            return AsignarOrdenTallerResponseDTO.builder()
                .exito(false)
                .mensaje("Error en el procesamiento: " + e.getMessage())
                .build();
        }
    }

    @Override
    public List<HistorialAsignacionDTO> obtenerHistorialPorPaciente(Long idPaciente) {
        return historialRepository.findByIdPacienteOrderByFechaAsignacionDesc(idPaciente.intValue())
            .stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    @Override
    public HistorialAsignacionDTO obtenerDetalleAsignacion(Long idHistorial) {
        return historialRepository.findById(idHistorial.intValue())
            .map(this::convertToDTO)
            .orElse(null);
    }

    @Override
    public void actualizarEstadoUsuario(Integer idSujeto, String estado) {
        try {
            Optional<EstadoUsuario> existente = estadoUsuarioRepository.findByIdSujeto(idSujeto);
            
            EstadoUsuario estadoUsuario;
            if (existente.isPresent()) {
                estadoUsuario = existente.get();
                estadoUsuario.setEstado(estado);
                estadoUsuario.setFechaActualizacion(LocalDateTime.now());
            } else {
                estadoUsuario = EstadoUsuario.builder()
                    .idSujeto(idSujeto)
                    .estado(estado)
                    .fechaActualizacion(LocalDateTime.now())
                    .build();
            }
            
            estadoUsuarioRepository.save(estadoUsuario);
            log.info("Estado del usuario {} actualizado a: {}", idSujeto, estado);
        } catch (Exception e) {
            log.error("Error al actualizar estado del usuario", e);
        }
    }

    @Override
    public String obtenerEstadoUsuario(Integer idSujeto) {
        return estadoUsuarioRepository.findByIdSujeto(idSujeto)
            .map(EstadoUsuario::getEstado)
            .orElse("DESCONOCIDO");
    }

    private HistorialAsignacionDTO convertToDTO(HistorialAsignacion entity) {
        return HistorialAsignacionDTO.builder()
            .idHistorial(entity.getIdHistorial() != null ? entity.getIdHistorial().longValue() : null)
            .idPaciente(entity.getIdPaciente() != null ? entity.getIdPaciente().longValue() : null)
            .idUsuarioAsignado(entity.getIdUsuarioAsignado() != null ? entity.getIdUsuarioAsignado().longValue() : null)
            .tipoAsignacion(entity.getTipoAsignacion())
            .estadoAsignacion(entity.getEstadoAsignacion())
            .fechaAsignacion(entity.getFechaAsignacion())
            .fechaFinalizacion(entity.getFechaFinalizacion())
            .rolUsuario(entity.getRolUsuario())
            .motivo(entity.getMotivo())
            .notas(entity.getNotas())
            .build();
    }
}
