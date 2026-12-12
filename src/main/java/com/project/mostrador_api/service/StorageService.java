package com.project.mostrador_api.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.util.Set;
import java.util.UUID;

@Service
public class StorageService {

    private static final Set<String> FORMATOS_PERMITIDOS = Set.of("image/jpeg", "image/png", "image/webp");

    private static final long MAX_BYTES = 5 * 1024 * 1024; // 5 MB por archivo

    private final S3Client s3Client;
    private final String bucket;
    private final String publicUrl;

    public StorageService(S3Client s3Client, @Value("${cloudflare.r2.bucket}") String bucket, @Value("${cloudflare.r2.public-url}") String publicUrl)
    {
        this.s3Client = s3Client;
        this.bucket = bucket;
        this.publicUrl = publicUrl.endsWith("/") ? publicUrl.substring(0, publicUrl.length() - 1) : publicUrl;
    }

    //Sube una imagen a Cloudflare R2 y retorna su URL pública lista para guardar en BD. archivo MultipartFile recibido desde el controlador
    // carpeta Subcarpeta lógica, ej: "tiendas/{tiendaId}/productos" o "tiendas/{tiendaId}/logo"
    public String subirImagen(MultipartFile archivo, String carpeta)
    {
        validarArchivo(archivo);

        String extension = obtenerExtension(archivo.getContentType());
        String key = carpeta + "/" + UUID.randomUUID() + extension;

        try
        {
            PutObjectRequest putRequest = PutObjectRequest.builder().bucket(bucket).key(key).contentType(archivo.getContentType()).build();

            s3Client.putObject(putRequest, RequestBody.fromInputStream(archivo.getInputStream(), archivo.getSize()));

            return publicUrl + "/" + key;
        }
        catch (IOException e)
        {
            throw new RuntimeException("Error al procesar el archivo para subir a R2", e);
        }
    }

    //Elimina una imagen de R2 a partir de su URL pública completa.
    public void eliminarImagen(String urlImagen)
    {
        if (urlImagen == null || urlImagen.isBlank())
            return;

        String prefijo = publicUrl + "/";
        if (!urlImagen.startsWith(prefijo))
            return; // No pertenece a este bucket R2

        String key = urlImagen.substring(prefijo.length());

        DeleteObjectRequest deleteRequest = DeleteObjectRequest.builder().bucket(bucket).key(key).build();

        s3Client.deleteObject(deleteRequest);
    }

    private void validarArchivo(MultipartFile archivo)
    {
        if (archivo == null || archivo.isEmpty())
            throw new IllegalArgumentException("El archivo de imagen es obligatorio");

        if (archivo.getSize() > MAX_BYTES)
            throw new IllegalArgumentException("La imagen excede el tamaño máximo permitido de 5 MB");

        String contentType = archivo.getContentType();
        if (contentType == null || !FORMATOS_PERMITIDOS.contains(contentType.toLowerCase()))
            throw new IllegalArgumentException("Formato no válido. Solo se permiten imágenes JPEG, PNG o WebP");

    }

    private String obtenerExtension(String contentType)
    {
        return switch (contentType.toLowerCase())
        {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> ".jpg";
        };
    }
}
