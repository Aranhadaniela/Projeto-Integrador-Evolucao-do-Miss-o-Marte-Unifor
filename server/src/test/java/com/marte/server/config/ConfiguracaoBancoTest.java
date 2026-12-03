package com.marte.server.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.nio.file.Path;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.springframework.core.env.PropertiesPropertySource;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.PropertiesLoaderUtils;

/** O banco padrao fica num caminho fixo (home do usuario), nao na pasta de onde o servidor sobe. */
class ConfiguracaoBancoTest {

    @Test
    void bancoPadraoFicaNaPastaMarteDoUsuario() throws Exception {
        assumeTrue(System.getenv("MARTE_DB_URL") == null && System.getenv("MARTE_H2_PATH") == null,
                "variaveis do banco definidas neste ambiente");
        Properties p = PropertiesLoaderUtils.loadProperties(new ClassPathResource("application.properties"));
        StandardEnvironment env = new StandardEnvironment();
        env.getPropertySources().addLast(new PropertiesPropertySource("app", p));

        String esperado = "jdbc:h2:file:" + System.getProperty("user.home") + "/.marte/marte";
        assertEquals(esperado, env.getProperty("spring.datasource.url"));
        assertEquals(Path.of(System.getProperty("user.home"), ".marte", "marte").toAbsolutePath(),
                Path.of(esperado.substring("jdbc:h2:file:".length())).toAbsolutePath());
    }
}
