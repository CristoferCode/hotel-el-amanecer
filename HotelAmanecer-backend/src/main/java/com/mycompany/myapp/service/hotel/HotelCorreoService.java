package com.mycompany.myapp.service.hotel;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;
import tech.jhipster.config.JHipsterProperties;

/**
 * Correos del caso de uso: código de verificación, confirmación de reserva
 * (con comprobante PDF y QR adjuntos) y recordatorios de 2 días y 1 día antes.
 *
 * Los métodos son @Async: si no hay servidor SMTP configurado, el error se registra
 * en el log y la operación del usuario no se ve afectada.
 */
@Service
public class HotelCorreoService {

    private static final Logger LOG = LoggerFactory.getLogger(HotelCorreoService.class);

    private final JavaMailSender mailSender;
    private final JHipsterProperties jHipsterProperties;

    public HotelCorreoService(JavaMailSender mailSender, JHipsterProperties jHipsterProperties) {
        this.mailSender = mailSender;
        this.jHipsterProperties = jHipsterProperties;
    }

    @Async
    public void enviarCodigoVerificacion(String correo, String nombre, String codigo) {
        String html = plantilla(
            "Verifica tu cuenta",
            "<p>Hola " + esc(nombre) + ",</p>" +
            "<p>Tu código de verificación es:</p>" +
            "<p style=\"font-size:28px;font-weight:bold;letter-spacing:6px\">" + esc(codigo) + "</p>" +
            "<p>El código vence en 15 minutos.</p>"
        );
        enviar(correo, "Hotel El Amanecer · Código de verificación", html, null, null);
    }

    @Async
    public void enviarConfirmacion(String correo, String nombre, String codigoReserva, byte[] pdf, byte[] qrPng) {
        String html = plantilla(
            "Reserva confirmada",
            "<p>Hola " + esc(nombre) + ",</p>" +
            "<p>Tu pago fue registrado y tu reserva está <strong>CONFIRMADA</strong>.</p>" +
            "<p>Código: <strong>" + esc(codigoReserva) + "</strong></p>" +
            "<p>Adjuntamos tu comprobante en PDF y tu código QR. Preséntalos junto con tu documento al llegar al hotel.</p>"
        );
        enviar(correo, "Reserva confirmada · " + codigoReserva, html, pdf, qrPng, codigoReserva);
    }

    @Async
    public void enviarRecordatorio(String correo, String nombre, String codigoReserva, LocalDate fechaEntrada, int diasAntes) {
        String cuerpo = diasAntes >= 2
            ? "<p>Estimado(a) " + esc(nombre) + ":</p>" +
              "<p>Le recordamos que su reserva está programada para el <strong>" + HotelSoporte.FECHA.format(fechaEntrada) + "</strong>.</p>" +
              "<p>Código: <strong>" + esc(codigoReserva) + "</strong></p>"
            : "<p>Estimado(a) " + esc(nombre) + ":</p>" +
              "<p>Su reserva es <strong>mañana</strong>. Lo esperamos.</p>" +
              "<p>Código: <strong>" + esc(codigoReserva) + "</strong></p>";
        enviar(correo, "Recordatorio de reserva · " + codigoReserva, plantilla("Recordatorio de reserva", cuerpo), null, null);
    }

    private void enviar(String para, String asunto, String html, byte[] pdf, byte[] qrPng) {
        enviar(para, asunto, html, pdf, qrPng, "reserva");
    }

    private void enviar(String para, String asunto, String html, byte[] pdf, byte[] qrPng, String nombreAdjunto) {
        try {
            MimeMessage mensaje = mailSender.createMimeMessage();
            boolean conAdjuntos = pdf != null || qrPng != null;
            MimeMessageHelper helper = new MimeMessageHelper(mensaje, conAdjuntos, StandardCharsets.UTF_8.name());
            helper.setTo(para);
            helper.setFrom(jHipsterProperties.getMail().getFrom());
            helper.setSubject(asunto);
            helper.setText(html, true);
            if (pdf != null) {
                helper.addAttachment("comprobante-" + nombreAdjunto + ".pdf", new ByteArrayResource(pdf), "application/pdf");
            }
            if (qrPng != null) {
                helper.addAttachment("qr-" + nombreAdjunto + ".png", new ByteArrayResource(qrPng), "image/png");
            }
            mailSender.send(mensaje);
            LOG.info("Correo enviado a {}: {}", para, asunto);
        } catch (MailException | MessagingException e) {
            LOG.warn("No se pudo enviar el correo '{}' a {} (¿servidor SMTP configurado?): {}", asunto, para, e.getMessage());
        }
    }

    private static String plantilla(String titulo, String cuerpo) {
        return (
            "<div style=\"font-family:Arial,sans-serif;max-width:520px;margin:auto;border:1px solid #eee;border-radius:10px;overflow:hidden\">" +
            "<div style=\"background:#c4622d;color:#fff;padding:16px 20px;font-size:18px;font-weight:bold\">Hotel El Amanecer</div>" +
            "<div style=\"padding:20px;color:#333\"><h2 style=\"margin-top:0\">" + esc(titulo) + "</h2>" + cuerpo + "</div>" +
            "</div>"
        );
    }

    private static String esc(String texto) {
        return texto == null ? "" : HtmlUtils.htmlEscape(texto);
    }
}
