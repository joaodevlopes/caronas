package br.edu.ifmg.caronas.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDateTime;

/**
 * Aviso para um usuário, como "Seu pedido foi aprovado". É criado pelo ouvinte {@code CaixaDeAvisos}.
 */
@Entity
public class Aviso {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String destinatarioId;

    private String caronaId;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false, length = 500)
    private String mensagem;

    @Column(nullable = false)
    private LocalDateTime criadoEm;

    /**
     * Construtor vazio exigido pelo JPA.
     */
    protected Aviso() {
    }

    public Aviso(String destinatarioId, String caronaId, String titulo, String mensagem, LocalDateTime criadoEm) {
        this.destinatarioId = destinatarioId;
        this.caronaId = caronaId;
        this.titulo = titulo;
        this.mensagem = mensagem;
        this.criadoEm = criadoEm;
    }

    public String getId() {
        return id;
    }

    public String getDestinatarioId() {
        return destinatarioId;
    }

    public String getCaronaId() {
        return caronaId;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getMensagem() {
        return mensagem;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }
}
