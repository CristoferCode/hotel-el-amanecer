package com.mycompany.myapp.service.hotel;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.DecodeHintType;
import com.google.zxing.EncodeHintType;
import com.google.zxing.LuminanceSource;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.NotFoundException;
import com.google.zxing.Result;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeWriter;
import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import org.springframework.stereotype.Component;

/**
 * Genera el código QR (PNG) y el comprobante PDF de una reserva.
 * También lee un QR desde una imagen (para la recepción).
 * Librerías: ZXing (QR) y OpenPDF (PDF).
 */
@Component
public class ComprobanteGenerator {

    private static final Color COLOR_MARCA = new Color(196, 98, 45);
    private static final Color COLOR_SUAVE = new Color(250, 242, 235);
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(HotelSoporte.ZONA);

    /** Datos que se imprimen en el comprobante. */
    public record DatosComprobante(
        String codigoComprobante,
        String codigoReserva,
        String cliente,
        String documento,
        String correo,
        String habitacion,
        LocalDate fechaEntrada,
        String horaEntrada,
        LocalDate fechaSalida,
        String horaSalida,
        Integer noches,
        Integer huespedes,
        BigDecimal descuento,
        BigDecimal montoPagado,
        String metodoPago,
        String numeroOperacion,
        String estadoReserva,
        Instant fechaEmision
    ) {}

    /** PNG del QR. El QR contiene solo el código de reserva. */
    public byte[] generarQrPng(String contenido, int tamano) {
        try {
            Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
            hints.put(EncodeHintType.MARGIN, 1);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            BitMatrix matriz = new QRCodeWriter().encode(contenido, BarcodeFormat.QR_CODE, tamano, tamano, hints);
            ByteArrayOutputStream salida = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matriz, "PNG", salida);
            return salida.toByteArray();
        } catch (WriterException | IOException e) {
            throw new IllegalStateException("No se pudo generar el código QR", e);
        }
    }

    /** Lee el contenido de un QR desde una imagen en base64 (acepta "data:image/png;base64,..."). */
    public String leerQr(String imagenBase64) {
        try {
            String datos = imagenBase64.contains(",") ? imagenBase64.substring(imagenBase64.indexOf(',') + 1) : imagenBase64;
            byte[] bytes = Base64.getDecoder().decode(datos.trim());
            BufferedImage imagen = ImageIO.read(new ByteArrayInputStream(bytes));
            if (imagen == null) {
                throw HotelSoporte.error("El archivo no es una imagen válida (usa JPG o PNG).");
            }
            LuminanceSource fuente = new BufferedImageLuminanceSource(imagen);
            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(fuente));
            Map<DecodeHintType, Object> hints = new EnumMap<>(DecodeHintType.class);
            hints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);
            hints.put(DecodeHintType.POSSIBLE_FORMATS, List.of(BarcodeFormat.QR_CODE));
            Result resultado = new MultiFormatReader().decode(bitmap, hints);
            return resultado.getText().trim();
        } catch (NotFoundException e) {
            throw HotelSoporte.error("No se encontró un código QR en la imagen. Intenta con una foto más nítida.");
        } catch (IllegalArgumentException | IOException e) {
            throw HotelSoporte.error("No se pudo leer la imagen enviada.");
        }
    }

    public byte[] generarPdf(DatosComprobante d) {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        Document documento = new Document(PageSize.A5, 36, 36, 36, 36);
        try {
            PdfWriter.getInstance(documento, salida);
            documento.open();

            Font titulo = new Font(Font.HELVETICA, 18, Font.BOLD, COLOR_MARCA);
            Font subtitulo = new Font(Font.HELVETICA, 10, Font.NORMAL, Color.DARK_GRAY);
            Font etiqueta = new Font(Font.HELVETICA, 9, Font.BOLD, Color.DARK_GRAY);
            Font valor = new Font(Font.HELVETICA, 9, Font.NORMAL, Color.BLACK);
            Font total = new Font(Font.HELVETICA, 12, Font.BOLD, COLOR_MARCA);

            Paragraph encabezado = new Paragraph("Hotel El Amanecer", titulo);
            encabezado.setAlignment(Element.ALIGN_CENTER);
            documento.add(encabezado);

            Paragraph sub = new Paragraph("Comprobante de reserva · " + d.codigoComprobante(), subtitulo);
            sub.setAlignment(Element.ALIGN_CENTER);
            sub.setSpacingAfter(12);
            documento.add(sub);

            Image qr = Image.getInstance(generarQrPng(d.codigoReserva(), 300));
            qr.scaleAbsolute(120, 120);
            qr.setAlignment(Element.ALIGN_CENTER);
            documento.add(qr);

            Paragraph codigo = new Paragraph(d.codigoReserva(), new Font(Font.COURIER, 12, Font.BOLD, Color.BLACK));
            codigo.setAlignment(Element.ALIGN_CENTER);
            codigo.setSpacingAfter(12);
            documento.add(codigo);

            PdfPTable tabla = new PdfPTable(new float[] { 2f, 3f });
            tabla.setWidthPercentage(100);
            fila(tabla, "Cliente", d.cliente(), etiqueta, valor);
            fila(tabla, "Documento", d.documento(), etiqueta, valor);
            fila(tabla, "Correo", d.correo(), etiqueta, valor);
            fila(tabla, "Habitación", d.habitacion(), etiqueta, valor);
            fila(tabla, "Ingreso", fecha(d.fechaEntrada()) + " desde las " + d.horaEntrada(), etiqueta, valor);
            fila(tabla, "Salida", fecha(d.fechaSalida()) + " hasta las " + d.horaSalida(), etiqueta, valor);
            fila(tabla, "Noches / huéspedes", d.noches() + " noche(s) · " + d.huespedes() + " huésped(es)", etiqueta, valor);
            if (d.descuento() != null && d.descuento().signum() > 0) {
                fila(tabla, "Descuento", "S/ " + d.descuento().setScale(2, RoundingMode.HALF_UP), etiqueta, valor);
            }
            fila(tabla, "Método de pago", d.metodoPago() + (d.numeroOperacion() == null ? "" : " · Op. " + d.numeroOperacion()), etiqueta, valor);
            fila(tabla, "Estado de la reserva", d.estadoReserva().replace('_', ' '), etiqueta, valor);
            fila(tabla, "Emitido", d.fechaEmision() == null ? "" : FECHA_HORA.format(d.fechaEmision()), etiqueta, valor);
            documento.add(tabla);

            Paragraph monto = new Paragraph("Monto pagado: S/ " + d.montoPagado().setScale(2, RoundingMode.HALF_UP), total);
            monto.setAlignment(Element.ALIGN_RIGHT);
            monto.setSpacingBefore(10);
            documento.add(monto);

            Paragraph nota = new Paragraph(
                "Presente este código QR y su documento de identidad en recepción al llegar y al retirarse.",
                subtitulo
            );
            nota.setSpacingBefore(14);
            nota.setAlignment(Element.ALIGN_CENTER);
            documento.add(nota);
            documento.add(new Chunk(" "));
        } catch (DocumentException | IOException e) {
            throw new IllegalStateException("No se pudo generar el comprobante PDF", e);
        } finally {
            documento.close();
        }
        return salida.toByteArray();
    }

    private static void fila(PdfPTable tabla, String etiqueta, String valor, Font fEtiqueta, Font fValor) {
        PdfPCell celdaEtiqueta = new PdfPCell(new Paragraph(etiqueta, fEtiqueta));
        celdaEtiqueta.setBackgroundColor(COLOR_SUAVE);
        celdaEtiqueta.setBorder(Rectangle.BOTTOM);
        celdaEtiqueta.setBorderColor(Color.LIGHT_GRAY);
        celdaEtiqueta.setPadding(5);
        PdfPCell celdaValor = new PdfPCell(new Paragraph(valor == null ? "—" : valor, fValor));
        celdaValor.setBorder(Rectangle.BOTTOM);
        celdaValor.setBorderColor(Color.LIGHT_GRAY);
        celdaValor.setPadding(5);
        tabla.addCell(celdaEtiqueta);
        tabla.addCell(celdaValor);
    }

    private static String fecha(LocalDate fecha) {
        return fecha == null ? "—" : HotelSoporte.FECHA.format(fecha);
    }
}
