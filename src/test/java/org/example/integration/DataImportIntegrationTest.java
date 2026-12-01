package org.example.integration;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
public class DataImportIntegrationTest extends IntegrationTest {
    private static final HttpServer server;
    private static final Path out;
    private static volatile String serverResponse = "";

    static{
        try{
            server = HttpServer.create(new InetSocketAddress("localhost", 0),0);
            server.createContext("/api/woods", exchange -> {
                byte[] body = serverResponse.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().add("Content-Type", "text/plain; charset=utf-8");
                exchange.sendResponseHeaders(200, body.length == 0 ? -1 : body.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(body);
                }
            });
            server.start();
            out = Files.createTempDirectory("wood-import").resolve("woods.json");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @DynamicPropertySource
    static void woodServer(DynamicPropertyRegistry reg) {
        reg.add("wood.server.url",()->"http://localhost:" + server.getAddress().getPort());
        reg.add("wood.import.file", out::toString);
    }

    @Autowired
    private WebApplicationContext context;

    @Value("${vigenere.key}")
    private String key;

    private MockMvc mvc;

    @BeforeEach
    void setUp() throws IOException {
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
        Files.deleteIfExists(out);
    }

    // pobiera zaszyfrowane dane, odszyfrowuje, zapisuje do pliku
    @Test
    void ImportDecrytionSaveTest() throws Exception {
        String expected = "{\"woods\":[{\"name\":\"Oak\",\"price\":120},{\"name\":\"Pine\",\"price\":80}]}";
        serverResponse = encrypt(expected, key);
        assertThat(serverResponse).isNotEqualTo(expected);

        mvc.perform(post("/api/import/woods").with(user("tester")))
                .andExpect(status().isOk())
                .andExpect(content().string(expected));

        assertThat(out).exists();
        assertThat(Files.readString(out)).isEqualTo(expected);
    }

    @Test
    void emptyResponse() {
        serverResponse = "";
        assertThatThrownBy(() ->
                mvc.perform(post("/api/import/woods").with(user("tester"))))
                .hasRootCauseInstanceOf(IllegalStateException.class);
        assertThat(out).doesNotExist();
    }

    @Test
    void importNoLogin() throws Exception {
        mvc.perform(post("/api/import/woods"))
                .andExpect(status().isUnauthorized());
    }

    @AfterAll
    static void stopServer(){
        server.stop(0);
    }

    public static String encrypt(String text, String key){

        StringBuilder res = new StringBuilder(text.length());
        String key_normalized = key.replaceAll("[^A-Za-z]","");

        int keyPosition = 0;

        for(char c:text.toCharArray()){
            if(c >= 'A' && c<= 'Z') {
                int shift = Character.toUpperCase(key_normalized.charAt(keyPosition % key_normalized.length())) - 'A';
                shift = -shift;
                res.append((char) ('A' + Math.floorMod(c - 'A' + shift,26)));
                keyPosition++;
            }else if(c >= 'a' && c<= 'z'){
                int shift = Character.toUpperCase(key_normalized.charAt(keyPosition % key_normalized.length())) - 'A';
                shift = -shift;
                res.append((char) ('a' + Math.floorMod(c - 'a' + shift,26)));
                keyPosition++;
            }else{
                res.append(c);
            }
        }
        return res.toString();
    }
}
