package com.rasju.backend.publicacoes;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse.BodyHandlers;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * Sobe o servidor de verdade, porque o MockMvc não aplica o limite de upload.
 * O usuário não tem conta, então nada é gravado: 409 quer dizer que a imagem passou pelo limite.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "linkedin.usuario-de-teste=teste-upload-sem-conta")
class PublicacaoUploadTests {

    @LocalServerPort
    int porta;

    @Test
    void aceitaImagemMaiorQueUmMega() throws Exception {
        assertThat(enviarImagem(2 * 1024 * 1024)).isEqualTo(409);
    }

    @Test
    void aceitaImagemDeCincoMegas() throws Exception {
        assertThat(enviarImagem(5 * 1024 * 1024)).isEqualTo(409);
    }

    private int enviarImagem(int bytes) throws Exception {
        String campo = "--limite\r\nContent-Disposition: form-data; name=\"%s\"\r\n\r\n%s\r\n";
        String inicio = campo.formatted("tipo", "PROPRIA") + campo.formatted("assunto", "Foto")
                + "--limite\r\nContent-Disposition: form-data; name=\"imagem\"; filename=\"foto.png\"\r\n"
                + "Content-Type: image/png\r\n\r\n";
        HttpRequest pedido = HttpRequest.newBuilder(URI.create("http://localhost:" + porta + "/api/publicacoes"))
                .header("Content-Type", "multipart/form-data; boundary=limite")
                .POST(BodyPublishers.concat(BodyPublishers.ofString(inicio),
                        BodyPublishers.ofByteArray(new byte[bytes]),
                        BodyPublishers.ofString("\r\n--limite--\r\n")))
                .build();
        try (HttpClient cliente = HttpClient.newHttpClient()) {
            return cliente.send(pedido, BodyHandlers.discarding()).statusCode();
        }
    }
}
