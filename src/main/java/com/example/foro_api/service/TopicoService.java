package com.example.foro.service;

import com.example.foro.dto.*;
import com.example.foro.model.*;
import com.example.foro.repository.TopicoRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TopicoService {

    private final TopicoRepository repo;

    public TopicoService(TopicoRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public TopicoResponseDTO crearTopico(TopicoCreateDTO dto) {
        // verifica duplicado
        repo.findByTituloAndMensaje(dto.getTitulo(), dto.getMensaje()).ifPresent(t -> {
            throw new DuplicateTopicoException("Ya existe un tópico con el mismo título y mensaje");
        });

        Topico t = Topico.builder()
                .titulo(dto.getTitulo())
                .mensaje(dto.getMensaje())
                .autor(dto.getAutor())
                .curso(dto.getCurso())
                .status(Status.ABIERTO)
                .build();

        Topico saved = repo.save(t);
        return mapToResponse(saved);
    }

    public List<TopicoResponseDTO> listarTopicos() {
        return repo.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public TopicoResponseDTO obtenerPorId(Long id) {
        Topico t = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Tópico no encontrado"));
        return mapToResponse(t);
    }

    @Transactional
    public TopicoResponseDTO actualizarTopico(Long id, TopicoUpdateDTO dto) {
        Topico t = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Tópico no encontrado"));
        // Si tit+msg cambian, comprobar duplicado (excepto sí mismo)
        if (!t.getTitulo().equals(dto.getTitulo()) || !t.getMensaje().equals(dto.getMensaje())) {
            repo.findByTituloAndMensaje(dto.getTitulo(), dto.getMensaje()).ifPresent(other -> {
                if (!other.getId().equals(id)) {
                    throw new DuplicateTopicoException("Ya existe un tópico con el mismo título y mensaje");
                }
            });
        }

        t.setTitulo(dto.getTitulo());
        t.setMensaje(dto.getMensaje());
        t.setAutor(dto.getAutor());
        t.setCurso(dto.getCurso());
        try {
            t.setStatus(Status.valueOf(dto.getStatus().toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Status inválido. Valores válidos: ABIERTO, RESPONDIDO, CERRADO");
        }
        Topico saved = repo.save(t);
        return mapToResponse(saved);
    }

    @Transactional
    public void eliminarTopico(Long id) {
        if (!repo.existsById(id)) {
            throw new ResourceNotFoundException("Tópico no encontrado");
        }
        repo.deleteById(id);
    }

    private TopicoResponseDTO mapToResponse(Topico t) {
        return TopicoResponseDTO.builder()
                .id(t.getId())
                .titulo(t.getTitulo())
                .mensaje(t.getMensaje())
                .fechaCreacion(t.getFechaCreacion())
                .status(t.getStatus().name())
                .autor(t.getAutor())
                .curso(t.getCurso())
                .build();
    }

    // Exceptions locales
    public static class DuplicateTopicoException extends RuntimeException {
        public DuplicateTopicoException(String msg) { super(msg); }
    }
    public static class ResourceNotFoundException extends RuntimeException {
        public ResourceNotFoundException(String msg) { super(msg); }
    }
    public static class BadRequestException extends RuntimeException {
        public BadRequestException(String msg) { super(msg); }
    }
}
